package com.chigusa.jsnstorage;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * 持ち物に、ふつうの上限（64 こなど）を超えた山があったら分ける。
 * 99 こを超えた山はマイクラが保存できず、持ち物や墓が消える原因になるため。
 */
@EventBusSubscriber(modid = JsnStorage.MODID)
public final class OversizeGuard {
    private OversizeGuard() {}

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || p.tickCount % 20 != 7) return;
        Inventory inv = p.getInventory();
        fix(p, p.containerMenu.getCarried());
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty() || s.getCount() <= s.getMaxStackSize()) continue;
            ItemStack extra = s.split(s.getCount() - s.getMaxStackSize());
            inv.setChanged();
            give(p, extra);
        }
    }

    private static void fix(ServerPlayer p, ItemStack carried) {
        if (carried.isEmpty() || carried.getCount() <= carried.getMaxStackSize()) return;
        give(p, carried.split(carried.getCount() - carried.getMaxStackSize()));
    }

    /** あまりを持ち物の空きへ。入らなければ足元に落とす */
    private static void give(ServerPlayer p, ItemStack extra) {
        while (!extra.isEmpty()) {
            ItemStack part = extra.split(Math.max(1, extra.getMaxStackSize()));
            if (!p.getInventory().add(part) || !part.isEmpty()) p.drop(part, false);
        }
    }
}
