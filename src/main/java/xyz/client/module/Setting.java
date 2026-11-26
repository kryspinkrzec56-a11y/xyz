package xyz.client.module;

public class Setting {
    public final String name;
    public final boolean isBool;
    public boolean b;
    public double d, min, max, step;

    private Setting(String name, boolean isBool) { this.name = name; this.isBool = isBool; }
    public static Setting bool(String name, boolean def) { Setting s = new Setting(name, true); s.b = def; return s; }
    public static Setting num(String name, double def, double min, double max, double step) {
        Setting s = new Setting(name, false); s.d = def; s.min = min; s.max = max; s.step = step; return s;
    }
    public void nudge(int dir) {
        d = Math.max(min, Math.min(max, Math.round((d + dir * step) / step) * step));
    }
    public String display() { return isBool ? (b ? "On" : "Off") : String.format("%.2f", d); }
}
