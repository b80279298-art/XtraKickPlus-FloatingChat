package com.xtrakickplus.app.ui.channel.suggested

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.cachedIn
import com.xtrakickplus.app.repository.KickRepository
import com.xtrakickplus.app.repository.datasource.ChannelSuggestedDataSource
import com.xtrakickplus.app.ui.channel.ChannelPagerFragmentArgs
import com.xtrakickplus.app.util.AppConstants
import com.xtrakickplus.app.util.KickApiHelper
import com.xtrakickplus.app.util.prefs
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@HiltViewModel
class ChannelSuggestedViewModel @Inject constructor(
    @ApplicationContext applicationContext: Context,
    private val kickRepository: KickRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val args = ChannelPagerFragmentArgs.fromSavedStateHandle(savedStateHandle)

    val flow = Pager(
        PagingConfig(pageSize = 30, prefetchDistance = 10, initialLoadSize = 30)
    ) {
        ChannelSuggestedDataSource(
            channelLogin = args.channelLogin,
            kickWebHeaders = KickApiHelper.getKickWebHeaders(applicationContext, true),
            kickRepository = kickRepository,
            enableIntegrity = applicationContext.prefs().getBoolean(AppConstants.ENABLE_INTEGRITY, false),
            networkLibrary = applicationContext.prefs().getString(AppConstants.NETWORK_LIBRARY, "OkHttp"),
        )
    }.flow.cachedIn(viewModelScope)
}
