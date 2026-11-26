package xyz.client.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import xyz.client.Config;
import xyz.client.Sounds;
import xyz.client.XYZ;
import xyz.client.module.Module;
import xyz.client.module.Modules;
import xyz.client.module.Setting;

import java.util.*;
import java.util.function.IntConsumer;

public class XYZScreen extends Screen {
    private record Hit(int x, int y, int w, int h, IntConsumer action) {}

    private static final String[] ANIM = {"Subtle", "Normal", "Energetic"};
    private static final float[] ANIM_SPEED = {0.10f, 0.20f, 0.38f};

    private final List<Hit> hits = new ArrayList<>();
    private final Map<Module, Float> prog = new HashMap<>();
    private final Map<Object, Float> togProg = new HashMap<>();
    private String category = "Combat";
    private Module detail = null;
    private String query = "";
    private double scroll = 0;
    private TextFieldWidget search;
    private int px, py, pw, ph;
    private static final int SIDEBAR = 92, RIGHT = 104;

    public XYZScreen() { super(Text.literal(XYZ.NAME)); }

    @Override
    protected void init() {
        pw = Math.min(width - 12, 470); ph = Math.min(height - 12, 270);
        px = (width - pw) / 2; py = (height - ph) / 2;
        search = new TextFieldWidget(textRenderer, px + 8, py + 8, SIDEBAR - 16, 16, Text.literal("Search"));
        search.setPlaceholder(Text.literal("Search"));
        search.setChangedListener(s -> { query = s.toLowerCase(Locale.ROOT); scroll = 0; detail = null; });
        addDrawableChild(search);
    }

    @Override public boolean shouldPause() { return false; }
    @Override public void close() { Config.save(); super.close(); }
    @Override public void renderBackground(DrawContext c, int mx, int my, float d) { c.fill(0, 0, width, height, 0xA0000000); }

    // ---------- helpers ----------
    private static int lerpColor(int a, int b, float t) {
        int r = 0;
        for (int s = 24; s >= 0; s -= 8) {
            int ca = (a >> s) & 255, cb = (b >> s) & 255;
            r |= ((int) (ca + (cb - ca) * t) & 255) << s;
        }
        return r;
    }
    private static int alpha(int c, int a) { return (c & 0xFFFFFF) | (a << 24); }
    private void rrect(DrawContext c, int x, int y, int w, int h, int col) {
        c.fill(x + 1, y, x + w - 1, y + h, col); c.fill(x, y + 1, x + w, y + h - 1, col);
    }
    private void text(DrawContext c, String s, int x, int y, int col) { c.drawText(textRenderer, s, x, y, col, false); }
    private void hit(int x, int y, int w, int h, IntConsumer a) { hits.add(new Hit(x, y, w, h, a)); }
    private float anim(Map<Object, Float> m, Object key, boolean on) {
        float t = on ? 1f : 0f, p = m.getOrDefault(key, t);
        p = Config.animations ? p + (t - p) * ANIM_SPEED[Config.animMode] : t;
        if (Math.abs(t - p) < 0.01f) p = t;
        m.put(key, p); return p;
    }
    private void toggle(DrawContext c, int x, int y, float p) {
        int acc = Config.accentColor();
        rrect(c, x, y, 24, 12, lerpColor(0xFF3A3F45, acc, p));
        int kx = x + 2 + (int) (12 * p);
        rrect(c, kx, y + 2, 8, 8, 0xFFFFFFFF);
    }
    private void chip(DrawContext c, int x, int y, int w, String label, boolean sel, Runnable r) {
        rrect(c, x, y, w, 16, sel ? Config.accentColor() : 0x33FFFFFF);
        text(c, label, x + (w - textRenderer.getWidth(label)) / 2, y + 4, 0xFFFFFFFF);
        hit(x, y, w, 16, b -> { Sounds.click(); r.run(); });
    }

    // ---------- render ----------
    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        hits.clear();
        int acc = Config.accentColor();
        renderBackground(c, mx, my, delta);
        c.fillGradient(px, py, px + pw, py + ph, 0xFF2A1F40, 0xFF12261D);
        c.fill(px, py, px + SIDEBAR, py + ph, 0x66000000);
        c.fill(px + pw - RIGHT, py, px + pw, py + ph, 0x88000000);

        // sidebar
        int sy = py + 32;
        for (String cat : Modules.CATEGORIES) { sidebarItem(c, cat, sy); sy += 20; }
        c.fill(px + 8, sy + 2, px + SIDEBAR - 8, sy + 3, 0x33FFFFFF); sy += 8;
        sidebarItem(c, "Friends", sy);
        String user = MinecraftClient.getInstance().getSession().getUsername();
        int uy = py + ph - 30;
        c.fill(px + 8, uy - 4, px + SIDEBAR - 8, uy - 3, 0x33FFFFFF);
        rrect(c, px + 10, uy + 2, 18, 18, acc);
        text(c, user, px + 33, uy + 3, 0xFFFFFFFF);
        text(c, XYZ.NAME + " " + XYZ.VERSION, px + 33, uy + 13, 0xFF9AA0A6);

