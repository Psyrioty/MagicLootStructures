package org.psyrioty.magicLootStructures;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.io.BukkitObjectInputStream;
import org.bukkit.util.io.BukkitObjectOutputStream;
import org.psyrioty.magicLootStructures.Commands.MLS;
import org.psyrioty.magicLootStructures.Core.Objects.MagicLoot;
import org.psyrioty.magicLootStructures.Listeners.PluginEvents;
import org.yaml.snakeyaml.external.biz.base64Coder.Base64Coder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;

public final class MagicLootStructures extends JavaPlugin {
    PluginManager pm;
    HashSet<MagicLoot> magicLoots = new HashSet<>();
    static MagicLootStructures plugin;

    @Override
    public void onEnable() {
        plugin = this;
        pm = Bukkit.getPluginManager();
        pm.registerEvents(new PluginEvents(), this);

        commands();

        loadAllMagicLoot();
    }

    private void commands(){
        MLS mls = new MLS();

        getCommand("mls").setExecutor(mls);
        getCommand("mls").setTabCompleter(mls);
    }

    private void loadAllMagicLoot(){
        List<File> files = getAllDataFiles(this);
        for(File file: files){
            String id = file.getName().replace(".yml", "");
            try {
                FileConfiguration config = YamlConfiguration.loadConfiguration(file);
                String hash = config.getString("hash");
                ItemStack itemStack = itemStackFromBase64(hash);
                if(itemStack == null){
                    Bukkit.getLogger().severe("Failed to create loot " + id);
                    continue;
                }
                int chance = config.getInt("chance");
                int minAmount = config.getInt("minAmount");
                int maxAmount = config.getInt("maxAmount");
                String lootKey = config.getString("lootKey");
                MagicLoot magicLoot = new MagicLoot(
                        lootKey,
                        itemStack,
                        chance,
                        minAmount,
                        maxAmount,
                        id
                        );
                magicLoots.add(magicLoot);
            }catch (Exception exception){
                Bukkit.getLogger().severe("Failed to create loot " + id);
            }
        }
    }

    @Override
    public void onDisable() {
        saveAllMagicLoots();
    }

    public static boolean deleteDataFile(JavaPlugin plugin, String fileName) {
        File file = new File(
                plugin.getDataFolder(),
                "data/" + fileName + ".yml"
        );

        if (!file.exists()) {
            return false;
        }

        return file.delete();
    }

    private void saveAllMagicLoots(){
        for(MagicLoot magicLoot: magicLoots){
            try {
                File file = createDataFile(this, magicLoot.getId());
                if(file == null){
                    continue;
                }
                FileConfiguration config = YamlConfiguration.loadConfiguration(file);
                String hash = itemStackToBase64(magicLoot.getItemStack());
                config.set("hash", hash);
                config.set("chance", magicLoot.getChance());
                config.set("minAmount", magicLoot.getMinAmount());
                config.set("maxAmount", magicLoot.getMaxAmount());
                config.set("lootKey", magicLoot.getLootKey());
                save(file, config);
            }catch (Exception exception){
                Bukkit.getLogger().severe(exception.getMessage());
            }
        }
    }

    public void save(File file, FileConfiguration config) {
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Не удалось сохранить файл: " + file.getName());
            e.printStackTrace();
        }
    }

    public HashSet<MagicLoot> getMagicLoots() {
        return magicLoots;
    }

    public static MagicLootStructures getPlugin() {
        return plugin;
    }

    public static String itemStackToBase64(ItemStack item) {
        if (item == null) return null;

        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             BukkitObjectOutputStream dataOutput = new BukkitObjectOutputStream(outputStream)) {

            dataOutput.writeObject(item);
            dataOutput.flush();

            return Base64.getEncoder().encodeToString(outputStream.toByteArray());

        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static ItemStack itemStackFromBase64(String data) {
        if (data == null || data.isEmpty()) return null;

        byte[] bytes = Base64.getDecoder().decode(data);

        try (ByteArrayInputStream inputStream = new ByteArrayInputStream(bytes);
             BukkitObjectInputStream dataInput = new BukkitObjectInputStream(inputStream)) {

            return (ItemStack) dataInput.readObject();

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
            return null;
        }
    }

    public static void createFolder(JavaPlugin plugin, String fileName) {
        File dataFolder = new File(plugin.getDataFolder(), "data");

        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }
    }

    public static File createDataFile(JavaPlugin plugin, String fileName) {
        File dataFolder = new File(plugin.getDataFolder(), "data");

        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }

        File file = new File(dataFolder, fileName + ".yml");

        if (!file.exists()) {
            try {
                file.createNewFile();

                YamlConfiguration config = new YamlConfiguration();
                config.save(file);

            } catch (IOException e) {
                plugin.getLogger().severe("Failed to create file: " + file.getName());
                e.printStackTrace();
            }
            return file;
        }
        return null;
    }

    public static List<File> getAllDataFiles(JavaPlugin plugin) {
        File dataFolder = new File(plugin.getDataFolder(), "data");

        if (!dataFolder.exists()) {
            dataFolder.mkdirs();
        }

        List<File> files = new ArrayList<>();

        File[] fileArray = dataFolder.listFiles();

        if (fileArray == null) {
            return files;
        }

        for (File file : fileArray) {
            if (file.isFile() && file.getName().endsWith(".yml")) {
                files.add(file);
            }
        }

        return files;
    }
}
