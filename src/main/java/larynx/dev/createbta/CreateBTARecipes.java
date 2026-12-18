package larynx.dev.createbta;

import larynx.dev.createbta.block.MillingRecipes;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import turniplabs.halplibe.helper.RecipeBuilder;
import turniplabs.halplibe.helper.recipeBuilders.RecipeBuilderShaped;

final class CreateBTARecipes {
	private static final String PLANKS = "minecraft:planks";

	private CreateBTARecipes() {
	}

	static void initNamespace() {
		RecipeBuilder.initNameSpace(CreateBTA.MOD_ID);
	}

	static void register() {
		MillingRecipes.init();

		shaped("I", "I")
			.addInput('I', Items.INGOT_IRON)
			.create("shaft", new ItemStack(CreateBTABlocks.SHAFT, 8));
		shaped(" P ", "PSP", " P ")
			.addInput('P', PLANKS).addInput('S', CreateBTABlocks.SHAFT)
			.create("cogwheel", new ItemStack(CreateBTABlocks.COGWHEEL, 2));
		shaped("PPP", "PCP", "PPP")
			.addInput('P', PLANKS).addInput('C', CreateBTABlocks.COGWHEEL)
			.create("large_cogwheel", new ItemStack(CreateBTABlocks.LARGE_COGWHEEL));
		shaped("PCP", "C C", "PCP")
			.addInput('P', PLANKS).addInput('C', CreateBTABlocks.COGWHEEL)
			.create("gearbox", new ItemStack(CreateBTABlocks.GEARBOX));
		shaped("PRP", "S S", "PIP")
			.addInput('P', PLANKS).addInput('R', Items.DUST_REDSTONE).addInput('S', CreateBTABlocks.SHAFT).addInput('I', Items.INGOT_IRON)
			.create("clutch", new ItemStack(CreateBTABlocks.CLUTCH));
		shaped("PRP", "S S", "PCP")
			.addInput('P', PLANKS).addInput('R', Items.DUST_REDSTONE).addInput('S', CreateBTABlocks.SHAFT).addInput('C', CreateBTABlocks.COGWHEEL)
			.create("gearshift", new ItemStack(CreateBTABlocks.GEARSHIFT));
		shaped("  T", "PPP", "S  ")
			.addInput('T', Items.STICK).addInput('P', PLANKS).addInput('S', CreateBTABlocks.SHAFT)
			.create("hand_crank", new ItemStack(CreateBTABlocks.HAND_CRANK));
		shaped("PIP", "ISI", "PIP")
			.addInput('P', PLANKS).addInput('I', Items.STICK).addInput('S', CreateBTABlocks.SHAFT)
			.create("water_wheel", new ItemStack(CreateBTABlocks.WATER_WHEEL));
		shaped("KKK", "KCK", "KSK")
			.addInput('K', Blocks.STONE).addInput('C', CreateBTABlocks.COGWHEEL).addInput('S', CreateBTABlocks.SHAFT)
			.create("millstone", new ItemStack(CreateBTABlocks.MILLSTONE));
		shaped(" I ", "ISI", "PCP")
			.addInput('I', Items.INGOT_IRON).addInput('S', CreateBTABlocks.SHAFT).addInput('P', PLANKS).addInput('C', CreateBTABlocks.COGWHEEL)
			.create("drill", new ItemStack(CreateBTABlocks.DRILL));
		shaped("PIP", "ICI", "PSP")
			.addInput('P', PLANKS).addInput('I', Items.INGOT_IRON).addInput('C', CreateBTABlocks.COGWHEEL).addInput('S', CreateBTABlocks.SHAFT)
			.create("fan", new ItemStack(CreateBTABlocks.FAN));
		shaped(" I ", "IRI", " S ")
			.addInput('I', Items.INGOT_IRON).addInput('R', Items.DUST_REDSTONE).addInput('S', CreateBTABlocks.SHAFT)
			.create("gauge", new ItemStack(CreateBTAItems.GAUGE));
	}

	private static RecipeBuilderShaped shaped(String... shape) {
		return new RecipeBuilderShaped(CreateBTA.MOD_ID, shape);
	}
}
