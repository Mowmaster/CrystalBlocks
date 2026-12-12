package com.mowmaster.crystalblocks.Items.Tools;

import com.mowmaster.crystalblocks.Blocks.Colorable.CBChainLantern;
import com.mowmaster.crystalblocks.Blocks.Colorable.CBTintableWindow;
import com.mowmaster.crystalblocks.Blocks.Storage.CBOrePile;
import com.mowmaster.crystalblocks.Items.CBDataComponents;
import com.mowmaster.mowlib.tint.CBTintBlockEntity;
import com.mowmaster.mowlib.tint.IColorableBlock;
import com.mowmaster.mowlib.tint.ITintHolder;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

// Shader: copies every tint of one block and pastes them onto others, region by region in the same order.
// - Sneak + right-click a colourable block: saves its colours (up to MAX_COLORS) in the SHADER_COLORS component
// - Right-click another colourable block: region 0 gets colour 0, region 1 colour 1, ... A region that was left
//   undyed on the copied block is set back to undyed (its default colour). Extra colours or extra regions are skipped.
// - Crafting it on its own clears it (a shapeless recipe whose result has no component)
// The item model (items/shader.json) shows the saved colours: 4 corner triangles (colours 1-4) and the two nested
// diamonds in the middle (5 and 6), greyscale while empty (ClientSide/CBShaderTint).
public class CBShaderItem extends Item
{
    public static final int MAX_COLORS = 6;

    public CBShaderItem(Properties properties)
    {
        super(properties);
    }

    // onItemUseFirst (a NeoForge addition) runs BEFORE the clicked block's useItemOn. The shader has to go first:
    // otherwise right-clicking a chest would open it, and dyeable blocks would treat the click as "not a dye".
    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context)
    {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        // "instanceof X name" (pattern matching, Java 16) checks the type and gives a typed variable in one go
        if (!(state.getBlock() instanceof IColorableBlock colorable)
                || !(level.getBlockEntity(pos) instanceof ITintHolder holder)) return InteractionResult.PASS;

        Player player = context.getPlayer(); // null for a block (e.g. another mod's deployer) using the item
        boolean copy = player != null && player.isSecondaryUseActive();
        List<Integer> saved = stack.get(CBDataComponents.SHADER_COLORS);

        if (copy) return copyFrom(stack, colorable, holder, level, pos, player);
        // Nothing saved yet: let the block react as usual (open a chest...)
        if (saved == null || saved.isEmpty()) return InteractionResult.PASS;
        return applyTo(saved, state, colorable, holder, level, pos, player);
    }

    private static InteractionResult copyFrom(ItemStack stack, IColorableBlock colorable, ITintHolder holder,
                                              Level level, BlockPos pos, Player player)
    {
        if (!level.isClientSide())
        {
            int count = Math.min(colorable.getTintRegionCount(), MAX_COLORS);
            List<Integer> colors = new ArrayList<>();
            for (int region = 0; region < count; region++) colors.add(holder.getColor(region));
            stack.set(CBDataComponents.SHADER_COLORS, List.copyOf(colors));
            level.playSound(null, pos, SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1f, 1f);
            player.sendOverlayMessage(Component.translatable("message.crystalblocks.shader.copied", count));
        }
        // SUCCESS on both sides so the client swings the arm and doesn't also try the block's own click
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult applyTo(List<Integer> saved, BlockState state, IColorableBlock colorable,
                                             ITintHolder holder, Level level, BlockPos pos, Player player)
    {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        int count = Math.min(colorable.getTintRegionCount(), saved.size());

        // Same rules as dyeing by hand. The state changes first: the block stays the same, so its block entity
        // (and every colour in it) is kept, and the colour updates below are sent with the new state.
        BlockState newState = state;
        Block block = state.getBlock();
        if (block instanceof CBTintableWindow || block instanceof CBChainLantern)
        {
            // Coloured glass swaps the clear glass texture for the tintable one (both classes use the same property)
            int glass = CBTintableWindow.GLASS_REGION;
            if (glass < count && saved.get(glass) != CBTintBlockEntity.UNDYED)
                newState = newState.setValue(CBTintableWindow.TINTED_GLASS, true);
        }
        if (block instanceof CBOrePile && saved.get(0) != CBTintBlockEntity.UNDYED)
        {
            // A chosen colour, so the heap stops following its ore
            newState = newState.setValue(CBOrePile.AUTO_TINT, false);
        }
        if (newState != state) level.setBlock(pos, newState, Block.UPDATE_ALL);

        int changed = 0;
        for (int region = 0; region < count; region++)
        {
            // saved.get returns an Integer (a boxed int); comparing with != against an int unboxes it, so this
            // compares the values. (Two Integer objects compared with != would compare references instead!)
            int color = saved.get(region);
            if (holder.getColor(region) != color)
            {
                holder.setColor(region, color);
                changed++;
            }
        }
        if (changed > 0 || newState != state) level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 1f, 1f);
        if (player != null) player.sendOverlayMessage(Component.translatable("message.crystalblocks.shader.applied", count));
        return InteractionResult.SUCCESS;
    }

    // The saved colours, each line drawn in its own colour
    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag)
    {
        super.appendHoverText(stack, context, display, tooltip, flag);
        List<Integer> saved = stack.get(CBDataComponents.SHADER_COLORS);
        if (saved == null || saved.isEmpty())
        {
            tooltip.accept(Component.translatable("tooltip.crystalblocks.shader.empty").withStyle(ChatFormatting.GRAY));
        }
        else
        {
            for (int i = 0; i < saved.size(); i++)
            {
                int color = saved.get(i);
                Component value = color == CBTintBlockEntity.UNDYED
                        ? Component.translatable("tooltip.crystalblocks.shader.default").withStyle(ChatFormatting.GRAY)
                        // %06X = the number in upper-case hex, padded with zeros to 6 digits; withColor draws it in that colour
                        : Component.literal(String.format("#%06X", color)).withColor(color);
                tooltip.accept(Component.translatable("tooltip.crystalblocks.shader.color", i + 1, value));
            }
            tooltip.accept(Component.translatable("tooltip.crystalblocks.shader.apply").withStyle(ChatFormatting.GRAY));
        }
        tooltip.accept(Component.translatable("tooltip.crystalblocks.shader.copy").withStyle(ChatFormatting.GRAY));
    }
}
