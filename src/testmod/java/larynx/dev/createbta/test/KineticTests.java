package larynx.dev.createbta.test;

import com.mojang.nbt.tags.CompoundTag;
import larynx.dev.createbta.CreateBTABlocks;
import larynx.dev.createbta.CreateBTAItems;
import larynx.dev.createbta.block.TileEntityHandCrank;
import larynx.dev.createbta.block.TileEntityMillstone;
import larynx.dev.createbta.kinetics.KineticNetworks;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.entity.TileEntityDispatcher;
import net.minecraft.core.block.material.Materials;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Side;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.function.Consumer;

public final class KineticTests {
	public static final Map<String, Consumer<TestContext>> ALL = new LinkedHashMap<>();

	static {
		ALL.put("shaft line", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			for (int x = 1; x <= 10; x++) {
				t.set(x, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
			}
			t.set(1, 1, 0, CreateBTABlocks.SHAFT, Axis.X);
			t.after(5, () -> {
				t.assertSpeed(1, 0, 0, 16);
				t.assertSpeed(10, 0, 0, 16);
				t.assertSpeed(1, 1, 0, 0);
				t.assertTrue(KineticNetworks.count(t.world) == 1, "Expected a single network");
			});
		});
		ALL.put("shaft only connects along its axis", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			t.set(1, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
			t.set(2, 0, 0, CreateBTABlocks.SHAFT, Axis.Y);
			t.after(5, () -> {
				t.assertSpeed(1, 0, 0, 16);
				t.assertSpeed(2, 0, 0, 0);
			});
		});
		ALL.put("breaking a shaft stops the rest", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			for (int x = 1; x <= 5; x++) {
				t.set(x, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
			}
			t.after(5, () -> t.remove(3, 0, 0));
			t.after(3, () -> {
				t.assertSpeed(2, 0, 0, 16);
				t.assertSpeed(4, 0, 0, 0);
				t.assertSpeed(5, 0, 0, 0);
				t.set(3, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
			});
			t.after(3, () -> t.assertSpeed(5, 0, 0, 16));
			t.after(1, () -> t.remove(0, 0, 0));
			t.after(3, () -> {
				t.assertSpeed(1, 0, 0, 0);
				t.assertSpeed(5, 0, 0, 0);
				t.assertTrue(KineticNetworks.count(t.world) == 0, "Network was left behind");
			});
		});
		ALL.put("meshing cogwheels", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			t.set(1, 0, 0, CreateBTABlocks.LARGE_COGWHEEL, Axis.X);
			t.set(1, 1, 1, CreateBTABlocks.COGWHEEL, Axis.X);
			t.set(1, 2, 1, CreateBTABlocks.COGWHEEL, Axis.X);
			t.after(5, () -> {
				t.assertSpeed(1, 0, 0, 16);
				t.assertSpeed(1, 1, 1, -32);
				t.assertSpeed(1, 2, 1, 32);
			});
		});
		ALL.put("large cogwheels at a right angle", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			t.set(1, 0, 0, CreateBTABlocks.LARGE_COGWHEEL, Axis.X);
			t.set(2, 1, 0, CreateBTABlocks.LARGE_COGWHEEL, Axis.Y);
			t.after(5, () -> t.assertSpeed(2, 1, 0, 16));
		});
		ALL.put("exceeding the speed limit breaks a component", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			t.set(1, 0, 0, CreateBTABlocks.LARGE_COGWHEEL, Axis.X);
			t.set(1, 1, 1, CreateBTABlocks.COGWHEEL, Axis.X);
			t.after(3, () -> t.motorSpeed(0, 0, 0, 256));
			t.after(5, () -> t.assertTrue(
				t.world.isAirBlock(t.pos(1, 0, 0)) || t.world.isAirBlock(t.pos(1, 1, 1)), "Nothing broke"));
		});
		ALL.put("opposing motors break", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			t.set(4, 0, 0, CreateBTABlocks.MOTOR, Side.WEST);
			t.after(2, () -> t.motorSpeed(4, 0, 0, -16));
			t.after(2, () -> {
				for (int x = 1; x <= 3; x++) {
					t.set(x, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
				}
			});
			t.after(5, () -> {
				int broken = 0;
				for (int x = 0; x <= 4; x++) {
					broken += t.world.isAirBlock(t.pos(x, 0, 0)) ? 1 : 0;
				}
				t.assertTrue(broken == 1, "Expected one broken component but got " + broken);
			});
		});
		ALL.put("faster motor takes over", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			t.set(4, 0, 0, CreateBTABlocks.MOTOR, Side.WEST);
			t.after(2, () -> t.motorSpeed(4, 0, 0, 64));
			t.after(2, () -> {
				for (int x = 1; x <= 3; x++) {
					t.set(x, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
				}
			});
			t.after(5, () -> {
				t.assertSpeed(0, 0, 0, 64);
				t.assertSpeed(2, 0, 0, 64);
				t.assertTrue(KineticNetworks.count(t.world) == 1, "Networks were not merged");
				t.remove(4, 0, 0);
			});
			t.after(5, () -> {
				t.assertSpeed(0, 0, 0, 16);
				t.assertSpeed(3, 0, 0, 16);
			});
		});
		ALL.put("gearbox", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			t.set(1, 0, 0, CreateBTABlocks.GEARBOX, Axis.Y);
			t.set(2, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
			t.set(1, 0, 1, CreateBTABlocks.SHAFT, Axis.Z);
			t.set(1, 0, -1, CreateBTABlocks.SHAFT, Axis.Z);
			t.set(1, 1, 0, CreateBTABlocks.SHAFT, Axis.Y);
			t.after(5, () -> {
				t.assertSpeed(2, 0, 0, -16);
				t.assertSpeed(1, 0, 1, 16);
				t.assertSpeed(1, 0, -1, -16);
				t.assertSpeed(1, 1, 0, 0);
			});
		});
		ALL.put("clutch", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			t.set(1, 0, 0, CreateBTABlocks.CLUTCH, Axis.X);
			t.set(2, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
			t.after(5, () -> {
				t.assertSpeed(2, 0, 0, 16);
				t.set(1, 1, 0, Blocks.BLOCK_REDSTONE, 0);
			});
			t.after(5, () -> {
				t.assertSpeed(1, 0, 0, 16);
				t.assertSpeed(2, 0, 0, 0);
				t.remove(1, 1, 0);
			});
			t.after(5, () -> t.assertSpeed(2, 0, 0, 16));
		});
		ALL.put("gearshift", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			t.set(1, 0, 0, CreateBTABlocks.GEARSHIFT, Axis.X);
			t.set(2, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
			t.set(1, 1, 0, Blocks.BLOCK_REDSTONE, 0);
			t.after(5, () -> {
				t.assertSpeed(2, 0, 0, -16);
				t.remove(1, 1, 0);
			});
			t.after(5, () -> t.assertSpeed(2, 0, 0, 16));
		});
		ALL.put("rotation survives a reload", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			for (int x = 1; x <= 4; x++) {
				t.set(x, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
			}
			float[] capacity = new float[1];
			t.after(5, () -> {
				capacity[0] = t.kinetic(4, 0, 0).getNetworkCapacity();
				t.assertTrue(capacity[0] == 16 * 16384, "Unexpected capacity " + capacity[0]);
				t.reload(0, 0, 0, 4, 0, 0);
				t.assertTrue(KineticNetworks.count(t.world) == 0, "Network kept without any loaded members");
			});
			t.after(5, () -> {
				t.assertSpeed(0, 0, 0, 16);
				t.assertSpeed(4, 0, 0, 16);
				t.assertTrue(KineticNetworks.count(t.world) == 1, "Expected a single network");
				t.assertTrue(t.kinetic(4, 0, 0).getNetworkCapacity() == capacity[0],
					"Capacity changed to " + t.kinetic(4, 0, 0).getNetworkCapacity());
				t.remove(0, 0, 0);
			});
			t.after(5, () -> t.assertSpeed(4, 0, 0, 0));
		});
		ALL.put("partly unloaded network keeps its capacity", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			t.set(1, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
			t.set(2, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
			t.after(5, () -> t.reload(0, 0, 0, 0, 0, 0));
			t.after(5, () -> {
				t.assertSpeed(2, 0, 0, 16);
				t.assertTrue(t.kinetic(2, 0, 0).getNetworkCapacity() == 16 * 16384,
					"Capacity changed to " + t.kinetic(2, 0, 0).getNetworkCapacity());
			});
		});
		ALL.put("hand crank winds down", t -> {
			t.set(0, 0, 0, CreateBTABlocks.HAND_CRANK, Side.TOP);
			t.set(0, -1, 0, CreateBTABlocks.SHAFT, Axis.Y);
			t.after(2, () -> ((TileEntityHandCrank) t.kinetic(0, 0, 0)).turn(false));
			t.after(3, () -> t.assertSpeed(0, -1, 0, 32));
			t.after(20, () -> t.assertSpeed(0, -1, 0, 0));
		});
		ALL.put("too much stress stops the network", t -> {
			t.set(0, 0, 0, CreateBTABlocks.HAND_CRANK, Side.EAST);
			for (int x = 1; x <= 3; x++) {
				t.set(-x, 0, 0, CreateBTABlocks.GEARBOX, Axis.Z);
				t.set(-x, 1, 0, CreateBTABlocks.MILLSTONE, 0);
			}
			t.after(2, () -> ((TileEntityHandCrank) t.kinetic(0, 0, 0)).turn(false));
			t.after(3, () -> {
				// 8 SU per RPM provided, 3 * 4 needed
				t.assertTrue(t.kinetic(-1, 1, 0).isOverStressed(), "Not overstressed");
				t.assertSpeed(-1, 1, 0, 0);
				t.remove(-2, 1, 0);
				((TileEntityHandCrank) t.kinetic(0, 0, 0)).turn(false);
			});
			t.after(3, () -> {
				t.assertTrue(!t.kinetic(-1, 1, 0).isOverStressed(), "Still overstressed");
				t.assertTrue(t.kinetic(-1, 1, 0).getSpeed() != 0, "Did not start again");
			});
		});
		ALL.put("water wheel", t -> {
			t.set(0, 0, 0, CreateBTABlocks.WATER_WHEEL, Axis.Z);
			t.set(0, 0, 1, CreateBTABlocks.SHAFT, Axis.Z);
			// Walled in, the source would pour down both sides of the wheel otherwise
			t.set(0, 3, 0, Blocks.STONE, 0);
			t.set(2, 3, 0, Blocks.STONE, 0);
			t.set(1, 3, -1, Blocks.STONE, 0);
			t.set(1, 3, 1, Blocks.STONE, 0);
			t.set(1, 3, 0, Blocks.FLUID_WATER_FLOWING, 0);
			t.after(60, () -> {
				t.assertTrue(t.kinetic(0, 0, 1).getSpeed() < 0, "Expected backwards rotation but got " + t.kinetic(0, 0, 1).getSpeed());
				t.set(1, 3, 0, Blocks.STONE, 0);
			});
			t.after(160, () -> t.assertSpeed(0, 0, 1, 0));
		});
		ALL.put("water on both sides keeps the wheel still", t -> {
			t.set(0, 0, 0, CreateBTABlocks.WATER_WHEEL, Axis.Z);
			t.set(0, 3, 0, Blocks.FLUID_WATER_FLOWING, 0);
			t.after(80, () -> {
				t.assertTrue(t.world.getBlockMaterial(t.pos(1, 0, 0)) == Materials.WATER, "No water next to the wheel");
				t.assertSpeed(0, 0, 0, 0);
			});
		});
		ALL.put("millstone grinds", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.TOP);
			t.set(0, 1, 0, CreateBTABlocks.MILLSTONE, 0);
			t.after(2, () -> {
				t.motorSpeed(0, 0, 0, 256);
				t.world.dropItem(t.pos(0, 2, 0), new ItemStack(Blocks.COBBLE_STONE, 3));
			});
			t.after(60, () -> {
				TileEntityMillstone millstone = (TileEntityMillstone) t.kinetic(0, 1, 0);
				t.assertTrue(millstone.getInput() == null, "Input left over");
				t.assertTrue(millstone.getOutput() != null && millstone.getOutput().stackSize == 3
					&& millstone.getOutput().getItem() == Blocks.GRAVEL.asItem(), "Unexpected output " + millstone.getOutput());
			});
		});
		ALL.put("drill breaks blocks", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			t.set(1, 0, 0, CreateBTABlocks.DRILL, Side.EAST);
			t.set(2, 0, 0, Blocks.STONE, 0);
			t.set(1, 1, 0, Blocks.STONE, 0);
			t.after(2, () -> t.motorSpeed(0, 0, 0, 256));
			t.after(20, () -> {
				t.assertBlock(2, 0, 0, Blocks.AIR);
				t.assertBlock(1, 1, 0, Blocks.STONE);
				t.set(2, 0, 0, Blocks.BEDROCK, 0);
			});
			t.after(40, () -> t.assertBlock(2, 0, 0, Blocks.BEDROCK));
		});
		ALL.put("fan pushes items", t -> {
			t.set(0, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
			t.set(1, 0, 0, CreateBTABlocks.FAN, Side.EAST);
			for (int x = 2; x <= 9; x++) {
				t.set(x, -1, 0, Blocks.STONE, 0);
			}
			EntityItem[] item = new EntityItem[1];
			t.after(2, () -> {
				t.motorSpeed(0, 0, 0, 128);
				item[0] = t.world.dropItem(t.pos(3, 0, 0), new ItemStack(Blocks.STONE));
			});
			t.after(30, () -> t.assertTrue(item[0].x > t.pos(5, 0, 0).x, "Item only moved to " + (item[0].x - t.pos(0, 0, 0).x)));
		});
		ALL.put("recipes are registered", t -> t.after(1, () -> {
			int recipes = Registries.RECIPES.getItem("create-bta").getItem("workbench").getAllRecipes().size();
			t.assertTrue(recipes == 12, "Expected 12 recipes but got " + recipes);
		}));
		ALL.put("worlds from before the rename load", t -> {
			List<Block<?>> blocks = blocks();
			for (int i = 0; i < blocks.size(); i++) {
				t.set(i * 2, 0, 0, blocks.get(i), 0);
			}
			t.after(2, () -> {
				for (int i = 0; i < blocks.size(); i++) {
					TileEntity te = t.kinetic(i * 2, 0, 0);
					CompoundTag tag = new CompoundTag();
					te.writeToNBT(tag);
					String id = tag.getString("id");
					t.assertTrue(id.startsWith("create-bta:"), "Saved as " + id);
					tag.putString("id", id.replace("create-bta:", "cogwork:"));
					TileEntity loaded = TileEntityDispatcher.createAndLoadEntity(tag);
					t.assertTrue(loaded != null && loaded.getClass() == te.getClass(), "Could not load " + tag.getString("id"));
				}
			});
		});
		ALL.put("everything has a name", t -> t.after(1, () -> {
			Properties names = new Properties();
			try (InputStream in = KineticTests.class.getResourceAsStream("/assets/create-bta/lang/en_US/en_US.lang")) {
				names.load(in);
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
			List<String> keys = new ArrayList<>(List.of(CreateBTAItems.GAUGE.getKey()));
			blocks().forEach(block -> keys.add(block.getKey()));
			for (String key : keys) {
				t.assertTrue(names.containsKey(key + ".name"), "No name for " + key);
				t.assertTrue(names.containsKey(key + ".desc"), "No description for " + key);
			}
		}));
	}

	private static List<Block<?>> blocks() {
		return List.of(CreateBTABlocks.SHAFT, CreateBTABlocks.COGWHEEL, CreateBTABlocks.LARGE_COGWHEEL, CreateBTABlocks.GEARBOX,
			CreateBTABlocks.CLUTCH, CreateBTABlocks.GEARSHIFT, CreateBTABlocks.MOTOR, CreateBTABlocks.HAND_CRANK,
			CreateBTABlocks.WATER_WHEEL, CreateBTABlocks.MILLSTONE, CreateBTABlocks.DRILL, CreateBTABlocks.FAN);
	}

	private KineticTests() {
	}
}
