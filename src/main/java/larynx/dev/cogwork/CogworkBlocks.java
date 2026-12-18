package larynx.dev.cogwork;

import larynx.dev.cogwork.block.BlockLogicCogwheel;
import larynx.dev.cogwork.block.BlockLogicFacingMachine;
import larynx.dev.cogwork.block.BlockLogicGearbox;
import larynx.dev.cogwork.block.BlockLogicHandCrank;
import larynx.dev.cogwork.block.BlockLogicMillstone;
import larynx.dev.cogwork.block.BlockLogicMotor;
import larynx.dev.cogwork.block.BlockLogicShaft;
import larynx.dev.cogwork.block.BlockLogicSplitShaft;
import larynx.dev.cogwork.block.BlockLogicWaterWheel;
import larynx.dev.cogwork.block.TileEntityDrill;
import larynx.dev.cogwork.block.TileEntityFan;
import larynx.dev.cogwork.block.TileEntityGearbox;
import larynx.dev.cogwork.block.TileEntityHandCrank;
import larynx.dev.cogwork.block.TileEntityMillstone;
import larynx.dev.cogwork.block.TileEntityMotor;
import larynx.dev.cogwork.block.TileEntitySplitShaft;
import larynx.dev.cogwork.block.TileEntityWaterWheel;
import larynx.dev.cogwork.kinetics.CogSize;
import larynx.dev.cogwork.kinetics.TileEntityKinetic;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityDispatcher;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.block.tag.BlockTags;
import net.minecraft.core.sound.BlockSounds;
import net.minecraft.core.util.collection.NamespaceID;
import turniplabs.halplibe.helper.BlockBuilder;

public final class CogworkBlocks {
	private static final int FIRST_ID = 11400;
	private static int nextId = FIRST_ID;

	private static final BlockBuilder METAL = new BlockBuilder(Cogwork.MOD_ID)
		.setBlockSound(BlockSounds.METAL).setHardness(1.5f).setResistance(5).addTags(BlockTags.MINEABLE_BY_PICKAXE);
	private static final BlockBuilder WOODEN = new BlockBuilder(Cogwork.MOD_ID)
		.setBlockSound(BlockSounds.WOOD).setHardness(1).setResistance(3)
		.addTags(BlockTags.MINEABLE_BY_AXE, BlockTags.MINEABLE_BY_PICKAXE);
	private static final BlockBuilder STONE = new BlockBuilder(Cogwork.MOD_ID)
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

	private CogworkBlocks() {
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
		TileEntityDispatcher.addMapping(type, NamespaceID.fromPool(Cogwork.MOD_ID, name));
	}
}
