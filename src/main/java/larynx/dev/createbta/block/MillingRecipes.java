package larynx.dev.createbta.block;

import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.IItemConvertible;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class MillingRecipes {
	private static final int WHITE_DYE = 15;

	private static final Map<Item, ItemStack> RECIPES = new HashMap<>();

	private MillingRecipes() {
	}

	public static void register(IItemConvertible input, ItemStack output) {
		RECIPES.put(input.asItem(), output);
	}

	/** @return a fresh copy of what one of the given items gets ground into */
	public static @Nullable ItemStack find(@Nullable ItemStack input) {
		ItemStack output = input == null ? null : RECIPES.get(input.getItem());
		return output == null ? null : output.copy();
	}

	public static void init() {
		register(Blocks.COBBLE_STONE, new ItemStack(Blocks.GRAVEL));
		register(Blocks.GRAVEL, new ItemStack(Blocks.SAND));
		register(Blocks.SANDSTONE, new ItemStack(Blocks.SAND, 4));
		register(Items.BONE, new ItemStack(Items.DYE, 5, WHITE_DYE));
		register(Items.SUGARCANE, new ItemStack(Items.DUST_SUGAR, 2));
		register(Items.WHEAT, new ItemStack(Items.DOUGH));
	}
}
