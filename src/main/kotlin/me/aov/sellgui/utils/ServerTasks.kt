package me.aov.sellgui.utils

import org.bukkit.Bukkit
import org.bukkit.entity.Player
import org.bukkit.plugin.Plugin

/** Keeps Folia-only API types out of the Bukkit/Spigot scheduling path. */
class ServerTasks(private val plugin: Plugin) {
    fun interface Task { fun cancel() }

    fun owns(player: Player): Boolean =
        if (isFolia) FoliaTasks.owns(player) else Bukkit.isPrimaryThread()

    fun forPlayer(player: Player, action: () -> Unit) {
        if (owns(player)) action() else later(player, 1, action)
    }

    fun later(player: Player, ticks: Long = 1, action: () -> Unit): Task? =
        if (isFolia) FoliaTasks.later(plugin, player, ticks.coerceAtLeast(1), action)
        else plugin.server.scheduler.runTaskLater(plugin, Runnable(action), ticks).let { Task(it::cancel) }

    fun repeat(player: Player, delay: Long, period: Long, action: () -> Unit): Task? =
        if (isFolia) FoliaTasks.repeat(plugin, player, delay.coerceAtLeast(1), period.coerceAtLeast(1), action)
        else plugin.server.scheduler.runTaskTimer(plugin, Runnable(action), delay, period.coerceAtLeast(1)).let { Task(it::cancel) }

    fun global(delay: Long = 1, period: Long? = null, action: () -> Unit): Task =
        if (isFolia) FoliaTasks.global(plugin, delay.coerceAtLeast(1), period, action)
        else (if (period == null) plugin.server.scheduler.runTaskLater(plugin, Runnable(action), delay)
              else plugin.server.scheduler.runTaskTimer(plugin, Runnable(action), delay, period)).let { Task(it::cancel) }

    fun async(action: () -> Unit) {
        if (isFolia) FoliaTasks.async(plugin, action)
        else plugin.server.scheduler.runTaskAsynchronously(plugin, Runnable(action))
    }

    companion object {
        val isFolia: Boolean by lazy {
            try {
                Class.forName("io.papermc.paper.threadedregions.RegionizedServer", false, Bukkit.getServer().javaClass.classLoader)
                true
            } catch (_: ClassNotFoundException) {
                false
            }
        }
    }
}

private object FoliaTasks {
    fun owns(player: Player): Boolean = Bukkit.isOwnedByCurrentRegion(player)

    fun later(plugin: Plugin, player: Player, delay: Long, action: () -> Unit): ServerTasks.Task? =
        player.scheduler.runDelayed(plugin, { action() }, null, delay)?.let { ServerTasks.Task { it.cancel() } }

    fun repeat(plugin: Plugin, player: Player, delay: Long, period: Long, action: () -> Unit): ServerTasks.Task? =
        player.scheduler.runAtFixedRate(plugin, { action() }, null, delay, period)?.let { ServerTasks.Task { it.cancel() } }

    fun global(plugin: Plugin, delay: Long, period: Long?, action: () -> Unit): ServerTasks.Task {
        val scheduler = Bukkit.getGlobalRegionScheduler()
        val task = if (period == null) scheduler.runDelayed(plugin, { action() }, delay)
                   else scheduler.runAtFixedRate(plugin, { action() }, delay, period)
        return ServerTasks.Task { task.cancel() }
    }

    fun async(plugin: Plugin, action: () -> Unit) {
        Bukkit.getAsyncScheduler().runNow(plugin) { action() }
    }
}
