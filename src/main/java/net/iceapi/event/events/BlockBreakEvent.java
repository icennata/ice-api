package net.iceapi.event.events;

import net.iceapi.event.IceEvent;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public final class BlockBreakEvent extends IceEvent {
    public final World world;
    public final PlayerEntity player;
    public final BlockPos pos;
    public final BlockState state;

    public BlockBreakEvent(World world, PlayerEntity player, BlockPos pos, BlockState state) {
        this.world = world; this.player = player; this.pos = pos; this.state = state;
    }
}
