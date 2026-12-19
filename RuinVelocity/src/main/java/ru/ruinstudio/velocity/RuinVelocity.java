package ru.ruinstudio.velocity;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;
import ru.ruinstudio.velocity.command.BlacklistCommand;
import ru.ruinstudio.velocity.command.FindCommand;
import ru.ruinstudio.velocity.command.HubCommand;
import ru.ruinstudio.velocity.config.PluginConfig;
import ru.ruinstudio.velocity.database.BlacklistDatabase;
import ru.ruinstudio.velocity.listener.BlacklistListener;
import java.nio.file.Path;

@Plugin(id = "ruinvelocity", name = "RuinVelocity", version = "1.1.3", authors = {"Vlad_mine", "RuinStudio"}, url = "https://t.me/RuinStudio")
public final class RuinVelocity {
    private final ProxyServer server;
    private final Logger logger;
    private final Path dataDirectory;
    private PluginConfig config;
    private BlacklistDatabase database;

    @Inject
    public RuinVelocity(ProxyServer server, Logger logger, @DataDirectory Path dataDirectory) {
        this.server = server;
        this.logger = logger;
        this.dataDirectory = dataDirectory;
    }

    @Subscribe
    public void onInitialize(ProxyInitializeEvent event) {
        try {
            config = new PluginConfig(dataDirectory);
            database = new BlacklistDatabase(dataDirectory, logger);
            server.getEventManager().register(this, new BlacklistListener(database, config));
            server.getCommandManager().register("blacklist", new BlacklistCommand(database, config));
            server.getCommandManager().register("find", new FindCommand(server, config));
            server.getCommandManager().register("hub", new HubCommand(server, config));
            logger.info("RuinVelocity 1.1.3 запущен. Проект RuinWorld / RuinStudio.");
        } catch (Exception e) {
            logger.error("Не удалось запустить RuinVelocity.", e);
        }
    }
}