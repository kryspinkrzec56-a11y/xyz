package xyz.client;

import com.google.gson.*;
import net.fabricmc.loader.api.FabricLoader;
import xyz.client.module.*;

import java.nio.file.*;
import java.util.*;

public class Config {
    public static final int[] ACCENTS = {0xFF7C5CFF, 0xFF3B82F6, 0xFF22C55E, 0xFFF59E0B, 0xFFEC4899};
    public static int accent = 0;
    public static boolean animations = true, sounds = true;
    public static int animMode = 1;   // 0 Subtle, 1 Normal, 2 Energetic
    public static int soundPack = 0;  // 0 Arcade, 1 Minimal, 2 Retro
    public static final Set<String> friends = new HashSet<>();

    static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("xyz.json"); }
    public static int accentColor() { return ACCENTS[accent]; }

    public static void save() {
        try {
            JsonObject o = new JsonObject();
            o.addProperty("accent", accent); o.addProperty("animations", animations);
            o.addProperty("sounds", sounds); o.addProperty("animMode", animMode); o.addProperty("soundPack", soundPack);
            JsonArray f = new JsonArray(); friends.forEach(f::add); o.add("friends", f);
            JsonObject mods = new JsonObject();
            for (Module m : Modules.ALL) {
                JsonObject mo = new JsonObject(); mo.addProperty("enabled", m.enabled);
                JsonObject so = new JsonObject();
                for (Setting s : m.settings) { if (s.isBool) so.addProperty(s.name, s.b); else so.addProperty(s.name, s.d); }
                mo.add("settings", so); mods.add(m.name, mo);
            }
            o.add("modules", mods);
            Files.writeString(file(), new GsonBuilder().setPrettyPrinting().create().toJson(o));
        } catch (Exception e) { e.printStackTrace(); }
    }

    public static void load() {
        try {
            if (!Files.exists(file())) return;
            JsonObject o = JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            if (o.has("accent")) accent = Math.max(0, Math.min(ACCENTS.length - 1, o.get("accent").getAsInt()));
            if (o.has("animations")) animations = o.get("animations").getAsBoolean();
            if (o.has("sounds")) sounds = o.get("sounds").getAsBoolean();
            if (o.has("animMode")) animMode = Math.max(0, Math.min(2, o.get("animMode").getAsInt()));
            if (o.has("soundPack")) soundPack = Math.max(0, Math.min(2, o.get("soundPack").getAsInt()));
            if (o.has("friends")) o.getAsJsonArray("friends").forEach(e -> friends.add(e.getAsString()));
            JsonObject mods = o.has("modules") ? o.getAsJsonObject("modules") : new JsonObject();
            for (Module m : Modules.ALL) {
                if (!mods.has(m.name)) continue;
                JsonObject mo = mods.getAsJsonObject(m.name);
                if (mo.has("enabled")) m.enabled = mo.get("enabled").getAsBoolean();
                if (mo.has("settings")) {
                    JsonObject so = mo.getAsJsonObject("settings");
                    for (Setting s : m.settings) {
                        if (!so.has(s.name)) continue;
                        if (s.isBool) s.b = so.get(s.name).getAsBoolean(); else s.d = so.get(s.name).getAsDouble();
                    }
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
    }
}
