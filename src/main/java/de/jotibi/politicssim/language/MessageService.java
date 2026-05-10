package de.jotibi.politicssim.language;

import java.util.Map;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

public final class MessageService {
    private final LanguageManager languageManager;

    public MessageService(LanguageManager languageManager) {
        this.languageManager = languageManager;
    }

    public String get(String key) {
        return color(languageManager.message(key));
    }

    public String get(String key, Map<String, String> placeholders) {
        return color(languageManager.message(key, placeholders));
    }

    public String get(String key, String placeholder, String value) {
        return color(languageManager.message(key, placeholder, value));
    }

    public void send(CommandSender sender, String key) {
        sender.sendMessage(get("general.prefix") + " " + get(key));
    }

    private String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
