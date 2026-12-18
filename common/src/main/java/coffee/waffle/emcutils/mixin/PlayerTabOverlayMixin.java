package coffee.waffle.emcutils.mixin;

import coffee.waffle.emcutils.feature.TabListOrganizer;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.List;

@Mixin(PlayerTabOverlay.class)
abstract class PlayerTabOverlayMixin {
	@Unique
	List<PlayerInfo> emcutils$customSortTabList(List<PlayerInfo> original) {
		return TabListOrganizer.sortPlayers(original);
	}
}
