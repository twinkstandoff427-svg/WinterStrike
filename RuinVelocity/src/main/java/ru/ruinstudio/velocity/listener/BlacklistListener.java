package ru.ruinstudio.velocity.listener;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.proxy.Player;
import ru.ruinstudio.velocity.config.PluginConfig;
import ru.ruinstudio.velocity.database.BlacklistDatabase;

public final class BlacklistListener {
    private final BlacklistDatabase database; private final PluginConfig config;
    public BlacklistListener(BlacklistDatabase database, PluginConfig config){this.database=database;this.config=config;}
    @Subscribe public void onLogin(LoginEvent event) {
        try { if(database.contains(event.getPlayer().getUsername())) event.setResult(LoginEvent.ComponentResult.denied(net.kyori.adventure.text.Component.text(config.message("blacklist-kick")))); }
        catch(Exception e) { if(config.failClosed()) event.setResult(LoginEvent.ComponentResult.denied(net.kyori.adventure.text.Component.text(config.message("database-error")))); }
    }
}