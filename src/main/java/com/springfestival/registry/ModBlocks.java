package com.springfestival.registry;

import com.springfestival.SpringFestivalMod;
import com.springfestival.couplet.CoupletBlock;
import com.springfestival.couplet.CoupletTableBlock;
import com.springfestival.couplet.CoupletType;
import com.springfestival.decoration.ChineseLanternBlock;
import com.springfestival.firework.CountdownFireworkBlock;
import com.springfestival.firework.FirecrackerStringBlock;
import com.springfestival.firework.FireworkCakeBlock;
import com.springfestival.firework.FountainFireworkBlock;
import com.springfestival.firework.GrandMortarBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(SpringFestivalMod.MOD_ID);

    public static final DeferredBlock<CoupletTableBlock> COUPLET_TABLE = BLOCKS.register("couplet_table",
            () -> new CoupletTableBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(2.0F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()));

    public static final DeferredBlock<CoupletBlock> COUPLET_VERTICAL = BLOCKS.register("couplet_vertical",
            () -> new CoupletBlock(CoupletType.UPPER, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .instabreak()
                    .noCollission()
                    .noOcclusion()
                    .sound(SoundType.WOOL)
                    .pushReaction(PushReaction.DESTROY)));

    public static final DeferredBlock<CoupletBlock> COUPLET_HORIZONTAL = BLOCKS.register("couplet_horizontal",
            () -> new CoupletBlock(CoupletType.HORIZONTAL, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .instabreak()
                    .noCollission()
                    .noOcclusion()
                    .sound(SoundType.WOOL)
                    .pushReaction(PushReaction.DESTROY)));

    public static final DeferredBlock<CoupletBlock> FU_CHARACTER = BLOCKS.register("fu_character",
            () -> new CoupletBlock(CoupletType.FU, BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .instabreak()
                    .noCollission()
                    .noOcclusion()
                    .sound(SoundType.WOOL)
                    .pushReaction(PushReaction.DESTROY)));

    public static final DeferredBlock<ChineseLanternBlock> CHINESE_LANTERN = BLOCKS.register("chinese_lantern",
            () -> new ChineseLanternBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(0.6F)
                    .sound(SoundType.WOOL)
                    .lightLevel(state -> 15)
                    .noOcclusion()));

    public static final DeferredBlock<FireworkCakeBlock> FIREWORK_CAKE = BLOCKS.register("firework_cake",
            () -> new FireworkCakeBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(0.8F)
                    .sound(SoundType.WOOD)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(FireworkCakeBlock.LIT) ? 10 : 0)));

    public static final DeferredBlock<GrandMortarBlock> GRAND_MORTAR = BLOCKS.register("grand_mortar",
            () -> new GrandMortarBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.2F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(GrandMortarBlock.LIT) ? 12 : 0)));

    public static final DeferredBlock<FountainFireworkBlock> FOUNTAIN_FIREWORK = BLOCKS.register("fountain_firework",
            () -> new FountainFireworkBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(0.5F)
                    .sound(SoundType.WOOL)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(FountainFireworkBlock.LIT) ? 14 : 0)));

    public static final DeferredBlock<FirecrackerStringBlock> FIRECRACKER_STRING = BLOCKS.register("firecracker_string",
            () -> new FirecrackerStringBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(0.2F)
                    .sound(SoundType.BAMBOO)
                    .noCollission()
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(FirecrackerStringBlock.LIT) ? 12 : 0)
                    .pushReaction(PushReaction.DESTROY)));

    public static final DeferredBlock<CountdownFireworkBlock> COUNTDOWN_FIREWORK = BLOCKS.register("countdown_firework",
            () -> new CountdownFireworkBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_RED)
                    .strength(1.4F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .lightLevel(state -> state.getValue(CountdownFireworkBlock.LIT) ? 14 : 0)));

    private ModBlocks() {}
}
