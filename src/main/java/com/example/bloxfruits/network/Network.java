package com.example.bloxfruits.network;

import com.example.bloxfruits.BloxFruits;
import com.example.bloxfruits.Config;
import com.example.bloxfruits.client.hud.ClientFruitData;
import com.example.bloxfruits.fruit.FruitActions;
import com.example.bloxfruits.fruit.FruitData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public final class Network {
    private static final SimpleChannel CHANNEL = ChannelBuilder
            .named(new ResourceLocation(BloxFruits.ID, "main")).networkProtocolVersion(1).simpleChannel();

    public record Cast(int slot) {}
    public record Sync(String fruit, int level, int maxLevel, long xp, long xpNeeded, int points,
                       double energy, double maxEnergy, int[] cooldowns) {
        void write(FriendlyByteBuf b) {
            b.writeUtf(fruit); b.writeVarInt(level); b.writeVarInt(maxLevel); b.writeLong(xp); b.writeLong(xpNeeded);
            b.writeVarInt(points); b.writeDouble(energy); b.writeDouble(maxEnergy); b.writeVarIntArray(cooldowns);
        }
        static Sync read(FriendlyByteBuf b) {
            return new Sync(b.readUtf(), b.readVarInt(), b.readVarInt(), b.readLong(), b.readLong(),
                    b.readVarInt(), b.readDouble(), b.readDouble(), b.readVarIntArray());
        }
    }

    public static void register() {
        CHANNEL.messageBuilder(Cast.class, NetworkDirection.PLAY_TO_SERVER)
                .encoder((m, b) -> b.writeVarInt(m.slot()))
                .decoder(b -> new Cast(b.readVarInt()))
                .consumerMainThread((m, ctx) -> {
                    ServerPlayer p = ctx.getSender();
                    if (p != null) FruitActions.cast(p, m.slot());
                }).add();
        CHANNEL.messageBuilder(Sync.class, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(Sync::write).decoder(Sync::read)
                .consumerMainThread((m, ctx) -> ClientFruitData.accept(m))
                .add();
    }

    public static void sendCast(int slot) {
        CHANNEL.send(new Cast(slot), PacketDistributor.SERVER.noArg());
    }

    public static void sync(ServerPlayer p, FruitData d) {
        if (p.connection == null) return;
        CHANNEL.send(new Sync(d.fruit.name(), d.level, Config.MAX_LEVEL.get(), d.xp, d.xpNeeded(),
                d.strengthPoints, d.energy, d.maxEnergy(), d.cooldowns.clone()), PacketDistributor.PLAYER.with(p));
    }
}
