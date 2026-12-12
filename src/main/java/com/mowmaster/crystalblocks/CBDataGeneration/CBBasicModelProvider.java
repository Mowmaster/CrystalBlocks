package com.mowmaster.crystalblocks.CBDataGeneration;

import com.mowmaster.crystalblocks.Blocks.CBBlockRegistry;
import com.mowmaster.crystalblocks.Blocks.Colorable.CBBoltedBeamBlock;
import com.mowmaster.crystalblocks.Blocks.Colorable.CBCornerBeam;
import com.mowmaster.crystalblocks.CBReferences;
import com.mowmaster.crystalblocks.Items.CBItemRegistry;
import net.minecraft.client.color.item.Dye;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;
import com.mowmaster.crystalblocks.Blocks.CBBlockSet;
import net.minecraft.resources.Identifier;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;

import java.util.stream.Stream;

public class CBBasicModelProvider  extends ModelProvider {
    public CBBasicModelProvider(PackOutput output) {
        super(output, CBReferences.MODID);
    }

    // NeoForge's ModelProvider fails if an item of this mod gets no item model here. The Shader's item model
    // (items/shader.json) is hand-written, because its custom "crystalblocks:shader" tints are only registered in a
    // running client, so it's left out of the check. filter keeps the stream entries the test is true for.
    @Override
    protected Stream<? extends Holder<Item>> getKnownItems()
    {
        return super.getKnownItems().filter(holder -> holder.value() != CBItemRegistry.SHADER.get());
    }

    @Override
    protected void registerModels(BlockModelGenerators blockModels, ItemModelGenerators itemModels) {

        itemModels.generateFlatItem(CBItemRegistry.CRYSTAL_CHISEL_BASE.get(), ModelTemplates.FLAT_ITEM);
        // The tamper's model is hand-made (models/item/tamper_tool.json)
        itemModels.itemModelOutput.accept(CBItemRegistry.TAMPER.get(),
                net.minecraft.client.data.models.model.ItemModelUtils.plainModel(CBReferences.id("item/tamper_tool")));
        itemModels.generateFlatItem(CBItemRegistry.WRENCH.get(), ModelTemplates.FLAT_ITEM);
        CBPathModels.generate(blockModels);
        // Shared by every set's column copies; created once so the file is only written once
        Identifier columnTemplate = CBBoltedModels.columnTemplate(blockModels);

        for (CBBlockSet set : CBBlockRegistry.SETS) {
            new CBTintedBlockFamily(blockModels, set.base().get(), new Dye(0xFFFFFFFF))
                    .stairs(set.stairs().get())
                    .twoToneSlab(set.slab().get())
                    .verticalSlab(set.verticalSlab().get())
                    .wall(set.wall().get())
                    .button(set.button().get())
                    .pressurePlate(set.pressurePlate().get())
                    .accentedPillar(set.accentedPillar().get())
                    .accentedPillarCap(set.accentedPillarCap().get())
                    .steppedPillar(set.steppedPillar().get())
                    .steppedPillarCap(set.steppedPillarCap().get());

            // The window's frame uses the set's own texture
            CBWindowModels.generate(blockModels, set.window().get(), set.name());
            CBBoltedModels.beam(blockModels, (CBBoltedBeamBlock) set.column().get(), columnTemplate,
                    CBBoltedModels.textures(set.name(), set.name()));
            CBBoltedModels.cornerBeam(blockModels, (CBCornerBeam) set.cornerBeam().get(),
                    CBBoltedModels.textures(set.name(), set.name()));
        }
        CBBoltedModels.generate(blockModels);

    }
}
