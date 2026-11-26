package xyz.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;

public class Combat {

    public static class Aura extends Module {
        final Setting range = num("Range", 4.2, 1, 6, 0.1);
        final Setting playersOnly = bool("Players only", false);
        public Aura() { super("Aura", "Automatically attacks valid nearby targets", "Combat"); }
        @Override public void onTick(MinecraftClient mc) {
            if (mc.player.getAttackCooldownProgress(0.5f) < 0.95f) return;
            LivingEntity t = Util.nearest(mc, range.d, playersOnly.b);
            if (t == null) return;
            mc.interactionManager.attackEntity(mc.player, t); // Criticals / NoFriendDamage hook in via mixin
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    public static class AutoGApple extends Module {
        final Setting health = num("Health", 10, 1, 19, 1);
        boolean eating; int prevSlot = -1;
        public AutoGApple() { super("Auto GApple", "Uses golden apples when needed", "Combat"); }
        @Override public void onTick(MinecraftClient mc) {
            boolean need = mc.player.getHealth() <= health.d;
            if (need) {
                int slot = Util.findHotbar(mc, Items.ENCHANTED_GOLDEN_APPLE, Items.GOLDEN_APPLE);
                if (slot < 0) return;
                if (!eating) { prevSlot = mc.player.getInventory().getSelectedSlot(); eating = true; }
                mc.player.getInventory().setSelectedSlot(slot);
                mc.options.useKey.setPressed(true);
            } else stop(mc);
        }
        void stop(MinecraftClient mc) {
            if (!eating) return;
            mc.options.useKey.setPressed(false);
            if (prevSlot >= 0) mc.player.getInventory().setSelectedSlot(prevSlot);
            eating = false; prevSlot = -1;
        }
        @Override public void onDisable() { MinecraftClient mc = MinecraftClient.getInstance(); if (mc.player != null) stop(mc); }
    }

    public static class AutoTrap extends Module {
        final Setting range = num("Range", 5, 2, 6, 0.5);
        final Setting perTick = num("Blocks per tick", 2, 1, 6, 1);
        public AutoTrap() { super("AutoTrap", "Places blocks to trap enemies", "Combat"); }
        @Override public void onTick(MinecraftClient mc) {
            LivingEntity t = Util.nearest(mc, range.d, true);
            if (t == null) return;
            BlockPos base = t.getBlockPos(); int placed = 0;
            for (int dy = 0; dy <= 2 && placed < perTick.d; dy++) {
                if (dy == 2) { if (Util.place(mc, base.up(2), Items.OBSIDIAN)) placed++; continue; }
                for (Direction d : Direction.Type.HORIZONTAL) {
                    if (placed >= perTick.d) break;
                    if (Util.place(mc, base.up(dy).offset(d), Items.OBSIDIAN)) placed++;
                }
            }
        }
    }

    public static class AutoWeb extends Module {
        final Setting range = num("Range", 5, 2, 6, 0.5);
        public AutoWeb() { super("AutoWeb", "Places cobwebs on enemies", "Combat"); }
        @Override public void onTick(MinecraftClient mc) {
            LivingEntity t = Util.nearest(mc, range.d, true);
            if (t == null) return;
            if (!Util.place(mc, t.getBlockPos(), Items.COBWEB)) Util.place(mc, t.getBlockPos().up(), Items.COBWEB);
        }
    }

    public static class SelfWeb extends Module {
        public SelfWeb() { super("SelfWeb", "Places a cobweb at your own feet", "Combat"); }
        @Override public void onTick(MinecraftClient mc) { Util.place(mc, mc.player.getBlockPos(), Items.COBWEB); }
    }

    public static class Criticals extends Module {
        public Criticals() { super("Criticals", "Forces critical hit conditions", "Combat"); }
        /** Called from ClientPlayerInteractionManagerMixin before each attack. */
        public static void apply(MinecraftClient mc) {
            if (!Modules.on(Criticals.class) || mc.player == null) return;
            PlayerEntity p = mc.player;
            if (!p.isOnGround() || p.isTouchingWater() || p.isClimbing()) return;
            double x = p.getX(), y = p.getY(), z = p.getZ();
            mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y + 0.0625, z, false, p.horizontalCollision));
            mc.getNetworkHandler().sendPacket(new PlayerMoveC2SPacket.PositionAndOnGround(x, y, z, false, p.horizontalCollision));
        }
    }

    public static class HitBox extends Module {
        public static final Setting expand = Setting.num("Expand", 0.3, 0.0, 1.0, 0.05);
        public HitBox() { super("HitBox", "Expands target hitboxes for easier hits", "Combat"); settings.add(expand); }
    }

    public static class NoFriendDamage extends Module {
        public NoFriendDamage() { super("No Friend Damage", "Manages friend related behavior", "Combat"); }
    }

    public static class NoVelocity extends Module {
        public NoVelocity() { super("NoVelocity", "Reduces or changes incoming knockback", "Combat"); }
    }

    public static class Nuker extends Module {
        final Setting radius = num("Radius", 4, 1, 6, 1);
        public Nuker() { super("Nuker", "Combat helper for fights and targeting", "Combat"); }
        @Override public void onTick(MinecraftClient mc) {
            int r = (int) radius.d; BlockPos o = mc.player.getBlockPos(); BlockPos best = null; double bd = Double.MAX_VALUE;
            Vec3d eye = mc.player.getEyePos();
            for (int x = -r; x <= r; x++) for (int y = -r; y <= r; y++) for (int z = -r; z <= r; z++) {
                BlockPos p = o.add(x, y, z); var st = mc.world.getBlockState(p);
                if (st.isAir() || !st.getFluidState().isEmpty() || st.getHardness(mc.world, p) < 0) continue;
                double d = Vec3d.ofCenter(p).squaredDistanceTo(eye);
                if (d < bd && d <= r * r) { bd = d; best = p; }
            }
            if (best == null) return;
            mc.interactionManager.updateBlockBreakingProgress(best, Direction.UP);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }
}
