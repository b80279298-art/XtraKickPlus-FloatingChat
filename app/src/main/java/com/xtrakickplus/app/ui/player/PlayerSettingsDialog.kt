package com.xtrakickplus.app.ui.player

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import com.xtrakickplus.app.util.bundleOf
import androidx.core.view.isVisible
import com.xtrakickplus.app.R
import com.xtrakickplus.app.databinding.PlayerSettingsBinding
import com.xtrakickplus.app.util.AppConstants
import com.xtrakickplus.app.util.AuthStateHelper
import com.xtrakickplus.app.util.DiagnosticLogger
import com.xtrakickplus.app.util.prefs
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class PlayerSettingsDialog : BottomSheetDialogFragment() {

    companion object {

        private const val TYPE = "type"
        private const val SPEED = "speed"

        fun newInstance(videoType: String?, speedText: String?): PlayerSettingsDialog {
            return PlayerSettingsDialog().apply {
                arguments = bundleOf(
                    TYPE to videoType,
                    SPEED to speedText,
                )
            }
        }
    }

    private var _binding: PlayerSettingsBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = PlayerSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val behavior = BottomSheetBehavior.from(view.parent as View)
        behavior.skipCollapsed = true
        behavior.state = BottomSheetBehavior.STATE_EXPANDED
        val arguments = requireArguments()
        val videoType = arguments.getString(TYPE)
        with(binding) {
            if (videoType != PlayerFragment.STREAM && requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_SPEED, false)) {
                menuSpeed.visibility = View.VISIBLE
                menuSpeed.setOnClickListener {
                    (parentFragment as? PlayerFragment)?.showSpeedDialog()
                    dismiss()
                }
                setSpeed(arguments.getString(SPEED))
            }
            if (requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_QUALITY, false)) {
                menuQuality.visibility = View.VISIBLE
                menuQuality.setOnClickListener { dismiss() }
                (parentFragment as? PlayerFragment)?.setQualityText()
            }
            if (videoType == PlayerFragment.STREAM) {
                if (requireContext().prefs().getBoolean(AppConstants.MULTIPOV_ENABLED, true)) {
                    menuMultiPov.visibility = View.VISIBLE
                    menuMultiPov.setOnClickListener {
                        (parentFragment as? PlayerFragment)?.openMultiPov()
                        dismiss()
                    }
                }
                if (requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_RESTART, false)) {
                    menuRestart.visibility = View.VISIBLE
                    menuRestart.setOnClickListener {
                        (parentFragment as? PlayerFragment)?.restartPlayer()
                        dismiss()
                    }
                }
                if (requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_REWIND, true)) {
                    menuRewind.visibility = View.VISIBLE
                    menuRewind.setOnClickListener {
                        (parentFragment as? PlayerFragment)?.showRewindLiveDialog()
                        dismiss()
                    }
                }
                if (!requireContext().prefs().getBoolean(AppConstants.CHAT_DISABLE, false)) {
                    val isLoggedIn = AuthStateHelper.isKickLoggedIn(requireContext())
                    if (requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_CHAT_BAR, true)) {
                        menuChatBar.visibility = View.VISIBLE
                        val isChatBarVisible = requireContext().prefs().getBoolean(AppConstants.KEY_CHAT_BAR_VISIBLE, true)
                        menuChatBar.text = when {
                            !isLoggedIn && isChatBarVisible -> getString(R.string.hide_login_prompt)
                            !isLoggedIn && !isChatBarVisible -> getString(R.string.show_login_prompt)
                            isChatBarVisible -> getString(R.string.hide_chat_bar)
                            else -> getString(R.string.show_chat_bar)
                        }
                        menuChatBar.setOnClickListener {
                            (parentFragment as? PlayerFragment)?.toggleChatBar()
                            dismiss()
                        }
                    }
                    if (requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_CHAT_DISCONNECT, true)) {
                        menuChatDisconnect.visibility = View.VISIBLE
                        if ((parentFragment as? PlayerFragment)?.isActive() == true) {
                            menuChatDisconnect.text = getString(R.string.disconnect_chat)
                            menuChatDisconnect.setOnClickListener {
                                (parentFragment as? PlayerFragment)?.disconnect()
                                dismiss()
                            }
                        } else {
                            menuChatDisconnect.text = getString(R.string.connect_chat)
                            menuChatDisconnect.setOnClickListener {
                                (parentFragment as? PlayerFragment)?.reconnect()
                                dismiss()
                            }
                        }
                    }
                }
                if (requireContext().prefs().getBoolean(AppConstants.DEBUG_PLAYER_MENU_PLAYLIST_TAGS, false)) {
                    menuMediaPlaylistTags.visibility = View.VISIBLE
                    menuMediaPlaylistTags.setOnClickListener {
                        (parentFragment as? PlayerFragment)?.showPlaylistTags(true)
                        dismiss()
                    }
                    menuMultivariantPlaylistTags.visibility = View.VISIBLE
                    menuMultivariantPlaylistTags.setOnClickListener {
                        (parentFragment as? PlayerFragment)?.showPlaylistTags(false)
                        dismiss()
                    }
                }
            }
            if (videoType == PlayerFragment.VIDEO) {
                if (requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_BOOKMARK, true)) {
                    (parentFragment as? PlayerFragment)?.checkBookmark()
                }
            }
            if (videoType != PlayerFragment.OFFLINE_VIDEO && requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_SHARE, true)) {
                menuShare.visibility = View.VISIBLE
                menuShare.setOnClickListener {
                    (parentFragment as? PlayerFragment)?.share()
                    dismiss()
                }
            }
            if (videoType != PlayerFragment.OFFLINE_VIDEO && requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_DOWNLOAD, true)) {
                menuDownload.visibility = View.VISIBLE
                menuDownload.setOnClickListener {
                    (parentFragment as? PlayerFragment)?.showDownloadDialog()
                    dismiss()
                }
            }
            if (videoType != PlayerFragment.CLIP && requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_SLEEP, true)) {
                menuTimer.visibility = View.VISIBLE
                menuTimer.setOnClickListener {
                    (parentFragment as? PlayerFragment)?.showSleepTimerDialog()
                    dismiss()
                }
            }
            if ((parentFragment as? PlayerFragment)?.getIsPortrait() == false) {
                if (requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_ASPECT, false)) {
                    menuRatio.visibility = View.VISIBLE
                    menuRatio.setOnClickListener {
                        (parentFragment as? PlayerFragment)?.setResizeMode()
                        dismiss()
                    }
                }
                if (requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_CHAT_TOGGLE, false)) {
                    menuChatToggle.visibility = View.VISIBLE
                    if (requireContext().prefs().getBoolean(AppConstants.KEY_CHAT_OPENED, true)) {
                        menuChatToggle.text = getString(R.string.hide_chat)
                        menuChatToggle.setOnClickListener {
                            (parentFragment as? PlayerFragment)?.hideChat()
                            dismiss()
                        }
                    } else {
                        menuChatToggle.text = getString(R.string.show_chat)
                        menuChatToggle.setOnClickListener {
                            (parentFragment as? PlayerFragment)?.showChat()
                            dismiss()
                        }
                    }
                }
            }
            if (requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_VOLUME, false)) {
                menuVolume.visibility = View.VISIBLE
                menuVolume.setOnClickListener {
                    (parentFragment as? PlayerFragment)?.showVolumeDialog()
                    dismiss()
                }
            }
            (parentFragment as? PlayerFragment)?.setSubtitlesButton()
            if ((videoType == PlayerFragment.STREAM || videoType == PlayerFragment.VIDEO) &&
                !requireContext().prefs().getBoolean(AppConstants.CHAT_DISABLE, false) &&
                requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_RELOAD_EMOTES, true)
            ) {
                menuReloadEmotes.visibility = View.VISIBLE
                menuReloadEmotes.setOnClickListener {
                    (parentFragment as? PlayerFragment)?.reloadEmotes()
                    dismiss()
                }
            }
            val isVideoStatsActive = (parentFragment as? PlayerFragment)?.isVideoStatsVisible() == true
            menuVideoStats.setText(if (isVideoStatsActive) R.string.hide_video_stats else R.string.show_video_stats)
            menuVideoStats.setOnClickListener {
                (parentFragment as? PlayerFragment)?.toggleVideoStats()
                dismiss()
            }

            menuFloatingChat.visibility = View.VISIBLE
            menuFloatingChat.text = getString(R.string.floating_chat)
            menuFloatingChat.setOnClickListener {
                showFloatingChatSettingsDialog()
                dismiss()
            }
        }
    }

    private fun showFloatingChatSettingsDialog() {
        val playerFragment = parentFragment as? PlayerFragment ?: return
        val context = requireContext()
        val prefs = context.prefs()

        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            setPadding(16, 16, 16, 16)
        }

        val enabledSwitch = Switch(context).apply {
            text = context.getString(R.string.floating_chat_enabled)
            isChecked = prefs.getBoolean(AppConstants.FLOATING_CHAT_ENABLED, false)
        }
        root.addView(enabledSwitch)

        fun seekBar(label: String, current: Int, min: Int, max: Int, onChange: (Int) -> Unit) {
            val tv = TextView(context).apply { text = "$label: $current%" }
            val sb = SeekBar(context).apply {
                max = max - min
                progress = current - min
                setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                    override fun onProgressChanged(s: SeekBar, p: Int, fromUser: Boolean) {
                        tv.text = "$label: ${p + min}%"
                        if (fromUser) onChange(p + min)
                    }
                    override fun onStartTrackingTouch(s: SeekBar) {}
                    override fun onStopTrackingTouch(s: SeekBar) {}
                })
            }
            root.addView(tv)
            root.addView(sb)
        }

        seekBar(context.getString(R.string.floating_chat_opacity),
            prefs.getInt(AppConstants.FLOATING_CHAT_OPACITY, 70), 0, 100) { opacity ->
            prefs.edit { putInt(AppConstants.FLOATING_CHAT_OPACITY, opacity) }
        }
        seekBar(context.getString(R.string.floating_chat_width),
            prefs.getInt(AppConstants.FLOATING_CHAT_WIDTH, 30), 10, 100) { width ->
            prefs.edit { putInt(AppConstants.FLOATING_CHAT_WIDTH, width) }
        }
        seekBar(context.getString(R.string.floating_chat_height),
            prefs.getInt(AppConstants.FLOATING_CHAT_HEIGHT, 40), 10, 100) { height ->
            prefs.edit { putInt(AppConstants.FLOATING_CHAT_HEIGHT, height) }
        }

        AlertDialog.Builder(context)
            .setTitle(context.getString(R.string.floating_chat))
            .setView(root)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                playerFragment.floatingChatEnabled = enabledSwitch.isChecked
                playerFragment.floatingChatWidthPct = prefs.getInt(AppConstants.FLOATING_CHAT_WIDTH, 30)
                playerFragment.floatingChatHeightPct = prefs.getInt(AppConstants.FLOATING_CHAT_HEIGHT, 40)
                playerFragment.floatingChatOpacityPct = prefs.getInt(AppConstants.FLOATING_CHAT_OPACITY, 70)
                playerFragment.applyFloatingChatLayout()
                playerFragment.saveFloatingChatPrefs()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    fun setQuality(text: String?) {
        with(binding) {
            if (!text.isNullOrBlank() && menuQuality.isVisible) {
                qualityValue.visibility = View.VISIBLE
                qualityValue.text = text
                menuQuality.setOnClickListener {
                    DiagnosticLogger.e("KickVodQuality", "settingsQualityClick parent=${parentFragment?.javaClass?.simpleName} text=$text")
                    (parentFragment as? PlayerFragment)?.showQualityDialog()
                    dismiss()
                }
            }
        }
    }

    fun setSpeed(text: String?) {
        with(binding) {
            if (!text.isNullOrBlank() && menuSpeed.isVisible) {
                speedValue.visibility = View.VISIBLE
                speedValue.text = text
            }
        }
    }

    fun setBookmarkText(isBookmarked: Boolean) {
        with(binding) {
            menuBookmark.visibility = View.VISIBLE
            menuBookmark.text = getString(if (isBookmarked) R.string.remove_bookmark else R.string.add_bookmark)
            menuBookmark.setOnClickListener {
                (parentFragment as? PlayerFragment)?.saveBookmark()
                dismiss()
            }
        }
    }

    fun setSubtitles(available: Boolean = false) {
        with(binding) {
            menuSubtitles.isVisible = available && requireContext().prefs().getBoolean(AppConstants.PLAYER_MENU_SUBTITLES, true)
            menuSubtitles.text = getString(R.string.subtitles)
            menuSubtitles.setOnClickListener {
                (parentFragment as? PlayerFragment)?.showSubtitleSelection()
                dismiss()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
