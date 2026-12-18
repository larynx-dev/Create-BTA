package larynx.dev.createbta;

import larynx.dev.createbta.block.BlockLogicCogwheel;
import larynx.dev.createbta.block.BlockLogicFacingMachine;
import larynx.dev.createbta.block.BlockLogicGearbox;
import larynx.dev.createbta.block.BlockLogicHandCrank;
import larynx.dev.createbta.block.BlockLogicMillstone;
import larynx.dev.createbta.block.BlockLogicMotor;
import larynx.dev.createbta.block.BlockLogicShaft;
import larynx.dev.createbta.block.BlockLogicSplitShaft;
import larynx.dev.createbta.block.BlockLogicWaterWheel;
import larynx.dev.createbta.block.TileEntityDrill;
import larynx.dev.createbta.block.TileEntityFan;
import larynx.dev.createbta.block.TileEntityGearbox;
import larynx.dev.createbta.block.TileEntityHandCrank;
import larynx.dev.createbta.block.TileEntityMillstone;
import larynx.dev.createbta.block.TileEntityMotor;
import larynx.dev.createbta.block.TileEntitySplitShaft;
import larynx.dev.createbta.block.TileEntityWaterWheel;
import larynx.dev.createbta.kinetics.CogSize;
import larynx.dev.createbta.kinetics.TileEntityKinetic;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityDispatcher;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.sound.BlockSounds;
import net.minecraft.core.util.collection.NamespaceID;
import turniplabs.halplibe.helper.BlockBuilder;

public final class CreateBTABlocks {
	private static final int FIRST_ID = 11400;
	private static int nextId = FIRST_ID;

	private static final BlockBuilder METAL = new BlockBuilder(CreateBTA.MOD_ID)
		.setBlockSound(BlockSounds.METAL).setHardness(1.5f).setResistance(5).addTags(BlockTags.MINEABLE_BY_PICKAXE);
	private static final BlockBuilder WOODEN = new BlockBuilder(CreateBTA.MOD_ID)
		.setBlockSound(BlockSounds.WOOD).setHardness(1).setResistance(3)
		.addTags(BlockTags.MINEABLE_BY_AXE, BlockTags.MINEABLE_BY_PICKAXE);
	private static final BlockBuilder STONE = new BlockBuilder(CreateBTA.MOD_ID)
		.setBlockSound(BlockSounds.STONE).setHardness(2).setResistance(6).addTags(BlockTags.MINEABLE_BY_PICKAXE);
	private static final BlockBuilder CASED = WOODEN.setHardness(2).setResistance(5);

	public static final Block<BlockLogicShaft> SHAFT = METAL.setTileEntity(TileEntityKinetic::new)
		.setUseInternalLight().setLightOpacity(0)
		.build("shaft", nextId++, b -> new BlockLogicShaft(b, Materials.METAL));
	public static final Block<BlockLogicCogwheel> COGWHEEL = WOODEN.setTileEntity(TileEntityKinetic::new)
		.setUseInternalLight().setLightOpacity(0)
		.build("cogwheel", nextId++, b -> new BlockLogicCogwheel(b, Materials.WOOD, CogSize.SMALL));
	public static final Block<BlockLogicCogwheel> LARGE_COGWHEEL = WOODEN.setTileEntity(TileEntityKinetic::new)
		.setUseInternalLight().setLightOpacity(0)
		.build("large_cogwheel", nextId++, b -> new BlockLogicCogwheel(b, Materials.WOOD, CogSize.LARGE));
	public static final Block<BlockLogicGearbox> GEARBOX = CASED.setTileEntity(TileEntityGearbox::new)
		.build("gearbox", nextId++, b -> new BlockLogicGearbox(b, Materials.WOOD));
	public static final Block<BlockLogicSplitShaft> CLUTCH = CASED.setTileEntity(TileEntitySplitShaft::new)
		.build("clutch", nextId++, b -> new BlockLogicSplitShaft(b, Materials.WOOD, 0));
	public static final Block<BlockLogicSplitShaft> GEARSHIFT = CASED.setTileEntity(TileEntitySplitShaft::new)
		.build("gearshift", nextId++, b -> new BlockLogicSplitShaft(b, Materials.WOOD, -1));
	public static final Block<BlockLogicMotor> MOTOR = METAL.setTileEntity(TileEntityMotor::new)
		.build("motor", nextId++, b -> new BlockLogicMotor(b, Materials.METAL));
	public static final Block<BlockLogicHandCrank> HAND_CRANK = WOODEN.setTileEntity(TileEntityHandCrank::new)
		.setUseInternalLight().setLightOpacity(0)
		.build("hand_crank", nextId++, b -> new BlockLogicHandCrank(b, Materials.WOOD));
	public static final Block<BlockLogicWaterWheel> WATER_WHEEL = WOODEN.setTileEntity(TileEntityWaterWheel::new)
		.setUseInternalLight().setLightOpacity(0)
		.build("water_wheel", nextId++, b -> new BlockLogicWaterWheel(b, Materials.WOOD));
	public static final Block<BlockLogicMillstone> MILLSTONE = STONE.setTileEntity(TileEntityMillstone::new)
		.build("millstone", nextId++, b -> new BlockLogicMillstone(b, Materials.STONE));
	public static final Block<BlockLogicFacingMachine> DRILL = CASED.setTileEntity(TileEntityDrill::new)
		.build("drill", nextId++, b -> new BlockLogicFacingMachine(b, Materials.WOOD, 4));
	public static final Block<BlockLogicFacingMachine> FAN = CASED.setTileEntity(TileEntityFan::new)
		.build("fan", nextId++, b -> new BlockLogicFacingMachine(b, Materials.WOOD, 2));

	private CreateBTABlocks() {
	}

	static void init() {
		addEntity(TileEntityKinetic.class, "kinetic");
		addEntity(TileEntityGearbox.class, "gearbox");
		addEntity(TileEntitySplitShaft.class, "split_shaft");
		addEntity(TileEntityMotor.class, "motor");
		addEntity(TileEntityHandCrank.class, "hand_crank");
		addEntity(TileEntityWaterWheel.class, "water_wheel");
		addEntity(TileEntityMillstone.class, "millstone");
		addEntity(TileEntityDrill.class, "drill");
		addEntity(TileEntityFan.class, "fan");
	}

	private static void addEntity(Class<? extends TileEntity> type, String name) {
		// Worlds from before the mod was renamed, has to come first because the last id is the one used for saving
		TileEntityDispatcher.addMapping(type, NamespaceID.fromPool("cogwork", name));
		TileEntityDispatcher.addMapping(type, NamespaceID.fromPool(CreateBTA.MOD_ID, name));
	}
}
