package com.mowmaster.crystalblocks.Items;

import com.mowmaster.crystalblocks.CBReferences;
import com.mowmaster.mowlib.MowLibReferences;
import com.mowmaster.crystalblocks.Items.Tools.BaseChisel;
import com.mowmaster.crystalblocks.Items.Tools.CBShaderItem;
import com.mowmaster.crystalblocks.Items.Tools.CBTamperItem;
import com.mowmaster.crystalblocks.Items.Tools.CBWrenchItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CBItemRegistry {

    public static final DeferredRegister.Items CBITEMS = DeferredRegister.createItems(CBReferences.MODID);

    // The colour picker and custom dye now come from MowLib (MowLibItems). These aliases turn the old crystalblocks:
    // items in saved worlds (inventories, chests) into MowLib's.
    static
    {
        CBITEMS.addAlias(CBReferences.id("color_picker"), MowLibReferences.id("color_picker"));
        CBITEMS.addAlias(CBReferences.id("custom_dye"), MowLibReferences.id("custom_dye"));
    }

    public static final DeferredItem<Item> CRYSTAL_CHISEL_BASE = CBITEMS.registerItem("base_chisel", properties -> new BaseChisel(properties.durability(100)));
    // Makes paths; as durable as an iron shovel
    public static final DeferredItem<Item> TAMPER = CBITEMS.registerItem("tamper_tool", properties -> new CBTamperItem(properties.durability(250)));
    // Turns blocks; no durability
    public static final DeferredItem<Item> WRENCH = CBITEMS.registerItem("wrench", properties -> new CBWrenchItem(properties.stacksTo(1)));
    // Copies all of a block's tints and pastes them onto other blocks; one per stack, since each holds its own colours
    public static final DeferredItem<Item> SHADER = CBITEMS.registerItem("shader", properties -> new CBShaderItem(properties.stacksTo(1)));


    public static void register(IEventBus eventBus)
    {
        CBITEMS.register(eventBus);
    }
}
