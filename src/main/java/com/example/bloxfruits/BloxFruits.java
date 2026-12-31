package com.example.bloxfruits;

import com.example.bloxfruits.flame.FlameAbilities;
import com.example.bloxfruits.fruit.FruitKits;
import com.example.bloxfruits.fruit.FruitType;
import com.example.bloxfruits.ice.IceAbilities;
import com.example.bloxfruits.network.Network;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BloxFruits.ID)
public class BloxFruits {
    public static final String ID = "bloxfruits_ie";

    public BloxFruits() {
        ModRegistry.register(FMLJavaModLoadingContext.get().getModEventBus());
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, Config.SPEC, ID + ".toml");
        FruitKits.register(FruitType.ICE, new IceAbilities());
        FruitKits.register(FruitType.FLAME, new FlameAbilities());
        Network.register();
    }
}
