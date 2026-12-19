package ru.ruinstudio.velocity.command;

import com.velocitypowered.api.command.*;
import com.velocitypowered.api.proxy.ProxyServer;
import net.kyori.adventure.text.Component;
import ru.ruinstudio.velocity.config.PluginConfig;
import ru.ruinstudio.velocity.database.BlacklistDatabase;
import java.util.*;

public final class FindCommand implements SimpleCommand {
    private final ProxyServer server; private final PluginConfig cfg;
    public FindCommand(ProxyServer server, PluginConfig cfg){this.server=server;this.cfg=cfg;}
    @Override public void execute(Invocation inv) {
        if(!inv.source().hasPermission("ruinvelocity.find")){inv.source().sendMessage(Component.text(cfg.message("no-permission")));return;}
        String[] a=inv.arguments();
        if(a.length!=1){inv.source().sendMessage(Component.text(cfg.message("find-usage")));return;}
        var p=server.getPlayer(a[0]);
        if(p.isEmpty()) inv.source().sendMessage(Component.text(cfg.message("find-not-found").replace("%player%",a[0])));
        else inv.source().sendMessage(Component.text(cfg.message("find-message").replace("%player%",p.get().getUsername()).replace("%server%",p.get().getCurrentServer().map(s->s.getServerInfo().getName()).orElse("unknown"))));
    }
}