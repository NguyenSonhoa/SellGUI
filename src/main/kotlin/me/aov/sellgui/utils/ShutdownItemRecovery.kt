package me.aov.sellgui.utils

import me.aov.sellgui.SellGUIMain
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.inventory.ItemStack
import java.io.File
import java.io.IOException
import java.nio.file.AtomicMoveNotSupportedException
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.util.UUID

/** Folia stops its schedulers before disabling plugins; do not drop items from a stopped region. */
internal class ShutdownItemRecovery(private val plugin: SellGUIMain) : Listener {
    private val file = File(plugin.dataFolder, "pending-returns.yml")
    private val config = YamlConfiguration.loadConfiguration(file)

    @Synchronized fun store(stacks: List<Pair<UUID, ItemStack>>) {
        if (stacks.isEmpty()) return
        for ((id, items) in stacks.groupBy({ it.first.toString() }, { it.second })) {
            config.set(id, pending(id) + items)
        }
        try {
            save()
        } catch (error: IOException) {
            plugin.logger.severe("Could not save pending Folia item returns: ${error.message}")
        }
    }

    @EventHandler fun onJoin(event: PlayerJoinEvent) {
        val player = event.player
        val id = player.uniqueId.toString()
        val items = take(id)
        if (items.isEmpty()) return
        items.forEach { item ->
            player.inventory.addItem(item).values.forEach { excess ->
                player.world.dropItemNaturally(player.location, excess)
            }
        }
    }

    @Synchronized private fun take(id: String): List<ItemStack> {
        val items = pending(id)
        if (items.isEmpty()) return emptyList()
        config.set(id, null)
        return try {
            save()
            items
        } catch (error: IOException) {
            config.set(id, items)
            plugin.logger.severe("Could not claim pending item returns for $id: ${error.message}")
            emptyList()
        }
    }

    private fun pending(id: String): List<ItemStack> = config.getList(id).orEmpty().filterIsInstance<ItemStack>()

    private fun save() {
        val tmp = File(file.parentFile, "pending-returns.yml.tmp")
        config.save(tmp)
        try {
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
        } catch (_: AtomicMoveNotSupportedException) {
            Files.move(tmp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
        }
    }
}
