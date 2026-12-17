package com.mycat.mycat.client;

import com.mycat.mycat.client.gui.MasterControlScreen;
import net.minecraft.client.Minecraft;

/**
 * Safe client-only screen opener so common item classes never directly load Screen subclasses on dedicated servers.
 */
public final class ClientScreenOpener {
    private ClientScreenOpener() {}

    public static void openMasterControlScreen() {
        Minecraft.getInstance().setScreen(new MasterControlScreen());
    }
}
