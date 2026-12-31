package com.example.bloxfruits.world.loot;

import com.example.bloxfruits.Config;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import java.util.List;

public class AddFruitModifier extends LootModifier {
    public static final Codec<AddFruitModifier> CODEC = RecordCodecBuilder.create(i -> codecStart(i).and(i.group(
            BuiltInRegistries.ITEM.byNameCodec().fieldOf("item").forGetter(m -> m.item),
            ResourceLocation.CODEC.listOf().fieldOf("tables").forGetter(m -> m.tables),
            Codec.floatRange(0, 1).fieldOf("chance").forGetter(m -> m.chance)
    )).apply(i, AddFruitModifier::new));

    private final Item item;
    private final List<ResourceLocation> tables;
    private final float chance;

    public AddFruitModifier(LootItemCondition[] conditions, Item item, List<ResourceLocation> tables, float chance) {
        super(conditions);
        this.item = item;
        this.tables = tables;
        this.chance = chance;
    }

    @Override
    protected ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (tables.contains(context.getQueriedLootTableId())
                && context.getRandom().nextDouble() < chance * Config.LOOT_MULTIPLIER.get()) {
            loot.add(new ItemStack(item));
        }
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() { return CODEC; }
}