        // main area
        int mx0 = px + SIDEBAR + 10, mw = pw - SIDEBAR - RIGHT - 20, top = py + 30, bottom = py + ph - 8;
        String title = detail != null ? detail.name : !query.isEmpty() ? "Search" : category;
        text(c, title, mx0, py + 12, 0xFFFFFFFF);
        c.enableScissor(mx0 - 2, top, mx0 + mw + 2, bottom);
        if (detail != null) renderDetail(c, mx0, top, mw);
        else if (category.equals("Friends") && query.isEmpty()) renderFriends(c, mx0, top, mw);
        else renderModules(c, mx0, top, mw, bottom);
        c.disableScissor();

        renderAppearance(c, px + pw - RIGHT + 10, py + 12, RIGHT - 20);
        super.render(c, mx, my, delta);
    }

    private void sidebarItem(DrawContext c, String cat, int y) {
        boolean sel = detail == null && query.isEmpty() && category.equals(cat);
        if (sel) rrect(c, px + 6, y, SIDEBAR - 12, 16, alpha(Config.accentColor(), 0xAA));
        text(c, cat, px + 14, y + 4, sel ? 0xFFFFFFFF : 0xFFB6BCC2);
        hit(px + 6, y, SIDEBAR - 12, 16, b -> { Sounds.click(); category = cat; detail = null; scroll = 0; search.setText(""); query = ""; });
    }

    private void renderModules(DrawContext c, int x0, int top, int mw, int bottom) {
        List<Module> list = new ArrayList<>();
        if (!query.isEmpty()) { for (Module m : Modules.ALL) if (m.name.toLowerCase(Locale.ROOT).contains(query)) list.add(m); }
        else list = Modules.inCategory(category);
        if (list.isEmpty()) { text(c, "No modules here yet.", x0, top + 4, 0xFF8A9096); return; }
        int gap = 6, cw = (mw - gap) / 2, ch = 34;
        int rows = (list.size() + 1) / 2;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, rows * (ch + gap) - (bottom - top))));
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            int x = x0 + (i % 2) * (cw + gap), y = top + (i / 2) * (ch + gap) - (int) scroll;
            if (y + ch < top || y > bottom) continue;
            rrect(c, x, y, cw, ch, 0x33FFFFFF);
            rrect(c, x + 6, y + 8, 18, 18, 0x33000000);
            c.fill(x + 12, y + 14, x + 18, y + 20, Config.accentColor());
            int tx = x + 30;
            text(c, m.name, tx, y + 7, 0xFFFFFFFF);
            text(c, textRenderer.trimToWidth(m.description, cw - 66), tx, y + 19, 0xFF9AA0A6);
            float p = prog.merge(m, m.enabled ? 1f : 0f, (old, t) -> old);
            float t = m.enabled ? 1f : 0f;
            p = Config.animations ? p + (t - p) * ANIM_SPEED[Config.animMode] : t;
            if (Math.abs(t - p) < 0.01f) p = t;
            prog.put(m, p);
            toggle(c, x + cw - 30, y + 11, p);
            hit(x, y, cw, ch, b -> {
                if (b == 1) { Sounds.click(); detail = m; scroll = 0; }
                else { m.toggle(); if (m.enabled) Sounds.on(); else Sounds.off(); }
            });
        }
    }

    private void renderDetail(DrawContext c, int x0, int top, int mw) {
        rrect(c, x0, top, 50, 16, 0x33FFFFFF);
        text(c, "< Back", x0 + 8, top + 4, 0xFFFFFFFF);
        hit(x0, top, 50, 16, b -> { Sounds.click(); detail = null; });
        text(c, detail.description, x0, top + 24, 0xFF9AA0A6);
        int y = top + 40;
        if (detail.settings.isEmpty()) { text(c, "No settings.", x0, y, 0xFF8A9096); return; }
        for (Setting s : detail.settings) {
            rrect(c, x0, y, mw, 24, 0x33FFFFFF);
            text(c, s.name, x0 + 8, y + 8, 0xFFFFFFFF);
            if (s.isBool) {
                float p = anim(togProg, s, s.b);
                toggle(c, x0 + mw - 32, y + 6, p);
                hit(x0, y, mw, 24, b -> { s.b = !s.b; if (s.b) Sounds.on(); else Sounds.off(); });
            } else {
                int rx = x0 + mw - 8;
                rrect(c, rx - 16, y + 4, 16, 16, 0x44FFFFFF); text(c, "+", rx - 11, y + 8, 0xFFFFFFFF);
                hit(rx - 16, y + 4, 16, 16, b -> { Sounds.click(); s.nudge(1); });
                String v = s.display(); int vw = textRenderer.getWidth(v);
                text(c, v, rx - 22 - vw, y + 8, Config.accentColor() | 0xFF000000);
                int mxp = rx - 26 - vw - 16;
                rrect(c, mxp, y + 4, 16, 16, 0x44FFFFFF); text(c, "-", mxp + 6, y + 8, 0xFFFFFFFF);
                hit(mxp, y + 4, 16, 16, b -> { Sounds.click(); s.nudge(-1); });
            }
            y += 28;
        }
    }

    private void renderFriends(DrawContext c, int x0, int top, int mw) {
        var mc = MinecraftClient.getInstance();
        text(c, "Click a player to add/remove a friend", x0, top, 0xFF9AA0A6);
        int y = top + 14;
        if (mc.world == null) return;
        for (PlayerEntity p : mc.world.getPlayers()) {
            if (p == mc.player) continue;
            String n = p.getName().getString(); boolean f = Config.friends.contains(n);
            rrect(c, x0, y, mw, 22, 0x33FFFFFF);
            text(c, n, x0 + 8, y + 7, 0xFFFFFFFF);
            String tag = f ? "Friend" : "Add"; int tw = textRenderer.getWidth(tag) + 12;
            rrect(c, x0 + mw - tw - 6, y + 3, tw, 16, f ? Config.accentColor() : 0x44FFFFFF);
            text(c, tag, x0 + mw - tw, y + 7, 0xFFFFFFFF);
            hit(x0, y, mw, 22, b -> { Sounds.click(); if (f) Config.friends.remove(n); else Config.friends.add(n); });
            y += 26;
        }
        for (String n : new ArrayList<>(Config.friends)) {
            boolean online = mc.world.getPlayers().stream().anyMatch(p -> p.getName().getString().equals(n));
            if (online) continue;
            rrect(c, x0, y, mw, 22, 0x22FFFFFF);
            text(c, n + " (offline)", x0 + 8, y + 7, 0xFF8A9096);
            hit(x0, y, mw, 22, b -> { Sounds.click(); Config.friends.remove(n); });
            y += 26;
        }
    }

    private void renderAppearance(DrawContext c, int x, int y, int w) {
        text(c, "Appearance", x, y, 0xFFFFFFFF); y += 20;
        text(c, "ACCENT COLOR", x, y, 0xFF9AA0A6); y += 12;
        for (int i = 0; i < Config.ACCENTS.length; i++) {
            int cx = x + i * 19;
            if (i == Config.accent) rrect(c, cx - 2, y - 2, 18, 18, 0xFFFFFFFF);
            rrect(c, cx, y, 14, 14, Config.ACCENTS[i]);
            final int idx = i;
            hit(cx - 2, y - 2, 18, 18, b -> { Sounds.click(); Config.accent = idx; });
        }
        y += 28;
        text(c, "ANIMATIONS", x, y, 0xFF9AA0A6); y += 12;
        toggle(c, x, y, anim(togProg, "anim", Config.animations));
        text(c, "Enable", x + 30, y + 2, 0xFFFFFFFF);
        hit(x, y, 60, 12, b -> { Config.animations = !Config.animations; if (Config.animations) Sounds.on(); else Sounds.off(); });
        y += 18;
        int cw = (w - 4) / 3;
        for (int i = 0; i < 3; i++) { final int idx = i; chip(c, x + i * (cw + 2), y, cw, ANIM[i].substring(0, Math.min(6, ANIM[i].length())), Config.animMode == i, () -> Config.animMode = idx); }
        y += 28;
        text(c, "SOUND", x, y, 0xFF9AA0A6); y += 12;
        toggle(c, x, y, anim(togProg, "snd", Config.sounds));
        text(c, "Effects", x + 30, y + 2, 0xFFFFFFFF);
        hit(x, y, 60, 12, b -> { Config.sounds = !Config.sounds; if (Config.sounds) Sounds.on(); });
        y += 18;
        for (int i = 0; i < 3; i++) { final int idx = i; chip(c, x + i * (cw + 2), y, cw, Sounds.PACKS[i].substring(0, Math.min(6, Sounds.PACKS[i].length())), Config.soundPack == i, () -> Config.soundPack = idx); }
    }

    // ---------- input ----------
    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        double mx = click.x(), my = click.y(); int b = click.button();
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (mx >= h.x && mx < h.x + h.w && my >= h.y && my < h.y + h.h) { h.action.accept(b); return true; }
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hAmt, double vAmt) {
        scroll -= vAmt * 14; if (scroll < 0) scroll = 0; return true;
    }
}
