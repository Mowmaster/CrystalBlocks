NeoForge 26.3.0.94, Minecraft 26.3. I'm coming from 1.20 and JDK 8. Explain new APIs and modern Java features as you use them. I copy code in myself, so give complete, clearly placed snippets.

## Project state
- All blocks are "tintable" with MowLib's tint system (`com.mowmaster.mowlib.tint`): one non-ticking block entity (`CBTintBlockEntity`, MowLib's `mowlib:tint_block_entity`) stores an RGB colour per tint region. MowLib registers the client tint sources for every `IColorableBlock`; this mod doesn't.
- Every dyeable block implements MowLib's `IColorableBlock` (creates the block entity, handles dyeing with leather-armour mixing; MowLib's Color Palette also dyes). Override `getTintRegionCount` / `getTintRegion` / `getRegionForTintIndex` / `getAddedRegion` for multi-region blocks (see `CBTintableSlab`).
- Colouring is free (no dye consumed). There is no washing. Broken blocks always drop at the default colour (plain `dropSelf`, no `copy_components`).
- Shapes done: full block, stairs, two-tone slab, vertical slab, wall, button, pressure plate, vertical column, horizontal column, accented pillar (wall/floor/ceiling), accented pillar cap, connected window.
- Custom Blockbench models with body (tintindex 0) + accent (tintindex 1): extend `CBAccentedBlock`, list the model's element boxes (north-facing) as `CBPixelBox`es (MowLib's `com.mowmaster.mowlib.util.CBPixelBox`), and return the blockstate x/y quarter turns per state. Shapes, click-to-dye-region and datagen rotations all come from those. Hand-made parent models live in `models/block/` and use `texture_one` / `texture_two` (`CBModelTemplates.TEXTURE_ONE/TWO`).
- Window (`CBTintableWindow`, datagen in `CBWindowModels`, not part of the family): facing north/east only; joins to same-facing windows up/down/left/right (left/right = the model's north/south edges). Six hand-made `window_tintable_singlepane_*` models, rotated in-plane with blockstate x rotations, cover all 16 join combinations; `CBWindowModels.choose` picks model + rotation automatically. Corner properties (`up_left` etc.) add generated 2x2 corner frame pieces where both edges are joined but the diagonal window is missing. Blockstate is multipart (window part + corner parts). Frame = region 0 (`tintable_stone`), glass = region 1; the first dye on the glass sets `tinted_glass=true`, swapping `cb_glass` for `tintable_glass` (a reset tool is planned).
- Block sets: each texture is a `CBBlockSet` (record of all 12 shapes) registered with one `CBBlockRegistry.registerSet(name, displayName, CBMaterial)` line and listed in `CBBlockRegistry.SETS`. The set name = base block id = texture file name. `CBMaterial` (STONE/WOOD/METAL) holds map colour, sound, button/plate set type, tool tag and tags.
- Everything loops over `SETS` or the block register: models + windows (`CBBasicModelProvider`), tags, loot (`dropSelf`, slab table for `SlabBlock`), lang (`CBLanguageProvider`, no hand-written en_us.json), creative tab, shape recipes (`shapeRecipes`), client tints (one source per tint region of every `IColorableBlock`), block entity type.
- Adding a texture: PNG + one `registerSet` line + add to `SETS` (+ optional base block recipe). Adding a new shape: block class, a field in `CBBlockSet` (+ `blocks()`), register it in `registerSet`, a `CBTintedBlockFamily` method and a lang suffix in `CBLanguageProvider`.- Datagen: models via `CBTintedBlockFamily` (hand-written `tinted_*` parent models, or `ExtendedModelTemplateBuilder` for generated ones). Recipes and loot tables go through `GatherDataRegistryEntriesEvent`. Each model file must be created only once per datagen run (create shared models before loops).
- Window bends: a window with exactly one in-line window on an east/west side and one on a north/south side becomes an L (`bend` property: none/north_west/north_east/south_east/south_west). Bend models are generated in `CBWindowModels.bendTemplate` for north_west and rotated; for bends, left/right = first/second arm.
- Beams can have a `modelXTurns()` base rotation (chain models are made running north-south) and `turnCount()` 1/2/4 (`turn` property). `connectionPoint(...)` lets another kind of beam snap to a spot when placed against it.
- Chained support beam: renders the plain `bolted_support_beam` plus a generated half-chain (`chain_beam_half.json`, tintindex 1) on each side whose `chain_<side>` flag is on (sides = as the beam stands after its turn). The half-chain follows the beam across its side but never along its own length, so it always starts at the block edge. Chains (vanilla `ChainBlock` or `CHAIN` kind beams) attach only when lined up within half a pixel.
- Colour sources (all MowLib): `mowlib:block_colors` data map, Colour Picker (`mowlib:color_picker`), Custom Dye (`mowlib:custom_dye`), the picked dye recipe. This mod only adds a crafting recipe for the picker (glass bottle + crystal stone). Tinting multiplies the texture, so dark textures give darker results.
- Bolted beams (`CBBoltedBeamBlock`): `Kind` (SQUARE, I_BEAM, CHAIN, CHAIN_MEDIUM, CHAIN_LARGE) decides what lines up; `offset_x/offset_z` place the body in whole pixels; caps have a 6-way `facing`, beams an `axis`; `alwaysUpright()` blocks have neither (facing is always UP). `bestFit` (protected) picks offsets/turn to match a target box. Datagen (`CBBoltedModels`) makes one model copy per position/turn moved by a NeoForge root transform. All bolted/chain/sconce/lantern blocks are listed in `CBBlockRegistry.BOLTED` (creative tab, tags).
- Bolts: models with bolt heads get one extra fixed region (`hasBolts()` in `CBBoltedBeamBlock` / `CBAccentedBlock`): region index = `regionBoxes().size()` (`boltRegion()`), default colour `CBBoltedBeamBlock.BOLT_COLOR` grey, no click area so it is never dyed, and never copied between beams. Bolt faces (elements named `f`) use that tintindex: 2 on support beams and the lantern caps (`hasBolts() = hasPlate()`), 1 on I-beams, the corner support cap and the chain caps. Item models use `getDefaultColor` per tint. Sconces still have untinted parts.
- Wrench on bolted beams: `CBBoltedBeamBlock#rotatedInPlace` turns the beam (turn around its own axis, otherwise facing) and `bestFit`s it back onto its old centre, so an off-centre beam turns in its spot.
- Chains: `CBChainSize` (SMALL, MEDIUM modelled centred at y 10, LARGE) holds footprint, plate and offset properties; `CBChainBeam` / `CBChainBeamCap` take a size via an anonymous subclass overriding `size()`. Chained support beams accept SMALL or MEDIUM (`chainSize()`).
- Torch sconce (`CBSconce`): horizontal `facing`, `torches` 1-3 (right-click with a sconce adds, shears remove and drop one), `lit` (light 15, flame particles), waterloggable; water or wind charge puts it out, torch / flint and steel relights. Drops one sconce per torch (`getDrops`). Models `sconce_torch_single/double/tripple`, textures `sconce_torch` / `sconce_torch_off`.
- Chain lanterns (`CBChainLantern`, an `alwaysUpright` chain-kind beam): small/medium via `size()`, cap versions via `hasPlate()`. Chain lanterns hang under a matching chain beam/cap, a chained support beam's lower side, or a vanilla chain (small), lined up and copying the chain's metal colour; with no chain they stand on the floor (`hanging=false`, models `chain_lantern` / `chain_medium_lantern`) and switch back when a chain is placed above. Caps hang under full-face blocks. Unsupported lanterns fall (`FallingBlockEntity.fall(...).disableDrop()`) and on landing shatter, lighting a fire if lit (`Fallable.onBrokenAfterFall`). `lit` stays on in water; wind charge or shears put it out, torch / flint and steel relights. Glass works like windows (`tinted_glass`). Region 0 metal, region 1 glass; `texture_three` (fasteners, untinted) is metal for now.
- Model conventions: tinted faces need `"tintindex"` (0 = metal/body, 1 = glass/accent); texture keys reference slots with `#` (`"1": "#texture_two"`). Chain-style models are made running north-south with the top at the north end (`modelXTurns() = 3`).
- Tech blocks (`CBTintableTechBlock`, `CBTintableTech3DBlock`): full metal blocks, region 0 stone base, region 1 glowing lines (`tintable_pulsing`). Glow elements use element-level `"light_emission": 15` + `"neoforge_data": { "ambient_occlusion": false }`. Flat version: base faces inset 0.01 under the glow faces (coplanar opaque faces z-fight); click region comes from a 16x16 pattern mapped per face. Raised version: lines stand 1px out of a stone core; a click in the outer layer on exactly one axis is a line.
- Storage: MowLib's `ITintHolder` is what dyeing/picker/tint sources read; MowLib's `CBTintData` holds colours for block entities that extend vanilla containers (the chest and barrel here). `IColorableBlock#usesTintBlockEntity()` false for those, `getDefaultColor(region)` for non-white defaults.
- Chest (`CBTintableChest`, extends vanilla `ChestBlock`): bottom is a block model, lid drawn by `CBTintableChestRenderer` from standalone models (`*_lid_textured`). Diamond/gold on the knob locks it to the placer (diamond: no automation, owner-only breaking; both explosion-proof). Barrel (`CBTintableBarrel`): opens for players or redstone.
- Bulk storage: MowLib's `CBBulkItemHandler` and `CBBulkStorageBlock` (+ block entity, MowLib's `mowlib:bulk_storage` type and item capability). This mod's piles (`Blocks/Storage`) subclass it with shape/tint regions, capacity + item tag in the constructor (`CBIngotPile` c:ingots, `CBLogPile` minecraft:logs, `CBOrePile` c:raw_materials). The ore pile keeps its colour when emptied (auto tint only changes it while ore is in it).
- Shader (`Items/Tools/CBShaderItem`, `onItemUseFirst`): sneak + right-click saves up to 6 region colours (`CBDataComponents.SHADER_COLORS`, List<Integer>, -1 = undyed); right-click applies them in region order (also sets window/lantern `tinted_glass`, ore pile `auto_tint=false`). Item model `items/shader.json` is hand-written (composite of `shader` + `shader_part_0..5`, each tinted by `crystalblocks:shader` = `ClientSide/CBShaderTint`, registered in `CrystalBlocksClient`), so `CBBasicModelProvider#getKnownItems` skips it. Recipes: 8 paper + `#c:dyes`; shader alone = reset.
- Guides (MowLib, hold G over an item): JSON in `assets/crystalblocks/guides/` (tamper, wrench, dyeing, placing, ore_pile, shader); words in `CBLanguageProvider` (`guide.crystalblocks.<scene>.*`). Tinted blocks in scenes use block entity `data` (`{"color": int, "color1": int}`).
- Raised rails (`iron_rails_raised_ne/sw`): elements are pre-squashed (height /√2, shifted along z) so after the 45° model rotation the rail heads meet the flat rails at y 1 and 17.
- Recipes: set blocks only come from the stonecutter, 1:1 within each set's item tag (`CBTags.SET_TAGS`, extras listed per set). Keep stonecutter counts at 1 to avoid dupes. Only stone and log have a recipe for their first block.

