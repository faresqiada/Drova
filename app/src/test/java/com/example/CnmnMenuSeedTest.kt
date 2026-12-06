package com.example

import com.example.data.seed.CnmnFactorySeed
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Guards the Cnmn factory menu that was transcribed from the owner's two menu photos.
 *
 * These checks catch a bad merge or an accidental edit. They do not judge the prices: those were
 * copied exactly as printed, and the owner reviews them with the restaurant.
 */
class CnmnMenuSeedTest {

    private val menu = CnmnFactorySeed.restaurant.menu

    @Test
    fun restaurantIdentityMatchesThePrintedMenu() {
        val restaurant = CnmnFactorySeed.restaurant
        assertEquals("Cnmn factory", restaurant.nameAr)
        assertEquals("Cnmn factory", restaurant.nameEn)
        assertEquals("01287966669", restaurant.phone)
    }

    @Test
    fun restaurantAddressIsTheBranchTheOwnerWorksFrom() {
        val restaurant = CnmnFactorySeed.restaurant
        assertEquals(
            "West Point Mall, Vodafone Square, 6th of October City (2), Giza Governorate 3225011, Egypt",
            restaurant.addressAr
        )
        assertEquals(29.9539, restaurant.latitude ?: 0.0, 1e-4)
        assertEquals(30.9129, restaurant.longitude ?: 0.0, 1e-4)
    }

    @Test
    fun everyMenuSectionIsPresent() {
        val expected = listOf(
            "CNMN BOX TO GO 4 PCS",
            "CNMN BOX TO GO 9 PCS",
            "CNMN BOX TO GO 20 PCS",
            "CHEESE CAKE",
            "CLASSIC FROM THE OVEN",
            "MINI FROM THE OVEN",
            "BITES ROLL 5 PCS",
            "TIRAMISU & CUP",
            "EXTRA",
            "SOFT DRINKS",
            "HOT SPECIALTY DRINKS",
            "ICED DRINKS",
            "MOJITO DRINKS",
            "MATCHA DRINKS",
            "COMBOS"
        )
        assertEquals(expected, menu.map { it.category }.distinct())
    }

    @Test
    fun itemCountsPerSectionMatchTheMenu() {
        val expected = mapOf(
            "CNMN BOX TO GO 4 PCS" to 8,
            "CNMN BOX TO GO 9 PCS" to 6,
            "CNMN BOX TO GO 20 PCS" to 6,
            "CHEESE CAKE" to 5,
            "CLASSIC FROM THE OVEN" to 11,
            "MINI FROM THE OVEN" to 6,
            "BITES ROLL 5 PCS" to 6,
            "TIRAMISU & CUP" to 6,
            "EXTRA" to 10,
            "SOFT DRINKS" to 2,
            "HOT SPECIALTY DRINKS" to 22,
            "ICED DRINKS" to 10,
            "MOJITO DRINKS" to 3,
            "MATCHA DRINKS" to 3,
            "COMBOS" to 2
        )
        assertEquals(106, menu.size)
        assertEquals(expected, menu.groupingBy { it.category }.eachCount())
    }

    @Test
    fun idsAreUniqueAndEveryItemHasANameAndAPrice() {
        assertEquals(menu.size, menu.map { it.id }.distinct().size)
        menu.forEach { item ->
            assertTrue("blank id in ${item.category}", item.id.isNotBlank())
            assertTrue("blank name in ${item.category}", item.nameEn.isNotBlank())
            assertTrue("bad price for ${item.nameEn}", item.price > 0.0)
        }
    }

    @Test
    fun drinkSizesAreSeparateItems() {
        val espresso = menu.filter { it.nameEn.startsWith("Espresso") }
        assertEquals(listOf("Espresso (S)", "Espresso (M)"), espresso.map { it.nameEn })
        assertEquals(listOf(65.0, 70.0), espresso.map { it.price })
        // Hot tea is printed without a size, so it stays a single item.
        assertEquals(1, menu.count { it.nameEn == "Hot Tea" })
    }

    @Test
    fun spotCheckPricesFromThePhotos() {
        fun priceOf(name: String) = menu.first { it.nameEn == name }.price
        assertEquals(420.0, priceOf("Classic Roll 4 PCS"), 0.0)
        assertEquals(750.0, priceOf("Mini Pecan roll 9 PCS"), 0.0)
        assertEquals(400.0, priceOf("Mix Pecan Bites 20 PCS"), 0.0)
        assertEquals(100.0, priceOf("Classic cheese cake"), 0.0)
        assertEquals(160.0, priceOf("Pecan caramel - Chocolat Pecan roll"), 0.0)
        assertEquals(85.0, priceOf("Mini Strawberry Or Blueberry roll"), 0.0)
        assertEquals(95.0, priceOf("Chocos Bites"), 0.0)
        assertEquals(75.0, priceOf("cnmn cup caramel"), 0.0)
        assertEquals(45.0, priceOf("Extra Lotus & Extra Oreo"), 0.0)
        assertEquals(35.0, priceOf("soft drinks"), 0.0)
        assertEquals(100.0, priceOf("Spanish Latte (M)"), 0.0)
        assertEquals(140.0, priceOf("Strawberry Matcha"), 0.0)
        assertEquals(175.0, priceOf("SAVING COMBO"), 0.0)
    }
}
