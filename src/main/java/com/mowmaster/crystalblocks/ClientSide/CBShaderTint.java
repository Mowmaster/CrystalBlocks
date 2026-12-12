package com.mowmaster.crystalblocks.ClientSide;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.mowmaster.crystalblocks.Items.CBDataComponents;
import com.mowmaster.mowlib.tint.CBTintBlockEntity;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

// An item model tint (26.x): item models list their tints in the item model definition (assets/<ns>/items/*.json)
// instead of a registered ItemColor. This one is the Shader's saved colour number `index`, or `default` (0xRRGGBB)
// when that colour isn't saved or was an undyed region. Used in items/shader.json:
//   {"type": "crystalblocks:shader", "index": 0, "default": 15658734}
// (JSON has no hex numbers: 15658734 = 0xEEEEEE.) Registered in CrystalBlocksClient.
//
// A record (Java 16) is a class whose fields are its constructor parameters; Java writes the constructor,
// the getters (index(), defaultColor()), equals and hashCode.
public record CBShaderTint(int index, int defaultColor) implements ItemTintSource
{
    // Reads the tint's settings from its JSON object; forGetter tells the codec how to write it back
    public static final MapCodec<CBShaderTint> MAP_CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
                    Codec.INT.fieldOf("index").forGetter(CBShaderTint::index),
                    Codec.INT.optionalFieldOf("default", 0xFFFFFF).forGetter(CBShaderTint::defaultColor))
            .apply(instance, CBShaderTint::new));

    // Tint colours are 0xAARRGGBB: OR-ing in 0xFF000000 makes them opaque
    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity)
    {
        List<Integer> saved = stack.get(CBDataComponents.SHADER_COLORS);
        if (saved != null && index < saved.size() && saved.get(index) != CBTintBlockEntity.UNDYED)
            return 0xFF000000 | saved.get(index);
        return 0xFF000000 | defaultColor;
    }

    @Override
    public MapCodec<CBShaderTint> type()
    {
        return MAP_CODEC;
    }
}
