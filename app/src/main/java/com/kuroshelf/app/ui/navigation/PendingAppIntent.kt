package com.kuroshelf.app.ui.navigation

import android.content.Intent
import com.kuroshelf.app.domain.ShareIntentParser
import com.kuroshelf.app.domain.SharedWishlistDraft
import com.kuroshelf.app.domain.model.RoutinePeriod

object AppIntentExtras {
    const val EXTRA_TARGET_TAB = "com.kuroshelf.app.extra.TARGET_TAB"
    const val EXTRA_ROUTINE_PERIOD = "com.kuroshelf.app.extra.ROUTINE_PERIOD"
}

sealed interface PendingAppIntent {
    data class ShareToWishlist(val draft: SharedWishlistDraft) : PendingAppIntent
    data class OpenTab(
        val tab: KuroTab,
        val routinePeriod: RoutinePeriod? = null
    ) : PendingAppIntent
}

fun parsePendingAppIntent(intent: Intent?): PendingAppIntent? {
    if (intent == null) return null

    if (intent.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
        val draft = ShareIntentParser.parse(
            subject = intent.getStringExtra(Intent.EXTRA_SUBJECT),
            text = intent.getStringExtra(Intent.EXTRA_TEXT)
        )
        return draft?.let { PendingAppIntent.ShareToWishlist(it) }
    }

    val tabRoute = intent.getStringExtra(AppIntentExtras.EXTRA_TARGET_TAB) ?: return null
    val tab = KuroTab.entries.firstOrNull { it.route == tabRoute } ?: return null
    val periodName = intent.getStringExtra(AppIntentExtras.EXTRA_ROUTINE_PERIOD)
    val period = periodName?.let { name ->
        RoutinePeriod.entries.firstOrNull { it.name == name }
    }
    return PendingAppIntent.OpenTab(tab = tab, routinePeriod = period)
}
