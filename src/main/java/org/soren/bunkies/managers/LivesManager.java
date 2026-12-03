package org.soren.bunkies.managers;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.soren.bunkies.Bunkies2;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class LivesManager {

    static FileConfiguration config = JavaPlugin.getPlugin(Bunkies2.class).getConfig();
    public static void startGame(List<Player> playerList) throws IOException {
        int defaultLives = 2;
        for(int i = 0; i < playerList.size(); i++) {
            config.set("lives."+(playerList.get(i).getUniqueId()), defaultLives);
        }


    }
    public static void addPlayer(UUID uuid) {
        config.set("lives."+uuid, 2);
    }
    public static void validDeath(UUID uuid) {

        int life = config.getInt("lives." + uuid);;
        life -= 1;
        config.set("lives."+uuid, life);


    }
    public static int getLives(UUID uuid) {
       int numberLives = config.getInt("lives." + uuid);

        return numberLives;
    }
    public static void setLives(UUID uuid, int amount, Player player) {
        int life = config.getInt("lives." + uuid);
        if(life < 0) {
            life = amount;
            config.set("lives."+uuid, life);
            player.setGameMode(GameMode.SURVIVAL);
        }
        if(amount == 0) {
            config.set("lives."+uuid, life);
            player.setGameMode(GameMode.SPECTATOR);
            player.sendMessage(Component.text("You have been killed", TextColor.fromHexString("#f0bf3a")));
        }
        else {
            life = amount;
            config.set("lives." + uuid, life);
            player.setGameMode(GameMode.SURVIVAL);
        }


    }

}
