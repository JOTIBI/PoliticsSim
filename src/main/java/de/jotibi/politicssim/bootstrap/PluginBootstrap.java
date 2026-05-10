package de.jotibi.politicssim.bootstrap;

import de.jotibi.politicssim.PoliticsSimPlugin;
import de.jotibi.politicssim.commands.NotImplementedCommand;
import de.jotibi.politicssim.commands.PoliticsCommand;
import de.jotibi.politicssim.config.ConfigManager;
import de.jotibi.politicssim.database.DatabaseManager;
import de.jotibi.politicssim.database.MigrationManager;
import de.jotibi.politicssim.language.LanguageManager;
import de.jotibi.politicssim.language.MessageService;
import de.jotibi.politicssim.web.EmbeddedWebServer;
import de.jotibi.politicssim.web.controllers.StateController;
import de.jotibi.politicssim.web.controllers.VersionController;
import java.sql.SQLException;
import java.util.Objects;
import java.util.logging.Level;

public final class PluginBootstrap {
    private final PoliticsSimPlugin plugin;
    private final ServiceRegistry registry;

    public PluginBootstrap(PoliticsSimPlugin plugin) {
        this.plugin = plugin;
        this.registry = new ServiceRegistry();
    }

    public void enable() {
        try {
            ConfigManager configManager = new ConfigManager(plugin);
            configManager.load();
            registry.register(ConfigManager.class, configManager);

            LanguageManager languageManager = new LanguageManager(plugin, configManager);
            languageManager.load();
            registry.register(LanguageManager.class, languageManager);

            MessageService messageService = new MessageService(languageManager);
            registry.register(MessageService.class, messageService);

            DatabaseManager databaseManager = new DatabaseManager(plugin, configManager);
            databaseManager.connect();
            registry.register(DatabaseManager.class, databaseManager);

            MigrationManager migrationManager = new MigrationManager(databaseManager);
            migrationManager.migrate();
            registry.register(MigrationManager.class, migrationManager);

            VersionController versionController = new VersionController(plugin);
            StateController stateController = new StateController(databaseManager, messageService);
            EmbeddedWebServer webServer = new EmbeddedWebServer(configManager, versionController, stateController);
            webServer.start();
            registry.register(EmbeddedWebServer.class, webServer);

            registerCommands(configManager, languageManager, messageService, databaseManager, webServer);
            plugin.getLogger().info("PoliticsSim enabled successfully.");
        } catch (SQLException | RuntimeException exception) {
            plugin.getLogger().log(Level.SEVERE, "Failed to enable PoliticsSim.", exception);
            plugin.getServer().getPluginManager().disablePlugin(plugin);
        }
    }

    public void disable() {
        EmbeddedWebServer webServer = tryGet(EmbeddedWebServer.class);
        if (webServer != null) {
            webServer.stop();
        }

        DatabaseManager databaseManager = tryGet(DatabaseManager.class);
        if (databaseManager != null) {
            databaseManager.close();
        }

        registry.clear();
        plugin.getLogger().info("PoliticsSim disabled cleanly.");
    }

    private void registerCommands(
        ConfigManager configManager,
        LanguageManager languageManager,
        MessageService messageService,
        DatabaseManager databaseManager,
        EmbeddedWebServer webServer
    ) {
        PoliticsCommand politicsCommand = new PoliticsCommand(
            configManager,
            languageManager,
            messageService,
            databaseManager,
            webServer,
            plugin.getPluginMeta().getVersion()
        );
        Objects.requireNonNull(plugin.getCommand("politics")).setExecutor(politicsCommand);
        Objects.requireNonNull(plugin.getCommand("politics")).setTabCompleter(politicsCommand);

        NotImplementedCommand notImplemented = new NotImplementedCommand(messageService);
        Objects.requireNonNull(plugin.getCommand("country")).setExecutor(notImplemented);
        Objects.requireNonNull(plugin.getCommand("party")).setExecutor(notImplemented);
        Objects.requireNonNull(plugin.getCommand("ministry")).setExecutor(notImplemented);
        Objects.requireNonNull(plugin.getCommand("law")).setExecutor(notImplemented);
        Objects.requireNonNull(plugin.getCommand("election")).setExecutor(notImplemented);
        Objects.requireNonNull(plugin.getCommand("parliament")).setExecutor(notImplemented);
    }

    private <T> T tryGet(Class<T> type) {
        try {
            return registry.get(type);
        } catch (IllegalStateException ignored) {
            return null;
        }
    }
}
