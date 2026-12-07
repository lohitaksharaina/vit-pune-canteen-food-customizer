package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.CustomisedOrderItem
import com.example.data.model.CustomizationPricingStatus
import com.example.data.model.OrderStatus
import com.example.data.model.UserRole
import com.example.data.repository.OrderRepository
import com.example.ui.viewmodel.AppMode
import com.example.ui.viewmodel.RestaurantViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CrossModeSyncAndFeaturesTest {

    @Test
    fun `student to chef and chef to student order lifecycle syncs cleanly`() {
        val repo = OrderRepository.getInstance()
        repo.clearCart()

        // Student adds customized item and places order
        repo.addToCart(
            CustomisedOrderItem(
                menuItemId = "vit_snack_01",
                name = "Puneri Special Misal Pav",
                unitPrice = 50.0,
                quantity = 1,
                isVeg = true,
                dislikedIngredients = listOf("Onions (Kanda)"),
                chefNote = "Extra crispy pav",
                spicePreference = "Spicy"
            )
        )
        val result = repo.placeOrder("Aarav", "Table 07")
        assertTrue(result.isSuccess)
        val placed = result.getOrThrow()

        // Student -> Chef: Chef sees the order with customizations
        val chefViewOrder = repo.orders.value.find { it.orderId == placed.orderId }
        assertNotNull(chefViewOrder)
        assertEquals(OrderStatus.RECEIVED, chefViewOrder?.status)
        assertEquals(listOf("Onions (Kanda)"), chefViewOrder?.items?.first()?.dislikedIngredients)
        assertEquals("Extra crispy pav", chefViewOrder?.items?.first()?.chefNote)

        // Chef -> Student: Chef accepts, marks ready, and settles at counter
        repo.acceptOrder(placed.orderId)
        assertEquals(
            OrderStatus.ACCEPTED_PREPARING,
            repo.orders.value.find { it.orderId == placed.orderId }?.status
        )

        repo.markOrderReady(placed.orderId)
        assertEquals(
            OrderStatus.READY_FOR_COUNTER,
            repo.orders.value.find { it.orderId == placed.orderId }?.status
        )

        repo.markOrderPaidAtCounter(placed.orderId)
        val settled = repo.orders.value.find { it.orderId == placed.orderId }
        assertEquals(OrderStatus.COMPLETED_SETTLED, settled?.status)
        assertTrue(settled?.isPaidAtCounter == true)
    }

    @Test
    fun `student to admin and admin to student custom pricing and stock sync`() {
        val repo = OrderRepository.getInstance()
        repo.clearCart()

        // Student -> Admin: Student places customized order
        repo.addToCart(
            CustomisedOrderItem(
                menuItemId = "vit_ff_01",
                name = "Veg Cheese Grilled Sandwich",
                unitPrice = 70.0,
                quantity = 1,
                isVeg = true,
                dislikedIngredients = listOf("Capsicum / Bell Peppers"),
                chefNote = "Add extra cheese"
            )
        )
        val placed = repo.placeOrder("Rohan", "Table 03").getOrThrow()
        assertTrue(repo.orders.value.any { it.orderId == placed.orderId && it.hasCustomizations })

        // Admin -> Student & Chef: Admin proposes custom price
        repo.proposeCustomPrice(placed.orderId, 90.0, "Extra cheese surcharge")
        val proposed = repo.orders.value.find { it.orderId == placed.orderId }
        assertEquals(CustomizationPricingStatus.PRICE_PROPOSED_BY_ADMIN, proposed?.customizationPricingStatus)
        assertEquals(90.0, proposed?.proposedCustomPrice ?: 0.0, 0.01)

        // Student responds -> Chef & Admin see accepted status
        repo.respondToCustomPrice(placed.orderId, accept = true)
        val accepted = repo.orders.value.find { it.orderId == placed.orderId }
        assertEquals(CustomizationPricingStatus.ACCEPTED_BY_CUSTOMER, accepted?.customizationPricingStatus)
        assertEquals(90.0, accepted?.subtotal ?: 0.0, 0.01)
    }

    @Test
    fun `admin to student and admin to chef dish and ingredient availability sync`() {
        val repo = OrderRepository.getInstance()

        // Admin toggles dish stock
        val testItemId = "vit_snack_01"
        val wasItemOut = repo.unavailableItemIds.value.contains(testItemId)
        repo.toggleItemAvailability(testItemId)
        assertEquals(!wasItemOut, repo.unavailableItemIds.value.contains(testItemId))
        repo.toggleItemAvailability(testItemId)
        assertEquals(wasItemOut, repo.unavailableItemIds.value.contains(testItemId))

        // Admin toggles customization ingredient stock
        val testIngredient = "Onions (Kanda)"
        val wasIngOut = repo.unavailableIngredients.value.contains(testIngredient)
        repo.toggleIngredientAvailability(testIngredient)
        assertEquals(!wasIngOut, repo.unavailableIngredients.value.contains(testIngredient))
        repo.toggleIngredientAvailability(testIngredient)
        assertEquals(wasIngOut, repo.unavailableIngredients.value.contains(testIngredient))
    }

    @Test
    fun `chef to admin settlement and feedback submission sync`() {
        val repo = OrderRepository.getInstance()
        repo.clearCart()

        repo.addToCart(
            CustomisedOrderItem(
                menuItemId = "vit_bev_02",
                name = "Kadak Special Cutting Chai",
                unitPrice = 15.0,
                quantity = 2,
                isVeg = true
            )
        )
        val placed = repo.placeOrder("Sneha", "Table 11").getOrThrow()

        // Chef settles order -> Admin revenue & settled count reflect it
        repo.acceptOrder(placed.orderId)
        repo.markOrderReady(placed.orderId)
        repo.markOrderPaidAtCounter(placed.orderId)
        val adminSeen = repo.orders.value.find { it.orderId == placed.orderId }
        assertTrue(adminSeen?.isPaidAtCounter == true)
        assertEquals(OrderStatus.COMPLETED_SETTLED, adminSeen?.status)

        // Student submits feedback -> Chef feedback list receives it
        val fb = repo.submitFeedback("Sneha", 5, "Chai was piping hot and delicious!")
        assertTrue(repo.feedbackList.value.any { it.id == fb.id && it.studentName == "Sneha" && it.rating == 5 })
    }

    @Test
    fun `student name persists in SharedPreferences across logins`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // Clear any prior saved name
        context.getSharedPreferences("vit_canteen_prefs", Context.MODE_PRIVATE).edit().clear().commit()

        val vm1 = RestaurantViewModel()
        vm1.loadSavedStudentName(context)
        assertTrue(vm1.login("student", "vit_student"))
        assertEquals(AppMode.CUSTOMER, vm1.currentMode.value)
        // First time: prompt should appear
        assertTrue(vm1.showStudentNamePrompt.value)

        // Save student name
        vm1.saveStudentName(context, "Pranav Joshi")
        assertFalse(vm1.showStudentNamePrompt.value)
        assertEquals("Pranav Joshi", vm1.savedStudentName.value)
        assertEquals("Pranav Joshi", vm1.customerName.value)

        // Simulate app restart / new ViewModel instance
        val vm2 = RestaurantViewModel()
        vm2.loadSavedStudentName(context)
        vm2.quickDemoLogin(UserRole.STUDENT)
        assertEquals(AppMode.CUSTOMER, vm2.currentMode.value)
        // Saved name should be loaded and prompt should NOT appear again
        assertEquals("Pranav Joshi", vm2.savedStudentName.value)
        assertEquals("Pranav Joshi", vm2.customerName.value)
        assertFalse(vm2.showStudentNamePrompt.value)
    }
}
