package larynx.dev.cogwork;

import larynx.dev.cogwork.item.ItemGauge;
import net.minecraft.core.item.Item;
import turniplabs.halplibe.helper.ItemBuilder;

public final class CogworkItems {
	private static final int FIRST_ID = 21400;

	public static final Item GAUGE = new ItemBuilder(Cogwork.MOD_ID)
		.build(new ItemGauge("item.gauge", "cogwork:item/gauge", FIRST_ID));

	private CogworkItems() {
	}

	static void init() {
	}
}
