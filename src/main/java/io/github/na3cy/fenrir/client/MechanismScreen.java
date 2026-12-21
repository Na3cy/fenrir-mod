package io.github.na3cy.fenrir.client;

import io.github.na3cy.fenrir.stats.Progression;
import io.github.na3cy.fenrir.stats.ProgressionSystem;
import io.github.na3cy.fenrir.stats.Stat;
import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** A read-only view of synced player data with requests to spend points on the server. */
final class MechanismScreen extends Screen {
    private static final int PANEL_WIDTH = 210;
    private static final int PANEL_HEIGHT = 190;
    private final Map<Stat, Button> buttons = new EnumMap<>(Stat.class);

    MechanismScreen() {
        super(Component.translatable("screen.fenrir.mechanism"));
    }

    @Override
    protected void init() {
        buttons.clear();
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        int row = 0;
        for (Stat stat : Stat.values()) {
            Button button = Button.builder(Component.literal("+"), ignored -> {
                if (minecraft != null && minecraft.getConnection() != null) {
                    minecraft.getConnection().sendCommand("fenrir allocate " + stat.name().toLowerCase(Locale.ROOT));
                }
            }).bounds(left + 15, top + 50 + row * 24, PANEL_WIDTH - 30, 20).build();
            buttons.put(stat, addRenderableWidget(button));
            row++;
        }
        refresh();
    }

    @Override
    public void tick() {
        refresh();
    }

    private Progression current() {
        return minecraft == null || minecraft.player == null ? Progression.START : ProgressionSystem.current(minecraft.player);
    }

    private void refresh() {
        Progression state = current();
        for (Stat stat : Stat.values()) {
            Button button = buttons.get(stat);
            String key = "stat.fenrir." + stat.name().toLowerCase(Locale.ROOT);
            button.setMessage(Component.translatable(key, state.value(stat)));
            button.active = state.points() > 0;
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        int left = (width - PANEL_WIDTH) / 2;
        int top = (height - PANEL_HEIGHT) / 2;
        graphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xED152126);
        graphics.fill(left, top, left + PANEL_WIDTH, top + 2, 0xFF76BFB1);
        graphics.drawCenteredString(font, title, width / 2, top + 12, 0xFFDBF5F0);
        Progression state = current();
        graphics.drawCenteredString(font, Component.translatable("screen.fenrir.level", state.level(), state.xp()), width / 2, top + 27, 0xFFFFFFFF);
        graphics.drawCenteredString(font, Component.translatable("screen.fenrir.points", state.points()), width / 2, top + 38, 0xFF76BFB1);
        super.render(graphics, mouseX, mouseY, delta);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
