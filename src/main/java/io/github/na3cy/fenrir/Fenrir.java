package io.github.na3cy.fenrir;

import io.github.na3cy.fenrir.stats.ProgressionSystem;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Entry point. Fabric calls onInitialize once, on both the client and the server.
 * Keep this class thin: it only registers things. Each system gets its own package.
 */
public class Fenrir implements ModInitializer {
	public static final String MOD_ID = "fenrir";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		ProgressionSystem.register();
		LOGGER.info("Fenrir loaded");
	}
}
