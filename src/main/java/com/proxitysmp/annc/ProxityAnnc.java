package com.proxitysmp.annc;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.time.Duration;

public class ProxityAnnc extends JavaPlugin {

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getLogger().info("ProxityAnnc enabled.");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("annc")) return false;

        if (!sender.hasPermission("proxityannc.use")) {
            sender.sendMessage(Component.text("You don't have permission to do that.", NamedTextColor.RED));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(Component.text("Usage: /annc <message>", NamedTextColor.RED));
            return true;
        }

        String message = String.join(" ", args);

        String titleText = getConfig().getString("title", "ProxitySmp");
        long fadeIn = (long) (getConfig().getDouble("fade-in", 0.2) * 1000);
        long stay = (long) (getConfig().getDouble("stay", 2.3) * 1000);
        long fadeOut = (long) (getConfig().getDouble("fade-out", 0.5) * 1000);

        // Big yellow title
        Component mainTitle = Component.text(titleText, NamedTextColor.YELLOW, TextDecoration.BOLD);
        // Announcement text (supports & color codes)
        Component subTitle = LegacyComponentSerializer.legacyAmpersand().deserialize(message)
                .colorIfAbsent(NamedTextColor.WHITE);

        Title title = Title.title(mainTitle, subTitle, Title.Times.times(
                Duration.ofMillis(fadeIn), Duration.ofMillis(stay), Duration.ofMillis(fadeOut)));

        for (Player p : Bukkit.getOnlinePlayers()) {
            p.showTitle(title);
            if (getConfig().getBoolean("send-in-chat", true)) {
                p.sendMessage(Component.text(titleText, NamedTextColor.YELLOW, TextDecoration.BOLD));
                p.sendMessage(subTitle);
            }
        }
        return true;
    }
}
