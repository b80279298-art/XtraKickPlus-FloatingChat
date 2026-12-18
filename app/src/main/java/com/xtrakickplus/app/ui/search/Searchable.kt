package com.xtrakickplus.app.ui.search

interface Searchable {
    fun search(query: String, saveToHistory: Boolean = false)
}
