package com.example.util

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.example.data.FreeFireEdition

/**
 * Monitors foreground application transitions using Android's UsageStatsManager
 * (PACKAGE_USAGE_STATS) so the floating panel shows only while the armed Free Fire
 * edition is active in the foreground and hides when the user exits to Home or other apps.
 */
class ForegroundAppMonitor(private val context: Context) {

    private var lastObservedForegroundPackage: String? = null
    private var lastPollTimestampMs: Long = 0L

    fun reset(initialForegroundPackage: String? = null) {
        lastObservedForegroundPackage = initialForegroundPackage
        lastPollTimestampMs = System.currentTimeMillis()
    }

    fun hasUsageAccess(): Boolean = AppLauncherHelper.hasUsageAccessPermission(context)

    fun isTargetGameForeground(edition: FreeFireEdition, resolvedPackage: String?): Boolean? {
        if (!hasUsageAccess()) return null

        val manager = context.getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager
            ?: return null

        val now = System.currentTimeMillis()
        val windowStart = if (lastPollTimestampMs > 0L) {
            (lastPollTimestampMs - 2_000L).coerceAtLeast(now - 60_000L)
        } else {
            now - 30_000L
        }

        val events = runCatching { manager.queryEvents(windowStart, now) }.getOrNull() ?: return null
        val event = UsageEvents.Event()

        var latestResumedPkg: String? = null
        var latestResumedTs = 0L
        var targetStoppedOrPausedTs = 0L

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            val pkg = event.packageName ?: continue
            when (event.eventType) {
                UsageEvents.Event.ACTIVITY_RESUMED -> {
                    if (event.timeStamp >= latestResumedTs) {
                        latestResumedTs = event.timeStamp
                        latestResumedPkg = pkg
                    }
                }
                @Suppress("DEPRECATION")
                UsageEvents.Event.MOVE_TO_FOREGROUND -> {
                    if (event.timeStamp >= latestResumedTs) {
                        latestResumedTs = event.timeStamp
                        latestResumedPkg = pkg
                    }
                }
                UsageEvents.Event.ACTIVITY_STOPPED -> {
                    if (isMatchingGame(pkg, edition, resolvedPackage) &&
                        event.timeStamp > targetStoppedOrPausedTs
                    ) {
                        targetStoppedOrPausedTs = event.timeStamp
                    }
                }
            }
        }

        if (latestResumedPkg != null) {
            lastObservedForegroundPackage = latestResumedPkg
        } else if (targetStoppedOrPausedTs > 0L &&
            isMatchingGame(lastObservedForegroundPackage, edition, resolvedPackage)
        ) {
            // Game activity stopped with no newer resumed activity from the game.
            lastObservedForegroundPackage = null
        }

        lastPollTimestampMs = now
        return isMatchingGame(lastObservedForegroundPackage, edition, resolvedPackage)
    }

    private fun isMatchingGame(
        pkg: String?,
        edition: FreeFireEdition,
        resolvedPackage: String?
    ): Boolean {
        if (pkg.isNullOrBlank()) return false
        return edition.matchesPackage(pkg) || (resolvedPackage != null && pkg == resolvedPackage)
    }
}
