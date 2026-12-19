package com.bombamod;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.UUID;

public class BombaModClient implements ClientModInitializer {

    private static KeyBinding openConfigKey;

    @Override
    public void onInitializeClient() {
        BombaConfig.load();

        openConfigKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.bombamod.open_config",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_B,
                "category.bombamod"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            BombaManager.tick();
            while (openConfigKey.wasPressed()) {
                if (client.currentScreen == null) {
                    client.setScreen(new BombaConfigScreen());
                }
            }
        });

        BombaRenderer.register();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {

            dispatcher.register(ClientCommandManager.literal("bomba")
                    .then(ClientCommandManager.argument("nick", StringArgumentType.word())
                            .executes(ctx -> runBomba(ctx.getSource(),
                                    StringArgumentType.getString(ctx, "nick"),
                                    BombaManager.DEFAULT_HIDE_AFTER_SECONDS))
                            .then(ClientCommandManager.argument("sekund_do_ukrycia", IntegerArgumentType.integer(1, 60))
                                    .executes(ctx -> runBomba(ctx.getSource(),
                                            StringArgumentType.getString(ctx, "nick"),
                                            IntegerArgumentType.getInteger(ctx, "sekund_do_ukrycia"))))));

            dispatcher.register(ClientCommandManager.literal("odbomba")
                    .then(ClientCommandManager.argument("nick", StringArgumentType.word())
                            .executes(ctx -> runOdbomba(ctx.getSource(),
                                    StringArgumentType.getString(ctx, "nick")))));
        });
    }

    private int runBomba(FabricClientCommandSource source, String nick, int hideAfterSeconds) {
        PlayerEntity target = findPlayerByName(nick);
        if (target == null) {
            source.sendError(Text.literal("Nie widzę gracza o nicku '" + nick + "' w zasięgu renderowania."));
            return 0;
        }

        BombaManager.start(target.getUuid(), target.getGameProfile().getName(), hideAfterSeconds);
        source.sendFeedback(Text.literal(
                "Oznaczono " + target.getGameProfile().getName()
                        + " - licznik 60s (tylko u Ciebie), zniknie dla Ciebie po "
                        + hideAfterSeconds + "s."));
        return 1;
    }

    private int runOdbomba(FabricClientCommandSource source, String nick) {
        PlayerEntity target = findPlayerByName(nick);
        UUID uuid = target != null ? target.getUuid() : findUuidByStoredName(nick);

        if (uuid == null || !BombaManager.cancel(uuid)) {
            source.sendError(Text.literal("Gracz '" + nick + "' nie jest aktualnie oznaczony."));
            return 0;
        }

        source.sendFeedback(Text.literal("Przywrócono widoczność graczowi " + nick + "."));
        return 1;
    }

    private static PlayerEntity findPlayerByName(String nick) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null) {
            return null;
        }
        for (PlayerEntity p : client.world.getPlayers()) {
            if (p.getGameProfile().getName().equalsIgnoreCase(nick)) {
                return p;
            }
        }
        return null;
    }

    /** Pozwala użyć /odbomba nawet gdy gracz akurat wyszedł z zasięgu renderowania. */
    private static UUID findUuidByStoredName(String nick) {
        for (BombaManager.Entry e : BombaManager.getActive()) {
            if (e.name.equalsIgnoreCase(nick)) {
                return e.uuid;
            }
        }
        return null;
    }
}
