package com.valkyria.daily;
import java.nio.file.*;
import java.io.IOException;
public final class ValkyriaDailyPlugin extends com.mira.daily.MiraDailyPlugin {
    @Override public void onEnable() {
        Path target = getDataFolder().toPath();
        Path legacy = target.resolveSibling("MiraDaily");
        try {
            if (Files.isDirectory(legacy)) {
                try (var paths = Files.walk(legacy)) {
                    for (Path source : paths.toList()) {
                        Path destination = target.resolve(legacy.relativize(source));
                        if (Files.isSymbolicLink(source)) continue;
                        if (Files.isDirectory(source)) Files.createDirectories(destination);
                        else if (Files.isRegularFile(source) && !Files.exists(destination)) {
                            Files.createDirectories(destination.getParent());
                            Files.copy(source, destination);
                        }
                    }
                }
            }
        } catch (IOException ex) {
            getLogger().severe("Legacy data migration failed: " + ex.getMessage());
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        super.onEnable();
    }
}
