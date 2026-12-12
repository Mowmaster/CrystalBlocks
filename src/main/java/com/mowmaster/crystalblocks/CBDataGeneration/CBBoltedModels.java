package com.mowmaster.crystalblocks.CBDataGeneration;

import com.mowmaster.mowlib.tint.IColorableBlock;
import com.mowmaster.mowlib.util.CBPixelBox;
import com.mowmaster.mowlib.block.HorizontalFacing;

import com.mowmaster.crystalblocks.Blocks.CBBlockRegistry;
import com.mowmaster.crystalblocks.Blocks.Colorable.*;
import com.mowmaster.crystalblocks.CBReferences;
import net.minecraft.client.color.item.Dye;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.MultiPartGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.*;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.generators.template.ExtendedModelTemplateBuilder;
import net.neoforged.neoforge.common.util.TransformationHelper;
import org.joml.Quaternionf;

import javax.annotation.Nullable;
import java.util.*;
import java.util.function.Function;

// Models and blockstates for the bolted supports and chains (fixed metal + stone / metal + log textures)
public class CBBoltedModels
{
    // Which hand-made model a state uses, a name for its copies, and any extra quarter turns around the beam's
    // length (e.g. half a turn to show a one-sided part on the other side)
    public record ModelChoice(String name, Identifier parent, int extraTurns) {}

    public static void generate(BlockModelGenerators blockModels)
    {
        TextureMapping metalAndStone = textures("tintable_metal", "tintable_stone");
        TextureMapping metalAndLog = textures("tintable_metal", "tintable_log_one");
        TextureMapping metalOnly = textures("tintable_metal", "tintable_metal");

        cornerSupportCap(blockModels, (CBAccentedPillarCap) CBBlockRegistry.BOLTED_CORNER_SUPPORT_CAP.get(), metalAndStone);
        beam(blockModels, (CBBoltedBeamBlock) CBBlockRegistry.BOLTED_I_BEAM.get(), model("bolted_i_beam"), metalAndStone);
        beam(blockModels, (CBBoltedBeamBlock) CBBlockRegistry.BOLTED_I_BEAM_CAP.get(), model("bolted_i_beam_cap"), metalAndStone);
        beam(blockModels, (CBBoltedBeamBlock) CBBlockRegistry.BOLTED_SUPPORT_BEAM.get(), model("bolted_support_beam"), metalAndLog);
        beam(blockModels, (CBBoltedBeamBlock) CBBlockRegistry.BOLTED_SUPPORT_BEAM_CAP.get(), model("bolted_support_beam_cap"), metalAndLog);
        beam(blockModels, (CBBoltedBeamBlock) CBBlockRegistry.CHAIN_BEAM.get(), model("chain_beam"), metalOnly);
        beam(blockModels, (CBBoltedBeamBlock) CBBlockRegistry.CHAIN_BEAM_CAP.get(), model("chain_beam_cap"), metalOnly);

        beam(blockModels, (CBBoltedBeamBlock) CBBlockRegistry.CHAIN_BEAM_MEDIUM.get(), model("chain_beam_medium"), metalOnly);
        beam(blockModels, (CBBoltedBeamBlock) CBBlockRegistry.CHAIN_BEAM_MEDIUM_CAP.get(), model("chain_beam_medium_cap"), metalOnly);
        beam(blockModels, (CBBoltedBeamBlock) CBBlockRegistry.CHAIN_BEAM_LARGE.get(), model("chain_beam_large"), metalOnly);
        beam(blockModels, (CBBoltedBeamBlock) CBBlockRegistry.CHAIN_BEAM_LARGE_CAP.get(), model("chain_beam_large_cap"), metalOnly);
        chainedSupportBeam(blockModels, (CBChainedSupportBeam) CBBlockRegistry.CHAINED_SUPPORT_BEAM_MEDIUM.get(),
                model("bolted_support_beam"), model("chain_beam_medium_half"), metalAndLog);

        // The chained support beam: the plain support beam plus half a chain on each joined side
        chainedSupportBeam(blockModels, (CBChainedSupportBeam) CBBlockRegistry.CHAINED_SUPPORT_BEAM.get(),
                model("bolted_support_beam"), model("chain_beam_half"), metalAndLog);

        sconce(blockModels, (CBSconce) CBBlockRegistry.SCONCE_TORCH.get());
        lantern(blockModels, (CBChainLantern) CBBlockRegistry.CHAIN_LANTERN.get(),
                model("chain_lantern_hanging"), model("chain_lantern"));
        lantern(blockModels, (CBChainLantern) CBBlockRegistry.CHAIN_LANTERN_CAP.get(),
                model("chain_lantern_hanging_cap"), null);
        lantern(blockModels, (CBChainLantern) CBBlockRegistry.CHAIN_LANTERN_MEDIUM.get(),
                model("chain_medium_lantern_hanging"), model("chain_medium_lantern"));
        lantern(blockModels, (CBChainLantern) CBBlockRegistry.CHAIN_LANTERN_MEDIUM_CAP.get(),
                model("chain_medium_lantern_hanging_cap"), null);

        techBlock(blockModels, CBBlockRegistry.TINTABLE_BLOCK_TECH.get(), CBModelTemplates.BLOCK_TECH);
        techBlock(blockModels, CBBlockRegistry.TINTABLE_BLOCK_TECH_3D.get(), CBModelTemplates.BLOCK_TECH_3D);

        CBStorageModels.generate(blockModels);
        CBRailModels.generate(blockModels);
    }

