package com.meepoffaith.sketched

import net.fabricmc.api.ModInitializer
import net.minecraft.resources.ResourceLocation
import org.slf4j.LoggerFactory

object SketchedPatterns : ModInitializer {
	const val MOD_ID: String = "sketched-patterns"

	lateinit var CONFIG: SketchedPatternsConfig

	@JvmField
    val LOGGER = LoggerFactory.getLogger(MOD_ID)

	override fun onInitialize() {
		LOGGER.info("QWFOPEJFIOPWQVEFIJMWIPFEVQOPJIMOWQEFVPIOMWFEQVOPKFQWEVOWPFMEKVQWEFVQPMOIK")
		CONFIG = SketchedPatternsConfig.setup()
	}

	fun id(path: String): ResourceLocation
		= ResourceLocation(MOD_ID, path)
}
