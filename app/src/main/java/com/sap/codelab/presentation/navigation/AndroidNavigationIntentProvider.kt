package com.sap.codelab.presentation.navigation

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.sap.codelab.data.service.NavigationIntentProvider
import com.sap.codelab.view.detail.ViewMemo
import com.sap.codelab.view.detail.BUNDLE_MEMO_ID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementation of NavigationIntentProvider that handles UI navigation.
 * This class belongs in the presentation layer and can safely depend on UI components.
 */
@Singleton
class AndroidNavigationIntentProvider @Inject constructor(
    private val context: Context
) : NavigationIntentProvider {
    
    override fun createMemoViewIntent(memoId: Long): PendingIntent {
        val intent = Intent(context, ViewMemo::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra(BUNDLE_MEMO_ID, memoId)
        }

        return PendingIntent.getActivity(
            context,
            memoId.toInt(), // Use memo ID as request code for unique pending intents
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
