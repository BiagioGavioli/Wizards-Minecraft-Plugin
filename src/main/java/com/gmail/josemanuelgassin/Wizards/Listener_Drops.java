package com.gmail.josemanuelgassin.Wizards;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.CreatureSpawnEvent.SpawnReason;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

class Listener_Drops implements Listener {
	_Wizards main;
	Listener_Drops(_Wizards instance) { main = instance; }

//============================================= Drops de Maná y Exp
	@EventHandler
	void muerteDeEntidad(EntityDeathEvent e) {
		EntityType v = e.getEntityType();
		if (v == null) return;

		//// Opciones anti farmeo
		Location l = e.getEntity().getLocation();

		// regiones no permitidas
		if (!main.BlackList_Regiones_Drops.isEmpty() && main.u_WG != null) {
			if (main.u_WG.localizaciónEnRegiónDenegada(l)) return;
		}

		// mob nacido en spawner
		if (main.FC.getBoolean("Anti_Farm_Utilities.Disable_Drops_If.Mobs_From_Spawners")) {
			if (!main.Entidades_De_Spawner.isEmpty()) {
				if (main.Entidades_De_Spawner.remove(e.getEntity().getUniqueId())) {
					return;
				}
			}
		}

		EntityDamageEvent lastDamage = e.getEntity().getLastDamageCause();
		// mobs muertos por caída
		if (main.FC.getBoolean("Anti_Farm_Utilities.Disable_Drops_If.Mobs_Killed_By_Falls")
				&& lastDamage != null && lastDamage.getCause() == DamageCause.FALL) {
			return;
		}

		// mobs muertos por fuego
		if (main.FC.getBoolean("Anti_Farm_Utilities.Disable_Drops_If.Mobs_Killed_By_Fire")
				&& lastDamage != null && lastDamage.getCause() == DamageCause.FIRE_TICK) {
			return;
		}

		String et = resolverClaveEntidadConfig(v);

		// generar drops
		enviarPociones(l, et);
		crearNetherStar(l, et);
	}

	private String resolverClaveEntidadConfig(EntityType v) {
		String name = v.name();
		if (main.FC.contains("Entity_Drops." + name)) {
			return name;
		}
		// Compatibilidad con nombres legacy presentes en config.yml della 1.6.4
		return switch (v) {
			case MOOSHROOM -> "MUSHROOM_COW";
			case ZOMBIFIED_PIGLIN -> "PIG_ZOMBIE";
			case SNOW_GOLEM -> "SNOWMAN";
			default -> name;
		};
	}

//============================================= Logeo de mobs spawneados en mob spawners
	@EventHandler
	void spawnDeMob(CreatureSpawnEvent e) {
		if (e.getSpawnReason() != SpawnReason.SPAWNER) return;
		main.Entidades_De_Spawner.add(e.getEntity().getUniqueId());
	}

//======================= Drops de Pociones de Maná
	void enviarPociones(Location l, String et) {
		for (int i = 1; i < main.pociones; i++) {
			String pocionDrop = "Entity_Drops." + et + ".Potion_" + i;
			if (!main.FC.contains(pocionDrop)) continue;
			String pocion = "Mana_Potions.Potion_" + i;
			dropearPorcentaje(l, pocion, pocionDrop);
		}
	}

	void dropearPorcentaje(Location l, String pocion, String pocionDrop) {
		int porcentaje = main.FC.getInt(pocionDrop);
		int aleatorioDe1A100 = (int) (Math.random() * 100);

		if (porcentaje >= aleatorioDe1A100) {
			ItemStack is = crearPocion(pocion);
			l.getWorld().dropItemNaturally(l, is);
		}
	}

	// Crear Poción y devolver ItemStack
	ItemStack crearPocion(String pocion) {
		ItemStack is = new ItemStack(Material.POTION, 1);
		ItemMeta meta = is.getItemMeta();
		if (meta != null) {
			String nombre = main.FC.getString(pocion + ".Name", "Mana Potion");
			meta.setDisplayName(nombre.replace("&", "§"));
			List<String> Lore = main.FC.getStringList(pocion + ".Lore");
			if (!Lore.isEmpty()) {
				List<String> LoreColorido = new ArrayList<String>();
				Iterator<String> Iterador = Lore.iterator();
				while (Iterador.hasNext()) {
					String lineaDeLore = Iterador.next()
							.replace("%mana", String.valueOf(main.FC.getInt(pocion + ".Recover")))
							.replace("&", "§");
					LoreColorido.add(lineaDeLore);
				}
				meta.setLore(LoreColorido);
			}
			is.setItemMeta(meta);
		}
		return is;
	}

//======================= Drops de Nether Stars de EXP
	void crearNetherStar(Location l, String et) {
		int exp = main.FC.getInt("Entity_Drops." + et + ".EXP");
		if (exp <= 0) return;
		ItemStack is = new ItemStack(Material.NETHER_STAR, 1);
		ItemMeta meta = is.getItemMeta();
		if (meta != null) {
			meta.getPersistentDataContainer().set(main.expItemKey, PersistentDataType.INTEGER, exp);
			is.setItemMeta(meta);
		}
		l.getWorld().dropItemNaturally(l, is);
	}
}