- Paths (`Blocks/Path/CBPathBlock`, `CBBlockRegistry.PATHS`): gravel, sand, red sand, clay and mud paths like vanilla's dirt path (turn back into the source block under something solid, drop it). Models reuse `minecraft:block/dirt_path` with the source texture (`CBPathModels`). The tamper (`CBTamperItem`) makes them, and dirt paths. `#crystalblocks:path_blocks` = all paths incl. dirt path.
- Path Runner enchantment (`Enchantments/`): definition from datagen (`CBEnchantments.bootstrap`, registry entry), effect in `CBPathRunner` (player tick: Soul Speed's speed on `#crystalblocks:path_blocks`, half its boot wear). Treasure tag is a hand-written `data/minecraft/tags/enchantment/treasure.json`. Only source: dungeon chests via the `CBDungeonBookModifier` global loot modifier (`Loot/`, data from `CBLootModifierProvider`).

## 26.x notes
- Render layer (solid/cutout/translucent) is chosen per face from the texture's alpha; models no longer set a render type. Use `noOcclusion()` on see-through blocks.
- Multipart blockstates: `MultiPartGenerator.multiPart(block).with(BlockModelGenerators.condition().term(...).term(...), variant)`; chained terms are ANDed.
- `PropertyDispatch.initial(...)` works with up to 5 properties; `BlockModelGenerators.X_ROT_*`, `Y_ROT_*`, `UV_LOCK`, `ROTATION_HORIZONTAL_FACING` are available.
- Textures in datagen are `Material`s (`net.minecraft.client.resources.model.sprite.Material`): `new Material(identifier)`, `TextureMapping.put(slot, material)`.
- `useItemOn` returns `InteractionResult.SUCCESS` / `PASS` / `TRY_WITH_EMPTY_HAND`; damage a tool with `stack.hurtAndBreak(1, player, hand)` (use the `hand` parameter, not `getUsedItemHand()`).
- `updateShape(state, LevelReader, ScheduledTickAccess, pos, direction, neighborPos, neighborState, random)`; schedule ticks through `ScheduledTickAccess`. Block entity save/load uses `ValueOutput` / `ValueInput`.
- Wind charges: `onExplosionHit` with `explosion.canTriggerBlocks()`.
- Loot: `BlockLootSubProvider(Set.of(), FeatureFlags.REGISTRY.allFlags(), context)`; `NumberProvider` is now `ContextIntProvider` (`ContextIntProviders.exactly(n)`).
- Data maps: `DataMapType.builder(...).synced(...)`, registered in `RegisterDataMapTypesEvent`, read with `block.builtInRegistryHolder().getData(TYPE)`.
- Recipe serializers are a `MapCodec` + `StreamCodec`; `CustomRecipe` has a no-arg constructor; NeoForge `getCraftingRemainder(ItemInstance)` returns an `ItemStackTemplate`.

## Ideas, not started
- Item that colours blocks as they're placed (`applyImplicitComponents` / `getAddedRegion` already support it)
- Easier colouring of many blocks at once (the Shader covers copying one block's colours)
- Tool to reset window glass back to `cb_glass` (set `tinted_glass=false`)
- Chisel: right-click swaps a block to the same shape in the next `CBBlockSet` (`withPropertiesOf` + copy block entity colours)
-

## MowLib (shared library)
- This mod depends on MowLib (mod id `mowlib`, package `com.mowmaster.mowlib`), bundled with Jar-in-Jar from
  mavenLocal (range `[0.0.4,1.0.0)`, built against 0.0.7). Source: `Mowmaster/MowLib`, branch `NeoForge-26x`; the
  version this project builds against is the tag matching `prefer` in build.gradle.
- MowLib builds for several Minecraft versions from one set of sources (Stonecutter; currently 26.3 and 26.1.2) and
  publishes each under its own Maven name: `com.mowmaster.mowlib:mowlib-<minecraft version>` (`mowlib-26.3`,
  `mowlib-26.1.2`). build.gradle asks for `name: "mowlib-${minecraft_version}"` (double quotes, so Gradle fills in
  the version). The old single name `com.mowmaster.mowlib:mowlib` is gone (0.0.4 and earlier only).
- This mod is still 26.3 only (not on Stonecutter yet).
- Before writing a shared system (tinting, storage, filters, transport, paging, knapping, bonus drops, tooltips,
  renderers...), clone MowLib and check whether it already exists there. Use it; don't copy it into this mod.
- Don't edit MowLib from this project's session. If something belongs in MowLib, or MowLib needs a change, write
  it up as a `mowlib-from-<mod id>.zip` (MowLib files + notes + migration), the same way as before.
- Code for MowLib must compile for every version MowLib builds (26.3 and 26.1.2). When an extraction uses an API
  that differs between them, say so in its NOTES.md and give the 26.1.2 version if known (NeoForge branch `26.1.x`),
  so the MowLib session can add a version comment. MowLib's CLAUDE.md ("Versions (Stonecutter)") lists the
  differences it already handles.
- Open proposal: `mowlib-from-crystalblocks.zip` adds `CBBulkStorageBlock#onContentsChanged`. Once MowLib has it,
  `CBOrePile` overrides it and drops its random ticks and `attack` override.
- MowLib's CLAUDE.md lists what it contains and its rules. When MowLib updates, read its `CHANGELOG.md` (the "Check" lines) and refactor here.
- From MowLib 0.0.4: horizontal facing helpers come from `com.mowmaster.mowlib.block.HorizontalFacing` (`FACING`,
  `quarterTurns`, `rotate`, `mirror`; `CBPixelBox.quarterTurns` is deprecated). Six-way models built facing up (barrel,
  bolted beams) turn with `CBPixelBox.xQuarterTurnsFromUp` / `yQuarterTurnsFromUp` / `rotateFromUp`. This mod doesn't use MowLib's filters, work cards or their
  tools.
- Moved to MowLib (deleted here): `IColorableBlock`, `ITintHolder`, `CBTintData`, `CBTintBlockEntity`, `CBPixelBox`,
  `CBBulkItemHandler`, `CBBulkStorageBlock(Entity)`, the colour picker, custom dye, picked dye recipe, block colour
  data map and the tint source. Registry aliases in `CBBlockEntityRegistry` and `CBItemRegistry` map the old
  `crystalblocks:` ids (tint_block_entity, bulk_storage, color_picker, custom_dye) to MowLib's, so old worlds load.

## Working with Claude
- Deliver changes as a zip of whole files at their repo paths (plus a DELETE.txt listing files to remove), not as snippets to paste.
- Pull and read the repo only; never commit or push. I handle git.
- For simple model fixes (a missing `tintindex`, `#`, texture key), just tell me the line to change; only send a model file when the geometry changes.
- A stop hook flags my local merge commit `98f7959` as unverified; ignore it (don't amend or push).
- To check 26.3 APIs, clone the public `neoforged/neoforge` repo (branch `26.3.x`; `26.1.x` for 26.1.2, e.g. code going into MowLib) and read the 26.3 porting primer in `neoforged/.github` (`primers/26.3/index.md`; 26.1 and 26.2 primers cover earlier changes). NeoForge's docs are in the public `neoforged/Documentation` repo (`docs/`).
