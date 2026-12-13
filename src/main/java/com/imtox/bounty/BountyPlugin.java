package com.imtox.bounty;

import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.*;
import java.util.stream.Collectors;

public class BountyPlugin extends JavaPlugin implements Listener {

    // hunter -> target
    private final Map<UUID, UUID> hunts = new HashMap<>();
    // hunter -> reward
    private final Map<UUID, Integer> rewards = new HashMap<>();

    @Override
    public void onEnable() {
        Bukkit.getPluginManager().registerEvents(this, this);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player)) return true;
        Player hunter = (Player) sender;

        List<Player> targets = Bukkit.getOnlinePlayers().stream()
                .filter(p -> !p.isOp() && !p.equals(hunter))
                .collect(Collectors.toList());

        if (targets.isEmpty()) {
            hunter.sendMessage("No targets online right now.");
            return true;
        }

        Player target = targets.get(new Random().nextInt(targets.size()));
        int hours = target.getStatistic(Statistic.PLAY_ONE_MINUTE) / 20 / 3600;
        int reward = 100 + hours * 50;

        hunts.put(hunter.getUniqueId(), target.getUniqueId());
        rewards.put(hunter.getUniqueId(), reward);

        hunter.sendMessage("Bounty: bring me the head of " + target.getName()
                + ". Reward: $" + reward);
        return true;
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent e) {
        Player victim = e.getEntity();
        Player killer = victim.getKiller();
        if (killer == null) return;

        UUID k = killer.getUniqueId();
        if (!victim.getUniqueId().equals(hunts.get(k))) return;

        int reward = rewards.get(k);
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(),
                "eco give " + killer.getName() + " " + reward);
        killer.sendMessage("Bounty complete! You earned $" + reward);

        // cancel every hunt on this victim, so only the first killer is paid
        hunts.entrySet().removeIf(en -> {
            if (en.getValue().equals(victim.getUniqueId())) {
                rewards.remove(en.getKey());
                return true;
            }
            return false;
        });
    }
}
