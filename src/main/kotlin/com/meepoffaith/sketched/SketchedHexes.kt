package com.meepoffaith.sketched

import net.fabricmc.api.ModInitializer
import net.minecraft.resources.ResourceLocation
import org.slf4j.LoggerFactory

object SketchedHexes : ModInitializer {
	const val MOD_ID: String = "sketched-hexes"

	@JvmField
    val LOGGER = LoggerFactory.getLogger(MOD_ID)

	override fun onInitialize() {
	}

	fun id(path: String): ResourceLocation
		= ResourceLocation(MOD_ID, path)
}
