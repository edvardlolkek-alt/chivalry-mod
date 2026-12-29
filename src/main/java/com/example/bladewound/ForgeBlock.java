package com.example.bladewound;

import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.util.ActionResultType;
import net.minecraft.util.Hand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.shapes.ISelectionContext;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.world.IBlockReader;
import net.minecraft.world.World;
import net.minecraftforge.common.ToolType;

public final class ForgeBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0, 0, 1, 16, 15, 15);

    public ForgeBlock() {
        super(Properties.of(Material.METAL).strength(3.5F, 6.0F).sound(SoundType.ANVIL)
                .harvestTool(ToolType.PICKAXE).harvestLevel(0).noOcclusion().lightLevel(state -> 7));
    }

    @Override
    public VoxelShape getShape(BlockState state, IBlockReader world, BlockPos pos, ISelectionContext context) {
        return SHAPE;
    }

    @Override
    public ActionResultType use(BlockState state, World world, BlockPos pos, PlayerEntity player, Hand hand,
                                BlockRayTraceResult hit) {
        if (player instanceof ServerPlayerEntity) {
            Network.sendTo((ServerPlayerEntity) player, new OpenForgeMessage(pos));
        }
        return ActionResultType.sidedSuccess(world.isClientSide);
    }
}
