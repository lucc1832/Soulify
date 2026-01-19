package com.example.myapplication.utils

object EmotionUtils {
    fun getEventEmotion(days: Int): String {
        return when {
            days == 0 -> "就是今天！🎉"
            days in 1..7 -> "近在咫尺，心跳加速 💓"
            days in 8..30 -> "期待在慢慢发酵 🍷"
            days in 31..100 -> "为了这一天，努力也变得甜美 🍬"
            days > 100 -> "虽然遥远，但光芒从未熄灭 ✨"
            else -> "美好的回忆，永远珍藏 📦" // days < 0
        }
    }
}
