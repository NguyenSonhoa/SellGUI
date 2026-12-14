package me.aov.sellgui.managers

import me.aov.sellgui.SellGUIMain
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.function.Consumer

/** Prices can call Bukkit and third-party hooks, so their work belongs to the player's region. */
class AsyncPriceCalculator(private val plugin: SellGUIMain) {
    private val defer = plugin.config.getBoolean("performance.async-calculations", true)

    private fun dispatch(player: Player, action: () -> Unit) {
        if (defer) plugin.tasks.later(player, action = action)
        else plugin.tasks.forPlayer(player, action)
    }

    fun calculatePriceAsync(item: ItemStack?, player: Player, callback: Consumer<Double>) {
        dispatch(player) { callback.accept(calculatePriceSync(item, player)) }
    }

    fun calculatePricesAsync(items: Array<ItemStack?>, player: Player, callback: Consumer<Array<Double?>>) {
        dispatch(player) { callback.accept(Array(items.size) { calculatePriceSync(items[it], player) }) }
    }

    fun calculateInventoryValueAsync(player: Player, callback: Consumer<Double>) {
        dispatch(player) {
            callback.accept(player.inventory.contents.sumOf { item ->
                if (item == null) 0.0 else item.amount * calculatePriceSync(item, player)
            })
        }
    }

    private fun calculatePriceSync(item: ItemStack?, player: Player): Double {
        if (item == null) return 0.0
        return try {
            plugin.getPriceCache()?.getCachedPrice(item, player)?.let { return it }
            val price = plugin.getPriceManager()?.getItemPriceWithPlayer(item, player) ?: 0.0
            if (price > 0) plugin.getPriceCache()?.cachePrice(item, player, price)
            price
        } catch (exception: Exception) {
            plugin.logger.warning("Error calculating price for ${item.type}: ${exception.message}")
            0.0
        }
    }

    fun getStats(): AsyncStats = AsyncStats(false, 0, 0, 0)
    fun shutdown() = Unit

    class AsyncStats(private val enabled: Boolean, private val maxConcurrent: Int, private val activeThreads: Int, private val queuedTasks: Int) {
        fun isEnabled(): Boolean = enabled
        fun getMaxConcurrent(): Int = maxConcurrent
        fun getActiveThreads(): Int = activeThreads
        fun getQueuedTasks(): Int = queuedTasks
    }
}
