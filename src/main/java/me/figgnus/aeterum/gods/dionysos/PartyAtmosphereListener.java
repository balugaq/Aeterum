package me.figgnus.aeterum.gods.dionysos;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import me.figgnus.aeterum.Aeterum;
import me.figgnus.aeterum.gods.GodsUtils;
import me.figgnus.aeterum.items.utils.ItemUtils;
import me.figgnus.aeterum.utils.CompatUtils;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;


public class PartyAtmosphereListener extends SlimefunItem implements Listener {
    private final Aeterum plugin;
    public PartyAtmosphereListener(ItemGroup itemGroup, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe, Aeterum plugin) {
        super(itemGroup, item, recipeType, recipe);
        this.plugin = plugin;

        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }
    @EventHandler
    public void onPlayerConsume(PlayerItemConsumeEvent event){
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (ItemUtils.isOurCustomItem(item, getItemName())){
            if (!player.hasPermission(GodsUtils.dionysusPermission)){
                player.sendMessage(GodsUtils.permissionItemMessage);
                return;
            }
            applyEffect(player);
        }
    }

    private void applyEffect(Player player) {
        new PotionEffectTask(player).runTaskTimer(plugin, 0, 20);
    }
    private static class PotionEffectTask extends BukkitRunnable {
        private final Player player;
        private int iterations = 0;
        private final int radius = 10;

        public PotionEffectTask(Player player) {
            this.player = player;
        }

        @Override
        public void run() {
            if (iterations >= 60) { // Stop after 1 minute (12 * 5 seconds)
                cancel();
                return;
            }
            for (Player nearbyPlayer : player.getWorld().getPlayers()) {
                if (nearbyPlayer.getLocation().distance(player.getLocation()) <= radius) {
                    CompatUtils.addEffect(nearbyPlayer, CompatUtils.REGENERATION, 100, 1);
                    CompatUtils.addEffect(nearbyPlayer, CompatUtils.SATURATION, 100, 1);
                    CompatUtils.addEffect(nearbyPlayer, CompatUtils.SPEED, 100, 1);
                    nearbyPlayer.getWorld().spawnParticle(CompatUtils.HAPPY_VILLAGER, nearbyPlayer.getLocation(), 30, 0.5, 0.5, 0.5, 0);
                }
            }
            spawnParticles(player.getLocation());
            iterations++;
        }

        private void spawnParticles(Location center) {
            for (int i = 0; i < 360; i += 10) { // 10-degree increments
                double radians = Math.toRadians(i);
                double x = center.getX() + radius * Math.cos(radians);
                double z = center.getZ() + radius * Math.sin(radians);
                Location particleLocation = new Location(center.getWorld(), x, center.getY(), z);
                center.getWorld().spawnParticle(CompatUtils.EFFECT, particleLocation, 1);
            }
        }
    }
}
