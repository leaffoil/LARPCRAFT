package com.larpcraft.larp;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LARPCRAFT implements ModInitializer {
	public static final String MOD_ID = "larpcraft";

	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Hello Fabric world!");

		LarpCommand.register();
		PassiveAbilities.register();
		ActiveAbilities.register();
		ComboHits.register();
		TimeStop.register();

		ServerLivingEntityEvents.ALLOW_DEATH.register((entity, source, amount) -> {
			if (entity instanceof ServerPlayer player) {
				TimeStop.forget(player);
				ComboHits.cancel(player.getUUID());
				if (PlayerCharacters.get(player.getUUID()).isPresent()) {
					SkillItems.removeAll(player);
					SkillBuffs.clear(player);
					PassiveAbilities.clearPassives(player);
					PlayerCharacters.clear(player.getUUID());
					ActiveAbilities.clearCooldowns(player.getUUID());
				}
			}
			return true;
		});
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}