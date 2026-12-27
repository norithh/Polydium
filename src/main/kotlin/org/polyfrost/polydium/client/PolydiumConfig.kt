package org.polyfrost.polydium.client

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import java.lang.reflect.Field
import java.nio.file.Files
//? if >= 1.21.11
import org.polyfrost.polydium.compat.CwbBorderlessPresent

object PolydiumConfig {
    private val logger = LoggerFactory.getLogger("Polydium")
    private val gson = GsonBuilder().setPrettyPrinting().create()

    @JvmField
    val fields: List<Field> = PolydiumToggles::class.java.declaredFields
        .filter { it.isAnnotationPresent(Switch::class.java) || it.isAnnotationPresent(Slider::class.java) }
        .onEach { it.isAccessible = true }

    private val defaults: Map<String, Any> = fields.associate { it.name to it.get(null) }

    //? if >= 1.21.11
    private var appliedBorderless = PolydiumToggles.captureFriendlyBorderless

    private val path get() = FabricLoader.getInstance().configDir.resolve("polydium.json")

    @JvmStatic
    fun defaultOf(field: Field): Any = defaults.getValue(field.name)

    fun load() {
        if (Files.notExists(path)) return save()
        try {
            val json = Files.newBufferedReader(path).use { JsonParser.parseReader(it) }.asJsonObject
            for (field in fields) {
                val value = json.get(field.name)?.takeIf { it.isJsonPrimitive }?.asJsonPrimitive ?: continue
                if (field.type == Boolean::class.javaPrimitiveType && value.isBoolean) {
                    field.setBoolean(null, value.asBoolean)
                }
                val slider = field.getAnnotation(Slider::class.java)
                if (slider != null && value.isNumber) {
                    field.setInt(null, value.asInt.coerceIn(slider.min.toInt(), slider.max.toInt()))
                }
            }
        } catch (e: Exception) {
            logger.warn("Could not read {}, using defaults", path, e)
        }
        //? if >= 1.21.11
        appliedBorderless = PolydiumToggles.captureFriendlyBorderless
    }

    fun save() {
        val json = JsonObject()
        for (field in fields) {
            when (val value = field.get(null)) {
                is Boolean -> json.addProperty(field.name, value)
                is Number -> json.addProperty(field.name, value)
            }
        }
        try {
            Files.createDirectories(path.parent)
            Files.newBufferedWriter(path).use { gson.toJson(json, it) }
        } catch (e: Exception) {
            logger.warn("Could not write {}", path, e)
        }
        //? if >= 1.21.11 {
        if (PolydiumToggles.captureFriendlyBorderless != appliedBorderless) {
            appliedBorderless = PolydiumToggles.captureFriendlyBorderless
            CwbBorderlessPresent.invalidateSurface()
        }
        //?}
    }
}
