package com.gmail.josemanuelgassin.Wizards;

import java.util.List;

import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

class Util_MetodosEspeciales {
	_Wizards main;
	Util_MetodosEspeciales(_Wizards instance) { main = instance; }

//============================================= Obtener Entidad Objetivo
	Entity obtenerEntidadObjetivo(final Entity en) {
		return obtenerObjetivo(en, en.getWorld().getEntities());
	}

	<T extends Entity> T obtenerObjetivo(final Entity en, final Iterable<T> entidades) {
		if (en == null) return null;
		T objetivo = null;
		final double threshold = 1;
		for (final T obtener : entidades) {
			if (obtener.equals(en)) continue;
			final Vector n = obtener.getLocation().toVector().subtract(en.getLocation().toVector());
			if (en.getLocation().getDirection().normalize().crossProduct(n).lengthSquared() < threshold
					&& n.clone().normalize().dot(en.getLocation().getDirection().normalize()) >= 0) {
				if (objetivo == null || objetivo.getLocation().distanceSquared(en.getLocation()) > obtener.getLocation().distanceSquared(en.getLocation())) {
					objetivo = obtener;
				}
			}
		}
		return objetivo;
	}

//============================================= Efectos por tiempo (repetidas veces)
	void enviadorDeEfectosPorTiempo(Entity en, int repeticiones, int timing, int daño, String funcion, Color efecto, boolean entidad, Location lTerreno, Player j, boolean quemarBloques, boolean romperBloques) {
		int tiempoVariable = 0;
		for (int i = 0; i < repeticiones; i++) {
			if (entidad && (en == null || en.isDead() || !en.isValid())) return;
			tiempoVariable += timing;
			temporizadorDeEfectosPorTiempo(en, tiempoVariable, daño, funcion, efecto, entidad, lTerreno, j, quemarBloques, romperBloques);
		}
	}

	void temporizadorDeEfectosPorTiempo(final Entity en, int timing, final int daño, final String funcion, final Color efecto, final boolean entidad, final Location lTerreno, final Player j, final boolean quemarBloques, final boolean romperBloques) {
		main.getServer().getScheduler().scheduleSyncDelayedTask(main, new Runnable() {
			public void run() {
				if (entidad && (en == null || en.isDead() || !en.isValid())) return;
				if (funcion.equals("ExplosionesPorTiempo")) {
					Location l = en.getLocation();
					l.getWorld().createExplosion(l.getX(), l.getY() + 1, l.getZ(), daño, false, false);
				}
				if (funcion.equals("DañoPorTiempo")) {
					if (en instanceof LivingEntity le) {
						le.getWorld().playEffect(le.getLocation(), Effect.POTION_BREAK, efecto != null ? efecto : Color.BLUE);
						le.damage(daño);
					}
				}
				if (funcion.equals("Void")) {
					lTerreno.getWorld().createExplosion(lTerreno.getX(), lTerreno.getY(), lTerreno.getZ(), daño, quemarBloques, romperBloques);
				}
				if (funcion.equals("Void2")) {
					if (en == null || !en.isValid()) return;
					en.getWorld().playEffect(en.getLocation(), Effect.ENDER_SIGNAL, null);
					List<Entity> entidades = en.getNearbyEntities(15, 15, 15);
					entidades.remove(j);

					for (Entity cercana : entidades) {
						if (!(cercana instanceof LivingEntity le)) continue;
						le.getWorld().playEffect(le.getLocation(), Effect.POTION_BREAK, efecto != null ? efecto : Color.FUCHSIA);
						Vector unidadVector = le.getLocation().toVector().subtract(lTerreno.toVector()).normalize();
						unidadVector.setY(+0.15);
						le.setVelocity(unidadVector.multiply(-2));
					}
				}
			}
		}, timing);
	}

//============================================= Obtener Dirección del Jugador
	final BlockFace[] eje = { BlockFace.NORTH, BlockFace.EAST, BlockFace.SOUTH, BlockFace.WEST };
	final BlockFace[] radial = { BlockFace.NORTH, BlockFace.NORTH_EAST, BlockFace.EAST, BlockFace.SOUTH_EAST, BlockFace.SOUTH, BlockFace.SOUTH_WEST, BlockFace.WEST, BlockFace.NORTH_WEST };

	BlockFace yawADireccion(float yaw) {
		return yawADireccion(yaw, false);
	}

	BlockFace yawADireccion(float yaw, boolean useSubCardinalDirections) {
		if (useSubCardinalDirections) {
			return radial[Math.round(yaw / 45f) & 0x7];
		} else {
			return eje[Math.round(yaw / 90f) & 0x3];
		}
	}

	// Arreglar descompensación de servidor:
	BlockFace arreglarDirección(BlockFace bf) {
		return switch (bf) {
			case NORTH -> BlockFace.SOUTH;
			case SOUTH -> BlockFace.NORTH;
			case EAST -> BlockFace.WEST;
			case WEST -> BlockFace.EAST;
			default -> bf;
		};
	}

	// Entidad es No muerto?
	boolean esUndead(EntityType et) {
		return switch (et) {
			case ZOMBIFIED_PIGLIN, ZOMBIE, SKELETON, WITHER_SKELETON, STRAY, BOGGED,
					HUSK, DROWNED, ZOMBIE_VILLAGER, PHANTOM, ZOGLIN, WITHER,
					SKELETON_HORSE, ZOMBIE_HORSE -> true;
			default -> false;
		};
	}

	void curarEntidad(LivingEntity le, int porcentaje) {
		double vida = le.getHealth();
		AttributeInstance attr = le.getAttribute(Attribute.MAX_HEALTH);
		double vidaMax = (attr != null) ? attr.getValue() : 20.0;
		double vidaCurar = (vidaMax * porcentaje) / 100.0;
		double vidaFinal = vida + vidaCurar;
		le.getWorld().playEffect(le.getLocation(), Effect.POTION_BREAK, Color.RED);
		if (vidaFinal > vidaMax) {
			le.setHealth(vidaMax);
			return;
		}
		le.setHealth(vidaFinal);
	}
}
