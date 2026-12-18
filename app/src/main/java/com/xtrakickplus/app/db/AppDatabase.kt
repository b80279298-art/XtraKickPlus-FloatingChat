package com.xtrakickplus.app.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.xtrakickplus.app.model.PendingKickFollow
import com.xtrakickplus.app.model.NotificationUser
import com.xtrakickplus.app.model.ShownNotification
import com.xtrakickplus.app.model.VideoPosition
import com.xtrakickplus.app.model.VideoPositionAlias
import com.xtrakickplus.app.model.chat.RecentEmote
import com.xtrakickplus.app.model.ui.Bookmark
import com.xtrakickplus.app.model.ui.LocalFollowChannel
import com.xtrakickplus.app.model.ui.LocalFollowGame
import com.xtrakickplus.app.model.ui.MutedChatUser
import com.xtrakickplus.app.model.ui.OfflineVideo
import com.xtrakickplus.app.model.ui.SavedFilter
import com.xtrakickplus.app.model.ui.RecentSearch
import com.xtrakickplus.app.model.ui.SortChannel
import com.xtrakickplus.app.model.ui.SortGame
import com.xtrakickplus.app.model.ui.VodBookmarkIgnoredUser

@Database(
    entities = [OfflineVideo::class, RecentEmote::class, VideoPosition::class, VideoPositionAlias::class, LocalFollowChannel::class, LocalFollowGame::class, Bookmark::class, VodBookmarkIgnoredUser::class, SortChannel::class, SortGame::class, ShownNotification::class, NotificationUser::class, SavedFilter::class, RecentSearch::class, MutedChatUser::class, PendingKickFollow::class],
    version = 42
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun pendingKickFollows(): PendingKickFollowDao

    abstract fun videos(): VideosDao
    abstract fun recentEmotes(): RecentEmotesDao
    abstract fun videoPositions(): VideoPositionsDao
    abstract fun localFollowsChannel(): LocalFollowsChannelDao
    abstract fun localFollowsGame(): LocalFollowsGameDao
    abstract fun bookmarks(): BookmarksDao
    abstract fun vodBookmarkIgnoredUsers(): VodBookmarkIgnoredUsersDao
    abstract fun mutedChatUsers(): MutedChatUsersDao
    abstract fun sortChannelDao(): SortChannelDao
    abstract fun sortGameDao(): SortGameDao
    abstract fun shownNotificationsDao(): ShownNotificationsDao
    abstract fun notificationsDao(): NotificationUsersDao
    abstract fun savedFiltersDao(): SavedFiltersDao
    abstract fun recentSearchDao(): RecentSearchDao
}
