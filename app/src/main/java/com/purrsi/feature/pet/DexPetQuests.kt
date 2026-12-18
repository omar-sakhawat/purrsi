package com.purrsi.feature.pet

import android.content.Context
import com.purrsi.data.PurrsiPreferences

data class PurrQuest(
    val id: String,
    val titleFa: String,
    val titleEn: String,
    val target: Int,
    val rewardCoins: Int,
    val rewardBond: Int
)

object DexPetQuests {
    private const val PREF = "purr_quests_state"

    val defaultQuests = listOf(
        PurrQuest("feed", "غذا دادن به پرسی", "Feed Purrsi", 1, 35, 10),
        PurrQuest("pet", "نوازش پرسی (۳ بار)", "Pet Purrsi (3x)", 3, 40, 12),
        PurrQuest("groom", "شونه کردن و آراستن", "Groom Fur", 1, 30, 8),
        PurrQuest("focus", "جلسه تمرکز پومودورو", "Pomodoro Focus", 1, 50, 20)
    )

    fun getProgress(context: Context, questId: String): Int {
        val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        return prefs.getInt("progress_${DexPetDay.dayKey()}_$questId", 0)
    }

    fun incrementProgress(context: Context, questId: String, amount: Int = 1) {
        val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        val key = "progress_${DexPetDay.dayKey()}_$questId"
        val cur = prefs.getInt(key, 0)
        val quest = defaultQuests.firstOrNull { it.id == questId } ?: return
        val updated = (cur + amount).coerceAtMost(quest.target)
        prefs.edit().putInt(key, updated).apply()
    }

    fun isClaimed(context: Context, questId: String): Boolean {
        val prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE)
        return prefs.getBoolean("claimed_${DexPetDay.dayKey()}_$questId", false)
    }

    fun claimReward(context: Context, questId: String): Boolean {
        if (isClaimed(context, questId)) return false
        val quest = defaultQuests.firstOrNull { it.id == questId } ?: return false
        if (getProgress(context, questId) < quest.target) return false

        context.getSharedPreferences(PREF, Context.MODE_PRIVATE).edit()
            .putBoolean("claimed_${DexPetDay.dayKey()}_$questId", true)
            .apply()

        PurrsiPreferences.addCompanionBond(context, quest.rewardBond)
        return true
    }
}
