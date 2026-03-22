package org.psyrioty.magicLootStructures.Commands;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.loot.LootTable;
import org.bukkit.loot.LootTables;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.psyrioty.magicLootStructures.Core.Objects.MagicLoot;
import org.psyrioty.magicLootStructures.MagicLootStructures;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.psyrioty.magicLootStructures.MagicLootStructures.deleteDataFile;

public class MLS implements CommandExecutor, TabCompleter {
    @Override
    public boolean onCommand(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if(!commandSender.hasPermission("mls.admin")){
            return true;
        }
        switch (strings[0]){
            case "add":
                add(strings, commandSender);
                return true;
            case "remove":
                remove(strings[1], commandSender);
                return true;
        }


        return true;
    }

    private void remove(String id, CommandSender commandSender){
        Set<MagicLoot> magicLoots = MagicLootStructures.getPlugin().getMagicLoots();
        for(MagicLoot magicLoot: magicLoots){
            if(magicLoot.getId().equals(id)){
                magicLoots.remove(magicLoot);
                deleteDataFile(MagicLootStructures.getPlugin(), magicLoot.getId());

                commandSender.sendMessage("Loot " + magicLoot.getId() + " removed");
                return;
            }
        }
    }

    private void add(String[] strings, CommandSender commandSender){
        if(!(commandSender instanceof Player player)){
            return;
        }
        if(strings.length != 6){
            return;
        }
        if(strings[1] == null){
            return;
        }
        if(strings[1].isEmpty()){
            return;
        }
        int chance;
        try {
            chance = Integer.parseInt(strings[2]);
        }catch (Exception exception){
            commandSender.sendMessage("The chance field is not an integer.");
            return;
        }
        if(chance <= 0 || chance > 100){
            commandSender.sendMessage("The chance field must be an integer between 1 and 100.");
            return;
        }
        LootTable lootTable = Bukkit.getLootTable(NamespacedKey.fromString(strings[1]));
        if(lootTable == null){
            return;
        }
        int minAmount;
        try {
            minAmount = Integer.parseInt(strings[3]);
        }catch (Exception exception){
            commandSender.sendMessage("The Min amount field must be an integer between 1 and 100.");
            return;
        }
        int maxAmount;
        try {
            maxAmount = Integer.parseInt(strings[4]);
        }catch (Exception exception){
            commandSender.sendMessage("The Max amount field must be an integer between 1 and 100.");
            return;
        }
        if(strings[5].isEmpty()){
            return;
        }
        if(minAmount > maxAmount){
            commandSender.sendMessage("The Min amount field cannot be greater than the Max amount.");
            return;
        }
        Set<MagicLoot> magicLoots = MagicLootStructures.getPlugin().getMagicLoots();
        for(MagicLoot magicLoot: magicLoots){
            if(magicLoot.getId().equals(strings[5])){
                commandSender.sendMessage("This ID already exists");
                return;
            }
        }
        ItemStack itemStack = player.getInventory().getItemInMainHand();
        if(itemStack == null){
            player.sendMessage("You must hold the object in your hand.");
            return;
        }
        if(itemStack.getType() == Material.AIR){
            player.sendMessage("You must hold the object in your hand.");
            return;
        }
        MagicLoot magicLoot = new MagicLoot(
                strings[1],
                itemStack.clone(),
                chance,
                minAmount,
                maxAmount,
                strings[5]
        );
        magicLoots.add(magicLoot);
        createFile(magicLoot);
        player.sendMessage("Item " + strings[5] + " added.");
    }

    private void createFile(MagicLoot magicLoot){
        try {
            File file = MagicLootStructures.getPlugin().createDataFile(MagicLootStructures.getPlugin(), magicLoot.getId());
            FileConfiguration config = YamlConfiguration.loadConfiguration(file);
            String hash = MagicLootStructures.getPlugin().itemStackToBase64(magicLoot.getItemStack());
            config.set("hash", hash);
            config.set("chance", magicLoot.getChance());
            config.set("minAmount", magicLoot.getMinAmount());
            config.set("maxAmount", magicLoot.getMaxAmount());
            config.set("lootKey", magicLoot.getLootKey());
            MagicLootStructures.getPlugin().save(file, config);
        }catch (Exception exception){
            Bukkit.getLogger().severe(exception.getMessage());
        }
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender commandSender, @NotNull Command command, @NotNull String s, @NotNull String @NotNull [] strings) {
        if(strings.length == 1){
            return List.of("add", "remove");
        }
        switch (strings[0]){
            case "add":
                switch (strings.length) {
                    case 2:
                        List<String> loots = new ArrayList<>();
                        for (LootTables lt : LootTables.values()) {
                            NamespacedKey key = lt.getKey();
                            loots.add(key.toString());
                        }
                        return loots;
                    case 3:
                        return List.of("Chance 1..100");
                    case 4:
                        return List.of("Min amount");
                    case 5:
                        return List.of("Max amount");
                    case 6:
                        return List.of("Id");
                }
            case "remove":
                if(strings.length == 2){
                    List<String> result = new ArrayList<>();
                    for(MagicLoot magicLoot: MagicLootStructures.getPlugin().getMagicLoots()){
                        result.add(magicLoot.getId());
                    }
                    return result;
                }
        }

        return List.of();
    }
}
