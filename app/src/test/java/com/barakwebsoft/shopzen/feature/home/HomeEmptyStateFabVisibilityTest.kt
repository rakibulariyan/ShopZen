package com.barakwebsoft.shopzen.feature.home

import com.barakwebsoft.shopzen.data.local.entity.ListStatus
import com.barakwebsoft.shopzen.domain.model.ShoppingList
import com.barakwebsoft.shopzen.domain.model.ShoppingListDetail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests validating conditional UI state for Home screen list creation CTAs.
 *
 * Verifies that:
 * 1. Zero lists (empty state): `isTrueEmpty == true`, `shouldShowFab == false`
 * 2. One list: `isTrueEmpty == false`, `shouldShowFab == true`
 * 3. Multiple lists: `isTrueEmpty == false`, `shouldShowFab == true`
 * 4. Loading state: `isLoading == true` ensures neither `isTrueEmpty` nor `shouldShowFab` is active
 * 5. Mutual exclusivity: `isTrueEmpty` and `shouldShowFab` can NEVER be true simultaneously
 * 6. Search with 0 matches preserves `shouldShowFab == true` and does not trigger true empty state
 */
class HomeEmptyStateFabVisibilityTest {

    @Test
    fun zeroLists_isTrueEmptyIsTrue_andShouldShowFabIsFalse() {
        val state = HomeUiState(
            isLoading = false,
            lists = emptyList(),
            filteredLists = emptyList()
        )

        assertTrue("Empty state must be active when lists collection is empty", state.isTrueEmpty)
        assertFalse("Floating New List button must be hidden when lists collection is empty", state.shouldShowFab)
    }

    @Test
    fun oneList_isTrueEmptyIsFalse_andShouldShowFabIsTrue() {
        val testList = createSampleList("list-1", "Weekly Groceries")
        val state = HomeUiState(
            isLoading = false,
            lists = listOf(testList),
            filteredLists = listOf(testList)
        )

        assertFalse("Empty state must NOT be active when 1 list exists", state.isTrueEmpty)
        assertTrue("Floating New List button must be visible when 1 list exists", state.shouldShowFab)
        assertEquals(1, state.totalActiveLists)
    }

    @Test
    fun multipleLists_isTrueEmptyIsFalse_andShouldShowFabIsTrue() {
        val list1 = createSampleList("list-1", "Produce Market")
        val list2 = createSampleList("list-2", "Weekend BBQ")
        val list3 = createSampleList("list-3", "Party Supplies")
        val state = HomeUiState(
            isLoading = false,
            lists = listOf(list1, list2, list3),
            filteredLists = listOf(list1, list2, list3)
        )

        assertFalse("Empty state must NOT be active when multiple lists exist", state.isTrueEmpty)
        assertTrue("Floating New List button must be visible when multiple lists exist", state.shouldShowFab)
        assertEquals(3, state.totalActiveLists)
    }

    @Test
    fun loadingState_neitherIsTrueEmptyNorShouldShowFabIsTrue() {
        val state = HomeUiState(
            isLoading = true,
            lists = emptyList(),
            filteredLists = emptyList()
        )

        assertTrue(state.isLoading)
        assertFalse("Loading state must not show empty-state CTA", state.isTrueEmpty)
        assertFalse("Loading state must not show FAB", state.shouldShowFab)
    }

    @Test
    fun mutualExclusivity_emptyStateCtaAndFabCanNeverAppearSimultaneously() {
        val testCases = listOf(
            HomeUiState(isLoading = true, lists = emptyList()),
            HomeUiState(isLoading = true, lists = listOf(createSampleList("1", "L1"))),
            HomeUiState(isLoading = false, lists = emptyList()),
            HomeUiState(isLoading = false, lists = listOf(createSampleList("1", "L1"))),
            HomeUiState(isLoading = false, lists = listOf(createSampleList("1", "L1"), createSampleList("2", "L2")))
        )

        for (state in testCases) {
            val bothActive = state.isTrueEmpty && state.shouldShowFab
            assertFalse(
                "Duplicate CTA violation: isTrueEmpty and shouldShowFab cannot both be true in state: $state",
                bothActive
            )
        }
    }

    @Test
    fun searchWithNoMatches_keepsFabVisible_andDoesNotTriggerTrueEmptyState() {
        val list = createSampleList("list-1", "Produce Market")
        val state = HomeUiState(
            isLoading = false,
            lists = listOf(list),
            searchQuery = "Unknown Item",
            filteredLists = emptyList()
        )

        assertTrue("Filtered lists are empty for search", state.filteredLists.isEmpty())
        assertFalse("isTrueEmpty must be false because collection has lists in DB", state.isTrueEmpty)
        assertTrue("FAB must stay visible so user can create a list from search screen", state.shouldShowFab)
    }

    private fun createSampleList(id: String, name: String): ShoppingListDetail {
        return ShoppingListDetail(
            list = ShoppingList(
                id = id,
                name = name,
                currencyCode = "USD",
                budgetMinor = 4000L,
                status = ListStatus.ACTIVE,
                createdAt = 1000L,
                updatedAt = 1000L
            ),
            items = emptyList()
        )
    }
}

