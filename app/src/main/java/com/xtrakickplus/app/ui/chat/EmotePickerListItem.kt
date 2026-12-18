package com.xtrakickplus.app.ui.chat

import com.xtrakickplus.app.model.chat.Emote

sealed class EmotePickerListItem {
    data class SectionHeader(val section: EmotePickerSection) : EmotePickerListItem()
    data class EmoteEntry(
        val sectionKey: String,
        val emote: Emote,
        val indexInSection: Int,
    ) : EmotePickerListItem()
}
