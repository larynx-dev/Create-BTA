package larynx.dev.createbta;

import larynx.dev.createbta.item.ItemGauge;
import net.minecraft.core.item.Item;
import turniplabs.halplibe.helper.ItemBuilder;

public final class CreateBTAItems {
	private static final int FIRST_ID = 21400;

	public static final Item GAUGE = new ItemBuilder(CreateBTA.MOD_ID)
		.build(new ItemGauge("gauge", "create-bta:item/gauge", FIRST_ID));

	private CreateBTAItems() {
	}

	static void init() {
	}
}
