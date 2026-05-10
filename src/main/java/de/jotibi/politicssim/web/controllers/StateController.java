package de.jotibi.politicssim.web.controllers;

import de.jotibi.politicssim.database.DatabaseManager;
import de.jotibi.politicssim.language.MessageService;
import de.jotibi.politicssim.web.ApiResponse;
import io.javalin.http.Context;
import java.util.Map;

public final class StateController {
    private final DatabaseManager databaseManager;
    private final MessageService messageService;

    public StateController(DatabaseManager databaseManager, MessageService messageService) {
        this.databaseManager = databaseManager;
        this.messageService = messageService;
    }

    public void getState(Context context) {
        if (!databaseManager.hasInitializedCountry()) {
            context.json(ApiResponse.empty(messageService.get("api.no-country")));
            return;
        }

        context.json(ApiResponse.ok(true, Map.of("countryInitialized", true)));
    }
}
