package larynx.dev.cogwork;

import larynx.dev.cogwork.block.MillingRecipes;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import turniplabs.halplibe.helper.RecipeBuilder;
import turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderShaped;

final class CogworkRecipes {
	private static final String PLANKS = "minecraft:planks";

	private CogworkRecipes() {
	}

	static void initNamespace() {
		RecipeBuilder.initNameSpace(Cogwork.MOD_ID);
	}

	static void register() {
		MillingRecipes.init();

		shaped("I", "I")
			.addInput('I', Items.INGOT_IRON)
			.create("shaft", new ItemStack(CogworkBlocks.SHAFT, 8));
		shaped(" P ", "PSP", " P ")
			.addInput('P', PLANKS).addInput('S', CogworkBlocks.SHAFT)
			.create("cogwheel", new ItemStack(CogworkBlocks.COGWHEEL, 2));
		shaped("PPP", "PCP", "PPP")
			.addInput('P', PLANKS).addInput('C', CogworkBlocks.COGWHEEL)
			.create("large_cogwheel", new ItemStack(CogworkBlocks.LARGE_COGWHEEL));
		shaped("PCP", "C C", "PCP")
			.addInput('P', PLANKS).addInput('C', CogworkBlocks.COGWHEEL)
			.create("gearbox", new ItemStack(CogworkBlocks.GEARBOX));
		shaped("PRP", "S S", "PIP")
			.addInput('P', PLANKS).addInput('R', Items.DUST_REDSTONE).addInput('S', CogworkBlocks.SHAFT).addInput('I', Items.INGOT_IRON)
			.create("clutch", new ItemStack(CogworkBlocks.CLUTCH));
		shaped("PRP", "S S", "PCP")
			.addInput('P', PLANKS).addInput('R', Items.DUST_REDSTONE).addInput('S', CogworkBlocks.SHAFT).addInput('C', CogworkBlocks.COGWHEEL)
			.create("gearshift", new ItemStack(CogworkBlocks.GEARSHIFT));
		shaped("  T", "PPP", "S  ")
			.addInput('T', Items.STICK).addInput('P', PLANKS).addInput('S', CogworkBlocks.SHAFT)
			.create("hand_crank", new ItemStack(CogworkBlocks.HAND_CRANK));
		shaped("PIP", "ISI", "PIP")
			.addInput('P', PLANKS).addInput('I', Items.STICK).addInput('S', CogworkBlocks.SHAFT)
			.create("water_wheel", new ItemStack(CogworkBlocks.WATER_WHEEL));
		shaped("KKK", "KCK", "KSK")
			.addInput('K', Blocks.STONE).addInput('C', CogworkBlocks.COGWHEEL).addInput('S', CogworkBlocks.SHAFT)
			.create("millstone", new ItemStack(CogworkBlocks.MILLSTONE));
		shaped(" I ", "ISI", "PCP")
			.addInput('I', Items.INGOT_IRON).addInput('S', CogworkBlocks.SHAFT).addInput('P', PLANKS).addInput('C', CogworkBlocks.COGWHEEL)
			.create("drill", new ItemStack(CogworkBlocks.DRILL));
		shaped("PIP", "ICI", "PSP")
			.addInput('P', PLANKS).addInput('I', Items.INGOT_IRON).addInput('C', CogworkBlocks.COGWHEEL).addInput('S', CogworkBlocks.SHAFT)
			.create("fan", new ItemStack(CogworkBlocks.FAN));
		shaped(" I ", "IRI", " S ")
			.addInput('I', Items.INGOT_IRON).addInput('R', Items.DUST_REDSTONE).addInput('S', CogworkBlocks.SHAFT)
			.create("gauge", new ItemStack(CogworkItems.GAUGE));
	}

	private static RecipeBuilderShaped shaped(String... shape) {
		return new RecipeBuilderShaped(Cogwork.MOD_ID, shape);
	}
}
