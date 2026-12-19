package com.bombamod.mixin;

import com.bombamod.BombaManager;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Przechwytuje punkt wejścia renderowania pojedynczej encji (gracza) i,
 * jeśli dany gracz jest lokalnie "ukryty" przez BombaManager, po prostu
 * anuluje jego rysowanie w TWOIM kliencie. Serwer i inni gracze nic o tym
 * nie wiedzą - to czysto kosmetyczna zmiana po Twojej stronie.
 *
 * UWAGA: dokładna sygnatura render(...) w EntityRenderDispatcher potrafi się
 * nieznacznie różnić między buildami mapowań Yarn. Jeśli projekt się nie
 * skompiluje, sprawdź w swoim środowisku (np. w dekompilowanym źródle albo
 * przez Linkie) aktualną sygnaturę metody "render" przyjmującej samą encję
 * (Entity) + pozycję + MatrixStack + VertexConsumerProvider + int light,
 * i popraw deskryptor metody poniżej.
 */
@Mixin(EntityRenderDispatcher.class)
public abstract class EntityRenderDispatcherMixin {

    @Inject(
            method = "render(Lnet/minecraft/entity/Entity;DDDFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private <E extends Entity> void bombamod$cancelHiddenPlayerRender(
            E entity, double x, double y, double z, float tickDelta,
            MatrixStack matrices, VertexConsumerProvider vertexConsumers, int light,
            CallbackInfo ci) {

        if (entity instanceof PlayerEntity && BombaManager.isHidden(entity.getUuid())) {
            ci.cancel();
        }
    }
}
