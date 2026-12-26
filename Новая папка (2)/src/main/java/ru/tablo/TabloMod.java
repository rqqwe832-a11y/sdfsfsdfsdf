package ru.tablo;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommands.literal;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.network.chat.Component;

public class TabloMod implements ClientModInitializer {
    public static Config config = new Config();
    /** true только пока игра рисует боковое табло. */
    public static boolean rendering = false;

    @Override
    public void onInitializeClient() {
        config = Config.load();

        KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.tablo.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_0, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.hasAltDown()) client.gui.setScreen(new TabloScreen());
            }
        });

        HudElementRegistry.replaceElement(VanillaHudElements.SCOREBOARD, vanilla -> (graphics, delta) -> {
            if (!config.visible) return;

            // Точка опоры — правый край, середина экрана
            float ax = graphics.guiWidth();
            float ay = graphics.guiHeight() / 2f;
            float scale = config.size / 100f;

            graphics.pose().pushMatrix();
            graphics.pose().translate(ax + config.x, ay + config.y);
            graphics.pose().scale(scale);
            graphics.pose().translate(-ax, -ay);
            rendering = true;
            try {
                vanilla.extractRenderState(graphics, delta);
            } finally {
                rendering = false;
                graphics.pose().popMatrix();
            }
        });

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) -> dispatcher.register(
            literal("tablo")
                .executes(c -> report(c.getSource()))
                .then(literal("size").then(argument("percent", IntegerArgumentType.integer(30, 200)).executes(c -> {
                    config.size = IntegerArgumentType.getInteger(c, "percent");
                    return apply(c.getSource());
                })))
                .then(literal("bg").then(argument("percent", IntegerArgumentType.integer(0, 100)).executes(c -> {
                    config.background = IntegerArgumentType.getInteger(c, "percent");
                    return apply(c.getSource());
                })))
                .then(literal("move").then(argument("x", IntegerArgumentType.integer())
                    .then(argument("y", IntegerArgumentType.integer()).executes(c -> {
                        config.x = IntegerArgumentType.getInteger(c, "x");
                        config.y = IntegerArgumentType.getInteger(c, "y");
                        return apply(c.getSource());
                    }))))
                .then(literal("numbers").then(argument("on", BoolArgumentType.bool()).executes(c -> {
                    config.numbers = BoolArgumentType.getBool(c, "on");
                    return apply(c.getSource());
                })))
                .then(literal("show").then(argument("on", BoolArgumentType.bool()).executes(c -> {
                    config.visible = BoolArgumentType.getBool(c, "on");
                    return apply(c.getSource());
                })))
                .then(literal("reset").executes(c -> {
                    config = new Config();
                    return apply(c.getSource());
                }))
        ));
    }

    private static int apply(FabricClientCommandSource source) {
        config.save();
        return report(source);
    }

    private static int report(FabricClientCommandSource source) {
        source.sendFeedback(Component.literal("Табло: размер " + config.size + "%, фон " + config.background
            + "%, сдвиг " + config.x + " " + config.y + ", цифры " + (config.numbers ? "вкл" : "выкл")
            + ", показ " + (config.visible ? "вкл" : "выкл")));
        return 1;
    }
}
