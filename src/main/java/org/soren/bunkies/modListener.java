package org.soren.bunkies;

import com.destroystokyo.paper.event.player.PlayerArmorChangeEvent;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;

import net.minelink.ctplus.CombatTagPlus;
import net.minelink.ctplus.Tag;
import org.bukkit.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ArmorMeta;
import org.bukkit.inventory.meta.trim.ArmorTrim;
import org.bukkit.inventory.meta.trim.TrimMaterial;
import org.bukkit.inventory.meta.trim.TrimPattern;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scoreboard.Team;
import org.soren.bunkies.managers.*;

import java.util.UUID;


public class modListener implements Listener {


    @EventHandler
    public void onEquipArmour(PlayerArmorChangeEvent event) {
        checkArmour(event.getPlayer());
    }

    @EventHandler
    public void playerDamage(EntityDamageByEntityEvent event) {
        if (GameManager.getGameStatus() == 0) {
            event.setCancelled(true);
        }
        if (event.getEntity() instanceof Player player) {

            if (player.getGameMode() == GameMode.SPECTATOR) {
                event.setCancelled(true);
            }
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerDeath(PlayerDeathEvent event) {

        CombatTagPlus combatTagPlus = (CombatTagPlus) Bukkit.getPluginManager().getPlugin("CombatTagPlus");

        Player victim = event.getEntity();
        String victimName = victim.getName();

        Tag tag = combatTagPlus.getTagManager()
                .getTag(victim.getUniqueId());

        if (tag.getAttackerId() == null) {
            Bukkit.getLogger().warning("No combat tag");

            return;
        }
        UUID person1 = victim.getUniqueId();
        UUID person2 = null;
        if (person1.equals(tag.getVictimId())) {
            person2 = tag.getAttackerId();
        } else if (person1.equals(tag.getAttackerId())) {
            person2 = tag.getVictimId();
        }

        if (person2 == null) {
            return;
        }






        if (person2 == null) {
            Bukkit.getLogger().warning("Attacker UUID is null!");
            return;
        }

        Player killer = Bukkit.getPlayer(person2);

        if (killer == null) {
            return;
        }
        if (Bukkit.getScoreboardManager().getMainScoreboard().getTeam("atk").hasPlayer(victim)) {

            if (Bukkit.getScoreboardManager().getMainScoreboard().getTeam("def").hasPlayer(killer)) {

                killer.sendMessage(Component.text("Successful kill on " + victimName, TextColor.fromHexString("#5555FF")));
                StatManager.updateDeaths(victim);
                StatManager.updateKills(killer);
                LivesManager.validDeath(victim.getUniqueId());


            }
        }
        if (Bukkit.getScoreboardManager().getMainScoreboard().getTeam("def").hasPlayer(victim)) {

            if (Bukkit.getScoreboardManager().getMainScoreboard().getTeam("atk").hasPlayer(killer)) {
                assert killer != null;
                killer.sendMessage(Component.text("Successful kill on " + victimName, TextColor.fromHexString("#FF5555")));
                LivesManager.validDeath(victim.getUniqueId());
                StatManager.updateDeaths(victim);
                StatManager.updateKills(killer);

            }
        }
        if (LivesManager.getLives(victim.getUniqueId()) <= 0) {
            victim.setGameMode(GameMode.SPECTATOR);
        }
    }
    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        FileConfiguration config = JavaPlugin.getPlugin(Bunkies2.class).getConfig();
        Player player = event.getPlayer();
        if (playerManager.getAtk().contains(player)) {
            Location location = config.getLocation("warps.atk");

            assert location != null;
            event.setRespawnLocation(location);
        }
        if (playerManager.getDef().contains(player)) {
            Location location = config.getLocation("warps.def");

            assert location != null;
            event.setRespawnLocation(location);
        }
    }




    public static void checkArmour(Player player) {
        Team atk = TeamManager.board.getTeam("atk");
        Team def = TeamManager.board.getTeam("def");
        String name = player.getName();

        TrimMaterial trimMat;
        if (def != null && def.hasEntry(name)) trimMat = TrimMaterial.DIAMOND;
        else if (atk != null && atk.hasEntry(name)) trimMat = TrimMaterial.REDSTONE;
        else return;

        PlayerInventory inv = player.getInventory();

        ItemStack boots = inv.getBoots();
        if (boots != null && !hasTrim(boots, trimMat))
            inv.setBoots(build(Material.DIAMOND_BOOTS, trimMat, true));

        ItemStack legs = inv.getLeggings();
        if (legs != null && !hasTrim(legs, trimMat))
            inv.setLeggings(build(Material.DIAMOND_LEGGINGS, trimMat, false));

        ItemStack chest = inv.getChestplate();
        if (chest != null && !hasTrim(chest, trimMat))
            inv.setChestplate(build(Material.DIAMOND_CHESTPLATE, trimMat, false));

        ItemStack helmet = inv.getHelmet();
        if (helmet != null && !hasTrim(helmet, trimMat))
            inv.setHelmet(build(Material.DIAMOND_HELMET, trimMat, false));
    }

    private static boolean hasTrim(ItemStack item, TrimMaterial expected) {
        if (item == null || !(item.getItemMeta() instanceof ArmorMeta meta)) return false;
        ArmorTrim trim = meta.getTrim();
        return trim != null
                && trim.getMaterial() == expected
                && trim.getPattern() == TrimPattern.RIB;
    }

    private static ItemStack build(Material type, TrimMaterial trimMat, boolean depthStrider) {
        ItemStack item = new ItemStack(type);
        ArmorMeta meta = (ArmorMeta) item.getItemMeta();
        meta.setTrim(new ArmorTrim(trimMat, TrimPattern.RIB));
        meta.addEnchant(Enchantment.PROTECTION, 4, false);
        meta.addEnchant(Enchantment.UNBREAKING, 3, false);
        if (depthStrider) meta.addEnchant(Enchantment.DEPTH_STRIDER, 3, false);
        item.setItemMeta(meta);
        return item;
    }
}