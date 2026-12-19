package ru.ruinstudio.velocity.command;

import com.velocitypowered.api.command.*;
import com.velocitypowered.api.proxy.Player;
import ru.ruinstudio.velocity.config.PluginConfig;
import ru.ruinstudio.velocity.database.BlacklistDatabase;
import net.kyori.adventure.text.Component;
import java.util.*;
import java.util.stream.Collectors;

public final class BlacklistCommand implements SimpleCommand {
    private final BlacklistDatabase db; private final PluginConfig cfg;
    public BlacklistCommand(BlacklistDatabase db, PluginConfig cfg){this.db=db;this.cfg=cfg;}
    @Override public void execute(Invocation inv) {
        if(!inv.source().hasPermission("ruinvelocity.blacklist")){inv.source().sendMessage(Component.text(cfg.message("no-permission")));return;}
        String[] a=inv.arguments();
        if(a.length==1 && a[0].equalsIgnoreCase("list")) {
            try { List<String> names=db.list(); inv.source().sendMessage(Component.text(names.isEmpty()?cfg.message("blacklist-list-empty"):cfg.message("blacklist-list-header").replace("%players%",String.join(", ",names))));}
            catch(Exception e){inv.source().sendMessage(Component.text(cfg.message("database-error")));} return;
        }
        if(a.length!=2 || !(a[0].equalsIgnoreCase("add")||a[0].equalsIgnoreCase("remove")) || !BlacklistDatabase.valid(a[1])) {inv.source().sendMessage(Component.text(cfg.message("blacklist-usage")));return;}
        if(a[0].equalsIgnoreCase("add")) inv.source().sendMessage(Component.text(cfg.message(db.add(a[1])?"blacklist-added":"blacklist-already").replace("%player%",a[1])));
        else inv.source().sendMessage(Component.text(cfg.message(db.remove(a[1])?"blacklist-removed":"blacklist-not-found").replace("%player%",a[1])));
    }
    @Override public List<String> suggest(Invocation inv) {
        if(!inv.source().hasPermission("ruinvelocity.blacklist")) return List.of();
        String[] a=inv.arguments();
        if(a.length<=1) return List.of("add","remove","list").stream().filter(s->a.length==0||s.startsWith(a[0].toLowerCase(Locale.ROOT))).toList();
        return List.of();
    }
}