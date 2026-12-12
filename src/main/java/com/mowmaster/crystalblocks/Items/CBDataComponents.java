package com.mowmaster.crystalblocks.Items;

import com.mojang.serialization.Codec;
import com.mowmaster.crystalblocks.CBReferences;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

// This mod's item data components. Data components replace 1.20's item NBT: each one is a typed value stored on the
// ItemStack (stack.get(TYPE), stack.set(TYPE, value), stack.remove(TYPE)).
// persistent(codec) = saved with the item; networkSynchronized(streamCodec) = sent to clients, which the item
// model tints and tooltip need.
public class CBDataComponents
{
    public static final DeferredRegister.DataComponents COMPONENTS =
            DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, CBReferences.MODID);

    // The colours a Shader has copied, in tint region order (0xRRGGBB, or -1 = CBTintBlockEntity.UNDYED for a
    // region that was left at its default colour). A component value must never be changed once made, so it's an
    // unmodifiable List (List.copyOf) and a new list is set to change it.
    // Codec.INT.listOf() saves it as a JSON/NBT list of ints; ByteBufCodecs.list() wraps the int stream codec
    // the same way for the network.
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<List<Integer>>> SHADER_COLORS =
            COMPONENTS.registerComponentType("shader_colors", builder -> builder
                    .persistent(Codec.INT.listOf())
                    .networkSynchronized(ByteBufCodecs.INT.apply(ByteBufCodecs.list())));

    public static void register(IEventBus eventBus)
    {
        COMPONENTS.register(eventBus);
    }
}
