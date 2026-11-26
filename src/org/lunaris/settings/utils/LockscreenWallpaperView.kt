/*
 * Copyright (C) 2024-2026 Lunaris AOSP
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.lunaris.settings.utils

import android.app.WallpaperManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.widget.ImageView

class LockscreenWallpaperView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : ImageView(context, attrs, defStyleAttr) {

    private var receiverRegistered: Boolean = false

    private val wallpaperChangedReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            updateLockscreenWallpaper()
        }
    }

    init {
        updateLockscreenWallpaper()
    }

    private fun updateLockscreenWallpaper() {
        val wallpaperManager = WallpaperManager.getInstance(context)
        val lockDrawable: Drawable? = try {
            wallpaperManager.getDrawable(WallpaperManager.FLAG_LOCK)
                ?: wallpaperManager.drawable
                ?: wallpaperManager.builtInDrawable
        } catch (_: Exception) {
            try {
                wallpaperManager.drawable
            } catch (_: Exception) {
                null
            }
        }

        if (lockDrawable != null) {
            setImageDrawable(lockDrawable)
        }
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (!receiverRegistered) {
            context.registerReceiver(
                wallpaperChangedReceiver,
                IntentFilter(Intent.ACTION_WALLPAPER_CHANGED),
                Context.RECEIVER_EXPORTED
            )
            receiverRegistered = true
        }
        updateLockscreenWallpaper()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        if (receiverRegistered) {
            try {
                context.unregisterReceiver(wallpaperChangedReceiver)
            } catch (_: IllegalArgumentException) {
            }
            receiverRegistered = false
        }
    }
}
