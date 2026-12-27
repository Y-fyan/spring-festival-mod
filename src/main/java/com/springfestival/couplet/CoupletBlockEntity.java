package com.springfestival.couplet;

import com.springfestival.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class CoupletBlockEntity extends BlockEntity {
    private CoupletData data;
    private int offsetMode;

    public CoupletBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.COUPLET.get(), pos, state);
        CoupletType type = state.getBlock() instanceof CoupletBlock cb ? cb.getDefaultType() : CoupletType.UPPER;
        this.data = CoupletData.defaultFor(type);
        this.offsetMode = 0;
    }

    public CoupletData getData() {
        return data;
    }

    public void setData(CoupletData newData) {
        this.data = newData;
        syncToClients();
    }

    public int getOffsetMode() {
        return offsetMode;
    }

    public void setOffsetMode(int offsetMode) {
        this.offsetMode = Math.floorMod(offsetMode, 3);
        syncToClients();
    }

    private void syncToClients() {
        setChanged();
        if (level != null && !level.isClientSide) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        CoupletData.CODEC.encodeStart(NbtOps.INSTANCE, data)
                .result()
                .ifPresent(encoded -> tag.put("CoupletData", encoded));
        tag.putInt("OffsetMode", offsetMode);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("CoupletData")) {
            CoupletData.CODEC.parse(NbtOps.INSTANCE, tag.get("CoupletData"))
                    .result()
                    .ifPresent(parsed -> this.data = parsed);
        }
        this.offsetMode = Math.floorMod(tag.getInt("OffsetMode"), 3);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
