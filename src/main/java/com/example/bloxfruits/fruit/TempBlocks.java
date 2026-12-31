package com.example.bloxfruits.fruit;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import java.util.*;

/** Saved with the world, so originals are restored even after a crash or restart. */
public class TempBlocks extends SavedData {
    private record Entry(BlockState original, Block placed, long expires, UUID owner) {}
    private final Map<BlockPos, Entry> blocks = new HashMap<>();

    public static TempBlocks get(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(TempBlocks::new, TempBlocks::load, null), "bloxfruits_ie_temp_blocks");
    }

    public static boolean place(ServerLevel level, BlockPos pos, BlockState temp, int ttl, UUID owner) {
        if (level.isOutsideBuildHeight(pos) || !level.isLoaded(pos)) return false;
        TempBlocks data = get(level);
        BlockState current = level.getBlockState(pos);
        Entry old = data.blocks.get(pos);
        if (old != null) {
            // Same effect cast again on the same spot: only extend the timer
            if (old.placed == temp.getBlock() && current.is(old.placed)) {
                data.blocks.put(pos.immutable(), new Entry(old.original, old.placed, level.getGameTime() + ttl, owner));
                data.setDirty();
            }
            return false;
        }
        if (current.hasBlockEntity()) return false;
        BlockPos key = pos.immutable();
        data.blocks.put(key, new Entry(current, temp.getBlock(), level.getGameTime() + ttl, owner));
        level.setBlock(key, temp, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        data.setDirty();
        return true;
    }

    public boolean contains(BlockPos pos) { return blocks.containsKey(pos); }

    public void restore(ServerLevel level, BlockPos pos) {
        Entry e = blocks.remove(pos);
        if (e == null) return;
        BlockState now = level.getBlockState(pos);
        if (now.is(e.placed) || now.isAir()) {
            int flags = e.original.getFluidState().isEmpty() ? Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE : Block.UPDATE_ALL;
            level.setBlock(pos, e.original, flags);
        }
        setDirty();
    }

    /** Fallback: positions that are not loaded wait until they are. */
    public void tick(ServerLevel level) {
        long now = level.getGameTime();
        List<BlockPos> due = new ArrayList<>();
        blocks.forEach((pos, e) -> { if (e.expires <= now && level.isLoaded(pos)) due.add(pos); });
        due.forEach(pos -> restore(level, pos));
    }

    /** Forge fires ChunkEvent.Unload before the chunk is saved, so write straight into the chunk. */
    public void restoreChunk(LevelChunk chunk) {
        List<BlockPos> inside = new ArrayList<>();
        blocks.keySet().forEach(pos -> {
            if ((pos.getX() >> 4) == chunk.getPos().x && (pos.getZ() >> 4) == chunk.getPos().z) inside.add(pos);
        });
        for (BlockPos pos : inside) {
            Entry e = blocks.remove(pos);
            BlockState now = chunk.getBlockState(pos);
            if (now.is(e.placed) || now.isAir()) chunk.setBlockState(pos, e.original, false);
        }
        if (!inside.isEmpty()) {
            chunk.setUnsaved(true);
            setDirty();
        }
    }

    /** owner == null restores everything (server stop). */
    public void restoreOwned(ServerLevel level, UUID owner) {
        List<BlockPos> mine = new ArrayList<>();
        blocks.forEach((pos, e) -> { if (owner == null || e.owner.equals(owner)) mine.add(pos); });
        mine.forEach(pos -> { level.getChunkAt(pos); restore(level, pos); });
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        blocks.forEach((pos, e) -> {
            CompoundTag t = new CompoundTag();
            t.putLong("pos", pos.asLong());
            t.put("original", NbtUtils.writeBlockState(e.original));
            t.put("placed", NbtUtils.writeBlockState(e.placed.defaultBlockState()));
            t.putLong("expires", e.expires);
            t.putUUID("owner", e.owner);
            list.add(t);
        });
        tag.put("blocks", list);
        return tag;
    }

    private static TempBlocks load(CompoundTag tag) {
        TempBlocks data = new TempBlocks();
        var lookup = BuiltInRegistries.BLOCK.asLookup();
        for (Tag raw : tag.getList("blocks", Tag.TAG_COMPOUND)) {
            CompoundTag t = (CompoundTag) raw;
            data.blocks.put(BlockPos.of(t.getLong("pos")), new Entry(
                    NbtUtils.readBlockState(lookup, t.getCompound("original")),
                    NbtUtils.readBlockState(lookup, t.getCompound("placed")).getBlock(),
                    t.getLong("expires"), t.getUUID("owner")));
        }
        return data;
    }
}
