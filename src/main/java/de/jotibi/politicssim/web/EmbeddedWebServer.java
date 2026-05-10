package de.jotibi.politicssim.web;

import de.jotibi.politicssim.config.ConfigKeys;
import de.jotibi.politicssim.config.ConfigManager;
import de.jotibi.politicssim.web.controllers.StateController;
import de.jotibi.politicssim.web.controllers.VersionController;
import io.javalin.Javalin;
import io.javalin.http.staticfiles.Location;

public final class EmbeddedWebServer {
    private final ConfigManager configManager;
    private final VersionController versionController;
    private final StateController stateController;
    private Javalin app;
    private boolean running;

    public EmbeddedWebServer(ConfigManager configManager, VersionController versionController, StateController stateController) {
        this.configManager = configManager;
        this.versionController = versionController;
        this.stateController = stateController;
    }

    public void start() {
        if (!configManager.config().getBoolean(ConfigKeys.WEBSERVER_ENABLED, true)) {
            running = false;
            return;
        }

        String host = configManager.config().getString(ConfigKeys.WEBSERVER_HOST, "0.0.0.0");
        int port = configManager.config().getInt(ConfigKeys.WEBSERVER_PORT, 8080);

        this.app = Javalin.create(cfg -> cfg.staticFiles.add(staticFileConfig -> {
            staticFileConfig.hostedPath = "/";
            staticFileConfig.directory = "/dashboard";
            staticFileConfig.location = Location.CLASSPATH;
        }));
        this.app.get("/", context -> context.redirect("/index.html"));
        this.app.get("/api/version", versionController::getVersion);
        this.app.get("/api/state", stateController::getState);
        this.app.start(host, port);
        this.running = true;
    }

    public void stop() {
        if (app != null) {
            app.stop();
            app = null;
        }
        running = false;
    }

    public void reload() {
        stop();
        start();
    }

    public boolean isRunning() {
        return running;
    }
}
