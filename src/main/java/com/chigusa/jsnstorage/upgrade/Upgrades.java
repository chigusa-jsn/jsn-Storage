package com.chigusa.jsnstorage.upgrade;

import com.chigusa.jsnstorage.storage.StorageInv;
import net.minecraft.world.item.ItemStack;

/** 入っているアップグレードを調べる */
public final class Upgrades {
    public static ItemStack find(StorageInv inv, UpgradeType t) {
        for (int i = 0; i < inv.tier.upgrades && i < inv.upgrades.getSlots(); i++) {
            ItemStack s = inv.upgrades.getStackInSlot(i);
            if (s.getItem() instanceof UpgradeItem u && u.type == t) return s;
        }
        return ItemStack.EMPTY;
    }

    /** 容量アップ：銅2倍・金4倍・ダイヤ8倍 */
    public static int stackMultiplier(StorageInv inv) {
        // いくつも付けたら倍率を足し算（ダイヤ2つで16倍）
        int sum = 0;
        for (int i = 0; i < inv.upgrades.getSlots(); i++) {
            ItemStack s = inv.upgrades.getStackInSlot(i);
            if (s.getItem() instanceof UpgradeItem u && u.type == UpgradeType.STACK) sum += UpgradeType.stackFactor(u.rank);
        }
        return Math.max(1, sum);
    }

    /** アップグレードの枠 skip をはずしたときの倍率 */
    public static int stackMultiplierWithout(StorageInv inv, int skip) {
        int sum = 0;
        for (int i = 0; i < inv.upgrades.getSlots(); i++) {
            if (i == skip) continue;
            ItemStack s = inv.upgrades.getStackInSlot(i);
            if (s.getItem() instanceof UpgradeItem u && u.type == UpgradeType.STACK) sum += UpgradeType.stackFactor(u.rank);
        }
        return Math.max(1, sum);
    }

    /** 容量アップをはずしても、中身があふれないか（あふれるならはずせない） */
    public static boolean canRemoveStack(StorageInv inv, int slot) {
        ItemStack up = inv.upgrades.getStackInSlot(slot);
        if (!(up.getItem() instanceof UpgradeItem u) || u.type != UpgradeType.STACK) return true;
        int mult = stackMultiplierWithout(inv, slot);
        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (!s.isEmpty() && s.getCount() > Math.min(64 * mult, s.getMaxStackSize() * mult)) return false;
        }
        return true;
    }

    /** 容量アップを別のもの（replacement）と入れかえても、中身があふれないか（上位への入れかえならOK） */
    public static boolean canReplaceStack(StorageInv inv, int slot, ItemStack replacement) {
        ItemStack up = inv.upgrades.getStackInSlot(slot);
        if (!(up.getItem() instanceof UpgradeItem u) || u.type != UpgradeType.STACK) return true;
        int others = 0;
        for (int i = 0; i < inv.upgrades.getSlots(); i++) {
            if (i == slot) continue;
            if (inv.upgrades.getStackInSlot(i).getItem() instanceof UpgradeItem o && o.type == UpgradeType.STACK) others += UpgradeType.stackFactor(o.rank);
        }
        if (replacement.getItem() instanceof UpgradeItem r && r.type == UpgradeType.STACK) others += UpgradeType.stackFactor(r.rank);
        int mult = Math.max(1, others);
        for (int i = 0; i < inv.getSlots(); i++) {
            ItemStack s = inv.getStackInSlot(i);
            if (!s.isEmpty() && s.getCount() > Math.min(64 * mult, s.getMaxStackSize() * mult)) return false;
        }
        return true;
    }

    private Upgrades() {}
}
