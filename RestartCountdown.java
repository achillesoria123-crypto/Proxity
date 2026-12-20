package com.proxitysmp.restart;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.time.Duration;

public class RestartCountdown extends JavaPlugin {

    private BukkitTask task;

    // Top title: big red RESTART!⚠️
    private static final Component TOP = Component.text("RESTART!⚠️", NamedTextColor.RED)
            .decorate(TextDecoration.BOLD);

    @Override
    public void onEnable() {
        getLogger().info("RestartCountdown enabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (cmd.getName().equalsIgnoreCase("rcancel")) {
            if (task == null) {
                sender.sendMessage(Component.text("No restart countdown is running.", NamedTextColor.RED));
            } else {
                task.cancel();
                task = null;
                sender.sendMessage(Component.text("Restart countdown cancelled.", NamedTextColor.GREEN));
            }
            return true;
        }

        boolean test = cmd.getName().equalsIgnoreCase("rctest");

        if (args.length < 1) {
            sender.sendMessage(Component.text("Usage: /" + cmd.getName() + " <number> <seconds|minutes|hours>  (example: /" + cmd.getName() + " 30 seconds)", NamedTextColor.RED));
            return true;
        }

        // Supports "/rc 30 seconds", "/rc 5 minutes", "/rc 1 hours" and also "/rc 30s", "/rc 5m", "/rc 1h"
        String input = args.length >= 2 ? args[0] + args[1] : args[0];
        int seconds = parseTime(input);
        if (seconds <= 0) {
            sender.sendMessage(Component.text("Invalid time. Example: /rc 30 seconds, /rc 5 minutes, /rc 1 hours", NamedTextColor.RED));
            return true;
        }

        if (task != null) task.cancel();
        startCountdown(seconds, test);
        return true;
    }

    @Override
    public java.util.List<String> onTabComplete(CommandSender sender, Command cmd, String alias, String[] args) {
        if ((cmd.getName().equalsIgnoreCase("rc") || cmd.getName().equalsIgnoreCase("rctest")) && args.length == 2) {
            return java.util.List.of("seconds", "minutes", "hours");
        }
        return java.util.List.of();
    }

    private int parseTime(String in) {
        try {
            in = in.toLowerCase().trim();
            int i = 0;
            while (i < in.length() && Character.isDigit(in.charAt(i))) i++;
            if (i == 0) return -1;
            int n = Integer.parseInt(in.substring(0, i));
            String unit = in.substring(i);
            if (unit.isEmpty() || unit.startsWith("s")) return n;
            if (unit.startsWith("m")) return n * 60;
            if (unit.startsWith("h")) return n * 3600;
            return -1;
        } catch (Exception e) {
            return -1;
        }
    }

    private String format(int s) {
        int h = s / 3600, m = (s % 3600) / 60, sec = s % 60;
        if (h > 0) return String.format("%d:%02d:%02d", h, m, sec);
        return String.format("%d:%02d", m, sec);
    }

    private void show(Component bottom) {
        // fade in 0, stay 1.2s, fade out 0.2s (refreshed every second)
        Title title = Title.title(TOP, bottom,
                Title.Times.times(Duration.ZERO, Duration.ofMillis(1200), Duration.ofMillis(200)));
        for (Player p : Bukkit.getOnlinePlayers()) p.showTitle(title);
    }

    private void startCountdown(int totalSeconds, boolean test) {
        final int[] left = {totalSeconds};

        // 1) First show "RESTARTING IN"
        show(Component.text("RESTARTING IN", NamedTextColor.YELLOW).decorate(TextDecoration.BOLD));

        // 2) After 2 seconds, tick the selected countdown
        task = Bukkit.getScheduler().runTaskTimer(this, new Runnable() {
            int delay = 2;

            @Override
            public void run() {
                if (delay > 0) {
                    delay--;
                    show(Component.text("RESTARTING IN", NamedTextColor.YELLOW).decorate(TextDecoration.BOLD));
                    return;
                }
                if (left[0] <= 0) {
                    task.cancel();
                    task = null;
                    if (test) {
                        // /rctest: only a preview, the server does NOT restart
                        show(Component.text("TEST FINISHED", NamedTextColor.GREEN).decorate(TextDecoration.BOLD));
                        return;
                    }
                    show(Component.text("RESTARTING NOW", NamedTextColor.YELLOW).decorate(TextDecoration.BOLD));
                    // /rc: run /restart when the countdown ends
                    Bukkit.getScheduler().runTaskLater(RestartCountdown.this,
                            () -> Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "restart"), 20L);
                    return;
                }
                show(Component.text(format(left[0]), NamedTextColor.YELLOW).decorate(TextDecoration.BOLD));
                left[0]--;
            }
        }, 20L, 20L);
    }
}
