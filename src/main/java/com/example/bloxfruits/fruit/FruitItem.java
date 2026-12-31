package com.example.bloxfruits.fruit;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import java.util.List;

public class FruitItem extends Item {
    private final FruitType type;

    public FruitItem(FruitType type) {
        super(new Properties().stacksTo(1).rarity(Rarity.EPIC));
        this.type = type;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer p) {
            var data = FruitCapability.get(p).resolve().orElse(null);
            if (data == null || data.fruit == type) return InteractionResultHolder.fail(stack);
            FruitActions.setFruit(p, data, type);
            level.playSound(null, p.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1f, 0.7f);
            p.displayClientMessage(Component.literal("You ate the " + type.name() + " fruit!").withStyle(ChatFormatting.GOLD), true);
            if (!p.isCreative()) stack.shrink(1);
        }
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Component.literal("Mythical Devil Fruit").withStyle(ChatFormatting.LIGHT_PURPLE));
        lines.add(Component.literal("Right-click to eat. Milk removes it.").withStyle(ChatFormatting.GRAY));
    }
}
