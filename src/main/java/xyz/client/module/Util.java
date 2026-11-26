package xyz.client.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ArmorStandEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import xyz.client.Config;

public class Util {
    public static boolean isFriend(Entity e) {
        return e instanceof PlayerEntity p && Config.friends.contains(p.getName().getString());
    }

    public static LivingEntity nearest(MinecraftClient mc, double range, boolean playersOnly) {
        LivingEntity best = null; double bd = range * range;
        for (Entity e : mc.world.getEntities()) {
            if (!(e instanceof LivingEntity le) || e == mc.player || !le.isAlive() || e instanceof ArmorStandEntity) continue;
            if (playersOnly && !(e instanceof PlayerEntity)) continue;
            if (isFriend(e)) continue;
            double d = mc.player.squaredDistanceTo(e);
            if (d <= bd) { bd = d; best = le; }
        }
        return best;
    }

    public static int findHotbar(MinecraftClient mc, Item... items) {
        for (int i = 0; i < 9; i++) {
            var st = mc.player.getInventory().getStack(i);
            for (Item it : items) if (st.isOf(it)) return i;
        }
        return -1;
    }

    /** Places `item` at pos against any adjacent solid block. Returns true if a placement was sent. */
    public static boolean place(MinecraftClient mc, BlockPos pos, Item item) {
        int slot = findHotbar(mc, item);
        if (slot < 0 || !mc.world.getBlockState(pos).isReplaceable()) return false;
        for (Direction d : Direction.values()) {
            BlockPos n = pos.offset(d);
            if (mc.world.getBlockState(n).isReplaceable()) continue;
            Direction face = d.getOpposite();
            Vec3d hitPos = Vec3d.ofCenter(n).add(face.getOffsetX() * 0.5, face.getOffsetY() * 0.5, face.getOffsetZ() * 0.5);
            int prev = mc.player.getInventory().getSelectedSlot();
            mc.player.getInventory().setSelectedSlot(slot);
            mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, new BlockHitResult(hitPos, face, n, false));
            mc.player.swingHand(Hand.MAIN_HAND);
            mc.player.getInventory().setSelectedSlot(prev);
            return true;
        }
        return false;
    }
}
