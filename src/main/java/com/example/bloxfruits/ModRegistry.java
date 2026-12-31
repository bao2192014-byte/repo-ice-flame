package com.example.bloxfruits;

import com.example.bloxfruits.flame.*;
import com.example.bloxfruits.fruit.FruitItem;
import com.example.bloxfruits.fruit.FruitType;
import com.example.bloxfruits.ice.*;
import com.example.bloxfruits.world.loot.AddFruitModifier;
import com.mojang.serialization.Codec;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModRegistry {
    private static final String ID = BloxFruits.ID;
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    private static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, ID);
    private static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    private static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);
    private static final DeferredRegister<Codec<? extends IGlobalLootModifier>> LOOT =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, ID);

    public static final RegistryObject<Item> ICE_FRUIT = ITEMS.register("ice_fruit", () -> new FruitItem(FruitType.ICE));
    public static final RegistryObject<Item> FLAME_FRUIT = ITEMS.register("flame_fruit", () -> new FruitItem(FruitType.FLAME));

    public static final RegistryObject<Block> FLOOR = BLOCKS.register("ice_floor", () -> new Block(ice().friction(0.92f)));
    public static final RegistryObject<Block> SPIKE = BLOCKS.register("ice_spike",
            () -> new IceSpikeBlock(ice().noOcclusion().noCollission()));
    public static final RegistryObject<Block> CAGE = BLOCKS.register("ice_cage", () -> new IceCageBlock(ice().noOcclusion()
            .isSuffocating((s, l, p) -> false).isViewBlocking((s, l, p) -> false)));
    public static final RegistryObject<Block> SCORCHED = BLOCKS.register("scorched_ground", ScorchedGroundBlock::new);

    public static final RegistryObject<MobEffect> FROZEN = EFFECTS.register("frozen", FrozenEffect::new);
    public static final RegistryObject<MobEffect> IGNITED = EFFECTS.register("ignited", IgnitedEffect::new);

    public static final RegistryObject<EntityType<IceSpearEntity>> SPEAR = entity("ice_spear", IceSpearEntity::new, 0.5f);
    public static final RegistryObject<EntityType<IceBirdEntity>> BIRD = entity("ice_bird", IceBirdEntity::new, 1.5f);
    public static final RegistryObject<EntityType<FireBulletEntity>> BULLET = entity("fire_bullet", FireBulletEntity::new, 0.4f);
    public static final RegistryObject<EntityType<FireColumnEntity>> COLUMN = entity("fire_column", FireColumnEntity::new, 1f);
    public static final RegistryObject<EntityType<FlameEmperorEntity>> EMPEROR = entity("flame_emperor", FlameEmperorEntity::new, 2f);

    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.bloxfruits_ie"))
            .icon(() -> new ItemStack(FLAME_FRUIT.get()))
            .displayItems((params, out) -> {
                out.accept(ICE_FRUIT.get());
                out.accept(FLAME_FRUIT.get());
            }).build());

    public static final RegistryObject<Codec<? extends IGlobalLootModifier>> ADD_FRUIT =
            LOOT.register("add_fruit", () -> AddFruitModifier.CODEC);

    private static BlockBehaviour.Properties ice() {
        return BlockBehaviour.Properties.of().strength(0.6f).noLootTable()
                .pushReaction(PushReaction.BLOCK).sound(SoundType.GLASS);
    }

    private static <T extends Entity> RegistryObject<EntityType<T>> entity(String name, EntityType.EntityFactory<T> f, float size) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(f, MobCategory.MISC)
                .sized(size, size).clientTrackingRange(8).updateInterval(1).noSave().build(name));
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
        BLOCKS.register(bus);
        ENTITIES.register(bus);
        EFFECTS.register(bus);
        TABS.register(bus);
        LOOT.register(bus);
    }
}
