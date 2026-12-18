package coffee.waffle.emcutils.neoforge;

import coffee.waffle.emcutils.Util;
import coffee.waffle.emcutils.feature.UsableItems;
import coffee.waffle.emcutils.feature.VaultScreen;
import coffee.waffle.emcutils.feature.VaultScreenHandler;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.client.registries.DependentDeferredRegister;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.client.gui.screens.MenuScreens;
import net.neoforged.neoforge.registries.RegisterEvent;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.Paths;

import static coffee.waffle.emcutils.Util.LOG;
import static coffee.waffle.emcutils.Util.MODID;

@Mod(MODID)
public class EMCUtilsNeoForge {
	public static final DeferredRegister<DataComponentType<?>> COMPONENTS;

	static {
		COMPONENTS = DeferredRegister.create(BuiltInRegistries.DATA_COMPONENT_TYPE, MODID);
	}

	public static final DeferredHolder<DataComponentType<?>, DataComponentType<Object>> USABLE_ITEM =
		COMPONENTS.register("usable_item", () ->
			DataComponentType.builder()
				.persistent(MapCodec.unitCodec(UsableItems.UsableItem.ITEM))
				.build()
		);

	public EMCUtilsNeoForge(ModContainer container, IEventBus modBus) {

		modBus.addListener(this::clientSetupEvent);
		modBus.addListener(this::componentEvent);
		modBus.addListener(this::registerScreens);

		COMPONENTS.register(modBus);

		container.registerConfig(ModConfig.Type.CLIENT, ConfigImpl.SPEC);

		movePacks("vt-dark-vault", "dark-ui-vault");

		LOG.info("Initialized " + MODID);

		}

	private static void movePacks(String... packs) {
		try {
			Files.createDirectories(Paths.get(FMLPaths.GAMEDIR + "/resourcepacks"));
		} catch (FileAlreadyExistsException ignored) {
		} catch (IOException e) {
			LOG.warn("Could not create resource packs folder");
			return;
		}

		for (String pack : packs) {
			try (InputStream packZip = EMCUtilsNeoForge.class.getResourceAsStream("/resourcepacks/" + pack + ".zip")) {
				Files.copy(packZip, Paths.get("resourcepacks/" + pack + ".zip")); // This works in prod but not dev
			} catch (FileAlreadyExistsException ignored) {
			} catch (IOException | NullPointerException e) {
				e.printStackTrace();
			}
		}
	}
	@SubscribeEvent
	public void registerScreens(RegisterEvent event) {
		event.register(ClientRegistries.MENU_SCREEN, helper -> {
			Identifier key = BuiltInRegistries.MENU.getKey(VaultScreen.GENERIC_9X7);
			assert key != null;
			helper.register(
				key,
				(MenuScreens.ScreenConstructor<VaultScreenHandler, VaultScreen>) VaultScreen::new
			);
		});
	}

	@SubscribeEvent
	public void clientSetupEvent(FMLClientSetupEvent event) {
		Util.runResidenceCollector();
	}

	@SubscribeEvent
	public void componentEvent(ModifyDefaultComponentsEvent event) {
		// this is deprecated
		event.modifyMatching(
			//x -> true,
			(item, components) -> true,
			(builder, registries, item) -> builder.set(USABLE_ITEM.get(), UsableItems.UsableItem.ITEM)
		);
	}
}
