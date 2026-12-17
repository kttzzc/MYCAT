package com.mycat.mycat.client.gui;

import com.mycat.mycat.data.CatgirlData;
import com.mycat.mycat.data.ModAttachments;
import com.mycat.mycat.network.MasterActionPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Master Control Screen: opened via the Master Bell or keybind (default 'K').
 * Lists all online catgirls owned by the local player and lets the master freeze, summon, teleport, headpat, or release them.
 */
public class MasterControlScreen extends Screen {
    private final List<Player> ownedCatgirls = new ArrayList<>();
    private int selectedIndex = 0;

    public MasterControlScreen() {
        super(Component.translatable("screen.mycat.master_control.title"));
    }

    @Override
    protected void init() {
        super.init();
        refreshOwnedCatgirls();
        rebuildWidgets();
    }

    private void refreshOwnedCatgirls() {
        ownedCatgirls.clear();
        Minecraft mc = Minecraft.getInstance();
        ClientLevel level = mc.level;
        Player self = mc.player;
        if (level == null || self == null) {
            return;
        }
        UUID selfId = self.getUUID();
        for (Player player : level.players()) {
            if (player.getUUID().equals(selfId)) {
                continue;
            }
            CatgirlData data = player.getData(ModAttachments.CATGIRL_DATA);
            if (data.catgirl() && data.isMaster(selfId)) {
                ownedCatgirls.add(player);
            }
        }
        if (selectedIndex >= ownedCatgirls.size()) {
            selectedIndex = Math.max(0, ownedCatgirls.size() - 1);
        }
    }

    @Override
    protected void rebuildWidgets() {
        this.clearWidgets();

        int centerX = this.width / 2;
        int topY = Math.max(40, this.height / 2 - 80);

        if (ownedCatgirls.isEmpty()) {
            this.addRenderableWidget(Button.builder(
                    Component.translatable("screen.mycat.close"),
                    btn -> this.onClose()
            ).bounds(centerX - 60, topY + 60, 120, 20).build());
            return;
        }

        // Selector row if multiple catgirls
        Player selected = ownedCatgirls.get(selectedIndex);
        CatgirlData data = selected.getData(ModAttachments.CATGIRL_DATA);

        this.addRenderableWidget(Button.builder(
                Component.literal("<"),
                btn -> {
                    selectedIndex = (selectedIndex - 1 + ownedCatgirls.size()) % ownedCatgirls.size();
                    rebuildWidgets();
                }
        ).bounds(centerX - 110, topY + 18, 20, 20).build());

        this.addRenderableWidget(Button.builder(
                Component.literal(">"),
                btn -> {
                    selectedIndex = (selectedIndex + 1) % ownedCatgirls.size();
                    rebuildWidgets();
                }
        ).bounds(centerX + 90, topY + 18, 20, 20).build());

        int btnWidth = 105;
        int leftX = centerX - btnWidth - 5;
        int rightX = centerX + 5;
        int row1Y = topY + 52;
        int row2Y = topY + 78;
        int row3Y = topY + 104;

        // Freeze / Unfreeze
        Component freezeLabel = Component.translatable(
                data.frozen() ? "screen.mycat.btn.unfreeze" : "screen.mycat.btn.freeze"
        );
        this.addRenderableWidget(Button.builder(freezeLabel, btn -> {
            sendAction(selected.getUUID(), MasterActionPayload.ACTION_TOGGLE_FREEZE);
            this.onClose();
        }).bounds(leftX, row1Y, btnWidth, 20).build());

        // Headpat (with animation)
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.mycat.btn.headpat"),
                btn -> {
                    sendAction(selected.getUUID(), MasterActionPayload.ACTION_HEADPAT);
                    this.onClose();
                }
        ).bounds(rightX, row1Y, btnWidth, 20).build());

        // Summon catgirl to master
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.mycat.btn.summon"),
                btn -> {
                    sendAction(selected.getUUID(), MasterActionPayload.ACTION_SUMMON_CAT);
                    this.onClose();
                }
        ).bounds(leftX, row2Y, btnWidth, 20).build());

        // Teleport master to catgirl
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.mycat.btn.tp_to_cat"),
                btn -> {
                    sendAction(selected.getUUID(), MasterActionPayload.ACTION_TP_TO_CAT);
                    this.onClose();
                }
        ).bounds(rightX, row2Y, btnWidth, 20).build());

        // Release / Unbind
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.mycat.btn.unbind"),
                btn -> {
                    sendAction(selected.getUUID(), MasterActionPayload.ACTION_UNBIND);
                    this.onClose();
                }
        ).bounds(leftX, row3Y, btnWidth, 20).build());

        // Close
        this.addRenderableWidget(Button.builder(
                Component.translatable("screen.mycat.close"),
                btn -> this.onClose()
        ).bounds(rightX, row3Y, btnWidth, 20).build());
    }

    private void sendAction(UUID targetUuid, int actionId) {
        ClientPacketDistributor.sendToServer(new MasterActionPayload(targetUuid, actionId));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int centerX = this.width / 2;
        int topY = Math.max(40, this.height / 2 - 80);

        graphics.drawCenteredString(this.font, this.title, centerX, topY - 4, 0xFFFFB6C1);

        if (ownedCatgirls.isEmpty()) {
            graphics.drawCenteredString(
                    this.font,
                    Component.translatable("screen.mycat.no_catgirls"),
                    centerX,
                    topY + 28,
                    0xFFCCCCCC
            );
        } else {
            Player selected = ownedCatgirls.get(selectedIndex);
            CatgirlData data = selected.getData(ModAttachments.CATGIRL_DATA);
            Component statusTag = Component.translatable(
                    data.frozen() ? "message.mycat.status_frozen" : "message.mycat.status_free"
            );
            Component label = Component.literal(selected.getScoreboardName() + " [")
                    .append(statusTag)
                    .append("]");
            graphics.drawCenteredString(this.font, label, centerX, topY + 24, 0xFFFFFFFF);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
