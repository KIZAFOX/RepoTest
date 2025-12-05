package fr.leagueuhc.uhc.game.world.pregen;

import fr.leagueuhc.uhc.LeagueUHC;
import org.bukkit.World;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.List;

public class PregenManager {
    private final LeagueUHC plugin;
    private final World world;
    private final int radius;
    private boolean isRunning = false;
    private int currentChunk = 0;
    private int totalChunks = 0;
    private List<ChunkCoord> chunksToGenerate = new ArrayList<>();

    public PregenManager(LeagueUHC plugin, World world, int radius) {
        this.plugin = plugin;
        this.world = world;
        this.radius = radius;
    }

    /**
     * Start pre-generating chunks
     */
    public void start() {
        if (isRunning) {
            plugin.getLogger().warning("Pregen already running!");
            return;
        }

        plugin.getLogger().info("Starting world pre-generation...");
        plugin.getLogger().info("  World: " + world.getName());
        plugin.getLogger().info("  Radius: " + radius + " blocks");

        isRunning = true;
        chunksToGenerate.clear();
        currentChunk = 0;

        // Calculate chunks to generate
        int chunkRadius = radius / 16;
        for (int x = -chunkRadius; x <= chunkRadius; x++) {
            for (int z = -chunkRadius; z <= chunkRadius; z++) {
                chunksToGenerate.add(new ChunkCoord(x, z));
            }
        }

        totalChunks = chunksToGenerate.size();
        plugin.getLogger().info("  Total chunks: " + totalChunks);

        // Start generation task
        new ChunkGenerationTask().runTaskTimer(plugin, 0L, 1L);
    }

    /**
     * Stop pre-generation
     */
    public void stop() {
        isRunning = false;
        plugin.getLogger().info("Pre-generation stopped.");
    }

    /**
     * Get progress percentage
     */
    public int getProgress() {
        if (totalChunks == 0) return 0;
        return (currentChunk * 100) / totalChunks;
    }

    /**
     * Check if pre-generation is running
     */
    public boolean isRunning() {
        return isRunning;
    }

    /**
     * Chunk generation task
     */
    private class ChunkGenerationTask extends BukkitRunnable {
        private static final int CHUNKS_PER_TICK = 5;

        @Override
        public void run() {
            if (!isRunning || currentChunk >= totalChunks) {
                finish();
                cancel();
                return;
            }

            // Generate multiple chunks per tick
            for (int i = 0; i < CHUNKS_PER_TICK && currentChunk < totalChunks; i++) {
                ChunkCoord coord = chunksToGenerate.get(currentChunk);
                world.loadChunk(coord.x, coord.z, true);
                currentChunk++;
            }

            // Log progress every 10%
            int progress = getProgress();
            if (progress % 10 == 0 && currentChunk > 0) {
                plugin.getLogger().info("  Progress: " + progress + "% (" + currentChunk + "/" + totalChunks + ")");
            }
        }

        private void finish() {
            isRunning = false;
            plugin.getLogger().info("╔══════════════════════════════════╗");
            plugin.getLogger().info("║  Pre-generation Complete!       ║");
            plugin.getLogger().info("║  Chunks: " + totalChunks + "                    ║");
            plugin.getLogger().info("╚══════════════════════════════════╝");
        }
    }

    /**
     * Chunk coordinate holder
     */
    private static class ChunkCoord {
        final int x;
        final int z;

        ChunkCoord(int x, int z) {
            this.x = x;
            this.z = z;
        }
    }
}
