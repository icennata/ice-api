package net.iceapi.mixin;

import net.iceapi.IceAPI;
import net.iceapi.event.events.BlockBreakEvent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Block.class)
public abstract class PlayerBlockBreakMixin {
    @Inject(method = "onBreak(Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;Lnet/minecraft/entity/player/PlayerEntity;)V",
            at = @At("HEAD"),
            cancellable = true)
    private void iceapi$fireBreakEvent(World world, BlockPos pos, BlockState state, PlayerEntity player, CallbackInfo ci) {
        BlockBreakEvent event = IceAPI.EVENTS.post(new BlockBreakEvent(world, player, pos, state));
        if (event.isCancelled()) ci.cancel();
    }
}
