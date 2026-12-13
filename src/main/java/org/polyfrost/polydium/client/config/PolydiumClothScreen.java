package org.polyfrost.polydium.client.config;

import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.polyfrost.polydium.client.PolydiumConfig;
import org.polyfrost.polydium.client.Toggle;

import java.lang.reflect.Field;

/** Builds the Cloth Config screen from the annotated fields of PolydiumToggles. Only loaded when Cloth Config is present. */
public final class PolydiumClothScreen {
    private PolydiumClothScreen() {
    }

    public static Screen create(Screen parent) {
        ConfigBuilder builder = ConfigBuilder.create()
            .setParentScreen(parent)
            .setTitle(Component.literal("Polydium"))
            .setSavingRunnable(PolydiumConfig.INSTANCE::save);

        ConfigCategory category = builder.getOrCreateCategory(Component.literal("Performance"));
        ConfigEntryBuilder entries = builder.entryBuilder();

        for (Field field : PolydiumConfig.fields) {
            Toggle toggle = field.getAnnotation(Toggle.class);
            var entry = entries.startBooleanToggle(Component.literal(toggle.title()), get(field))
                .setDefaultValue(PolydiumConfig.defaultOf(field))
                .setSaveConsumer(value -> set(field, value));
            if (!toggle.description().isEmpty()) {
                entry.setTooltip(Component.literal(toggle.description()));
            }
            category.addEntry(entry.build());
        }

        return builder.build();
    }

    private static boolean get(Field field) {
        try {
            return field.getBoolean(null);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }

    private static void set(Field field, boolean value) {
        try {
            field.setBoolean(null, value);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException(e);
        }
    }
}
