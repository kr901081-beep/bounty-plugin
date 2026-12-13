package com.imtox.bounty;

import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.entity.Villager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Collectors;

public class BountyPlugin extends JavaPlugin implements Listener {

    private final Map<UUID, UUID> targets = new HashMap<>();
    private final Map<UUID, Integer> rewards = new HashMap<>();

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player p = (Player) sender;

        if (args.length > 0 && args[0].equalsIgnoreCase("bounty") && p.isOp()) {
            Villager npc = (Villager) p.getWorld().spawnEntity(p.getLocation(), EntityType.VILLAGER);
            npc.setCustomName("Bounty Master");
            npc.setCustomNameVisible(true);
            npc.setAI(false);
            npc.setInvulnerable(true);
            npc.setSilent(true);
            p.sendMessage("Bounty NPC placed.");
        }
        return true;
    }

    @EventHandler
    public void onClick(PlayerInteractEntityEvent e) {
        if (!(e.getRightClicked() instanceof Villager)) return;
        Villager v = (Villager) e.getRightClicked();
        if (!"Bounty Master".equals(v.getCustomName())) return;
        e.setCancelled(true);
        giveBounty(e.getPlayer());
    }

    private void giveBounty(Player hunter) {
        List<Player> options = Bukkit.getOnlinePlayers().stream()
                .filter(p -> !p.isOp() && !p.equals(hunter))
                .collect(Collectors.toList());

        if (options.isEmpty()) {
            hunter.sendMessage("No targets online right now.");
            return;
        }

        Player target = options.get(new Random().nextInt(options.size()));
        int hours = target.getStatistic(Statistic.PLAY_ONE_MINUTE) / 20 / 3600;
        int reward = 100 + hours * 50;

        targets.put(hunter.getUniqueId(), target.getUniqueId());
        rewards.put(hunter.getUniqueId(), reward);

        hunter.sendMessage("Bounty: bring me the head of " + target.getName()
                + ". Reward: $" + reward);
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null) return;

        UUID killerId = killer.getUniqueId();
        if (!victim.getUniqueId().equals(targets.get(killerId))) return;

        int reward = rewards.get(killerId);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                "eco give " + killer.getName() + " " + reward);
        killer.sendMessage("Bounty complete! You earned $" + reward);

        UUID victimId = victim.getUniqueId();
        List<UUID> hunters = targets.entrySet().stream()
                .filter(en -> en.getValue().equals(victimId))
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        for (UUID h : hunters) {
            targets.remove(h);
            rewards.remove(h);
        }
    }
}
