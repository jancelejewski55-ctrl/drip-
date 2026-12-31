package pl.stal;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.block.*;
import net.minecraft.block.enums.BlockHalf;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.*;
import org.lwjgl.glfw.GLFW;

public class Mod implements ClientModInitializer {
    static boolean running;
    private static BlockPos target;
    private static int step, wait;

    private static KeyBinding key(String name, int code) {
        return KeyBindingHelper.registerKeyBinding(
            new KeyBinding(name, InputUtil.Type.KEYSYM, code, "Auto Stalaktyty"));
    }

    @Override
    public void onInitializeClient() {
        Config.load();
        KeyBinding start = key("Start", GLFW.GLFW_KEY_J);
        KeyBinding stop = key("Stop", GLFW.GLFW_KEY_K);
        KeyBinding menu = key("Menu", GLFW.GLFW_KEY_O);
        ClientTickEvents.END_CLIENT_TICK.register(mc -> {
            while (start.wasPressed()) start(mc);
            while (stop.wasPressed()) stop(mc, "Zatrzymano");
            while (menu.wasPressed()) mc.setScreen(new Menu());
            tick(mc);
        });
    }

    static void start(MinecraftClient mc) {
        if (mc.player == null) return;
        if (!(mc.crosshairTarget instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK
                || !usable(mc.world.getBlockState(hit.getBlockPos()))) {
            msg(mc, "Celuj w drewnianą (lub miedzianą) klapę w dolnej połowie bloku");
            return;
        }
        target = hit.getBlockPos().toImmutable();
        running = true;
        step = 0;
        wait = 0;
        msg(mc, "Start");
    }

    static void stop(MinecraftClient mc, String why) {
        if (!running) return;
        running = false;
        mc.options.sneakKey.setPressed(false);
        msg(mc, why);
    }

    private static void msg(MinecraftClient mc, String s) {
        if (mc.player != null) mc.player.sendMessage(Text.literal(s), true);
    }

    private static boolean usable(BlockState s) {
        return s.getBlock() instanceof TrapdoorBlock && !s.isOf(Blocks.IRON_TRAPDOOR)
            && s.get(TrapdoorBlock.HALF) == BlockHalf.BOTTOM;
    }

    private static void tick(MinecraftClient mc) {
        if (!running) return;
        if (mc.player == null || mc.world == null) { running = false; return; }
        if (mc.currentScreen != null) {
            mc.options.sneakKey.setPressed(false);
            step = 0;
            return;
        }
        if (wait-- > 0) return;
        BlockState state = mc.world.getBlockState(target);
        if (!usable(state)) { stop(mc, "Brak klapy"); return; }
        if (mc.player.getEyePos().distanceTo(Vec3d.ofCenter(target)) > 4.5) { stop(mc, "Za daleko"); return; }
        boolean open = state.get(TrapdoorBlock.OPEN);
        BlockState below = mc.world.getBlockState(target.down());

        switch (step) {
            case 0 -> { // przygotowanie
                if (open) { use(mc); wait = Config.close; return; }
                if (below.isOf(Blocks.POINTED_DRIPSTONE)) { step = 2; return; }
                if (!below.isAir()) return;
                int slot = -1;
                for (int i = 0; i < 9; i++)
                    if (mc.player.getInventory().getStack(i).isOf(Items.POINTED_DRIPSTONE)) { slot = i; break; }
                if (slot < 0) { stop(mc, "Brak nacieków na pasku"); return; }
                mc.player.getInventory().selectedSlot = slot;
                mc.options.sneakKey.setPressed(true); // inaczej klik otworzy klapę
                wait = Config.place;
                step = 1;
            }
            case 1 -> { // stawianie
                use(mc);
                mc.options.sneakKey.setPressed(false);
                wait = Config.open;
                step = 2;
            }
            case 2 -> { // otwarcie
                if (!open) use(mc);
                wait = Config.close;
                step = 0;
            }
        }
    }

    private static void use(MinecraftClient mc) {
        Vec3d point = Vec3d.ofCenter(target).add(0, -0.5, 0);
        BlockHitResult hit = new BlockHitResult(point, Direction.DOWN, target, false);
        mc.interactionManager.interactBlock(mc.player, Hand.MAIN_HAND, hit);
        mc.player.swingHand(Hand.MAIN_HAND);
    }
}
