package com.chigusa.jsnstorage.upgrade;

import com.chigusa.jsnstorage.JsnStorage;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * アップグレードを上のランクにしたとき（銅→金など）、ためていた経験値・マナ・スタミナや、登録した物を引き継ぐ。
 * 前はレシピで新しく作られるだけだったので、ためていた分が消えていた。
 */
@EventBusSubscriber(modid = JsnStorage.MODID)
public final class UpgradeCraftKeep {
    @SubscribeEvent
    static void crafted(PlayerEvent.ItemCraftedEvent e) {
        ItemStack out = e.getCrafting();
        if (!(out.getItem() instanceof UpgradeItem uo)) return;
        var inv = e.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack in = inv.getItem(i);
            if (in.getItem() instanceof UpgradeItem ui && ui.type == uo.type && in.has(DataComponents.CUSTOM_DATA)) {
                CustomData d = in.get(DataComponents.CUSTOM_DATA);
                out.set(DataComponents.CUSTOM_DATA, d);
                // 新しいランクの上限をこえないように
                double cap = uo.type.capacity(uo.rank);
                if (cap > 0 && UpgradeData.stored(out) > cap) UpgradeData.setStored(out, cap);
                return;
            }
        }
    }

    private UpgradeCraftKeep() {}
}
