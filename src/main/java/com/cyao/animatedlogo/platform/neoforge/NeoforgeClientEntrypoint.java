package com.cyao.animatedlogo.platform.neoforge;

//? neoforge {

/*import com.cyao.animatedlogo.AnimatedLogo;
import com.cyao.animatedlogo.config.ConfigScreens;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod(value = AnimatedLogo.MOD_ID, dist = Dist.CLIENT)
public class NeoforgeClientEntrypoint {

	public NeoforgeClientEntrypoint(ModContainer container) {
		if (ConfigScreens.isAvailable()) {
			container.registerExtensionPoint(IConfigScreenFactory.class, new IConfigScreenFactory() {
				@Override
				public Screen createScreen(ModContainer mod, Screen parent) {
					return ConfigScreens.create(parent);
				}
			});
		}
	}
}
*///?}
