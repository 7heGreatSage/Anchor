package com.smoothview.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.item.Items;
import org.jetbrains.annotations.Nullable;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {

    @Shadow
    private int itemUseCooldown;

    @Shadow
    @Nullable
    public ClientPlayerEntity player;

    @Shadow
    @Final
    public GameOptions options;

    @Unique
    private boolean smoothview$pendingState = false;

    @Inject(method = "doItemUse", at = @At("HEAD"))
    private void smoothview$onUse(CallbackInfo ci) {
        if (this.player != null && this.player.getMainHandStack().isOf(Items.ENDER_PEARL)) {
            this.smoothview$pendingState = true;
        }
    }

    @Inject(
        method = "handleInputEvents",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/MinecraftClient;itemUseCooldown:I",
            opcode = Opcodes.GETFIELD
        )
    )
    private void smoothview$onHandleInput(CallbackInfo ci) {
        if (!this.smoothview$pendingState) {
            return;
        }

        if (this.itemUseCooldown <= 0
                || this.player == null
                || !this.options.useKey.isPressed()) {
            this.smoothview$pendingState = false;
            return;
        }

        if (this.player.isUsingItem() || !this.player.getMainHandStack().isOf(Items.WIND_CHARGE)) {
            return;
        }

        this.itemUseCooldown = 0;
        this.smoothview$pendingState = false;
    }
}
