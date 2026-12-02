package com.barakwebsoft.shopzen.feature.home

import com.barakwebsoft.shopzen.domain.model.ShoppingListDetail

/**
 * UI State for the Home screen.
 */
data class HomeUiState(
    val isLoading: Boolean = true,
    val lists: List<ShoppingListDetail> = emptyList(),
    val searchQuery: String = "",
    val filteredLists: List<ShoppingListDetail> = emptyList()
) {
    /**
     * Whether the user has no lists created at all (true zero-state).
     */
    val isTrueEmpty: Boolean
        get() = !isLoading && lists.isEmpty()

    /**
     * Total count of active shopping lists.
     */
    val totalActiveLists: Int
        get() = lists.size

    /**
     * Whether the floating "New List" action button should be rendered.
     * True only when lists are loaded and at least one shopping list exists.
     * In the true empty state, the empty-state CTA is rendered instead, avoiding duplicate buttons.
     */
    val shouldShowFab: Boolean
        get() = !isLoading && lists.isNotEmpty()
}

