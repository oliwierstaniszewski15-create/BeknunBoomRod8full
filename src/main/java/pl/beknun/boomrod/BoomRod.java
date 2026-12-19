package pl.beknun.boomrod;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.RayTraceResult;

public final class BoomRod extends JavaPlugin implements Listener {
    private NamespacedKey rodKey;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        rodKey = new NamespacedKey(this, "boom_rod");
        getServer().getPluginManager().registerEvents(this, this);
        getLogger().info("BeknunBoomRod 1.2.0 wlaczony.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("boomrod")) return false;
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Tej komendy moze uzyc tylko gracz.");
            return true;
        }
        if (!player.hasPermission("boomrod.give")) {
            player.sendMessage(ChatColor.RED + "Nie masz uprawnien.");
            return true;
        }
        ItemStack rod = new ItemStack(Material.FISHING_ROD);
        ItemMeta meta = rod.getItemMeta();
        meta.setDisplayName(ChatColor.GOLD + "Boom Rod");
        meta.setLore(java.util.List.of(ChatColor.GRAY + "Jednorazowa wedka", ChatColor.YELLOW + "PPM: natychmiastowy wybuch"));
        meta.getPersistentDataContainer().set(rodKey, PersistentDataType.BYTE, (byte) 1);
        rod.setItemMeta(meta);
        player.getInventory().addItem(rod).values().forEach(item -> player.getWorld().dropItemNaturally(player.getLocation(), item));
        player.sendMessage(ChatColor.GREEN + "Otrzymales Boom Rod!");
        return true;
    }

    @EventHandler
    public void onUse(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        Action action = event.getAction();
        if (action != Action.RIGHT_CLICK_AIR && action != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getItem();
        if (!isBoomRod(item)) return;
        event.setCancelled(true);

        Player player = event.getPlayer();
        double range = getConfig().getDouble("range", 45.0);
        RayTraceResult hit = player.getWorld().rayTraceBlocks(
                player.getEyeLocation(), player.getEyeLocation().getDirection(), range);
        if (hit == null || hit.getHitBlock() == null) {
            player.sendMessage(ChatColor.RED + "Wyceluj w blok, aby odpalic Boom Rod.");
            return;
        }

        Block target = hit.getHitBlock();
        var center = hit.getHitPosition().toLocation(player.getWorld());
        player.getWorld().playSound(center, Sound.ENTITY_GENERIC_EXPLODE, 4.0f, 0.8f);
        player.getWorld().spawnParticle(Particle.EXPLOSION, center, 1);
        player.getWorld().spawnParticle(Particle.FLAME, center, 45, 1.2, 0.8, 1.2, 0.03);

        double radius = getConfig().getDouble("player-radius", 4.0);
        double health = getConfig().getDouble("health-after-hit", 4.0);
        for (Player victim : player.getWorld().getPlayers()) {
            if (victim.getLocation().distanceSquared(center) <= radius * radius) {
                if (victim.getHealth() > health) victim.setHealth(Math.max(0.0, health));
                victim.setFireTicks(Math.max(victim.getFireTicks(), 60));
            }
        }

        if (getConfig().getBoolean("fire-enabled", true)) placeFire3x3(target);
        consumeOne(player);
        player.sendMessage(ChatColor.GOLD + "BOOM!");
    }

    private boolean isBoomRod(ItemStack item) {
        if (item == null || item.getType() != Material.FISHING_ROD || !item.hasItemMeta()) return false;
        Byte marker = item.getItemMeta().getPersistentDataContainer().get(rodKey, PersistentDataType.BYTE);
        return marker != null && marker == (byte) 1;
    }

    private void consumeOne(Player player) {
        ItemStack hand = player.getInventory().getItemInMainHand();
        if (hand.getAmount() <= 1) player.getInventory().setItemInMainHand(null);
        else hand.setAmount(hand.getAmount() - 1);
    }

    private void placeFire3x3(Block hitBlock) {
        for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
                Block base = hitBlock.getRelative(x, 0, z);
                Block fire = base.getRelative(BlockFace.UP);
                if (base.getType().isSolid() && fire.getType().isAir()) {
                    fire.setType(Material.FIRE, false);
                }
            }
        }
    }
}
