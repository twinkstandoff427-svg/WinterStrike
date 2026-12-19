package ru.ruinstudio.velocity.database;

import org.slf4j.Logger;
import java.nio.file.*;
import java.sql.*;
import java.util.*;

public final class BlacklistDatabase {
    private final Path file;
    private final Logger logger;
    public BlacklistDatabase(Path dir, Logger logger) throws Exception {
        this.file = dir.resolve("blacklist.db");
        this.logger = logger;
        Files.createDirectories(dir);
        Class.forName("org.sqlite.JDBC");
        try (Connection c = connect(); Statement s = c.createStatement()) {
            s.execute("PRAGMA journal_mode=WAL");
            s.execute("PRAGMA busy_timeout=5000");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS blacklist (name TEXT PRIMARY KEY COLLATE NOCASE, added_at INTEGER NOT NULL)");
        }
        importLegacy(dir.resolve("blacklist.txt"));
    }
    private Connection connect() throws SQLException { return DriverManager.getConnection("jdbc:sqlite:" + file.toAbsolutePath()); }
    private void importLegacy(Path legacy) {
        if (!Files.isRegularFile(legacy)) return;
        try {
            for (String line : Files.readAllLines(legacy)) {
                String name = line.trim();
                if (valid(name)) add(name);
            }
            logger.info("Старый blacklist.txt импортирован; исходный файл сохранён.");
        } catch (Exception e) { logger.warn("Не удалось импортировать старый blacklist.txt", e); }
    }
    public static boolean valid(String name) { return name != null && name.matches("[A-Za-z0-9_]{3,16}"); }
    public boolean contains(String name) throws SQLException {
        try (Connection c=connect(); PreparedStatement p=c.prepareStatement("SELECT 1 FROM blacklist WHERE name=?")) {
            p.setString(1,name); try(ResultSet r=p.executeQuery()){return r.next();}
        }
    }
    public boolean add(String name) {
        try (Connection c=connect(); PreparedStatement p=c.prepareStatement("INSERT OR IGNORE INTO blacklist(name,added_at) VALUES(?,?)")) {
            p.setString(1,name); p.setLong(2,System.currentTimeMillis()); return p.executeUpdate()>0;
        } catch (SQLException e) { logger.error("Ошибка добавления в blacklist",e); return false; }
    }
    public boolean remove(String name) {
        try (Connection c=connect(); PreparedStatement p=c.prepareStatement("DELETE FROM blacklist WHERE name=?")) {
            p.setString(1,name); return p.executeUpdate()>0;
        } catch (SQLException e) { logger.error("Ошибка удаления из blacklist",e); return false; }
    }
    public List<String> list() throws SQLException {
        List<String> result=new ArrayList<>();
        try(Connection c=connect(); Statement s=c.createStatement(); ResultSet r=s.executeQuery("SELECT name FROM blacklist ORDER BY name COLLATE NOCASE")) {
            while(r.next()) result.add(r.getString(1));
        } return result;
    }
}