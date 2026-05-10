package de.jotibi.politicssim.commands;

import de.jotibi.politicssim.config.ConfigManager;
import de.jotibi.politicssim.database.DatabaseManager;
import de.jotibi.politicssim.language.LanguageManager;
import de.jotibi.politicssim.language.MessageService;
import de.jotibi.politicssim.web.EmbeddedWebServer;
import java.util.List;
import java.util.Map;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class PoliticsCommand implements CommandExecutor, TabCompleter {
    private final ConfigManager configManager;
    private final LanguageManager languageManager;
    private final MessageService messageService;
    private final DatabaseManager databaseManager;
    private final EmbeddedWebServer webServer;
    private final String pluginVersion;

    public PoliticsCommand(
        ConfigManager configManager,
        LanguageManager languageManager,
        MessageService messageService,
        DatabaseManager databaseManager,
        EmbeddedWebServer webServer,
        String pluginVersion
    ) {
        this.configManager = configManager;
        this.languageManager = languageManager;
        this.messageService = messageService;
        this.databaseManager = databaseManager;
        this.webServer = webServer;
        this.pluginVersion = pluginVersion;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            messageService.send(sender, "general.unknown-command");
            return true;
        }

        if ("status".equalsIgnoreCase(args[0])) {
            sendStatus(sender);
            return true;
        }

        if ("reload".equalsIgnoreCase(args[0])) {
            if (!sender.hasPermission("politicssim.reload")) {
                messageService.send(sender, "general.no-permission");
                return true;
            }
            configManager.reload();
            languageManager.reload();
            webServer.reload();
            messageService.send(sender, "general.reload-success");
            return true;
        }

        messageService.send(sender, "general.unknown-command");
        return true;
    }

    private void sendStatus(CommandSender sender) {
        sender.sendMessage(messageService.get("general.prefix") + " " + messageService.get("politics.status-header"));
        sender.sendMessage(messageService.get("politics.version", Map.of("version", pluginVersion)));
        sender.sendMessage(messageService.get("politics.database", "status", databaseManager.isConnected() ? "connected" : "disconnected"));
        sender.sendMessage(messageService.get("politics.webserver", "status", webServer.isRunning() ? "running" : "stopped"));
        sender.sendMessage(messageService.get("politics.language", "language", languageManager.activeLanguage()));
        sender.sendMessage(messageService.get("politics.country-initialized", "status", databaseManager.hasInitializedCountry() ? "yes" : "no"));
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return List.of("status", "reload");
        }
        return List.of();
    }
}