    // A single plain model; the "_textured" suffix keeps it from having the same name as the hand-made parent
    private static void techBlock(BlockModelGenerators blockModels, Block block, ModelTemplate template)
    {
        Identifier model = template.create(ModelLocationUtils.getModelLocation(block, "_textured"),
                textures("tintable_stone", "tintable_pulsing"), blockModels.modelOutput);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(block, BlockModelGenerators.plainVariant(model)));
        tintedItem(blockModels, block, model, 2);
    }

    // One model copy per position, with clear and with tintable glass, moved into place with a root transform like
    // the beams. Chain lanterns also get a standing copy, chosen by "hanging". Lit and waterlogged don't change the
    // model (the flame is a particle), so the blockstate ignores them.
    private static void lantern(BlockModelGenerators blockModels, CBChainLantern lantern, Identifier hangingParent,
                                @Nullable Identifier standingParent)
    {
        Material metal = new Material(Identifier.fromNamespaceAndPath(CBReferences.MODID, "block/tintable_metal"));
        BlockState item = lantern.defaultBlockState();
        Identifier itemModel = null;
        // Caps only ever hang
        boolean[] hangingValues = standingParent == null ? new boolean[] { true } : new boolean[] { true, false };

        MultiPartGenerator blockState = MultiPartGenerator.multiPart(lantern);
        for (int x = lantern.minOffsetX(); x <= lantern.maxOffsetX(); x++)
        {
            for (int z = lantern.minOffsetZ(); z <= lantern.maxOffsetZ(); z++)
            {
                for (boolean hanging : hangingValues)
                {
                    for (boolean tinted : new boolean[] { false, true })
                    {
                        Material glass = new Material(Identifier.fromNamespaceAndPath(CBReferences.MODID,
                                "block/" + (tinted ? "tintable_glass" : "cb_glass")));
                        TextureMapping textures = TextureMapping.cube(metal)
                                .put(CBModelTemplates.TEXTURE_ONE, metal)
                                .put(CBModelTemplates.TEXTURE_TWO, glass)
                                // Untinted fastener texture; metal for now
                                .put(CBModelTemplates.TEXTURE_THREE, metal);

                        Vec3 translation = lantern.modelTranslation(x, z, 0);
                        String suffix = (hanging ? "" : "_standing") + "_x" + x + "_z" + z + (tinted ? "_tinted" : "");
                        Identifier model = ExtendedModelTemplateBuilder.builder()
                                .parent(hanging ? hangingParent : standingParent)
                                .requiredTextureSlot(TextureSlot.PARTICLE)
                                .requiredTextureSlot(CBModelTemplates.TEXTURE_ONE)
                                .requiredTextureSlot(CBModelTemplates.TEXTURE_TWO)
                                .requiredTextureSlot(CBModelTemplates.TEXTURE_THREE)
                                .rootTransforms(transform -> transform
                                        .translation((float) translation.x / 16, (float) translation.y / 16, (float) translation.z / 16)
                                        .rotation(lantern.rootRotation(0))
                                        .origin(TransformationHelper.TransformOrigin.CENTER))
                                .build()
                                .create(ModelLocationUtils.getModelLocation(lantern, suffix), textures, blockModels.modelOutput);

                        var condition = BlockModelGenerators.condition()
                                .term(lantern.offsetXProperty(), x)
                                .term(lantern.offsetZProperty(), z)
                                .term(CBChainLantern.TINTED_GLASS, tinted);
                        if (standingParent != null) condition = condition.term(CBChainLantern.HANGING, hanging);
                        blockState.with(condition, BlockModelGenerators.plainVariant(model));

                        if (hanging && !tinted && x == lantern.offsetX(item) && z == lantern.offsetZ(item)) itemModel = model;
                    }
                }
            }
        }
        blockModels.blockStateOutput.accept(blockState);

        // The item is the hanging lantern at its default position, with clear glass
        tintedItem(blockModels, lantern, itemModel, lantern.getTintRegionCount());
    }
    // Six models (1-3 torches, lit and unlit textures), turned for the facing
    private static void sconce(BlockModelGenerators blockModels, CBSconce sconce)
    {
        ModelTemplate[] templates = { CBModelTemplates.SCONCE_SINGLE, CBModelTemplates.SCONCE_DOUBLE, CBModelTemplates.SCONCE_TRIPLE };
        // [torches - 1][0 = unlit, 1 = lit]
        Identifier[][] models = new Identifier[3][2];
        for (int torches = 1; torches <= 3; torches++)
        {
            for (int lit = 0; lit < 2; lit++)
            {
                String suffix = (lit == 1 ? "_lit_" : "_unlit_") + torches;
                TextureMapping textures = textures("tintable_metal", lit == 1 ? "sconce_torch" : "sconce_torch_off");
                models[torches - 1][lit] = templates[torches - 1].create(
                        ModelLocationUtils.getModelLocation(sconce, suffix), textures, blockModels.modelOutput);
            }
        }

        // waterlogged isn't listed: it doesn't change the model
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(sconce)
                .with(PropertyDispatch.initial(CBSconce.FACING, CBSconce.TORCHES, CBSconce.LIT)
                        .generate((facing, torches, lit) ->
                                rotated(models[torches - 1][lit ? 1 : 0], 0, HorizontalFacing.quarterTurns(facing)))));

        // The item is a single lit sconce
        tintedItem(blockModels, sconce, models[0][1], 1);
    }

    // Same blockstate as the accented cap, asking the block for its rotations (this one has an extra half turn)
    private static void cornerSupportCap(BlockModelGenerators blockModels, CBAccentedPillarCap cap, TextureMapping textures)
    {
        // A suffix keeps the generated model from having the same name as the hand-made one it's built from
        Identifier model = CBModelTemplates.BOLTED_CORNER_SUPPORT_CAP.create(
                ModelLocationUtils.getModelLocation(cap, "_textured"), textures, blockModels.modelOutput);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(cap)
                .with(PropertyDispatch.initial(CBAccentedPillarCap.FACING, CBAccentedPillarCap.HALF)
                        .generate((facing, half) -> {
                            BlockState state = cap.defaultBlockState()
                                    .setValue(CBAccentedPillarCap.FACING, facing)
                                    .setValue(CBAccentedPillarCap.HALF, half);
                            return rotated(model, cap.xQuarterTurns(state), cap.yQuarterTurns(state));
                        })));
        tintedItem(blockModels, cap, model, cap.getTintRegionCount());
    }

    // One model per set (the hand-made corner_beam with the set's texture), turned by the blockstate for each
    // facing and half. CBCornerBeam works out the same rotations for its shape, so the two always agree.
    public static void cornerBeam(BlockModelGenerators blockModels, CBCornerBeam corner, TextureMapping textures)
    {
        Identifier model = CBModelTemplates.CORNER_BEAM.create(corner, textures, blockModels.modelOutput);
        blockModels.blockStateOutput.accept(MultiVariantGenerator.dispatch(corner)
                .with(PropertyDispatch.initial(CBCornerBeam.FACING, CBCornerBeam.HALF)
                        .generate((facing, half) -> {
                            BlockState state = corner.defaultBlockState()
                                    .setValue(CBCornerBeam.FACING, facing)
                                    .setValue(CBCornerBeam.HALF, half);
                            return rotated(model, CBCornerBeam.xQuarterTurns(state), CBCornerBeam.yQuarterTurns(state));
                        })));
        tintedItem(blockModels, corner, model, 1);
    }

    // A beam that always uses the same hand-made model
    public static void beam(BlockModelGenerators blockModels, CBBoltedBeamBlock beam, Identifier parent, TextureMapping textures)
    {
        beam(blockModels, beam, state -> new ModelChoice("", parent, 0), textures);
    }

    // One multipart entry per block state, each using a copy of its hand-made model moved and turned into place
    // by a NeoForge root transform, then rotated for the facing by the blockstate.
    public static void beam(BlockModelGenerators blockModels, CBBoltedBeamBlock beam, Function<BlockState, ModelChoice> modelFor,
                            TextureMapping textures)
    {
        // Model copies, created the first time a state needs them so each file is only written once
        Map<String, Identifier> copies = new HashMap<>();

        MultiPartGenerator blockState = MultiPartGenerator.multiPart(beam);
        for (BlockState state : beam.getStateDefinition().getPossibleStates())
        {
            var condition = BlockModelGenerators.condition()
                    .term(beam.offsetXProperty(), beam.offsetX(state))
                    .term(beam.offsetZProperty(), beam.offsetZ(state));
            if (beam.isCap()) condition = condition.term(CBBoltedBeamBlock.FACING, beam.facing(state));
            else condition = condition.term(CBBoltedBeamBlock.AXIS, beam.facing(state).getAxis());
            if (beam.turnProperty() != null) condition = condition.term(beam.turnProperty(), beam.turn(state));

            Identifier model = modelCopy(blockModels, beam, state, modelFor.apply(state), textures, copies);
            blockState.with(condition, rotated(model, beam.xQuarterTurns(state), beam.yQuarterTurns(state)));
        }
        blockModels.blockStateOutput.accept(blockState);

        // The item shows the beam in its default (centred, upright, unturned) state
        BlockState item = beam.defaultBlockState();
        Identifier itemModel = modelCopy(blockModels, beam, item, modelFor.apply(item), textures, copies);
        tintedItem(blockModels, beam, itemModel, beam.getTintRegionCount());
    }

    // The beam part is the plain support beam, added once per position, turn and axis (the chain flags don't
    // move it). Each side then gets a half-chain part, drawn whenever that side's chain flag is on.
    private static void chainedSupportBeam(BlockModelGenerators blockModels, CBChainedSupportBeam beam,
                                           Identifier beamModel, Identifier chainModel, TextureMapping textures)
    {
        Map<String, Identifier> copies = new HashMap<>();
        Set<String> added = new HashSet<>();
        MultiPartGenerator blockState = MultiPartGenerator.multiPart(beam);

        for (BlockState state : beam.getStateDefinition().getPossibleStates())
        {
            int x = beam.offsetX(state);
            int z = beam.offsetZ(state);
            int turn = beam.turn(state);
            Direction.Axis axis = beam.facing(state).getAxis();
            if (!added.add(x + "_" + z + "_" + turn + "_" + axis)) continue;

            int xTurns = beam.xQuarterTurns(state);
            int yTurns = beam.yQuarterTurns(state);

            // The beam
            Identifier beamCopy = modelCopy(blockModels, beam, state, new ModelChoice("", beamModel, 0), textures, copies);
            blockState.with(
                    BlockModelGenerators.condition()
                            .term(beam.offsetXProperty(), x)
                            .term(beam.offsetZProperty(), z)
                            .term(CBBoltedBeamBlock.AXIS, axis)
                            .term(beam.turnProperty(), turn),
                    rotated(beamCopy, xTurns, yTurns));

            // A half-chain per side, only when a chain joins that side
            for (Direction side : CBChainedSupportBeam.CHAIN_SIDES)
            {
                Vec3 translation = beam.chainModelTranslation(state, side);
                String key = "_chain_" + side.getSerializedName()
                        + "_x" + pixels(translation.x) + "_y" + pixels(translation.y) + "_z" + pixels(translation.z);
                Identifier chainCopy = copies.computeIfAbsent(key, name -> chainTemplate(chainModel, translation, CBChainedSupportBeam.chainTurns(side))
                        .create(ModelLocationUtils.getModelLocation(beam, name), textures, blockModels.modelOutput));

                blockState.with(
                        BlockModelGenerators.condition()
                                .term(beam.offsetXProperty(), x)
                                .term(beam.offsetZProperty(), z)
                                .term(CBBoltedBeamBlock.AXIS, axis)
                                .term(beam.turnProperty(), turn)
                                .term(CBChainedSupportBeam.chainProperty(side), true),
                        rotated(chainCopy, xTurns, yTurns));
            }
        }
        blockModels.blockStateOutput.accept(blockState);

        // The item is the plain beam, centred and upright
        BlockState item = beam.defaultBlockState();
        Identifier itemModel = modelCopy(blockModels, beam, item, new ModelChoice("", beamModel, 0), textures, copies);
        tintedItem(blockModels, beam, itemModel, beam.getTintRegionCount());
    }

    // The south half-chain, turned round to its side and moved across with the beam (same maths as chainBox)
    private static ModelTemplate chainTemplate(Identifier parent, Vec3 translation, int quarterTurns)
    {
        return ExtendedModelTemplateBuilder.builder()
                .parent(parent)
                .requiredTextureSlot(TextureSlot.PARTICLE)
                .requiredTextureSlot(CBModelTemplates.TEXTURE_ONE)
                .requiredTextureSlot(CBModelTemplates.TEXTURE_TWO)
                .rootTransforms(transform -> transform
                        .translation((float) translation.x / 16, (float) translation.y / 16, (float) translation.z / 16)
                        // -90 = clockwise seen from above, the same direction as CBPixelBox.rotateY(1)
                        .rotation(0, -90f * quarterTurns, 0, true)
                        .origin(TransformationHelper.TransformOrigin.CENTER))
                .build();
    }

    // A pixel amount for a model file name: 2 -> "2", -2 -> "m2", 0.5 -> "0p5"
    private static String pixels(double value)
    {
        String text = value == Math.rint(value) ? String.valueOf((int) value) : String.valueOf(value);
        return text.replace("-", "m").replace(".", "p");
    }

    // The copy of the chosen model for this state's position and turn (made if it doesn't exist yet)
    private static Identifier modelCopy(BlockModelGenerators blockModels, CBBoltedBeamBlock beam, BlockState state,
                                        ModelChoice choice, TextureMapping textures, Map<String, Identifier> copies)
    {
        int x = beam.offsetX(state);
        int z = beam.offsetZ(state);
        int turn = beam.turn(state);
        String suffix = choice.name() + "_x" + x + "_z" + z + "_t" + turn + (choice.extraTurns() != 0 ? "_r" + choice.extraTurns() : "");

        return copies.computeIfAbsent(suffix, key -> {
            // The extra turns only spin the model; the position still follows the beam's own turn
            Vec3 translation = beam.modelTranslation(x, z, turn);
            Quaternionf rotation = beam.rootRotation(turn + choice.extraTurns());
            ModelTemplate template = ExtendedModelTemplateBuilder.builder()
                    .parent(choice.parent())
                    .requiredTextureSlot(TextureSlot.PARTICLE)
                    .requiredTextureSlot(CBModelTemplates.TEXTURE_ONE)
                    .requiredTextureSlot(CBModelTemplates.TEXTURE_TWO)
                    .rootTransforms(transform -> transform
                            // Root transforms are in block units: 1 pixel = 1/16
                            .translation((float) translation.x / 16, (float) translation.y / 16, (float) translation.z / 16)
                            .rotation(rotation)
                            .origin(TransformationHelper.TransformOrigin.CENTER))
                    .build();
            return template.create(ModelLocationUtils.getModelLocation(beam, key), textures, blockModels.modelOutput);
        });
    }

    // Item with every tint index at the block's default colour: white for dyeable regions, grey for bolts.
    // Item tints are 0xAARRGGBB, so the 0xFF000000 makes the colour opaque.
    private static void tintedItem(BlockModelGenerators blockModels, Block block, Identifier model, int tintCount)
    {
        ItemTintSource[] tints = new ItemTintSource[tintCount];
        for (int index = 0; index < tintCount; index++)
        {
            int color = block instanceof IColorableBlock colorable ? colorable.getDefaultColor(index) : 0xFFFFFF;
            tints[index] = new Dye(0xFF000000 | color);
        }
        blockModels.itemModelOutput.accept(block.asItem(), ItemModelUtils.tintedModel(model, tints));
    }

    // x first, then y, the same order the game applies them
    private static MultiVariant rotated(Identifier model, int xQuarterTurns, int yQuarterTurns)
    {
        MultiVariant variant = BlockModelGenerators.plainVariant(model);
        variant = switch (xQuarterTurns % 4)
        {
            case 1 -> variant.with(BlockModelGenerators.X_ROT_90);
            case 2 -> variant.with(BlockModelGenerators.X_ROT_180);
            case 3 -> variant.with(BlockModelGenerators.X_ROT_270);
            default -> variant;
        };
        return switch (yQuarterTurns % 4)
        {
            case 1 -> variant.with(BlockModelGenerators.Y_ROT_90);
            case 2 -> variant.with(BlockModelGenerators.Y_ROT_180);
            case 3 -> variant.with(BlockModelGenerators.Y_ROT_270);
            default -> variant;
        };
    }

    // texture_one = metal, texture_two = the beam's main material
    public static TextureMapping textures(String one, String two)
    {
        Material first = new Material(Identifier.fromNamespaceAndPath(CBReferences.MODID, "block/" + one));
        Material second = new Material(Identifier.fromNamespaceAndPath(CBReferences.MODID, "block/" + two));
        return TextureMapping.cube(first)
                .put(CBModelTemplates.TEXTURE_ONE, first)
                .put(CBModelTemplates.TEXTURE_TWO, second);
    }

    private static Identifier model(String name)
    {
        return Identifier.fromNamespaceAndPath(CBReferences.MODID, "block/" + name);
    }

    // A plain centred 8x8 column using #texture_one with tint 0. Generated once and shared by every set's column copies.
    public static Identifier columnTemplate(BlockModelGenerators blockModels)
    {
        CBPixelBox box = CBBoltedSupportBeam.FOOTPRINT;
        ModelTemplate template = ExtendedModelTemplateBuilder.builder()
                .parent(Identifier.withDefaultNamespace("block/block"))
                .element(element -> element
                        .from((float) box.minX(), (float) box.minY(), (float) box.minZ())
                        .to((float) box.maxX(), (float) box.maxY(), (float) box.maxZ())
                        .allFaces((direction, face) -> face
                                .texture(CBModelTemplates.TEXTURE_ONE)
                                .tintindex(0)
                                // The ends always reach the block's edge; the sides only do at some positions
                                .cullface(direction.getAxis().isVertical() ? direction : null)))
                .build();
        Identifier id = model("column_template");
        template.create(id, TextureMapping.cube(new Material(id)), blockModels.modelOutput);
        return id;
    }
}