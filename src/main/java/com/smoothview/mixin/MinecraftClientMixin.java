package com.smoothview.mixin;

import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.RespawnAnchorBlock;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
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
    @Nullable
    public ClientWorld world;

    @Shadow
    @Nullable
    public HitResult crosshairTarget;

    @Shadow
    @Final
    public GameOptions options;

    @Unique
    private boolean smoothview$pendingState = false;

    @Inject(method = "doItemUse", at = @At("HEAD"))
    private void smoothview$onUse(CallbackInfo ci) {
        if (this.player != null
                && this.player.getMainHandStack().isOf(Items.RESPAWN_ANCHOR)
                && this.crosshairTarget instanceof BlockHitResult blockHit
                && blockHit.getType() == HitResult.Type.BLOCK) {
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
                || this.world == null
                || !this.options.useKey.isPressed()) {
            this.smoothview$pendingState = false;
            return;
        }

        if (this.player.isUsingItem() || !this.player.getMainHandStack().isOf(Items.GLOWSTONE)) {
            return;
        }

        if (this.crosshairTarget instanceof BlockHitResult blockHit
                && blockHit.getType() == HitResult.Type.BLOCK) {
            BlockState state = this.world.getBlockState(blockHit.getBlockPos());
            if (state.isOf(Blocks.RESPAWN_ANCHOR) && state.get(RespawnAnchorBlock.CHARGES) < 4) {
                this.itemUseCooldown = 0;
                this.smoothview$pendingState = false;
            }
        }
    }
}
