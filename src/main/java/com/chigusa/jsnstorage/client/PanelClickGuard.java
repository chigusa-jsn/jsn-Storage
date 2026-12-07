package com.chigusa.jsnstorage.client;

import com.chigusa.jsnstorage.JsnStorage;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

/**
 * アップグレードの設定パネルは画面の右（JEI のアイテム一覧のあたり）に出るので、
 * パネルの上のクリックが後ろの JEI に先に取られないよう、いちばん先に受け取って止める。
 */
@EventBusSubscriber(modid = JsnStorage.MODID, value = Dist.CLIENT)
public final class PanelClickGuard {
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPress(ScreenEvent.MouseButtonPressed.Pre e) {
        if (e.getScreen() instanceof StorageScreen s && s.inPanel(e.getMouseX(), e.getMouseY())) {
            s.mouseClicked(e.getMouseX(), e.getMouseY(), e.getButton());
            e.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onRelease(ScreenEvent.MouseButtonReleased.Pre e) {
        if (e.getScreen() instanceof StorageScreen s && s.inPanel(e.getMouseX(), e.getMouseY())) e.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onScroll(ScreenEvent.MouseScrolled.Pre e) {
        if (e.getScreen() instanceof StorageScreen s && s.inPanel(e.getMouseX(), e.getMouseY())) e.setCanceled(true);
    }

    private PanelClickGuard() {}
}
