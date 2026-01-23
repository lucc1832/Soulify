package com.example.myapplication.ui.breakeven

import com.example.myapplication.data.entity.Goods
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class CostResult(
    val dailyCost: Double,
    val daysUsed: Long,
    val progress: Int,
    val estimatedEndDate: String,
    val breakEvenDate: String // Date when daily cost reaches 1.0
)

object BreakevenUtils {

    fun calculateCost(item: Goods): CostResult {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val buyDate = try {
            dateFormat.parse(item.buyDate)
        } catch (e: Exception) {
            null
        } ?: Date()

        val now = Date()
        val diffInMillis = now.time - buyDate.time
        val daysUsed = TimeUnit.DAYS.convert(diffInMillis, TimeUnit.MILLISECONDS).coerceAtLeast(1)

        val price = item.buyPrice ?: 0.0
        val dailyCost = if (daysUsed > 0) price / daysUsed else price

        val lifespan = item.roiCycleDays ?: 365
        val progress = if (lifespan > 0) {
            ((daysUsed.toDouble() / lifespan) * 100).toInt().coerceIn(0, 100)
        } else {
            0
        }
        
        // Calculate ROI Date (Target End Date based on Lifespan)
        val roiEndMillis = buyDate.time + TimeUnit.DAYS.toMillis(lifespan.toLong())
        val roiEndDate = dateFormat.format(Date(roiEndMillis))
        
        // Calculate Break-even Date (When Daily Cost = 1.0, i.e., Days Used = Price)
        // If price is 0, break-even is immediate (buyDate)
        val daysToBreakEven = price.toLong()
        val breakEvenMillis = buyDate.time + TimeUnit.DAYS.toMillis(daysToBreakEven)
        val breakEvenDate = dateFormat.format(Date(breakEvenMillis))

        return CostResult(
            dailyCost = String.format(java.util.Locale.US, "%.2f", dailyCost).toDouble(),
            daysUsed = daysUsed,
            progress = progress,
            estimatedEndDate = roiEndDate, // This is the "推算到期"
            breakEvenDate = breakEvenDate   // This is the "预计回本" (when cost = 1/day)
        )
    }
}
