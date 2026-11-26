package xyz.client.module;

import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    public final String name, description, category;
    public boolean enabled;
    public final List<Setting> settings = new ArrayList<>();

    protected Module(String name, String description, String category) {
        this.name = name; this.description = description; this.category = category;
    }
    protected Setting bool(String n, boolean def) { Setting s = Setting.bool(n, def); settings.add(s); return s; }
    protected Setting num(String n, double def, double min, double max, double step) {
        Setting s = Setting.num(n, def, min, max, step); settings.add(s); return s;
    }
    public void toggle() { enabled = !enabled; if (enabled) onEnable(); else onDisable(); }
    public void onEnable() {}
    public void onDisable() {}
    public void onTick(MinecraftClient mc) {}
}
