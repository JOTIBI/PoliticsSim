package de.jotibi.politicssim.commands;

import de.jotibi.politicssim.language.MessageService;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;

public final class NotImplementedCommand implements CommandExecutor {
    private final MessageService messageService;

    public NotImplementedCommand(MessageService messageService) {
        this.messageService = messageService;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        messageService.send(sender, "general.not-implemented");
        return true;
    }
}
