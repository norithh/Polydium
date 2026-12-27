package org.polyfrost.polydium.client.config

import me.shedaniel.clothconfig2.api.ConfigBuilder
import net.minecraft.client.gui.screens.Screen
import net.minecraft.network.chat.Component
import org.polyfrost.polydium.client.PolydiumConfig
import org.polyfrost.polydium.client.Slider
import org.polyfrost.polydium.client.Switch

// only loaded when Cloth Config is present
object PolydiumClothScreen {
    fun create(parent: Screen): Screen {
        val builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(Component.literal("Polydium"))
            .setSavingRunnable(PolydiumConfig::save)
        val category = builder.getOrCreateCategory(Component.literal("Performance"))
        val entries = builder.entryBuilder()

        for (field in PolydiumConfig.fields) {
            val slider = field.getAnnotation(Slider::class.java)
            if (slider != null) {
                category.addEntry(
                    entries.startIntSlider(Component.literal(slider.title), field.getInt(null), slider.min.toInt(), slider.max.toInt())
                        .setDefaultValue(PolydiumConfig.defaultOf(field) as Int)
                        .setTooltip(Component.literal(slider.description))
                        .setSaveConsumer { field.setInt(null, it) }
                        .build(),
                )
                continue
            }
            val toggle = field.getAnnotation(Switch::class.java)
            val entry = entries.startBooleanToggle(Component.literal(toggle.title), field.getBoolean(null))
                .setDefaultValue(PolydiumConfig.defaultOf(field) as Boolean)
                .setSaveConsumer { field.setBoolean(null, it) }
            if (toggle.description.isNotEmpty()) entry.setTooltip(Component.literal(toggle.description))
            category.addEntry(entry.build())
        }
        return builder.build()
    }
}
