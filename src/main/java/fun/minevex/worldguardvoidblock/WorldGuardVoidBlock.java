package fun.minevex.worldguardvoidblock;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPhysicsEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class WorldGuardVoidBlock extends JavaPlugin implements Listener {
    private final Map<String, Set<String>> configuredRegions = new HashMap<>();

    @Override
    public void onEnable() {
        if (Bukkit.getPluginManager().getPlugin("WorldGuard") == null) {
            getLogger().severe("WorldGuard is required. Disabling WorldGuardVoidBlock.");
            Bukkit.getPluginManager().disablePlugin(this);
            return;
        }

        saveDefaultConfig();
        loadRegions();
        Bukkit.getPluginManager().registerEvents(this, this);
        getLogger().info("Enabled. Loaded region lists for " + configuredRegions.size() + " worlds.");
    }

    private void loadRegions() {
        reloadConfig();
        configuredRegions.clear();

        if (!getConfig().isConfigurationSection("regions")) {
            return;
        }

        var section = getConfig().getConfigurationSection("regions");
        if (section == null) {
            return;
        }

        for (String worldName : section.getKeys(false)) {
            Set<String> ids = new HashSet<>();
            for (String regionId : getConfig().getStringList("regions." + worldName)) {
                if (regionId != null && !regionId.isBlank()) {
                    ids.add(regionId.toLowerCase(Locale.ROOT));
                }
            }
            if (!ids.isEmpty()) {
                configuredRegions.put(worldName.toLowerCase(Locale.ROOT), Set.copyOf(ids));
            }
        }
    }

    private boolean isConfiguredRegion(Location location) {
        World world = location.getWorld();
        if (world == null) {
            return false;
        }

        Set<String> ids = configuredRegions.get(world.getName().toLowerCase(Locale.ROOT));
        if (ids == null || ids.isEmpty()) {
            return false;
        }

        RegionManager manager = WorldGuard.getInstance()
                .getPlatform()
                .getRegionContainer()
                .get(BukkitAdapter.adapt(world));

        if (manager == null) {
            return false;
        }

        return manager.getApplicableRegions(BukkitAdapter.asBlockVector(location))
                .getRegions()
                .stream()
                .anyMatch(region -> ids.contains(region.getId().toLowerCase(Locale.ROOT)));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onGravityPhysics(BlockPhysicsEvent event) {
        Block block = event.getBlock();

        // Only suppress vanilla gravity updates for gravity-affected block materials.
        if (!block.getType().hasGravity()) {
            return;
        }

        if (isConfiguredRegion(block.getLocation())) {
            event.setCancelled(true);
        }
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("wgv")) {
            return false;
        }

        if (args.length != 1 || !args[0].equalsIgnoreCase("reload")) {
            sender.sendMessage("§cUsage: /wgv reload");
            return true;
        }

        if (!sender.hasPermission("wgv.reload.perms")) {
            sender.sendMessage("§cYou don't have permission to use this command.");
            return true;
        }

        loadRegions();
        sender.sendMessage("§aWorldGuardVoidBlock configuration reloaded.");
        return true;
    }
}
