package larynx.dev.createbta.item;

import larynx.dev.createbta.kinetics.TileEntityKinetic;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;
import net.minecraft.core.world.pos.TilePosc;

/** Reads the speed and stress of the network it is used on. */
public class ItemGauge extends Item {
	public ItemGauge(String translationKey, String namespaceId, int id) {
		super(translationKey, namespaceId, id);
		this.setMaxStackSize(1);
	}

	public static boolean isHeldBy(Player player) {
		ItemStack held = player.getHeldItem();
		return held != null && held.getItem() instanceof ItemGauge;
	}

	@Override
	public boolean onUseOnBlock(ItemStack stack, World world, Player player, TilePosc tilePos, Side side, double xHit, double yHit) {
		if (!(world.getTileEntity(tilePos) instanceof TileEntityKinetic te)) {
			return false;
		}
		if (!world.isClientSide) {
			String stress = Math.round(te.getNetworkStress()) + " / " + Math.round(te.getNetworkCapacity()) + " SU";
			player.sendStatusMessage(Math.round(te.getTheoreticalSpeed()) + " RPM, " + stress + (te.isOverStressed() ? " (overstressed)" : ""));
		}
		return true;
	}
}
