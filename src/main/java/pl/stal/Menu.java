package pl.stal;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.*;
import net.minecraft.text.Text;
import java.util.function.IntConsumer;

class Menu extends Screen {
    Menu() { super(Text.literal("Auto Stalaktyty")); }

    @Override
    protected void init() {
        int x = width / 2 - 100, y = height / 2 - 60;
        slider(x, y, "Przed postawieniem", Config.place, v -> Config.place = v);
        slider(x, y + 24, "Przed otwarciem", Config.open, v -> Config.open = v);
        slider(x, y + 48, "Przed zamknięciem", Config.close, v -> Config.close = v);
        addDrawableChild(ButtonWidget.builder(Text.literal("Gotowe"), b -> close())
            .dimensions(x, y + 80, 200, 20).build());
    }

    private void slider(int x, int y, String name, int start, IntConsumer set) {
        addDrawableChild(new SliderWidget(x, y, 200, 20, Text.empty(), (start - 2) / 38.0) {
            { updateMessage(); }
            private int ticks() { return 2 + (int) Math.round(value * 38); }
            @Override protected void updateMessage() { setMessage(Text.literal(name + ": " + ticks() + " t")); }
            @Override protected void applyValue() { set.accept(ticks()); }
        });
    }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        super.render(ctx, mx, my, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 80, 0xFFFFFF);
    }

    @Override public void close() { Config.save(); super.close(); }
    @Override public boolean shouldPause() { return false; }
}
