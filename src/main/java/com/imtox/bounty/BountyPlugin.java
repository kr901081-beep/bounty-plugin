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
}
