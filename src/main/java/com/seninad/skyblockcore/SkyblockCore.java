package com.seninad.skyblockcore;

import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.generator.ChunkGenerator;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.Random;
import java.util.UUID;

public class SkyblockCore extends JavaPlugin {

    private static final String WORLD_NAME = "skyblock_world";
    private static final int SPACING = 250;

    private File dataFile;
    private FileConfiguration dataConfig;
    private World islandWorld;

    @Override
    public void onEnable() {
        createDataFile();
        createIslandWorld();
        getLogger().info("SkyblockCore aktif!");
    }

    @Override
    public void onDisable() {
        saveData();
    }

    private void createDataFile() {
        dataFile = new File(getDataFolder(), "islands.yml");
        if (!dataFile.exists()) {
            dataFile.getParentFile().mkdirs();
            try {
                dataFile.createNewFile();
            } catch (IOException e) {
                getLogger().severe("islands.yml olusturulamadi: " + e.getMessage());
            }
        }
        dataConfig = YamlConfiguration.loadConfiguration(dataFile);
    }

    private void saveData() {
        try {
            dataConfig.save(dataFile);
        } catch (IOException e) {
            getLogger().severe("islands.yml kaydedilemedi: " + e.getMessage());
        }
    }

    private void createIslandWorld() {
        WorldCreator creator = new WorldCreator(WORLD_NAME);
        creator.environment(World.Environment.NORMAL);
        creator.generator(new ChunkGenerator() {
            @Override
            public boolean shouldGenerateNoise() { return false; }
            @Override
            public boolean shouldGenerateSurface() { return false; }
            @Override
            public boolean shouldGenerateCaves() { return false; }
            @Override
            public boolean shouldGenerateDecorations() { return false; }
            @Override
            public boolean shouldGenerateMobs() { return false; }
            @Override
            public boolean shouldGenerateStructures() { return false; }

            @Override
            public void generateNoise(WorldInfo worldInfo, Random random, int chunkX, int chunkZ, ChunkData chunkData) {
                // Bosluk (void) dunya
            }
        });
        islandWorld = Bukkit.createWorld(creator);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Bu komut sadece oyuncular icindir.");
            return true;
        }

        if (!command.getName().equalsIgnoreCase("is")) return false;

        UUID uuid = player.getUniqueId();
        String basePath = "islands." + uuid;

        if (!dataConfig.contains(basePath + ".x")) {
            int index = dataConfig.getInt("counter", 0);
            dataConfig.set("counter", index + 1);

            int x = index * SPACING;
            int y = 100;
            int z = 0;

            buildStarterIsland(x, y, z);

            dataConfig.set(basePath + ".x", x);
            dataConfig.set(basePath + ".y", y + 2);
            dataConfig.set(basePath + ".z", z);
            saveData();

            player.sendMessage(ChatColor.GREEN + "Adan olusturuldu!");
        }

        double x = dataConfig.getDouble(basePath + ".x");
        double y = dataConfig.getDouble(basePath + ".y");
        double z = dataConfig.getDouble(basePath + ".z");

        Location dest = new Location(islandWorld, x + 0.5, y, z + 0.5);
        player.teleport(dest);
        player.sendMessage(ChatColor.AQUA + "Adana isinlandin.");
        return true;
    }

    private void buildStarterIsland(int x, int y, int z) {
        if (islandWorld == null) return;

        for (int dx = -2; dx <= 2; dx++) {
            for (int dz = -2; dz <= 2; dz++) {
                Block dirt = islandWorld.getBlockAt(x + dx, y - 1, z + dz);
                dirt.setType(Material.DIRT);

                Block grass = islandWorld.getBlockAt(x + dx, y, z + dz);
                grass.setType(Material.GRASS_BLOCK);
            }
        }

        islandWorld.getBlockAt(x + 2, y + 1, z - 2).setType(Material.OAK_LOG);
        islandWorld.getBlockAt(x + 2, y + 2, z - 2).setType(Material.OAK_LOG);
        islandWorld.getBlockAt(x + 2, y + 3, z - 2).setType(Material.OAK_LEAVES);

        islandWorld.getBlockAt(x - 1, y + 1, z).setType(Material.CHEST);
    }
}
