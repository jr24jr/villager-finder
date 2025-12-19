
/*
 *    MCreator note: This file will be REGENERATED on each build.
 */
package net.mcreator.zombievillagerfinder.init;

import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.DeferredRegister;

import net.minecraft.world.item.Item;

import net.mcreator.zombievillagerfinder.item.DetectorZombieItem;
import net.mcreator.zombievillagerfinder.ZombievillagerfinderMod;

public class ZombievillagerfinderModItems {
	public static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, ZombievillagerfinderMod.MODID);
	public static final RegistryObject<Item> DETECTOR_ZOMBIE = REGISTRY.register("detector_zombie", () -> new DetectorZombieItem());
	// Start of user code block custom items
	// End of user code block custom items
}
