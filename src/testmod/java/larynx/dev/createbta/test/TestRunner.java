package larynx.dev.createbta.test;

import net.minecraft.core.block.Blocks;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Runs every test one after another in the sky above the spawn. */
public final class TestRunner {
	private static final Logger LOGGER = LoggerFactory.getLogger("Create-BTA Tests");
	private static final int AREA = 12;

	private final Iterator<Map.Entry<String, Consumer<TestContext>>> tests = KineticTests.ALL.entrySet().iterator();
	private final List<String> failures = new ArrayList<>();
	private String name;
	private Iterator<TestContext.Step> steps;
	private TestContext.Step step;
	private int wait;
	private TilePos origin;

	/** @return true once all tests are done */
	public boolean tick(World world) {
		if (this.steps == null) {
			if (!this.tests.hasNext()) {
				if (this.failures.isEmpty()) {
					LOGGER.info("ALL {} TESTS PASSED", KineticTests.ALL.size());
				} else {
					LOGGER.error("{} OF {} TESTS FAILED: {}", this.failures.size(), KineticTests.ALL.size(), this.failures);
				}
				return true;
			}
			this.start(world, this.tests.next());
			return false;
		}
		try {
			while (this.step != null && this.wait-- <= 0) {
				this.step.action().run();
				this.advance();
			}
		} catch (Throwable t) {
			LOGGER.error("FAILED {}: {}", this.name, t.toString(), t instanceof AssertionError ? null : t);
			this.failures.add(this.name);
			this.step = null;
		}
		if (this.step == null) {
			if (!this.failures.contains(this.name)) {
				LOGGER.info("passed {}", this.name);
			}
			this.clear(world);
			this.steps = null;
		}
		return false;
	}

	private void start(World world, Map.Entry<String, Consumer<TestContext>> test) {
		TilePos spawn = new TilePos(world.getSpawnPoint());
		this.origin = new TilePos(spawn.x, 180, spawn.z);
		this.clear(world);
		this.name = test.getKey();
		TestContext context = new TestContext(world, this.origin);
		test.getValue().accept(context);
		this.steps = context.steps().iterator();
		this.advance();
	}

	private void advance() {
		this.step = this.steps.hasNext() ? this.steps.next() : null;
		this.wait = this.step == null ? 0 : this.step.delay();
	}

	private void clear(World world) {
		for (int x = -AREA; x <= AREA; x++) {
			for (int y = -AREA; y <= AREA; y++) {
				for (int z = -AREA; z <= AREA; z++) {
					TilePos pos = new TilePos(this.origin.x + x, this.origin.y + y, this.origin.z + z);
					if (world.getBlockType(pos) != Blocks.AIR) {
						world.setBlockTypeNotify(pos, Blocks.AIR);
					}
				}
			}
		}
	}
}
