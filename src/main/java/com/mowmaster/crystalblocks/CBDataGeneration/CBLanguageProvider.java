package com.mowmaster.crystalblocks.CBDataGeneration;

import com.mowmaster.crystalblocks.Blocks.CBBlockRegistry;
import com.mowmaster.crystalblocks.Blocks.CBBlockSet;
import com.mowmaster.crystalblocks.CBReferences;
import com.mowmaster.crystalblocks.Items.CBItemRegistry;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.LanguageProvider;

public class CBLanguageProvider extends LanguageProvider
{
    public CBLanguageProvider(PackOutput output)
    {
        super(output, CBReferences.MODID, "en_us");
    }

    @Override
    protected void addTranslations()
    {
        add("itemGroup.crystalblocks.blocks", "Crystal Blocks");
        add("itemGroup.crystalblocks.items", "Crystal Items");
        addItem(CBItemRegistry.CRYSTAL_CHISEL_BASE, "Chisel (Basic)");

        // Every set's blocks are named "<display name> <shape>"
        for (CBBlockSet set : CBBlockRegistry.SETS)
        {
            String name = set.displayName();
            addBlock(set.base(), name);
            addBlock(set.stairs(), name + " Stairs");
            addBlock(set.slab(), name + " Slab");
            addBlock(set.verticalSlab(), name + " Slab (Vertical)");
            addBlock(set.wall(), name + " Wall");
            addBlock(set.button(), name + " Button");
            addBlock(set.pressurePlate(), name + " Pressure Plate");
            addBlock(set.column(), name + " Column");
            addBlock(set.cornerBeam(), name + " Corner Beam");
            addBlock(set.accentedPillar(), name + " Accented Pillar");
            addBlock(set.accentedPillarCap(), name + " Accented Pillar Cap");
            addBlock(set.steppedPillar(), name + " Stepped Pillar");
            addBlock(set.steppedPillarCap(), name + " Stepped Pillar Cap");
            addBlock(set.window(), name + " Window");
        }
        addBlock(CBBlockRegistry.BOLTED_CORNER_SUPPORT_CAP, "Bolted Corner Support");
        addBlock(CBBlockRegistry.BOLTED_I_BEAM, "Bolted I-Beam");
        addBlock(CBBlockRegistry.BOLTED_I_BEAM_CAP, "Bolted I-Beam Cap");
        addBlock(CBBlockRegistry.BOLTED_SUPPORT_BEAM, "Bolted Support Beam");
        addBlock(CBBlockRegistry.BOLTED_SUPPORT_BEAM_CAP, "Bolted Support Beam Cap");

        addBlock(CBBlockRegistry.CHAINED_SUPPORT_BEAM, "Chained Support Beam");
        addBlock(CBBlockRegistry.CHAIN_BEAM, "Chain Beam");
        addBlock(CBBlockRegistry.CHAIN_BEAM_CAP, "Chain Beam Cap");
        addBlock(CBBlockRegistry.CHAIN_BEAM_MEDIUM, "Medium Chain Beam");
        addBlock(CBBlockRegistry.CHAIN_BEAM_MEDIUM_CAP, "Medium Chain Beam Cap");
        addBlock(CBBlockRegistry.CHAIN_BEAM_LARGE, "Large Chain Beam");
        addBlock(CBBlockRegistry.CHAIN_BEAM_LARGE_CAP, "Large Chain Beam Cap");
        addBlock(CBBlockRegistry.CHAINED_SUPPORT_BEAM_MEDIUM, "Medium Chained Support Beam");

        addBlock(CBBlockRegistry.SCONCE_TORCH, "Torch Sconce");
        addBlock(CBBlockRegistry.CHAIN_LANTERN, "Chain Lantern");
        addBlock(CBBlockRegistry.CHAIN_LANTERN_CAP, "Chain Lantern Cap");
        addBlock(CBBlockRegistry.CHAIN_LANTERN_MEDIUM, "Medium Chain Lantern");
        addBlock(CBBlockRegistry.CHAIN_LANTERN_MEDIUM_CAP, "Medium Chain Lantern Cap");
        addBlock(CBBlockRegistry.TINTABLE_BLOCK_TECH, "Crystal Tech Block");
        addBlock(CBBlockRegistry.TINTABLE_BLOCK_TECH_3D, "Crystal Raised Tech Block");

        addBlock(CBBlockRegistry.TINTABLE_BARREL, "Crystal Barrel");
        addBlock(CBBlockRegistry.TINTABLE_CHEST, "Crystal Chest");

        addBlock(CBBlockRegistry.TINTABLE_INGOT_PILE, "Crystal Ingot Pile");
        addBlock(CBBlockRegistry.TINTABLE_LOG_PILE, "Crystal Log Pile");
        addBlock(CBBlockRegistry.TINTABLE_ORE_PILE, "Crystal Ore Pile");

        addBlock(CBBlockRegistry.TINTABLE_RAIL, "Crystal Rail");
        addBlock(CBBlockRegistry.GRAVEL_PATH, "Gravel Path");
        addBlock(CBBlockRegistry.SAND_PATH, "Sand Path");
        addBlock(CBBlockRegistry.RED_SAND_PATH, "Red Sand Path");
        addBlock(CBBlockRegistry.CLAY_PATH, "Clay Path");
        addBlock(CBBlockRegistry.MUD_PATH, "Mud Path");
        addBlock(CBBlockRegistry.PACKED_MUD_PATH, "Packed Mud Path");
        addItem(CBItemRegistry.TAMPER, "Tamper");
        addItem(CBItemRegistry.WRENCH, "Wrench");
        add("message.crystalblocks.wrench.cannot_rotate", "This block can't be turned that way");
        add("tooltip.crystalblocks.wrench.click", "Right-click: turn around the clicked face");
        add("tooltip.crystalblocks.wrench.keys", "%s: X axis, %s: Z axis, %s: Y axis");
        add("tooltip.crystalblocks.wrench.sneak", "Sneak to turn the other way");
        addItem(CBItemRegistry.SHADER, "Shader");
        add("message.crystalblocks.shader.copied", "Saved %s colours");
        add("message.crystalblocks.shader.applied", "Applied %s colours");
        add("tooltip.crystalblocks.shader.empty", "No colours saved");
        add("tooltip.crystalblocks.shader.color", "%s: %s");
        add("tooltip.crystalblocks.shader.default", "default");
        add("tooltip.crystalblocks.shader.apply", "Right-click a block: apply these colours in order");
        add("tooltip.crystalblocks.shader.copy", "Sneak + right-click a block: save its colours");
        add("enchantment.crystalblocks.path_runner", "Path Runner");
        // Guide scenes (assets/crystalblocks/guides/*.json; hold G over the item in a screen)
        add("guide.crystalblocks.tamper.1", "Right-click gravel, sand, red sand, clay, mud, packed mud or dirt with the Tamper to pack it into a path");
        add("guide.crystalblocks.tamper.2", "A path turns back into its block when something solid is put on top, and drops that block when broken");
        add("guide.crystalblocks.tamper.3", "Boots with Path Runner (found in dungeon chests) run faster on any path, like Soul Speed");
        add("guide.crystalblocks.tamper.title", "Making Paths");
        add("guide.crystalblocks.wrench.1", "Right-click with the Wrench to turn a block a quarter turn around the face you clicked");
        add("guide.crystalblocks.wrench.2", "Sneak to turn it the other way");
        add("guide.crystalblocks.wrench.3", "Clicking a side turns it over that side: stairs flip upside down");
        add("guide.crystalblocks.wrench.4", "Beams and columns turn in their own spot: a beam set off to one side stays there while it turns");
        add("guide.crystalblocks.wrench.5", "Without clicking a block: MowLib's next page key turns around X, previous page around Z, and the activate key around Y (keybinds under Controls)");
        add("guide.crystalblocks.wrench.title", "Turning Blocks");
        add("guide.crystalblocks.dyeing.1", "Right-click any Crystal block with a dye to colour it. No dye is used up");
        add("guide.crystalblocks.dyeing.2", "Dyeing a coloured block mixes the colours, like leather armour");
        add("guide.crystalblocks.dyeing.3", "Many blocks have more than one part. Each part is dyed where you click: the top and bottom of a slab, a window's frame and glass, a lantern's metal and glass");
        add("guide.crystalblocks.dyeing.4", "Colouring multiplies the texture, so dark textures give darker colours");
        add("guide.crystalblocks.dyeing.5", "Other colour sources come from MowLib: the Colour Picker copies a block's colour, the Colour Palette holds several dyes, and Custom Dye holds any colour");
        add("guide.crystalblocks.dyeing.6", "Broken blocks always drop uncoloured");
        add("guide.crystalblocks.dyeing.title", "Dyeing Blocks");
        add("guide.crystalblocks.placing.1", "A beam or column placed onto a coloured one it lines up with takes its colours");
        add("guide.crystalblocks.placing.2", "Corner beams join to beams the same way");
        add("guide.crystalblocks.placing.3", "Placing the second half of a slab gives it the first half's colour; dye either half after");
        add("guide.crystalblocks.placing.4", "Crystal Rails take the colours of the rail they connect to");
        add("guide.crystalblocks.placing.5", "Chain lanterns hung under a chain copy its metal colour");
        add("guide.crystalblocks.placing.6", "To copy every colour of a block onto another, use a Shader");
        add("guide.crystalblocks.placing.title", "Colours When Placing");
        add("guide.crystalblocks.ore_pile.1", "An ore pile takes the colour of the raw ore put into it");
        add("guide.crystalblocks.ore_pile.2", "It keeps that colour when the ore is taken out again");
        add("guide.crystalblocks.ore_pile.3", "Dye it to choose your own colour: it then stops following its ore");
        add("guide.crystalblocks.ore_pile.4", "Sneak + right-click with an empty hand to go back to the ore's colour");
        add("guide.crystalblocks.ore_pile.title", "Ore Pile Colours");
        add("guide.crystalblocks.shader.1", "Sneak + right-click a block with the Shader to save all of its colours, in order");
        add("guide.crystalblocks.shader.2", "Right-click another block to give it the same colours, part by part");
        add("guide.crystalblocks.shader.3", "It holds up to 6 colours: the four corners and two diamonds of its icon show them");
        add("guide.crystalblocks.shader.4", "Made from paper around any dye");
        add("guide.crystalblocks.shader.5", "Craft it on its own to clear its colours");
        add("guide.crystalblocks.shader.title", "Shader");
    }
}
