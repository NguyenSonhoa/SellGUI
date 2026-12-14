package me.aov.sellgui

import me.aov.sellgui.commands.SellCommand
import me.aov.sellgui.utils.ShutdownItemRecovery
import org.bukkit.Material
import org.bukkit.event.player.PlayerJoinEvent
import org.bukkit.inventory.ItemStack
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RegionSchedulingRegressionTest : SellGUITestFixture() {
    @Test
    fun `independent sell menus stay associated with the right player`() {
        val first = server.addPlayer("First")
        val second = server.addPlayer("Second")
        assertTrue(server.dispatchCommand(first, "sell"))
        assertTrue(server.dispatchCommand(second, "sell"))
        assertEquals(2, SellCommand.getSellGUIs().size)
        assertNotNull(SellCommand.getSellGUI(second))
        first.closeInventory()
        server.scheduler.performOneTick()
        assertNull(SellCommand.getSellGUI(first))
        assertNotNull(SellCommand.getSellGUI(second))
    }

    @Test
    fun `price callback is deferred to the server scheduler`() {
        val player = server.addPlayer()
        val values = mutableListOf<Double>()
        plugin.getAsyncCalculator().calculatePriceAsync(null, player) { values.add(it) }
        assertTrue(values.isEmpty())
        server.scheduler.performOneTick()
        assertEquals(listOf(0.0), values)
    }

    @Test
    fun `shutdown recovery restores staged items only once`() {
        val player = server.addPlayer()
        ShutdownItemRecovery(plugin).store(listOf(player.uniqueId to ItemStack(Material.STONE, 5)))
        val reader = ShutdownItemRecovery(plugin)
        val join = PlayerJoinEvent(player, net.kyori.adventure.text.Component.empty())
        reader.onJoin(join)
        ShutdownItemRecovery(plugin).onJoin(join)
        assertEquals(5, player.inventory.all(Material.STONE).values.sumOf { it.amount })
    }
}
