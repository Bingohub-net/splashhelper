package com.splashhelper;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.awt.Desktop;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Splash Helper
 *
 * Keeps a plain text template file at
 * .minecraft/config/splashhelper/splashmessage.txt and watches for the
 * SkyBlock/Dungeon Hub Selector GUI. The /splashhub command copies a
 * selected hub's splash message.
 *
 * (Hub Selector behaviour is ported/adapted from a 1.8.9 ChatTriggers module.)
 */
public class SplashHelperClient implements ClientModInitializer {

	private static final String MOD_ID = "splashhelper";

	private Path configDir;
	private Path splashFile;

	@Override
	public void onInitializeClient() {
		configDir = FabricLoader.getInstance().getConfigDir().resolve(MOD_ID);
		splashFile = configDir.resolve("splashmessage.txt");

		ensureSplashFileExists();
		HubSelectorHandler hubSelectorHandler = new HubSelectorHandler(splashFile);

		KeyMapping.Category category = KeyMapping.Category.register(
			ResourceLocation.fromNamespaceAndPath(MOD_ID, "main"));
		KeyMapping partyMessageKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.splashhelper.party_message",
			InputConstants.Type.KEYBOARD,
			InputConstants.KEY_H,
			category
		));
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (partyMessageKey.consumeClick()) {
				hubSelectorHandler.sendPartyHubMessage();
			}
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
			dispatcher.register(ClientCommands.literal("splashhub")
				.then(ClientCommands.argument("number", com.mojang.brigadier.arguments.IntegerArgumentType.integer(1))
					.executes(context -> hubSelectorHandler.copySplashMessage(
						Integer.toString(com.mojang.brigadier.arguments.IntegerArgumentType.getInteger(context, "number"))))));
			dispatcher.register(ClientCommands.literal("splashmessage")
					.executes(context -> openSplashFile()));
			dispatcher.register(ClientCommands.literal("splashfile")
				.executes(context -> openSplashFile()));
		});

		hubSelectorHandler.register();
	}

	/**
	 * Creates config/splashhelper/ and splashmessage.txt if either does not
	 * already exist.
	 */
	private void ensureSplashFileExists() {
		try {
			if (!Files.isDirectory(configDir)) {
				Files.createDirectories(configDir);
			}
			if (!Files.exists(splashFile)) {
				Files.writeString(splashFile, SplashMessageTemplate.DEFAULT_TEMPLATE, StandardCharsets.UTF_8);
			}
		} catch (IOException e) {
			throw new RuntimeException("Splash Helper: could not create " + splashFile, e);
		}
	}

	private int openSplashFile() {
		try {
			ensureSplashFileExists();
			if (Files.isRegularFile(splashFile) && Desktop.isDesktopSupported()) {
				Desktop desktop = Desktop.getDesktop();
				if (desktop.isSupported(Desktop.Action.OPEN)) {
					try {
						desktop.open(splashFile.toFile());
						return 1;
					} catch (IOException | UnsupportedOperationException ignored) {
					}
				}
			}

			Path parent = splashFile.toAbsolutePath().getParent();
			if (parent != null && Desktop.isDesktopSupported()
				&& Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
				Desktop.getDesktop().open(parent.toFile());
				return 1;
			}
		} catch (IOException | UnsupportedOperationException ignored) {
		}

		Minecraft.getInstance().gui.getChat().addClientSystemMessage(
			Component.literal("§cSplash Helper couldn't open splashmessage.txt or its folder."));
		return 0;
	}
}
