package org.polyfrost.polydium.client

import com.google.gson.GsonBuilder
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import net.fabricmc.loader.api.FabricLoader
import org.slf4j.LoggerFactory
import java.lang.reflect.Field
import java.lang.reflect.Modifier
import java.nio.file.Files
import java.nio.file.Path
//? if >= 1.21.11
import org.polyfrost.polydium.compat.CwbBorderlessPresent

/**
 * Loads and saves [PolydiumToggles] to `config/polydium.json`.
 *
 * Every static boolean field annotated with [Toggle] is stored under its field name.
 * Missing or malformed keys fall back to the field's default value.
 */
object PolydiumConfig {
    private val logger = LoggerFactory.getLogger("Polydium")
    private val gson = GsonBuilder().setPrettyPrinting().create()

    /** Annotated toggle fields, in declaration order. */
    @JvmField
    val fields: List<Field> = PolydiumToggles::class.java.declaredFields
        .filter { it.isAnnotationPresent(Toggle::class.java) }
        .filter { Modifier.isStatic(it.modifiers) && it.type == Boolean::class.javaPrimitiveType }
        .onEach { it.isAccessible = true }

    /** Initial field values, captured before any config is loaded. */
    private val defaults: Map<String, Boolean> = fields.associate { it.name to it.getBoolean(null) }

    //? if >= 1.21.11
    private var appliedBorderless = PolydiumToggles.captureFriendlyBorderless

    private val path: Path
        get() = FabricLoader.getInstance().configDir.resolve("polydium.json")

    @JvmStatic
    fun defaultOf(field: Field): Boolean = defaults.getValue(field.name)

    @JvmStatic
    fun load() {
        val file = path
        if (Files.notExists(file)) {
            save() // write out defaults so the file is discoverable
            return
        }

        try {
            val json = Files.newBufferedReader(file).use { JsonParser.parseReader(it) }.asJsonObject
            for (field in fields) {
                val element = json.get(field.name)
                if (element != null && element.isJsonPrimitive && element.asJsonPrimitive.isBoolean) {
                    field.setBoolean(null, element.asBoolean)
                }
            }
        } catch (e: Exception) {
            logger.warn("Could not read {}, using defaults", file, e)
        }
        //? if >= 1.21.11
        appliedBorderless = PolydiumToggles.captureFriendlyBorderless
    }

    fun save() {
        val json = JsonObject()
        for (field in fields) json.addProperty(field.name, field.getBoolean(null))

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
