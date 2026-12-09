package com.example

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Guards the published Firestore rules against drifting away from what the app needs.
 *
 * The app can only read a restaurant, create a phone user, and list orders if the rules allow it;
 * these checks fail loudly when a rule change would quietly empty a screen.
 */
class FirestoreRulesTest {

    private fun repoFile(path: String): File {
        val candidates = listOf(File(path), File("../$path"))
        return candidates.firstOrNull { it.exists() }
            ?: error("cannot find $path from ${File(".").absolutePath}")
    }

    private fun compact(text: String) = text.replace(Regex("\\s+"), "")

    private val rules = compact(repoFile("firestore.rules").readText())

    @Test
    fun signedInUsersCanBrowseRestaurantsAndOnlyTheOwnerOrAdminWrites() {
        assertTrue(
            "restaurants must be readable by any signed-in user",
            rules.contains("match/restaurants/{restaurantId}") && rules.contains("allowread:ifsignedIn();")
        )
        assertTrue(
            "restaurant writes must be limited to the owner or an admin",
            rules.contains("allowwrite:ifisAdmin()||(isRestaurant()&&(restaurantId==request.auth.uid||resource.data.ownerUid==request.auth.uid));")
        )
    }

    @Test
    fun emailAndPhoneUsersCanCreateTheirProfile() {
        assertTrue(
            "phone sign-in must be able to create the user document",
            rules.contains("sign_in_providerin['google.com','phone','password']")
        )
    }

    @Test
    fun roleRequestsMayCarryTheApplicantPhone() {
        assertTrue(
            "a captain or restaurant application keeps the applicant phone number",
            rules.contains("'requesterUid','requestedRole','status','email','fullName','phone'")
        )
    }

    @Test
    fun orderListsAreAllowedForTheRoleFieldsTheAppFiltersOn() {
        assertTrue(
            "customer orders",
            rules.contains("(signedIn()&&resource.data.customerId==request.auth.uid)")
        )
        assertTrue(
            "restaurant orders",
            rules.contains("(signedIn()&&resource.data.restaurantId==request.auth.uid)")
        )
        assertTrue(
            "captain deliveries",
            rules.contains("(signedIn()&&resource.data.captainId==request.auth.uid)")
        )
        assertTrue(
            "unclaimed orders ready for pickup, for captains only",
            rules.contains(
                "isCaptain()&&resource.data.status=='READY_FOR_PICKUP'&&resource.data.captainId==null"
            )
        )
    }

    @Test
    fun orderReadsDoNotDependOnGetOnlyHelpers() {
        val start = rules.indexOf("match/orders/{orderId}{")
        assertTrue("the orders block must exist", start >= 0)
        val ordersBlock = rules.substring(start, minOf(rules.length, start + 1200))
        val readClause = ordersBlock.substringAfter("allowread:", "")
        assertFalse(
            "isOrderCustomer uses get() and cannot authorise a list query",
            readClause.contains("isOrderCustomer(orderId)")
        )
    }

    @Test
    fun ordersStayClosedToEveryoneElse() {
        assertFalse("no public order reads", rules.contains("allowread:iftrue"))
        assertTrue(
            "the deny-all fallback must stay in place",
            rules.contains("match/{document=**}{allowread,write:iffalse;}")
        )
    }

    @Test
    fun theAppNeverListensToOrdersWithoutARoleFilter() {
        val repository = compact(
            repoFile("app/src/main/java/com/example/data/repository/OrderRepositoryImpl.kt").readText()
        )
        assertTrue(
            "the repository must build its listeners from OrderQueryPlan",
            repository.contains("OrderQueryPlan.forRole(role,uid)")
        )
        assertFalse(
            "an unfiltered orders listener is denied for every role but admin",
            repository.contains("collection(COLLECTION).addSnapshotListener")
        )
    }
}
