package com.libred.ui.navigation

import top.yukonga.miuix.kmp.nav.core.NavBackStack

internal class Navigator(
    val backStack: NavBackStack,
) {
    val current: Screen?
        get() = backStack.lastOrNull() as? Screen

    fun push(screen: Screen) {
        if (backStack.lastOrNull() == screen) return
        backStack.add(screen)
    }

    fun replace(screen: Screen) {
        if (backStack.isEmpty()) {
            backStack.add(screen)
        } else {
            backStack[backStack.lastIndex] = screen
        }
    }

    fun pop(): Boolean {
        if (backStack.size <= 1) return false
        backStack.removeAt(backStack.lastIndex)
        return true
    }

    fun popTo(screen: Screen): Boolean {
        val index = backStack.indexOfLast { it == screen }
        if (index == -1) return false
        while (backStack.lastIndex > index) {
            backStack.removeAt(backStack.lastIndex)
        }
        return true
    }

    fun resetTo(screen: Screen) {
        backStack.clear()
        backStack.add(screen)
    }
}
