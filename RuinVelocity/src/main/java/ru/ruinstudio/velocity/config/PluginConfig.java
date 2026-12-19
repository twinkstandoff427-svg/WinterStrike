package ru.ruinstudio.velocity.config;

import org.yaml.snakeyaml.Yaml;
import java.io.InputStream;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.*;

public final class PluginConfig {
    private final Map<String,Object> root;
    public PluginConfig(Path dir) throws Exception {
        Files.createDirectories(dir);
        Path file = dir.resolve("config.yml");
        if (Files.notExists(file)) try (InputStream in = getClass().getResourceAsStream("/config.yml")) {
            if (in == null) throw new IllegalStateException("Встроенный config.yml не найден");
            Files.copy(in, file);
        }
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            Map<String,Object> parsed = new Yaml().load(reader);
            root = parsed == null ? new HashMap<>() : parsed;
        }
    }
    @SuppressWarnings("unchecked") public String message(String key) {
        Object messages = root.get("messages");
        if (messages instanceof Map<?,?> map) {
            Object value = map.get(key);
            if (value != null) return String.valueOf(value).replace('&','§');
        }
        return "§cСообщение не настроено: " + key;
    }
    @SuppressWarnings("unchecked") public List<String> lobbyServers() {
        Object value = root.get("servers");
        if (value instanceof List<?> list) return list.stream().map(String::valueOf).toList();
        return List.of("lobby");
    }
    @SuppressWarnings("unchecked") public boolean failClosed() {
        Object settings = root.get("settings");
        if (settings instanceof Map<?,?> map) Object value = map.get("blacklist-fail-closed"); return Boolean.parseBoolean(value == null ? "false" : String.valueOf(value));
        return false;
    }
}