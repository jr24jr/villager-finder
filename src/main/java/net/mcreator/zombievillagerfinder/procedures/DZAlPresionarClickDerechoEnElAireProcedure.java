package net.mcreator.zombievillagerfinder.procedures;

import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.network.chat.Component;

import java.util.List;
import net.minecraft.server.level.ServerLevel;

public class DZAlPresionarClickDerechoEnElAireProcedure {
	public static void execute(LevelAccessor world, Entity entity) {
		if (entity == null)
			return;

		if (!(entity instanceof Player player))
			return;

		// -----------------------------
		// 1) Verificar si tiene 1 esmeralda
		// -----------------------------
		int emeralds = 0;
		for (ItemStack stack : player.getInventory().items) {
			if (stack.getItem() == Items.EMERALD) {
				emeralds += stack.getCount();
			}
		}

		if (emeralds < 1) {
			player.displayClientMessage(Component.literal("Necesitas 1 esmeralda"), true);
			return;
		}

		// -----------------------------
		// 2) Consumir 1 esmeralda
		// -----------------------------
		int toRemove = 1;

		for (int i = 0; i < player.getInventory().items.size(); i++) {
			ItemStack stack = player.getInventory().items.get(i);

			if (stack.getItem() == Items.EMERALD) {
				int remove = Math.min(stack.getCount(), toRemove);
				stack.shrink(remove);
				toRemove -= remove;

				if (toRemove == 0)
					break;
			}
		}

		// -----------------------------
		// 3) Distancia visible segura (NO CRASHEA)
		// -----------------------------
		int chunks = 12; // valor seguro en cliente

		if (!player.level().isClientSide()) {
			// Solo en servidor → ya NO crashea
			chunks = player.level().getServer().getPlayerList().getViewDistance();
		}

		double radius = chunks * 16;

		// -----------------------------
		// 4) Buscar aldeano zombi más cercano
		// -----------------------------
		List<ZombieVillager> list =
				world.getEntitiesOfClass(ZombieVillager.class,
						player.getBoundingBox().inflate(radius),
						e -> true);

		ZombieVillager target = null;
		double minDist = Double.MAX_VALUE;

		for (ZombieVillager zv : list) {
			double d = player.distanceTo(zv);
			if (d < minDist) {
				minDist = d;
				target = zv;
			}
		}

		if (target != null) {
			int dist = (int) player.distanceTo(target);
			player.displayClientMessage(
					Component.literal("§aAldeano Zombi más cercano a " + dist + " bloques"),
					true
			);
			player.level().playSound(
	            null,
	            player.blockPosition(),
	            net.minecraft.sounds.SoundEvents.EXPERIENCE_ORB_PICKUP,
	            net.minecraft.sounds.SoundSource.PLAYERS,
	            1.0F, 1.0F
		    );
			// --------------------------------------
			// 5) Añadir partículas que señalan la dirección
			// --------------------------------------
			if (!player.level().isClientSide() && target != null) {
			    ServerLevel server = (ServerLevel) player.level();
			    double px = player.getX();
			    double py = player.getY() + 1.5;
			    double pz = player.getZ();
			
			    double tx = target.getX();
			    double ty = target.getY() + 1.0;
			    double tz = target.getZ();
			
			    // Vector dirección
			    double dx = (tx - px);
			    double dy = (ty - py);
			    double dz = (tz - pz);
			
			    int steps = 290;
			
			    // -------------------------------
			    // 💚 5) Línea de partículas hacia el aldeano zombi
			    // -------------------------------
			    for (int i = 0; i < steps; i++) {
			        double t = i / (double)steps;
			        double x = px + dx * t;
			        double y = py + dy * t;
			        double z = pz + dz * t;
			
			        server.sendParticles(
			                net.minecraft.core.particles.ParticleTypes.HAPPY_VILLAGER,
			                x, y, z,
			                1,
			                0, 0, 0,
			                0
			        );
			    }
			    // -------------------------------
			    // 🔥 6) Partículas alrededor del aldeano zombi
			    // -------------------------------
			    for (int i = 0; i < 60; i++) {
			
			        double ox = (Math.random() - 0.5) * 1.5;
			        double oy = Math.random() * 2;
			        double oz = (Math.random() - 0.5) * 1.5;
			
			        server.sendParticles(
			                net.minecraft.core.particles.ParticleTypes.FLAME,
			                tx + ox, ty + oy, tz + oz,
			                1,
			                0, 0, 0,
			                0
			        );
			    }
			}

		} else {
			player.displayClientMessage(
					Component.literal("§cNo hay aldeanos zombis en tu distancia de visión"),
					true
			);
		}
	}
}
