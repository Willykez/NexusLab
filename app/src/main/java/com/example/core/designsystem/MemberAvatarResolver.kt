package com.example.core.designsystem

import androidx.annotation.DrawableRes
import com.example.R

/**
 * Resolves bundled real member profile photos by username/nickname or full name.
 * Returns null for newly added members so avatars gracefully fall back to gradient initials.
 */
@DrawableRes
fun resolveMemberAvatarRes(nameOrUsername: String): Int? {
    val key = nameOrUsername.trim().lowercase()
    return when {
        "willykez" in key || "elia" in key || "mwenda" in key -> R.drawable.avatar_willykez
        "dizaki" in key || "ezekiel" in key || "enock" in key -> R.drawable.avatar_dizaki
        "mchibula" in key || "pili" in key || "machibula" in key -> R.drawable.avatar_mchibula
        "galaxy" in key || "gerald" in key || "karisha" in key -> R.drawable.avatar_galaxy
        "zawadi" in key || "martine" in key -> R.drawable.avatar_zawadi
        else -> null
    }
}
