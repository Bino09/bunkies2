package org.soren.bunkies.managers;



import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import net.kyori.adventure.audience.ForwardingAudience;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.soren.bunkies.Bunkies2;


public class playerManager {
    static FileConfiguration config = JavaPlugin.getPlugin(Bunkies2.class).getConfig();

    public static void genTeams(int numberOfDefenders) throws IOException {
        List<Player> players = new ArrayList<>(Bukkit.getOnlinePlayers());
        LivesManager.startGame(players);
        StatManager.startGame(players);

        players.removeIf(Player::isOp);

        Random r = new Random();

        for (int i = 0; i < numberOfDefenders; i++) {
            int index = r.nextInt(players.size());
            Player player = players.get(index);
            config.set("teams."+player.getUniqueId(), "def");
            players.remove(index);
            TeamManager.addDef(player);
            player.setGameMode(GameMode.ADVENTURE);



        }
        for (int i = 0; i < players.size(); i++) {

            Player player = players.get(i);
            config.set("teams."+player.getUniqueId(), "atk");
            TeamManager.addAtk(player);
            player.setGameMode(GameMode.ADVENTURE);



        }


    }



    public static void addDef(Player player) {
        config.set("teams."+player.getUniqueId(), "def");


    }
    public static void addAtk(Player player) {
        config.set("teams."+player.getUniqueId(), "atk");


    }

    public static void listTeams(Player player){ //depreciated will fix later
        //String atk_team = "";
        //List<String> atk = new ArrayList<>();
        //atk.addAll(getAtk().stream().map(Player::getName).toList());
        //for(int i=0; i < atk.size(); i++ ) {
            //atk_team = atk_team + atk.get(i) + ", ";
        //}
        //String def_team = "";
                //List<String> def = new ArrayList<>();
                //def.addAll(getDef().stream().map(Player::getName).toList());
                //for(int i=0; i < def.size(); i++ ) {
                    //def_team = def_team + def.get(i) + ", ";
                //}



        //player.sendMessage(Component.text("Atk: " + atk_team + "Def: " + def_team));

    }

}

