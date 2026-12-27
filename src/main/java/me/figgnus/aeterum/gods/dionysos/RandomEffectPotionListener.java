package me.figgnus.aeterum.gods.dionysos;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import me.figgnus.aeterum.Aeterum;
import me.figgnus.aeterum.gods.GodsUtils;
import me.figgnus.aeterum.items.utils.ItemUtils;
import me.figgnus.aeterum.utils.CompatUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;

import java.util.List;
import java.util.Random;

public class RandomEffectPotionListener extends SlimefunItem implements Listener {
    private final Aeterum plugin;
    // 原版常量 PotionEffectType.JUMP / DAMAGE_RESISTANCE / INCREASE_DAMAGE / FAST_DIGGING 在 1.20.5+ 已被移除，
    // 通过 CompatUtils 在运行时解析，效果列表与原实现一致
    private final List<PotionEffectType> effects = List.of(CompatUtils.SPEED,
            CompatUtils.JUMP_BOOST,
            CompatUtils.RESISTANCE,
            CompatUtils.STRENGTH,
            CompatUtils.POISON,
            CompatUtils.NIGHT_VISION,
            CompatUtils.BLINDNESS,
            CompatUtils.HASTE,
            CompatUtils.LUCK);
    public RandomEffectPotionListener(ItemGroup itemGroup, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe, Aeterum plugin) {
        super(itemGroup, item, recipeType, recipe);
        this.plugin = plugin;

        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }
    @EventHandler
    public void onItemConsume(PlayerItemConsumeEvent event){
        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (ItemUtils.isOurCustomItem(item, getItemName())){
            if (!player.hasPermission(GodsUtils.dionysusPermission)){
                player.sendMessage(GodsUtils.permissionItemMessage);
                return;
            }
            applyRandomEffect(player);
        }
    }

    private void applyRandomEffect(Player player) {
        Random random = new Random();
        int index = random.nextInt(0, effects.size());
        int duration = random.nextInt(20, 600);
        int amplifier = random.nextInt(1, 3);
        CompatUtils.addEffect(player, effects.get(index), duration, amplifier, false);
    }
}
