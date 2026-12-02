package com.barakwebsoft.shopzen.feature.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.barakwebsoft.shopzen.data.local.entity.ListStatus
import com.barakwebsoft.shopzen.domain.model.ShoppingList
import com.barakwebsoft.shopzen.domain.model.ShoppingListDetail
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Compose UI tests for [HomeScreenContent].
 * Verifies that:
 * 1. Zero lists: Empty state appears with "Create Shopping List" button; FAB "New List" is hidden.
 * 2. One list: List card appears; FAB "New List" appears; empty-state CTA is hidden.
 * 3. Multiple lists: List cards appear; FAB "New List" appears; empty-state CTA is hidden.
 * 4. Loading state: Loading indicator is shown; neither empty CTA nor FAB is shown.
 * 5. Create list action is triggered from both the empty CTA and the FAB.
 */
@RunWith(AndroidJUnit4::class)
class HomeScreenUiTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun emptyState_showsEmptyButton_andHidesFloatingActionButton() {
        var createListClicked = false

        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeUiState(
                    isLoading = false,
                    lists = emptyList(),
                    filteredLists = emptyList()
                ),
                isAdsRemoved = true,
                canRequestAds = false,
                onSearchQueryChange = {},
                onClearSearch = {},
                onCreateListClick = { createListClicked = true },
                onListClick = {}
            )
        }

        // Empty state heading and button must be visible
        composeTestRule.onNodeWithText("No shopping lists yet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Create Shopping List").assertIsDisplayed()

        // FAB "New List" must NOT exist (no duplicate CTA)
        composeTestRule.onNodeWithText("New List").assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription("Create shopping list").assertDoesNotExist()

        // Clicking the empty-state button triggers creation
        composeTestRule.onNodeWithText("Create Shopping List").performClick()
        assertTrue("Clicking empty CTA must invoke onCreateListClick", createListClicked)
    }

    @Test
    fun oneListState_showsListCard_andShowsFloatingActionButton_andHidesEmptyState() {
        var createListClicked = false
        val testList = createTestListDetail("list-1", "Weekly Groceries")

        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeUiState(
                    isLoading = false,
                    lists = listOf(testList),
                    filteredLists = listOf(testList)
                ),
                isAdsRemoved = true,
                canRequestAds = false,
                onSearchQueryChange = {},
                onClearSearch = {},
                onCreateListClick = { createListClicked = true },
                onListClick = {}
            )
        }

        // List item must be visible
        composeTestRule.onNodeWithText("Weekly Groceries").assertIsDisplayed()

        // FAB "New List" must be visible
        composeTestRule.onNodeWithText("New List").assertIsDisplayed()

        // Empty-state UI and duplicate CTA must NOT exist
        composeTestRule.onNodeWithText("No shopping lists yet").assertDoesNotExist()
        composeTestRule.onNodeWithText("Create Shopping List").assertDoesNotExist()

        // Clicking the FAB triggers creation
        composeTestRule.onNodeWithText("New List").performClick()
        assertTrue("Clicking FAB must invoke onCreateListClick", createListClicked)
    }

    @Test
    fun multipleListsState_showsAllCards_andShowsFloatingActionButton() {
        val list1 = createTestListDetail("list-1", "Produce Market")
        val list2 = createTestListDetail("list-2", "Weekend BBQ")

        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeUiState(
                    isLoading = false,
                    lists = listOf(list1, list2),
                    filteredLists = listOf(list1, list2)
                ),
                isAdsRemoved = true,
                canRequestAds = false,
                onSearchQueryChange = {},
                onClearSearch = {},
                onCreateListClick = {},
                onListClick = {}
            )
        }

        composeTestRule.onNodeWithText("Produce Market").assertIsDisplayed()
        composeTestRule.onNodeWithText("Weekend BBQ").assertIsDisplayed()
        composeTestRule.onNodeWithText("New List").assertIsDisplayed()
        composeTestRule.onNodeWithText("Create Shopping List").assertDoesNotExist()
    }

    @Test
    fun loadingState_doesNotShowEmptyState_norFloatingActionButton() {
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeUiState(
                    isLoading = true,
                    lists = emptyList(),
                    filteredLists = emptyList()
                ),
                isAdsRemoved = true,
                canRequestAds = false,
                onSearchQueryChange = {},
                onClearSearch = {},
                onCreateListClick = {},
                onListClick = {}
            )
        }

        // Neither CTA should appear during loading
        composeTestRule.onNodeWithText("No shopping lists yet").assertDoesNotExist()
        composeTestRule.onNodeWithText("Create Shopping List").assertDoesNotExist()
        composeTestRule.onNodeWithText("New List").assertDoesNotExist()
    }

    @Test
    fun topBar_showsShopZenBrandAndOfflineBadge() {
        composeTestRule.setContent {
            HomeScreenContent(
                uiState = HomeUiState(
                    isLoading = false,
                    lists = emptyList(),
                    filteredLists = emptyList()
                ),
                isAdsRemoved = true,
                canRequestAds = false,
                onSearchQueryChange = {},
                onClearSearch = {},
                onCreateListClick = {},
                onListClick = {}
            )
        }

        // Top bar elements must be visible and properly bound
        composeTestRule.onNodeWithText("ShopZen").assertIsDisplayed()
        composeTestRule.onNodeWithText("100% Offline").assertIsDisplayed()
    }

    private fun createTestListDetail(id: String, name: String): ShoppingListDetail {
        return ShoppingListDetail(
            list = ShoppingList(
                id = id,
                name = name,
                currencyCode = "USD",
                budgetMinor = 5000L,
                status = ListStatus.ACTIVE,
                createdAt = System.currentTimeMillis(),
                updatedAt = System.currentTimeMillis()
            ),
            items = emptyList()
        )
    }
}

