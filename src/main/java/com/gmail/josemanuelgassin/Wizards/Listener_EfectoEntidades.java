package com.gmail.josemanuelgassin.Wizards;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Snowball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

class Listener_EfectoEntidades implements Listener {
	_Wizards main;
	Listener_EfectoEntidades(_Wizards instance) { main = instance; }

//============================================= Cancelar daño de caídas
	@EventHandler
	void dañoCaídas(EntityDamageEvent e) {
		if (!(e.getEntity() instanceof Player j)) return;
		if (e.getCause() != DamageCause.FALL) return;
		if (main.PrevenirDañoCaídas.contains(j.getName())) e.setCancelled(true);
	}

//============================================= Impactos de Proyectiles
	@EventHandler
	void impactosDeProyectiles(EntityDamageByEntityEvent e) {
		Entity en = e.getEntity();
		if (en.isDead()) return;
		if (main.FrostBite.isEmpty() && main.IceJail.isEmpty() && main.Bolt.isEmpty() && main.CadenasDeLuz.isEmpty()) return;
		if (e.getCause() != EntityDamageEvent.DamageCause.PROJECTILE) return;

		// Bolas de Nieve
		if (e.getDamager() instanceof Snowball pro) {
			if (!(pro.getShooter() instanceof Player)) return;
			UUID proid = pro.getUniqueId();
			if (main.FrostBite.containsKey(proid)) {
				String ruta = main.FrostBite.remove(proid);
				if (en instanceof LivingEntity le) {
					le.getWorld().playEffect(le.getLocation(), Effect.POTION_BREAK, Color.BLUE);
					le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, main.FC.getInt(ruta + "Slow_Duration") * 20, main.FC.getInt(ruta + "Slow_Power")));
					le.damage(main.FC.getInt(ruta + "Damage"));
				}
				return;
			}
			if (main.IceJail.contains(proid)) {
				main.IceJail.remove(proid);
				en.getWorld().playEffect(en.getLocation(), Effect.POTION_BREAK, Color.BLUE);
				Block b = en.getLocation().getBlock();
				// area de 3x3 cúbica de prisión de hielo
				List<Block> bloques = new ArrayList<Block>();
				List<Block> colocados = new ArrayList<Block>();

				for (int dy = 0; dy <= 2; dy++) {
					for (int dx = -1; dx <= 1; dx++) {
						for (int dz = -1; dz <= 1; dz++) {
							bloques.add(b.getLocation().add(dx, dy, dz).getBlock());
						}
					}
				}

				for (Block bloque : bloques) {
					if (!bloque.getType().isAir()) continue;
					bloque.setType(Material.ICE);
					colocados.add(bloque);
				}
				ParticleUtils.scheduleTemporaryIce(main, colocados, main.FC.getInt("Temporary_Ice_Seconds", 8));
				return;
			}
			if (main.CadenasDeLuz.containsKey(proid)) {
				String ruta = main.CadenasDeLuz.remove(proid);
				if (en instanceof LivingEntity le) {
					le.getWorld().playEffect(le.getLocation(), Effect.POTION_BREAK, Color.ORANGE);
					le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, main.FC.getInt(ruta + "Slow_Duration") * 20, main.FC.getInt(ruta + "Slow_Power")));
					le.damage(main.FC.getInt(ruta + "Damage"));
					le.setFireTicks(main.FC.getInt(ruta + "Burn_Time") * 20);
				}
			}
			return;
		}

		// Perlas de Ender
		if (e.getDamager() instanceof EnderPearl pro) {
			UUID proid = pro.getUniqueId();
			if (!(pro.getShooter() instanceof Player aj)) return;
			if (main.Bolt.containsKey(aj.getName())) {
				if (proid.equals(main.Bolt.get(aj.getName()))) {
					if (main.BoltNivel.containsKey(proid)) {
						String ruta = main.BoltNivel.remove(proid);
						main.u_MetodosEspeciales.enviadorDeEfectosPorTiempo(
								en,
								main.FC.getInt(ruta + "Damage_Times"),
								main.FC.getInt(ruta + "Damage_Timing") * 20,
								main.FC.getInt(ruta + "Damage"),
								"DañoPorTiempo",
								Color.ORANGE,
								true,
								null,
								null,
								false,
								false
						);
						return;
					}
				}
			}
		}
	}
}
