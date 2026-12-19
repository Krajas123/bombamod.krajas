package com.bombamod;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.LightmapTextureManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

/**
 * Rysuje napis "BOMBA <sekundy>" nad głową oznaczonego gracza.
 * To zwykły, lokalny tekst doklejony do świata (podobny do standardowego
 * nicku nad graczem) - widzi go wyłącznie osoba z tym modem.
 */
public final class BombaRenderer {

    private BombaRenderer() {
    }

    public static void register() {
        net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.AFTER_ENTITIES.register(BombaRenderer::onRender);
    }

    private static void onRender(WorldRenderContext context) {
        if (context.world() == null) {
            return;
        }
        for (BombaManager.Entry entry : BombaManager.getActive()) {
            int secondsLeft = entry.secondsLeft();
            if (secondsLeft <= 0) {
                // licznik dobiegł końca - przestajemy rysować napis,
                // ale gracz (jeśli hidden) pozostaje ukryty aż do /odbomba
                continue;
            }

            PlayerEntity player = findPlayer(context, entry.uuid);
            if (player == null) {
                continue;
            }

            String label = "BOMBA " + secondsLeft;
            drawLabel(context, player, label);
        }
    }

    private static PlayerEntity findPlayer(WorldRenderContext context, java.util.UUID uuid) {
        for (PlayerEntity p : context.world().getPlayers()) {
            if (p.getUuid().equals(uuid)) {
                return p;
            }
        }
        return null;
    }

    private static void drawLabel(WorldRenderContext context, PlayerEntity player, String label) {
        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider consumers = context.consumers();
        Camera camera = context.camera();
        if (matrices == null || consumers == null || camera == null) {
            return;
        }

        Vec3d camPos = camera.getPos();
        double x = player.getX() - camPos.x;
        double y = player.getY() + player.getHeight() + 0.65 - camPos.y;
        double z = player.getZ() - camPos.z;

        MinecraftClient client = MinecraftClient.getInstance();
        TextRenderer textRenderer = client.textRenderer;
        net.minecraft.text.Style style = net.minecraft.text.Style.EMPTY
                .withColor(net.minecraft.text.TextColor.fromRgb(BombaConfig.textColor))
                .withBold(BombaConfig.bold);
        Text text = Text.literal(label).setStyle(style);

        matrices.push();
        matrices.translate(x, y, z);
        matrices.multiply(camera.getRotation());
        matrices.scale(-0.025f, -0.025f, 0.025f);

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        float xOffset = -textRenderer.getWidth(text) / 2.0f;
        int background = (int) (0.4f * 255.0f) << 24;

        textRenderer.draw(
                text,
                xOffset,
                0,
                BombaConfig.textColor,
                false,
                matrix,
                consumers,
                TextRenderer.TextLayerType.SEE_THROUGH,
                background,
                LightmapTextureManager.MAX_LIGHT_COORDINATE
        );

        matrices.pop();
    }
}
