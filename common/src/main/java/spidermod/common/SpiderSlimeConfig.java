package spidermod.common;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The one config file, identical on every platform: {@code <config dir>/<mod_id>.json}.
 * Missing keys fall back to the defaults below and are written back on load.
 */
public final class SpiderSlimeConfig {
    private static final Logger LOG = Logger.getLogger(ModInfo.MOD_ID);
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Also render subclasses of the vanilla spider class as pink slimes (needs restart). */
    public boolean autoDetectSpiders = true;

    /** Extra entity registry ids (e.g. "modid:thing") to render as slimes (needs restart). Missing ids are ignored. */
    public List<String> extraSpiders = defaultExtraSpiders();

    /** Spawn heart particles around slime spiders. */
    public boolean showHeartParticles = true;

    /** Ticks between heart bursts (20 = once a second). */
    public int heartIntervalTicks = 40;

    /** Hearts per burst. */
    public int heartsPerBurst = 2;

    /** Spawn vanilla slime particles + squish sound when a spider lands. */
    public boolean landingEffects = true;

    public static List<String> defaultExtraSpiders() {
        List<String> l = new ArrayList<String>();
        String[] ids = {
            "divinerpg:pumpkin_spider", "divinerpg:jungle_spider", "divinerpg:soul_spider",
            "divinerpg:hell_spider", "divinerpg:ender_spider",
            "erebus:lava_web_spider", "erebus:money_spider",
            "arphex:spider_ambusher", "arphex:spider_brood", "arphex:spider_flat",
            "arphex:spider_funnel", "arphex:spider_larvae", "arphex:spider_moth",
            "arphex:spider_moth_larvae",
            "born_in_chaos_v1:baby_spider", "born_in_chaos_v1:mother_spider"
        };
        for (String s : ids) l.add(s);
        return l;
    }

    /** Loads (creating/normalising the file if needed). Never throws. */
    public static SpiderSlimeConfig load(Path file) {
        SpiderSlimeConfig cfg = null;
        try {
            if (Files.exists(file)) {
                Reader r = Files.newBufferedReader(file, StandardCharsets.UTF_8);
                try {
                    cfg = GSON.fromJson(r, SpiderSlimeConfig.class);
                } finally {
                    r.close();
                }
            }
        } catch (Exception e) {
            LOG.log(Level.WARNING, "Could not read " + file + ", using defaults", e);
        }
        if (cfg == null) cfg = new SpiderSlimeConfig();
        if (cfg.extraSpiders == null) cfg.extraSpiders = new ArrayList<String>();
        cfg.heartIntervalTicks = Math.max(1, cfg.heartIntervalTicks);
        cfg.heartsPerBurst = Math.max(0, cfg.heartsPerBurst);
        cfg.save(file);
        return cfg;
    }

    public void save(Path file) {
        try {
            if (file.getParent() != null) Files.createDirectories(file.getParent());
            Writer w = Files.newBufferedWriter(file, StandardCharsets.UTF_8);
            try {
                GSON.toJson(this, w);
            } finally {
                w.close();
            }
        } catch (IOException e) {
            LOG.log(Level.WARNING, "Could not write " + file, e);
        }
    }

    public static Path fileIn(Path configDir) {
        return configDir.resolve(ModInfo.MOD_ID + ".json");
    }
}
