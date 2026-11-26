package xyz.client.module;

import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.List;

public class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    public static final String[] CATEGORIES = {"Combat", "Movement", "Visuals", "Player", "Misc"};

    public static void init() {
        add(new Combat.Aura()); add(new Combat.AutoGApple()); add(new Combat.AutoTrap()); add(new Combat.AutoWeb());
        add(new Combat.Criticals()); add(new Combat.HitBox()); add(new Combat.NoFriendDamage());
        add(new Combat.NoVelocity()); add(new Combat.Nuker()); add(new Combat.SelfWeb());
        add(new Movement.Sprint());
    }
    private static void add(Module m) { ALL.add(m); }
    public static <T extends Module> T get(Class<T> c) {
        for (Module m : ALL) if (c.isInstance(m)) return c.cast(m);
        return null;
    }
    public static boolean on(Class<? extends Module> c) { Module m = get(c); return m != null && m.enabled; }
    public static List<Module> inCategory(String cat) {
        List<Module> out = new ArrayList<>();
        for (Module m : ALL) if (m.category.equals(cat)) out.add(m);
        out.sort((a, b) -> a.name.compareToIgnoreCase(b.name));
        return out;
    }
    public static void tick(MinecraftClient mc) { for (Module m : new ArrayList<>(ALL)) if (m.enabled) m.onTick(mc); }
}
