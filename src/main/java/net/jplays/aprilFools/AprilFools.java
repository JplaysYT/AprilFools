package net.jplays.aprilFools;

import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public final class AprilFools extends JavaPlugin implements Listener {

    private final Random random = new Random();

    @Override
    public void onEnable() {
        getLogger().info("AprilFools plugin enabled. Prepare for chaos!");
        Bukkit.getPluginManager().registerEvents(this, this);

        startInventoryShuffleTask();
        startPhantomSoundsTask();
        startSneakTrollTask();
        startTripLagTask();
        startFakeChatTask();
    }

    @Override
    public void onDisable() {
        getLogger().info("AprilFools plugin disabled. Players may now relax.");
    }

    // --- Block break annoyance ---
    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        Player p = event.getPlayer();
        if (p.getGameMode() == GameMode.CREATIVE) return;

        // Delay breaking
        event.setCancelled(true);
        Bukkit.getScheduler().runTaskLater(this, () -> {
            event.getBlock().breakNaturally(p.getInventory().getItemInMainHand());
        }, 20L); // 1s delay

        // Chance of block reappearing
        if (random.nextInt(100) < 15) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                event.getBlock().setType(event.getBlock().getType());
                p.sendMessage("§cThe block refuses to break!");
            }, 40L);
        }
    }

    // --- Inventory shuffle ---
    private void startInventoryShuffleTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    ItemStack[] contents = p.getInventory().getContents();
                    List<ItemStack> items = Arrays.asList(contents);
                    Collections.shuffle(items);
                    p.getInventory().setContents(items.toArray(new ItemStack[0]));
                    p.sendMessage("§eYour inventory feels... different.");
                }
            }
        }.runTaskTimer(this, 20 * 60, 20 * 120);
    }

    // --- Phantom sounds ---
    private void startPhantomSoundsTask() {
        Sound[] scary = {
                Sound.ENTITY_CREEPER_PRIMED,
                Sound.ENTITY_GHAST_SCREAM,
                Sound.ENTITY_TNT_PRIMED
        };
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (random.nextInt(100) < 25) {
                        Sound s = scary[random.nextInt(scary.length)];
                        p.playSound(p.getLocation(), s, 1.0f, 1.0f);
                        p.sendMessage("§7(You think you heard something...)");
                    }
                }
            }
        }.runTaskTimer(this, 20 * 30, 20 * 30);
    }

    // --- Sneak toggle ---
    private void startSneakTrollTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (random.nextInt(100) < 10) {
                        p.setSneaking(!p.isSneaking());
                        p.sendMessage("§aYou suddenly feel crouchy.");
                    }
                }
            }
        }.runTaskTimer(this, 20 * 10, 20 * 10);
    }

    // --- Fake lag trip ---
    private void startTripLagTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (random.nextInt(100) < 10) {
                        Location loc = p.getLocation();
                        loc.add(0, 0.3, 0);
                        p.teleport(loc);
                        p.sendMessage("§7You stumbled slightly...");
                    }
                }
            }
        }.runTaskTimer(this, 20 * 8, 20 * 8);
    }

    // --- Hunger drain + food sometimes useless ---
    @EventHandler
    public void onFood(PlayerItemConsumeEvent event) {
        Player p = event.getPlayer();
        if (random.nextInt(100) < 25) {
            Bukkit.getScheduler().runTaskLater(this, () -> {
                p.setFoodLevel(p.getFoodLevel() - 2); // cancels restore
                p.sendMessage("§cThat food tasted... empty.");
            }, 1L);
        }
    }

    @EventHandler
    public void onSprint(PlayerToggleSprintEvent event) {
        Player p = event.getPlayer();
        if (event.isSprinting() && random.nextInt(100) < 20) {
            p.setFoodLevel(Math.max(0, p.getFoodLevel() - 2));
            p.sendMessage("§cYou feel extra hungry while sprinting!");
        }
    }

    // --- Fake chat spam ---
    private void startFakeChatTask() {
        String[] fakes = {
                "⚠ You will be kicked in 30 seconds!",
                "Your game mode has been changed to SPECTATOR.",
                "Admin muted you for spam.",
                "Server restarting in 1 minute!",
                "Connection lost: Timed out."
        };
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player p : Bukkit.getOnlinePlayers()) {
                    if (random.nextInt(100) < 15) {
                        p.sendMessage("§c[Server] " + fakes[random.nextInt(fakes.length)]);
                    }
                }
            }
        }.runTaskTimer(this, 20 * 45, 20 * 60);
    }

    // --- Reverse controls (W/S swap) ---
    @EventHandler
    public void onMove(PlayerMoveEvent event) {
        Player p = event.getPlayer();
        if (random.nextInt(500) == 1) { // rare trigger
            Location from = event.getFrom();
            Location to = event.getTo();
            if (to != null && random.nextBoolean()) {
                // Force backwards
                Location backwards = from.clone().subtract(to.toVector().subtract(from.toVector()));
                event.setTo(backwards);
                p.sendMessage("§eYou feel disoriented!");
            }
        }
    }
}
