package larynx.dev.createbta.test;

import larynx.dev.createbta.CreateBTABlocks;
import larynx.dev.createbta.CreateBTAItems;
import net.minecraft.client.Minecraft;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.gamemode.Gamemodes;
import net.minecraft.core.util.helper.Axis;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.Dimension;
import net.minecraft.core.world.pos.TilePos;
import net.minecraft.core.world.settings.WorldConfiguration;
import net.minecraft.core.world.type.WorldTypeGroups;
import net.minecraft.core.world.type.WorldTypes;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.ByteBuffer;

/** Builds a contraption in a fresh world, takes a few pictures of it and closes the game. */
public final class Showcase {
	private static final int START = 40;
	private static final int BUILD = 60;

	private int ticks;
	private int pictures;
	private boolean capture;
	private TestContext scene;

	public void tick(Minecraft mc) {
		if (mc.currentWorld == null) {
			if (++this.ticks == START) {
				WorldConfiguration configuration = new WorldConfiguration();
				configuration.setWorldName("showcase");
				configuration.setGamemode(Gamemodes.CREATIVE);
				configuration.setCheatsEnabled(true);
				configuration.setWorldTypeGroup(WorldTypeGroups.GROUPS.stream()
					.filter(group -> group.get(Dimension.OVERWORLD) == WorldTypes.FLAT).findFirst().orElseThrow());
				mc.createAndStartWorld(configuration);
				this.ticks = START;
			}
			return;
		}
		this.ticks++;
		if (this.ticks == BUILD) {
			mc.displayScreen(null);
			mc.currentWorld.setWorldTime(6000);
			this.build(mc);
		}
		if (this.ticks < BUILD) {
			return;
		}
		this.view(mc, 0, 5.5, 11, 180, 25, 110);
		this.view(mc, 1.5, 4, 8, 180, 30, 150);
		this.view(mc, -1, 3.2, 7.5, 180, 28, 190);
		if (this.ticks == 230) {
			mc.shutdown();
		}
	}

	private void view(Minecraft mc, double x, double y, double z, float yaw, float pitch, int tick) {
		if (this.ticks > tick || this.ticks <= tick - 40) {
			return;
		}
		TilePos origin = this.scene.pos(0, 0, 0);
		mc.thePlayer.setNoclip(true);
		mc.thePlayer.absMoveTo(origin.x + 0.5 + x, origin.y + y, origin.z + 0.5 + z, yaw, pitch);
		mc.thePlayer.xd = 0;
		mc.thePlayer.yd = 0;
		mc.thePlayer.zd = 0;
		this.capture = this.ticks == tick;
	}

	public void frameDone(Minecraft mc) {
		if (this.capture) {
			this.capture = false;
			this.save(mc.gameWindow.getWidthPixels(), mc.gameWindow.getHeightPixels());
		}
	}

	/** The game's own screenshots replace the content of the clipboard. */
	private void save(int width, int height) {
		ByteBuffer pixels = BufferUtils.createByteBuffer(width * height * 4);
		GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		for (int i = 0; i < width * height; i++) {
			int rgb = (pixels.get(i * 4) & 255) << 16 | (pixels.get(i * 4 + 1) & 255) << 8 | pixels.get(i * 4 + 2) & 255;
			image.setRGB(i % width, height - 1 - i / width, rgb);
		}
		try {
			ImageIO.write(image, "png", new File("showcase-" + ++this.pictures + ".png"));
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
	}

	private void build(Minecraft mc) {
		TilePos player = new TilePos(mc.thePlayer);
		int ground = mc.currentWorld.getHeightValue(player.x, player.z - 8);
		TestContext t = this.scene = new TestContext(mc.currentWorld, new TilePos(player.x, ground + 1, player.z - 8));

		t.set(-6, 0, 0, CreateBTABlocks.MOTOR, Side.EAST);
		t.set(-5, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
		t.set(-4, 0, 0, CreateBTABlocks.CLUTCH, Axis.X);
		t.set(-3, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
		t.set(-2, 0, 0, CreateBTABlocks.GEARSHIFT, Axis.X);
		t.set(-1, 0, 0, CreateBTABlocks.SHAFT, Axis.X);
		t.set(0, 0, 0, CreateBTABlocks.GEARBOX, Axis.Y);
		t.set(0, 0, 1, CreateBTABlocks.COGWHEEL, Axis.Z);
		t.set(1, 0, 1, CreateBTABlocks.COGWHEEL, Axis.Z);
		t.set(2, 1, 1, CreateBTABlocks.LARGE_COGWHEEL, Axis.Z);
		t.set(3, 2, 1, CreateBTABlocks.COGWHEEL, Axis.Z);
		t.set(5, 0, 0, Blocks.PLANKS_OAK, 0);
		t.set(5, 1, 0, CreateBTABlocks.HAND_CRANK, Side.TOP);
		t.set(6, 0, 0, CreateBTABlocks.COGWHEEL, Axis.Y);
		t.set(-4, 1, 0, Blocks.BLOCK_REDSTONE, 0);

		// Machines in a second row
		t.set(-6, 0, 4, CreateBTABlocks.MOTOR, Side.EAST);
		t.set(-5, 0, 4, CreateBTABlocks.SHAFT, Axis.X);
		t.set(-4, 0, 4, CreateBTABlocks.DRILL, Side.EAST);
		t.set(-1, 0, 4, CreateBTABlocks.MOTOR, Side.TOP);
		t.set(-1, 1, 4, CreateBTABlocks.MILLSTONE, 0);
		t.set(1, 0, 4, CreateBTABlocks.MOTOR, Side.TOP);
		t.set(1, 1, 4, CreateBTABlocks.FAN, Side.TOP);
		t.set(4, 1, 4, CreateBTABlocks.WATER_WHEEL, Axis.Z);
		t.set(4, 1, 3, CreateBTABlocks.SHAFT, Axis.Z);

		Block<?>[] items = {
			CreateBTABlocks.SHAFT, CreateBTABlocks.COGWHEEL, CreateBTABlocks.LARGE_COGWHEEL, CreateBTABlocks.GEARBOX,
			CreateBTABlocks.WATER_WHEEL, CreateBTABlocks.MILLSTONE, CreateBTABlocks.DRILL, CreateBTABlocks.FAN
		};
		mc.thePlayer.inventory.setItem(items.length, new ItemStack(CreateBTAItems.GAUGE));
		for (int i = 0; i < items.length; i++) {
			mc.thePlayer.inventory.setItem(i, new ItemStack(items[i]));
		}
	}
}
