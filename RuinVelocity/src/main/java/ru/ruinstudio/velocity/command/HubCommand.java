package ru.ruinstudio.velocity.command;

import com.velocitypowered.api.command.*;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.Component;
import ru.ruinstudio.velocity.config.PluginConfig;
import java.util.*;

public final class HubCommand implements SimpleCommand {
    private final ProxyServer server; private final PluginConfig cfg;
    public HubCommand(ProxyServer server, PluginConfig cfg){this.server=server;this.cfg=cfg;}
    @Override public void execute(Invocation inv) {
        if(!(inv.source() instanceof Player player)){inv.source().sendMessage(Component.text("Эту команду может использовать только игрок."));return;}
        if(!player.hasPermission("ruinvelocity.hub")){player.sendMessage(Component.text(cfg.message("no-permission")));return;}
        List<String> names=cfg.lobbyServers();
        names.stream().map(name -> server.getServer(name)).flatMap(Optional::stream)
            .sorted(Comparator.comparingInt((com.velocitypowered.api.proxy.server.RegisteredServer s) -> s.getPlayersConnected().size()))
            .findFirst().ifPresentOrElse(s->player.createConnectionRequest(s).connect().thenAccept(result->{
                if(!result.isSuccessful()) player.sendMessage(Component.text(cfg.message("lobby-single-overloaded")));
            }),()->player.sendMessage(Component.text(cfg.message("lobby-all-overloaded"))));
    }
}