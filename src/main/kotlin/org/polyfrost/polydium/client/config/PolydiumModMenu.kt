package org.polyfrost.polydium.client.config

import com.terraformersmc.modmenu.api.ConfigScreenFactory
import com.terraformersmc.modmenu.api.ModMenuApi
import net.fabricmc.loader.api.FabricLoader

class PolydiumModMenu : ModMenuApi {
    override fun getModConfigScreenFactory(): ConfigScreenFactory<*> =
        ConfigScreenFactory { parent ->
            // null keeps Mod Menu's button disabled without Cloth Config
            if (FabricLoader.getInstance().isModLoaded("cloth-config")) PolydiumClothScreen.create(parent) else null
        }
}
