package com.example.bloxfruits.progression;

import com.example.bloxfruits.BloxFruits;
import com.example.bloxfruits.Config;
import com.example.bloxfruits.fruit.FruitActions;
import com.example.bloxfruits.fruit.FruitCapability;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = BloxFruits.ID)
public final class Progression {
    @SubscribeEvent
    public static void xp(LivingExperienceDropEvent e) {
        if (!(e.getAttackingPlayer() instanceof ServerPlayer p) || e.getEntity() instanceof Player) return;
        long amount = Math.round(e.getDroppedExperience() * Config.XP_MULTIPLIER.get());
        FruitCapability.get(p).ifPresent(d -> {
            int gained = d.addXp(amount);
            if (gained > 0) {
                p.displayClientMessage(Component.literal("LEVEL UP! " + d.level), true);
                FruitActions.applyStats(p);
            }
        });
        if (Config.CONSUME_VANILLA_XP.get()) e.setCanceled(true);
    }

    /** /bfruit level <n> (operators only), for testing high levels. */
    @SubscribeEvent
    public static void commands(RegisterCommandsEvent e) {
        e.getDispatcher().register(Commands.literal("bfruit").requires(s -> s.hasPermission(2))
                .then(Commands.literal("level").then(Commands.argument("n", IntegerArgumentType.integer(1, 300)).executes(c -> {
                    ServerPlayer p = c.getSource().getPlayerOrException();
                    FruitCapability.get(p).ifPresent(d -> {
                        d.level = Math.min(IntegerArgumentType.getInteger(c, "n"), Config.MAX_LEVEL.get());
                        d.strengthPoints = d.level - 1;
                        d.xp = 0;
                        FruitActions.applyStats(p);
                    });
                    return 1;
                }))));
    }
}
