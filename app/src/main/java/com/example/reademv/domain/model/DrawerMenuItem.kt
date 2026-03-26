package com.example.reademv.domain.model

import androidx.compose.ui.graphics.vector.ImageVector
/**
 * DrawerMenuItem is a data class that represents a menu item in the drawer.
 * It is used to display the menu item in the drawer.
 * It is also used to navigate to the destination when the menu item is clicked.
 * It is also used to display the selected and unselected icons.
 * It is also used to display the notification badge.
 */
data class DrawerMenuItem(
    val label:String,
    val destination:String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val hasNotification: Boolean,
    val badgeCount:Int? = null,

    )