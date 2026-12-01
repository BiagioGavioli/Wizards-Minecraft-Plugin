package com.gmail.josemanuelgassin.Wizards;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.BlockData;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Creature;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.LargeFireball;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.SmallFireball;
import org.bukkit.entity.Snowball;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionEffectTypeCategory;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

/**
 * Gestione del lancio di tutti i 43 incantesimi e dei relativi controlli WorldGuard/Mana/Cooldown.
 *
 * @author Jose Manuel Gassin Perez-Traverso
 * @author BlazeLegend1981 (1.21.2 Migration, Visual Effects & 10 New Spells)
 */
class Listener_LanzarHechizos implements Listener {
	_Wizards main;
	Listener_LanzarHechizos(_Wizards instance) { main = instance; }

//============================================= Lanzar Hechizos
	@EventHandler
	void ejecutarHechizo(PlayerInteractEvent e) {
		if (e.getAction() != Action.LEFT_CLICK_AIR && e.getAction() != Action.LEFT_CLICK_BLOCK) return;
		if (e.getHand() != null && e.getHand() != EquipmentSlot.HAND) return;
		final Player j = e.getPlayer();
		ItemStack mano = j.getInventory().getItemInMainHand();
		if (mano.getType() != Material.BOOK) return;
		String jn = j.getName();

		// Check Seguro (pasar maná a hashmap, cargar usuario...)
		if (!main.checkSeguro(jn)) return;

		//// Tipo de Hechizo Seleccionado
		String HechizoSeleccionado = main.lch.leerHechizoSeleccionado(j);
		if (HechizoSeleccionado.isEmpty()) return;

		//// Nombre y Nivel de Hechizo
		String[] NombreYNivel = HechizoSeleccionado.split(":");
		final String NombreHechizo = NombreYNivel[0];
		final int NivelHechizo = Integer.parseInt(NombreYNivel[1]);

		// whitelist de regiones
		if (!esUbicaciónPermitida(j.getLocation(), NombreHechizo, NivelHechizo)) {
			j.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("SpellCast.Restricted.Region"));
			return;
		}

		//// Mirar si el hechizo está en cooldown
		if (!main.hcd.mirarCD(j, NombreHechizo)) return;

		// Coste de Maná
		int CosteManá = main.FC.getInt("Spells." + NombreHechizo + ".Level_" + NivelHechizo + ".Mana_Cost");
		if (j.hasPermission("wizards.mana.bypass")) CosteManá = 0;

		//// Comprobar que se tenga maná suficiente para lanzar el hechizo
		if (!comprobarManá(j, NombreHechizo, CosteManá)) return;

		final Location jLoc = j.getLocation();
		final String ruta = "Spells." + NombreHechizo + ".Level_" + NivelHechizo + ".Specific_Parameters.";
		int CoolDown = main.FC.getInt("Spells." + NombreHechizo + ".Level_" + NivelHechizo + ".CoolDown");

		// FireBall
		if (NombreHechizo.equals("FireBall")) {
			j.playSound(jLoc, Sound.BLOCK_FIRE_EXTINGUISH, 1, 0);
			Location l = j.getEyeLocation().toVector().add(jLoc.getDirection().multiply(2)).toLocation(j.getWorld(), jLoc.getYaw(), jLoc.getPitch());
			Projectile pro = j.launchProjectile(SmallFireball.class);
			Vector dirección = l.getDirection().normalize();
			pro.setVelocity(dirección.multiply(dirección.length() * main.FC.getInt(ruta + "Projectile_Speed") / 100.0));
			ParticleUtils.attachProjectileTrail(main, pro, Particle.FLAME, Particle.SMOKE, 1L, 200);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// FireBlast
		if (NombreHechizo.equals("FireBlast")) {
			j.playSound(jLoc, Sound.ENTITY_GHAST_SHOOT, 1, 0);
			Location l = j.getEyeLocation().toVector().add(jLoc.getDirection().multiply(2)).toLocation(j.getWorld(), jLoc.getYaw(), jLoc.getPitch());
			Fireball bolaFuego = j.getWorld().spawn(l, Fireball.class);
			Vector dirección = l.getDirection().normalize();
			bolaFuego.setVelocity(dirección.multiply(dirección.length() * main.FC.getInt(ruta + "Projectile_Speed") / 100.0));
			main.FireBlast.put(bolaFuego.getUniqueId(), ruta);
			ParticleUtils.attachProjectileTrail(main, bolaFuego, Particle.FLAME, Particle.LAVA, 1L, 200);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// FlameDash
		if (NombreHechizo.equals("FlameDash")) {
			double dashPower = main.FC.getDouble(ruta + "Dash_Power", 1.8);
			final int dashTicks = Math.max(4, Math.min(30, main.FC.getInt(ruta + "Dash_Ticks", 14)));
			final double hitRange = main.FC.getDouble(ruta + "Effect_Range", 2.4);
			final double damage = main.FC.getDouble(ruta + "Damage", 5.0);
			final int burnSeconds = main.FC.getInt(ruta + "Burn_Time", 4);

			Vector dir = jLoc.getDirection();
			Vector dashVec = dir.clone().setY(0);
			if (dashVec.lengthSquared() < 0.001) {
				dashVec = dir.clone();
			}
			dashVec.normalize().multiply(dashPower);
			dashVec.setY(Math.max(0.22, Math.min(0.55, dir.getY() * 0.65 + 0.25)));
			j.setVelocity(dashVec);
			activarInmunidadCaida(jn, 3);

			j.getWorld().playSound(jLoc, Sound.ENTITY_BLAZE_SHOOT, 1.0f, 1.2f);
			j.getWorld().spawnParticle(Particle.FLAME, jLoc.clone().add(0, 0.5, 0), 20, 0.4, 0.3, 0.4, 0.08);

			final Set<UUID> golpeados = new HashSet<UUID>();
			new BukkitRunnable() {
				int ticks = 0;

				@Override
				public void run() {
					ticks++;
					if (!j.isOnline() || !j.isValid() || j.isDead() || ticks > dashTicks) {
						cancel();
						return;
					}
					Location cur = j.getLocation();
					World w = cur.getWorld();
					if (w == null) {
						cancel();
						return;
					}
					w.spawnParticle(Particle.FLAME, cur.clone().add(0, 0.4, 0), 8, 0.25, 0.25, 0.25, 0.03);
					w.spawnParticle(Particle.SOUL_FIRE_FLAME, cur.clone().add(0, 0.3, 0), 4, 0.2, 0.2, 0.2, 0.02);
					w.spawnParticle(Particle.SMOKE, cur.clone().add(0, 0.4, 0), 3, 0.2, 0.2, 0.2, 0.02);

					for (Entity en : j.getNearbyEntities(hitRange, hitRange, hitRange)) {
						if (!(en instanceof LivingEntity le)) continue;
						if (golpeados.contains(le.getUniqueId())) continue;
						if (!puedeAfectar(j, le, NombreHechizo, NivelHechizo)) continue;
						golpeados.add(le.getUniqueId());
						le.damage(damage, j);
						le.setFireTicks(burnSeconds * 20);
						w.spawnParticle(Particle.FLAME, le.getLocation().add(0, 0.8, 0), 15, 0.35, 0.4, 0.35, 0.06);
						w.playSound(le.getLocation(), Sound.ENTITY_BLAZE_HURT, 0.8f, 1.1f);
					}
				}
			}.runTaskTimer(main, 1L, 1L);

			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// InfernoNova
		if (NombreHechizo.equals("InfernoNova")) {
			double range = main.FC.getDouble(ruta + "Effect_Range", 6.5);
			double damage = main.FC.getDouble(ruta + "Damage", 6.0);
			int burnSeconds = main.FC.getInt(ruta + "Burn_Time", 5);
			double pushPower = main.FC.getDouble(ruta + "Push_Power", 1.8);

			jLoc.getWorld().playSound(jLoc, Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 1.0f, 1.0f);
			jLoc.getWorld().spawnParticle(Particle.SOUL_FIRE_FLAME, jLoc.clone().add(0, 0.6, 0), 30, 0.6, 0.4, 0.6, 0.12);
			ParticleUtils.spawnExpandingShockwave(main, jLoc, range, Particle.FLAME, Particle.LAVA);

			for (Entity en : j.getNearbyEntities(range, range, range)) {
				if (!(en instanceof LivingEntity le)) continue;
				if (le.getLocation().distance(jLoc) > range) continue;
				if (!puedeAfectar(j, le, NombreHechizo, NivelHechizo)) continue;
				le.damage(damage, j);
				le.setFireTicks(burnSeconds * 20);
				aplicarKnockback(le, jLoc, pushPower, 0.4);
			}
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Destruction
		if (NombreHechizo.equals("Destruction")) {
			Location l = j.getTargetBlock((Set<Material>) null, main.FC.getInt(ruta + "Cast_Range")).getLocation();
			l.getWorld().createExplosion(l.getX(), l.getY(), l.getZ(), main.FC.getInt(ruta + "Explosion_Power"), main.FC.getBoolean(ruta + "Ignite_Blocks"), main.FC.getBoolean(ruta + "Destroy_Blocks"));
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Fire Aura
		if (NombreHechizo.equals("FireAura")) {
			main.sch.temporizadorDeAuras(j, main.FC.getInt(ruta + "Aura_Duration"), main.FC.getInt(ruta + "Aura_Range"), main.FC.getInt(ruta + "Aura_Timing"), 0, main.FC.getInt(ruta + "Burn_Time"), "FireAura");
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Fire Snake
		if (NombreHechizo.equals("FireSnake")) {
			j.playSound(jLoc, Sound.ENTITY_GHAST_WARN, 1, 0);
			final int rango = main.FC.getInt(ruta + "Cast_Range");
			BlockFace dirección = main.u_MetodosEspeciales.arreglarDirección(main.u_MetodosEspeciales.yawADireccion(jLoc.getYaw()));
			Location locVariable = j.getLocation();

			double x = 0;
			double z = 0;

			if (dirección == BlockFace.NORTH) z = -1;
			if (dirección == BlockFace.SOUTH) z = +1;
			if (dirección == BlockFace.EAST) x = +1;
			if (dirección == BlockFace.WEST) x = -1;

			final double xFinal = x;
			final double zFinal = z;

			// incendiar bloques en linea
			int tiempo = 0;
			locVariable.add(x, 0, z);
			for (int i = 0; i < rango; i++) {
				Block b = locVariable.add(x, 0, z).getBlock();
				if (!b.getType().isAir()) break;
				modificadorDeBloques(tiempo, b, Material.FIRE);
				tiempo += 2;
			}

			// causar explosión
			final Location explosion = locVariable;
			final int tiempoNuevo = tiempo;
			new BukkitRunnable() {
				@Override
				public void run() {
					if (explosion.getWorld() != null) {
						explosion.getWorld().createExplosion(explosion.getX(), explosion.getY(), explosion.getZ(), main.FC.getInt(ruta + "Explosion_Power"), main.FC.getBoolean(ruta + "Ignite_Blocks"), main.FC.getBoolean(ruta + "Destroy_Blocks"));
						comprobarBloques(rango, jLoc.clone(), xFinal, zFinal, Material.FIRE, Material.AIR, tiempoNuevo);
					}
				}
			}.runTaskLater(main, Math.max(1L, tiempo));
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Eyes Of Doom
		if (NombreHechizo.equals("EyesOfDoom")) {
			Entity en = main.u_MetodosEspeciales.obtenerEntidadObjetivo(j);
			if (en == null) return;
			double distancia = j.getEyeLocation().distance(en.getLocation());
			if (distancia > main.FC.getInt(ruta + "Cast_Range")) return;
			j.playSound(jLoc, Sound.ENTITY_WITHER_SHOOT, 1, 0);
			ParticleUtils.drawRay(
					j.getEyeLocation(),
					en.getLocation().add(0, en.getHeight() * 0.5, 0),
					Particle.FLAME,
					Particle.SOUL_FIRE_FLAME,
					new Particle.DustOptions(Color.fromRGB(220, 30, 10), 1.25f),
					0.35
			);
			en.setFireTicks(main.FC.getInt(ruta + "Burn_Time") * 20);
			en.getWorld().playEffect(en.getLocation(), Effect.POTION_BREAK, Color.MAROON);
			main.u_MetodosEspeciales.enviadorDeEfectosPorTiempo(en, main.FC.getInt(ruta + "Explosion_Amount"), main.FC.getInt(ruta + "Explosion_Timing") * 20, main.FC.getInt(ruta + "Explosion_Power"), "ExplosionesPorTiempo", null, true, null, null, main.FC.getBoolean(ruta + "Ignite_Blocks"), main.FC.getBoolean(ruta + "Destroy_Blocks"));
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Meteor
		if (NombreHechizo.equals("Meteor")) {
			Location lObjetivo = j.getTargetBlock((Set<Material>) null, main.FC.getInt(ruta + "Cast_Range")).getLocation();
			if (lObjetivo.getBlock().getType().isAir()) return;
			j.playSound(j.getLocation(), Sound.ENTITY_WITHER_DEATH, 1, 0);
			Location lOrigen = new Location(lObjetivo.getWorld(), lObjetivo.getX(), lObjetivo.getY() + 12, lObjetivo.getZ(), 0, 0);
			Fireball bolaFuego = j.getWorld().spawn(lOrigen, LargeFireball.class);

			double xDis = lObjetivo.getX() - lOrigen.getX();
			double yDis = lObjetivo.getY() - lOrigen.getY();
			double zDis = lObjetivo.getZ() - lOrigen.getZ();

			double Dis = Math.sqrt((xDis * xDis) + (yDis * yDis) + (zDis * zDis));

			double xVel = (xDis / Dis) * 0.8;
			double yVel = (yDis / Dis) * 0.8;
			double zVel = (zDis / Dis) * 0.8;

			Vector vectorFinal = new Vector(xVel, yVel, zVel);

			bolaFuego.setVelocity(vectorFinal);
			bolaFuego.setDirection(vectorFinal);

			main.Meteoritos.put(bolaFuego.getUniqueId(), ruta);
			ParticleUtils.attachProjectileTrail(main, bolaFuego, Particle.FLAME, Particle.LARGE_SMOKE, 1L, 120);
			ParticleUtils.spawnMeteorWarningCircle(main, lObjetivo, bolaFuego, 120);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// FrostBite
		if (NombreHechizo.equals("FrostBite")) {
			Projectile pro = j.launchProjectile(Snowball.class);
			Vector v = pro.getVelocity();
			pro.setVelocity(v.multiply(v.length() * main.FC.getInt(ruta + "Projectile_Speed") / 100.0));
			main.FrostBite.put(pro.getUniqueId(), ruta);
			ParticleUtils.attachProjectileTrail(main, pro, Particle.SNOWFLAKE, Particle.ITEM_SNOWBALL, 1L, 200);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Hypothermia
		if (NombreHechizo.equals("Hypothermia")) {
			Entity en = main.u_MetodosEspeciales.obtenerEntidadObjetivo(j);
			if (!(en instanceof LivingEntity le) || en.isDead()) return;
			double distancia = j.getEyeLocation().distance(en.getLocation());
			if (distancia > main.FC.getInt(ruta + "Cast_Range")) return;
			j.getWorld().playEffect(jLoc, Effect.POTION_BREAK, Color.AQUA);
			j.playSound(jLoc, Sound.ENTITY_PLAYER_BREATH, 1, 0);
			ParticleUtils.drawRay(
					j.getEyeLocation(),
					le.getLocation().add(0, le.getHeight() * 0.5, 0),
					Particle.SNOWFLAKE,
					Particle.CLOUD,
					new Particle.DustOptions(Color.fromRGB(100, 220, 255), 1.2f),
					0.35
			);
			le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, main.FC.getInt(ruta + "Slow_Duration") * 20, main.FC.getInt(ruta + "Slow_Power")));
			main.u_MetodosEspeciales.enviadorDeEfectosPorTiempo(en, main.FC.getInt(ruta + "Damage_Times"), main.FC.getInt(ruta + "Damage_Timing") * 20, main.FC.getInt(ruta + "Damage"), "DañoPorTiempo", Color.BLUE, true, null, null, false, false);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// FrostNova
		if (NombreHechizo.equals("FrostNova")) {
			double range = main.FC.getDouble(ruta + "Effect_Range", 6.5);
			double damage = main.FC.getDouble(ruta + "Damage", 4.0);
			int freezeSeconds = main.FC.getInt(ruta + "Freeze_Seconds", 6);
			int slowPower = main.FC.getInt(ruta + "Slow_Power", 3);
			int slowDuration = main.FC.getInt(ruta + "Slow_Duration", 4);

			jLoc.getWorld().playSound(jLoc, Sound.ENTITY_PLAYER_HURT_FREEZE, 1.0f, 1.1f);
			jLoc.getWorld().playSound(jLoc, Sound.BLOCK_GLASS_BREAK, 0.8f, 1.3f);
			jLoc.getWorld().spawnParticle(Particle.SNOWFLAKE, jLoc.clone().add(0, 0.6, 0), 40, 1.2, 0.6, 1.2, 0.08);
			ParticleUtils.spawnExpandingShockwave(main, jLoc, range, Particle.SNOWFLAKE, Particle.ITEM_SNOWBALL);

			for (Entity en : j.getNearbyEntities(range, range, range)) {
				if (!(en instanceof LivingEntity le)) continue;
				if (le.getLocation().distance(jLoc) > range) continue;
				if (!puedeAfectar(j, le, NombreHechizo, NivelHechizo)) continue;
				le.damage(damage, j);
				le.setFreezeTicks(Math.max(le.getFreezeTicks(), freezeSeconds * 20));
				le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, slowDuration * 20, slowPower));
				le.getWorld().spawnParticle(Particle.SNOWFLAKE, le.getLocation().add(0, 0.9, 0), 16, 0.35, 0.4, 0.35, 0.04);
			}
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// GlacialLance
		if (NombreHechizo.equals("GlacialLance")) {
			double maxDist = main.FC.getDouble(ruta + "Cast_Range", 20.0);
			double damage = main.FC.getDouble(ruta + "Damage", 7.0);
			int freezeSeconds = main.FC.getInt(ruta + "Freeze_Seconds", 5);
			int slowPower = main.FC.getInt(ruta + "Slow_Power", 3);
			int slowDuration = main.FC.getInt(ruta + "Slow_Duration", 4);

			Location eye = j.getEyeLocation();
			Vector dir = eye.getDirection().normalize();
			World w = eye.getWorld();

			RayTraceResult blockHit = w.rayTraceBlocks(eye, dir, maxDist, FluidCollisionMode.NEVER, true);
			double actualDist = (blockHit != null) ? blockHit.getHitPosition().distance(eye.toVector()) : maxDist;
			Location endLoc = eye.clone().add(dir.clone().multiply(actualDist));

			w.playSound(jLoc, Sound.BLOCK_AMETHYST_BLOCK_CHIME, 1.0f, 1.4f);
			w.playSound(jLoc, Sound.ITEM_TRIDENT_THROW, 0.9f, 1.6f);
			ParticleUtils.drawRay(
					eye.clone().add(dir.clone().multiply(0.6)),
					endLoc,
					Particle.SNOWFLAKE,
					Particle.END_ROD,
					new Particle.DustOptions(Color.fromRGB(130, 235, 255), 1.35f),
					0.3
			);

			Vector eyeVec = eye.toVector();
			for (Entity en : j.getNearbyEntities(actualDist + 2.0, actualDist + 2.0, actualDist + 2.0)) {
				if (!(en instanceof LivingEntity le)) continue;
				if (!puedeAfectar(j, le, NombreHechizo, NivelHechizo)) continue;
				if (le.getBoundingBox().expand(0.45).rayTrace(eyeVec, dir, actualDist) == null) continue;

				le.damage(damage, j);
				le.setFreezeTicks(Math.max(le.getFreezeTicks(), freezeSeconds * 20));
				le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, slowDuration * 20, slowPower));
				w.spawnParticle(Particle.ITEM_SNOWBALL, le.getLocation().add(0, 0.9, 0), 14, 0.3, 0.4, 0.3, 0.08);
				w.playSound(le.getLocation(), Sound.BLOCK_GLASS_BREAK, 0.8f, 1.5f);
			}
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// IceAura
		if (NombreHechizo.equals("IceAura")) {
			main.sch.temporizadorDeAuras(j, main.FC.getInt(ruta + "Aura_Duration"), main.FC.getInt(ruta + "Aura_Range"), main.FC.getInt(ruta + "Aura_Timing"), main.FC.getInt(ruta + "Slow_Power"), main.FC.getInt(ruta + "Slow_Duration"), "IceAura");
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// IceJail
		if (NombreHechizo.equals("IceJail")) {
			Projectile pro = j.launchProjectile(Snowball.class);
			Vector v = pro.getVelocity();
			pro.setVelocity(v.multiply(v.length() * main.FC.getInt(ruta + "Projectile_Speed") / 100.0));
			main.IceJail.add(pro.getUniqueId());
			ParticleUtils.attachProjectileTrail(main, pro, Particle.SNOWFLAKE, Particle.CLOUD, 2L, 200);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// IceWall
		if (NombreHechizo.equals("IceWall")) {
			Location lOrigen = j.getTargetBlock((Set<Material>) null, main.FC.getInt(ruta + "Cast_Range")).getLocation();
			Block b = lOrigen.getBlock();
			if (b.getType().isAir()) return;

			lOrigen.getWorld().playEffect(lOrigen.clone().add(0, +2, 0), Effect.POTION_BREAK, Color.BLUE);
			BlockFace dirección = main.u_MetodosEspeciales.arreglarDirección(main.u_MetodosEspeciales.yawADireccion(j.getLocation().getYaw()));

			double x = 0;
			double z = 0;
			double xModf = 0;
			double zModf = 0;

			if (dirección == BlockFace.NORTH) {
				x = -3;
				xModf = +1;
			}
			if (dirección == BlockFace.SOUTH) {
				x = +3;
				xModf = -1;
			}
			if (dirección == BlockFace.EAST) {
				z = -3;
				zModf = +1;
			}
			if (dirección == BlockFace.WEST) {
				z = +3;
				zModf = -1;
			}

			// muro de 7x3 de hielo
			List<Block> bloques = new ArrayList<Block>();
			List<Block> colocados = new ArrayList<Block>();
			for (int row = 1; row <= 3; row++) {
				double cx = x;
				double cz = z;
				for (int col = 0; col < 7; col++) {
					bloques.add(b.getLocation().add(cx, row, cz).getBlock());
					cx += xModf;
					cz += zModf;
				}
			}

			for (Block bloque : bloques) {
				if (!bloque.getType().isAir()) continue;
				bloque.setType(Material.ICE);
				colocados.add(bloque);
			}
			ParticleUtils.scheduleTemporaryIce(main, colocados, main.FC.getInt("Temporary_Ice_Seconds", 8));
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Blizzard
		if (NombreHechizo.equals("Blizzard")) {
			j.playSound(jLoc, Sound.ENTITY_WITHER_SHOOT, 1, 0);
			jLoc.getWorld().playEffect(jLoc, Effect.POTION_BREAK, Color.BLUE);
			int range = main.FC.getInt(ruta + "Effect_Range");
			ParticleUtils.spawnExpandingShockwave(main, jLoc, range, Particle.SNOWFLAKE, Particle.CLOUD);
			List<Entity> entidades = j.getNearbyEntities(range, range, range);

			for (Entity en : entidades) {
				if (!(en instanceof LivingEntity le)) continue;
				le.damage(main.FC.getInt(ruta + "Damage"));
				le.getWorld().playEffect(le.getLocation(), Effect.POTION_BREAK, Color.BLUE);
				le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, main.FC.getInt(ruta + "Slow_Duration") * 20, main.FC.getInt(ruta + "Slow_Power")));
			}
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Bolt
		if (NombreHechizo.equals("Bolt")) {
			Projectile pro = j.launchProjectile(EnderPearl.class);
			Vector v = pro.getVelocity();
			pro.setVelocity(v.multiply(v.length() * main.FC.getInt(ruta + "Projectile_Speed") / 100.0));
			main.Bolt.put(jn, pro.getUniqueId());
			main.BoltNivel.put(pro.getUniqueId(), ruta);
			ParticleUtils.attachProjectileTrail(main, pro, Particle.ELECTRIC_SPARK, Particle.PORTAL, 1L, 200);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Thunder
		if (NombreHechizo.equals("Thunder")) {
			Location l = j.getTargetBlock((Set<Material>) null, main.FC.getInt(ruta + "Cast_Range")).getLocation();
			if (l.getBlock().getType().isAir()) return;
			l.getWorld().strikeLightning(l);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// TempestLeap
		if (NombreHechizo.equals("TempestLeap")) {
			double leapPower = main.FC.getDouble(ruta + "Leap_Power", 1.5);
			double leapUpward = main.FC.getDouble(ruta + "Leap_Upward", 0.85);
			int noFallSeconds = main.FC.getInt(ruta + "No_Fall_Duration", 6);

			Vector dir = jLoc.getDirection();
			Vector horizontal = dir.clone().setY(0);
			if (horizontal.lengthSquared() < 0.001) {
				horizontal = dir.clone();
			}
			horizontal.normalize().multiply(leapPower);
			horizontal.setY(Math.max(leapUpward, Math.min(1.45, dir.getY() * leapPower + 0.45)));
			j.setVelocity(horizontal);

			activarInmunidadCaida(jn, noFallSeconds);
			jLoc.getWorld().playSound(jLoc, Sound.ENTITY_BREEZE_WIND_BURST, 1.0f, 1.1f);
			jLoc.getWorld().spawnParticle(Particle.GUST, jLoc.clone().add(0, 0.4, 0), 3, 0.3, 0.2, 0.3, 0.0);
			ParticleUtils.spawnExpandingShockwave(main, jLoc, 3.0, Particle.CLOUD, Particle.ELECTRIC_SPARK);
			ParticleUtils.attachProjectileTrail(main, j, Particle.CLOUD, Particle.ELECTRIC_SPARK, 2L, 30);

			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// ThunderBolt
		if (NombreHechizo.equals("ThunderBolt")) {
			Location l = j.getTargetBlock((Set<Material>) null, main.FC.getInt(ruta + "Cast_Range")).getLocation();
			if (l.getBlock().getType().isAir()) return;
			l.getWorld().strikeLightning(l);
			l.getWorld().createExplosion(l.getX(), l.getY(), l.getZ(), main.FC.getInt(ruta + "Explosion_Power"), main.FC.getBoolean(ruta + "Ignite_Blocks"), main.FC.getBoolean(ruta + "Destroy_Blocks"));
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// ChainLightning
		if (NombreHechizo.equals("ChainLightning")) {
			double castRange = main.FC.getDouble(ruta + "Cast_Range", 18.0);
			double chainRange = main.FC.getDouble(ruta + "Chain_Range", 8.0);
			int maxTargets = Math.max(2, main.FC.getInt(ruta + "Max_Targets", 3));
			double damage = main.FC.getDouble(ruta + "Damage", 7.0);

			List<LivingEntity> candidatosIniciales = new ArrayList<LivingEntity>();
			for (Entity en : j.getNearbyEntities(castRange, castRange, castRange)) {
				if (!(en instanceof LivingEntity le)) continue;
				if (!puedeAfectar(j, le, NombreHechizo, NivelHechizo)) continue;
				candidatosIniciales.add(le);
			}
			LivingEntity current = main.u_MetodosEspeciales.obtenerObjetivo(j, candidatosIniciales);
			if (current == null || j.getEyeLocation().distance(current.getLocation()) > castRange) return;

			Set<UUID> golpeados = new HashSet<UUID>();
			Location prevPoint = j.getEyeLocation();
			Particle.DustOptions sparkDust = new Particle.DustOptions(Color.fromRGB(255, 255, 110), 1.15f);

			for (int hop = 0; hop < maxTargets && current != null; hop++) {
				golpeados.add(current.getUniqueId());
				Location targetCenter = current.getLocation().add(0, current.getHeight() * 0.5, 0);

				ParticleUtils.drawRay(prevPoint, targetCenter, Particle.ELECTRIC_SPARK, Particle.END_ROD, sparkDust, 0.28);
				current.getWorld().strikeLightningEffect(current.getLocation());
				current.getWorld().playSound(current.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_IMPACT, 0.85f, 1.3f);
				current.damage(damage, j);

				// Cercare il prossimo nemico entro Chain_Range
				LivingEntity next = null;
				double bestDistSq = chainRange * chainRange;
				for (Entity nearby : current.getNearbyEntities(chainRange, chainRange, chainRange)) {
					if (!(nearby instanceof LivingEntity candidate)) continue;
					if (golpeados.contains(candidate.getUniqueId())) continue;
					if (!puedeAfectar(j, candidate, NombreHechizo, NivelHechizo)) continue;
					double distSq = candidate.getLocation().distanceSquared(current.getLocation());
					if (distSq <= bestDistSq) {
						bestDistSq = distSq;
						next = candidate;
					}
				}
				prevPoint = targetCenter;
				current = next;
			}
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// StaticAura
		if (NombreHechizo.equals("StaticAura")) {
			main.sch.temporizadorDeAuras(j, main.FC.getInt(ruta + "Aura_Duration"), main.FC.getInt(ruta + "Aura_Range"), main.FC.getInt(ruta + "Aura_Timing"), main.FC.getInt(ruta + "Damage"), 0, "StaticAura");
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// StormChild
		if (NombreHechizo.equals("StormChild")) {
			main.sch.temporizadorDeAuras(j, main.FC.getInt(ruta + "Aura_Duration"), main.FC.getInt(ruta + "Aura_Range"), main.FC.getInt(ruta + "Aura_Timing"), 0, 0, "StormChild");
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// LightningVeins
		if (NombreHechizo.equals("LightningVeins")) {
			Location l = j.getTargetBlock((Set<Material>) null, main.FC.getInt(ruta + "Cast_Range")).getLocation();
			if (l.getBlock().getType().isAir()) return;
			j.teleport(l.add(0, +1, 0));
			int range = main.FC.getInt(ruta + "Effect_Range");
			List<Entity> entidades = j.getNearbyEntities(range, range, range);

			for (Entity en : entidades) {
				if (en instanceof LivingEntity le) {
					le.getWorld().strikeLightning(le.getLocation());
				}
			}
			l.getWorld().strikeLightningEffect(j.getLocation());
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Mobility
		if (NombreHechizo.equals("Mobility")) {
			j.getWorld().playEffect(j.getLocation(), Effect.POTION_BREAK, Color.AQUA);
			int tiempoEfectosDeSalto = main.FC.getInt(ruta + "Buff_Duration(JUMP)");
			j.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, main.FC.getInt(ruta + "Buff_Duration(SPEED)") * 20, main.FC.getInt(ruta + "Buff_Power(SPEED)")));
			j.addPotionEffect(new PotionEffect(PotionEffectType.JUMP_BOOST, tiempoEfectosDeSalto * 20, main.FC.getInt(ruta + "Buff_Power(JUMP)")));
			activarInmunidadCaida(jn, tiempoEfectosDeSalto);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Invisibility
		if (NombreHechizo.equals("Invisibility")) {
			j.getWorld().playEffect(j.getLocation(), Effect.POTION_BREAK, Color.SILVER);
			j.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, main.FC.getInt(ruta + "Buff_Duration(INVISIBILITY)") * 20, main.FC.getInt(ruta + "Buff_Power(INVISIBILITY)")));
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Blink
		if (NombreHechizo.equals("Blink")) {
			int castRange = main.FC.getInt(ruta + "Cast_Range", 14);
			Location originEye = j.getEyeLocation().clone();
			Location safeDest = findSafeBlinkLocation(j, castRange);
			if (safeDest == null) return;

			if (!esUbicaciónPermitida(safeDest, NombreHechizo, NivelHechizo)) {
				j.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("SpellCast.Restricted.Region"));
				return;
			}

			World w = j.getWorld();
			w.playSound(jLoc, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.2f);
			w.spawnParticle(Particle.PORTAL, jLoc.clone().add(0, 1.0, 0), 25, 0.35, 0.5, 0.35, 0.15);
			ParticleUtils.drawRay(originEye, safeDest.clone().add(0, 1.0, 0), Particle.REVERSE_PORTAL, Particle.PORTAL, null, 0.45);

			j.setFallDistance(0f);
			j.teleport(safeDest);
			w.playSound(safeDest, Sound.ENTITY_ENDERMAN_TELEPORT, 1.0f, 1.4f);
			w.spawnParticle(Particle.REVERSE_PORTAL, safeDest.clone().add(0, 1.0, 0), 28, 0.35, 0.5, 0.35, 0.12);

			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// NightVision
		if (NombreHechizo.equals("NightVision")) {
			j.getWorld().playEffect(j.getLocation(), Effect.POTION_BREAK, Color.NAVY);
			j.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, main.FC.getInt(ruta + "Buff_Duration(NIGHT_VISION)") * 20, main.FC.getInt(ruta + "Buff_Power(NIGHT_VISION)")));
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// PsychoWave
		if (NombreHechizo.equals("PsychoWave")) {
			Entity en = main.u_MetodosEspeciales.obtenerEntidadObjetivo(j);
			if (!(en instanceof LivingEntity le) || en.isDead()) return;
			double distancia = j.getEyeLocation().distance(le.getLocation());
			if (distancia > main.FC.getInt(ruta + "Cast_Range")) return;
			j.getWorld().playSound(j.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1, 0);
			ParticleUtils.spawnPsychoWaveAnvil(main, le, 10);

			// dañar entidad y efecto retardado (danno/spinta identici)
			new BukkitRunnable() {
				@Override
				public void run() {
					if (le.isDead() || !le.isValid()) return;
					Vector unidadVector = le.getLocation().toVector().subtract(j.getLocation().toVector()).normalize();
					unidadVector.setY(+0.2);
					le.setVelocity(unidadVector.multiply(main.FC.getInt(ruta + "Push_Power")));
					le.getWorld().playEffect(le.getLocation(), Effect.STEP_SOUND, Material.ANVIL);
					le.getWorld().playSound(le.getLocation(), Sound.BLOCK_ANVIL_LAND, 1, 0);
					le.damage(main.FC.getInt(ruta + "Damage"));
				}
			}.runTaskLater(main, 10L);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Telekinesis
		if (NombreHechizo.equals("Telekinesis")) {
			Block bInicial = j.getTargetBlock((Set<Material>) null, main.FC.getInt(ruta + "Cast_Range"));
			if (bInicial.getType().isAir()) return;

			if (main.TelekinesisBlockData.containsKey(jn)) {
				BlockData blockData = main.TelekinesisBlockData.get(jn);
				Block bFinal = bInicial.getLocation().add(0, +1, 0).getBlock();
				if (!bFinal.getType().isAir()) return;
				bFinal.setBlockData(blockData, true);
				bFinal.getWorld().playSound(bFinal.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1, 0);
				bFinal.getWorld().playEffect(bFinal.getLocation(), Effect.POTION_BREAK, Color.FUCHSIA);
				main.TelekinesisBlockData.remove(jn);
				main.lch.enviarActionBar(j);
				return;
			}
			bInicial.getWorld().playSound(bInicial.getLocation(), Sound.ENTITY_ENDERMAN_TELEPORT, 1, 0);
			bInicial.getWorld().playEffect(bInicial.getLocation(), Effect.ENDER_SIGNAL, null);
			main.TelekinesisBlockData.put(jn, bInicial.getBlockData().clone());
			bInicial.setType(Material.AIR);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// FusRoDah
		if (NombreHechizo.equals("FusRoDah")) {
			World w = jLoc.getWorld();
			w.playSound(jLoc, Sound.ENTITY_WITHER_HURT, 1, 0);
			w.playEffect(jLoc, Effect.ENDER_SIGNAL, null);
			w.createExplosion(jLoc.clone().add(0, +1, 0), 0);
			int range = main.FC.getInt(ruta + "Effect_Range");
			ParticleUtils.spawnExpandingShockwave(main, jLoc, range, Particle.CLOUD, Particle.POOF);
			List<Entity> entidades = j.getNearbyEntities(range, range, range);

			for (Entity en : entidades) {
				if (!(en instanceof LivingEntity le)) continue;
				le.getWorld().playEffect(le.getLocation(), Effect.POTION_BREAK, Color.FUCHSIA);
				Vector unidadVector = le.getLocation().toVector().subtract(jLoc.toVector()).normalize();
				unidadVector.setY(+0.25);
				le.setVelocity(unidadVector.multiply(main.FC.getInt(ruta + "Push_Power")));
			}
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Gravity
		if (NombreHechizo.equals("Gravity")) {
			double range = main.FC.getDouble(ruta + "Effect_Range", 8.0);
			int levPower = main.FC.getInt(ruta + "Levitation_Power", 1);
			int levDuration = main.FC.getInt(ruta + "Levitation_Duration", 4);
			int slowFallingDuration = main.FC.getInt(ruta + "Slow_Falling_Duration", 8);

			jLoc.getWorld().playSound(jLoc, Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.3f);
			ParticleUtils.spawnExpandingShockwave(main, jLoc, range, Particle.REVERSE_PORTAL, Particle.WITCH);

			j.addPotionEffect(new PotionEffect(PotionEffectType.SLOW_FALLING, slowFallingDuration * 20, 0));
			activarInmunidadCaida(jn, slowFallingDuration);

			for (Entity en : j.getNearbyEntities(range, range, range)) {
				if (!(en instanceof LivingEntity le)) continue;
				if (le.getLocation().distance(jLoc) > range) continue;
				if (!puedeAfectar(j, le, NombreHechizo, NivelHechizo)) continue;
				le.addPotionEffect(new PotionEffect(PotionEffectType.LEVITATION, levDuration * 20, levPower));
				le.getWorld().spawnParticle(Particle.PORTAL, le.getLocation().add(0, 0.8, 0), 18, 0.3, 0.5, 0.3, 0.1);
			}
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Void
		if (NombreHechizo.equals("Void")) {
			Location l = j.getTargetBlock((Set<Material>) null, main.FC.getInt(ruta + "Cast_Range")).getLocation();
			j.getWorld().playSound(j.getLocation(), Sound.ENTITY_ENDERMAN_SCREAM, 1, 0);
			l.getWorld().playEffect(l, Effect.ENDER_SIGNAL, null);
			l.getWorld().strikeLightningEffect(l);
			main.u_MetodosEspeciales.enviadorDeEfectosPorTiempo(null, main.FC.getInt(ruta + "Explosion_Amount"), main.FC.getInt(ruta + "Explosion_Timing") * 20, main.FC.getInt(ruta + "Explosion_Power"), "Void", null, false, l, null, main.FC.getBoolean(ruta + "Ignite_Blocks"), main.FC.getBoolean(ruta + "Destroy_Blocks"));

			final Entity pulsar = l.getWorld().spawn(l.clone().add(0.5, +1, 0.5), EnderCrystal.class);
			main.u_MetodosEspeciales.enviadorDeEfectosPorTiempo(pulsar, main.FC.getInt(ruta + "Attraction_Amount"), main.FC.getInt(ruta + "Attraction_Timing") * 20, main.FC.getInt(ruta + "Attraction_Power"), "Void2", Color.FUCHSIA, false, l, j, false, false);
			ParticleUtils.spawnVoidConvergingSpiral(main, l, pulsar, 4.5, 12 * 20);

			final UUID uuid = pulsar.getUniqueId();
			main.EnderCristals.add(uuid);

			new BukkitRunnable() {
				@Override
				public void run() {
					main.EnderCristals.remove(uuid);
					if (pulsar.isValid()) pulsar.remove();
				}
			}.runTaskLater(main, 12 * 20L);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// SelfHeal
		if (NombreHechizo.equals("SelfHeal")) {
			main.u_MetodosEspeciales.curarEntidad(j, main.FC.getInt(ruta + "Healing_Percentage"));
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// HolyLight
		if (NombreHechizo.equals("HolyLight")) {
			jLoc.getWorld().strikeLightningEffect(jLoc);
			int range = main.FC.getInt(ruta + "Effect_Range");
			ParticleUtils.spawnExpandingShockwave(main, jLoc, range, Particle.END_ROD, Particle.FLAME);
			List<Entity> entidades = j.getNearbyEntities(range, range, range);

			for (Entity en : entidades) {
				if (!(en instanceof LivingEntity le)) continue;
				le.addPotionEffect(new PotionEffect(PotionEffectType.BLINDNESS, main.FC.getInt(ruta + "Blind_Duration") * 20, main.FC.getInt(ruta + "Blind_Power")));
				le.getWorld().playEffect(le.getLocation(), Effect.POTION_BREAK, Color.GRAY);
				if (main.u_MetodosEspeciales.esUndead(le.getType())) {
					le.setFireTicks(main.FC.getInt(ruta + "Burn_Time(Undead)") * 20);
				}
			}
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Purify
		if (NombreHechizo.equals("Purify")) {
			double range = main.FC.getDouble(ruta + "Effect_Range", 7.0);
			jLoc.getWorld().playSound(jLoc, Sound.BLOCK_AMETHYST_BLOCK_RESONATE, 1.0f, 1.3f);
			jLoc.getWorld().playSound(jLoc, Sound.ENTITY_PLAYER_LEVELUP, 0.6f, 1.6f);
			ParticleUtils.spawnExpandingShockwave(main, jLoc, range, Particle.HAPPY_VILLAGER, Particle.END_ROD);

			purificarEntidad(j);
			for (Entity en : j.getNearbyEntities(range, range, range)) {
				if (!(en instanceof LivingEntity le)) continue;
				if (le.getLocation().distance(jLoc) > range) continue;
				if (!(le instanceof Player) && !(le instanceof Tameable t && t.isTamed())) continue;
				if (!esUbicaciónPermitida(le.getLocation(), NombreHechizo, NivelHechizo)) continue;
				purificarEntidad(le);
			}
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// SuperSoldier
		if (NombreHechizo.equals("SuperSoldier")) {
			Entity en = main.u_MetodosEspeciales.obtenerEntidadObjetivo(j);
			if (!(en instanceof LivingEntity le)) return;
			double distancia = j.getEyeLocation().distance(en.getLocation());
			if (distancia > main.FC.getInt(ruta + "Cast_Range")) return;
			j.playSound(jLoc, Sound.ENTITY_PLAYER_LEVELUP, 1, 0);
			ParticleUtils.drawRay(
					j.getEyeLocation(),
					le.getLocation().add(0, le.getHeight() * 0.5, 0),
					Particle.WAX_ON,
					Particle.TOTEM_OF_UNDYING,
					new Particle.DustOptions(Color.fromRGB(255, 215, 45), 1.2f),
					0.35
			);
			le.addPotionEffect(new PotionEffect(PotionEffectType.STRENGTH, main.FC.getInt(ruta + "Buff_Duration(INCREASE_DAMAGE)") * 20, main.FC.getInt(ruta + "Buff_Power(INCREASE_DAMAGE)")));
			le.addPotionEffect(new PotionEffect(PotionEffectType.RESISTANCE, main.FC.getInt(ruta + "Buff_Duration(DAMAGE_RESISTANCE)") * 20, main.FC.getInt(ruta + "Buff_Power(DAMAGE_RESISTANCE)")));
			le.addPotionEffect(new PotionEffect(PotionEffectType.FIRE_RESISTANCE, main.FC.getInt(ruta + "Buff_Duration(FIRE_RESISTANCE)") * 20, main.FC.getInt(ruta + "Buff_Power(FIRE_RESISTANCE)")));
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Sanctuary
		if (NombreHechizo.equals("Sanctuary")) {
			double range = main.FC.getDouble(ruta + "Effect_Range", 6.5);
			int absPower = main.FC.getInt(ruta + "Buff_Power(ABSORPTION)", 1);
			int absDuration = main.FC.getInt(ruta + "Buff_Duration(ABSORPTION)", 14);
			double pushPower = main.FC.getDouble(ruta + "Push_Power", 1.8);
			int burnUndead = main.FC.getInt(ruta + "Burn_Time(Undead)", 5);

			jLoc.getWorld().playSound(jLoc, Sound.BLOCK_BEACON_ACTIVATE, 1.0f, 1.4f);
			jLoc.getWorld().playSound(jLoc, Sound.BLOCK_BEACON_POWER_SELECT, 0.8f, 1.2f);
			j.addPotionEffect(new PotionEffect(PotionEffectType.ABSORPTION, absDuration * 20, absPower));

			ParticleUtils.spawnExpandingShockwave(main, jLoc, range, Particle.END_ROD, Particle.TOTEM_OF_UNDYING);
			ParticleUtils.spawnSanctuaryBarrier(main, j, Math.min(80, absDuration * 20));

			for (Entity en : j.getNearbyEntities(range, range, range)) {
				if (!(en instanceof LivingEntity le)) continue;
				if (!main.u_MetodosEspeciales.esUndead(le.getType())) continue;
				if (le.getLocation().distance(jLoc) > range) continue;
				if (!puedeAfectar(j, le, NombreHechizo, NivelHechizo)) continue;
				aplicarKnockback(le, jLoc, pushPower, 0.4);
				if (burnUndead > 0) {
					le.setFireTicks(burnUndead * 20);
				}
				le.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, le.getLocation().add(0, 0.9, 0), 14, 0.3, 0.4, 0.3, 0.08);
			}
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// AreaHealing
		if (NombreHechizo.equals("AreaHealing")) {
			j.playSound(jLoc, Sound.ENTITY_PLAYER_LEVELUP, 1, 0);
			jLoc.getWorld().playEffect(jLoc, Effect.POTION_BREAK, Color.RED);
			int range = main.FC.getInt(ruta + "Effect_Range");
			ParticleUtils.spawnExpandingShockwave(main, jLoc, range, Particle.HEART, Particle.TOTEM_OF_UNDYING);
			List<Entity> entidades = j.getNearbyEntities(range, range, range);

			for (Entity en : entidades) {
				if (!(en instanceof LivingEntity le)) continue;
				le.getWorld().playEffect(le.getLocation(), Effect.POTION_BREAK, Color.RED);
				if (main.u_MetodosEspeciales.esUndead(le.getType())) {
					le.setFireTicks(main.FC.getInt(ruta + "Burn_Time(Undead)") * 20);
					continue;
				}
				main.u_MetodosEspeciales.curarEntidad(le, main.FC.getInt(ruta + "Healing_Percentage"));
			}
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// SwineFury
		if (NombreHechizo.equals("SwineFury")) {
			Location l = j.getTargetBlock((Set<Material>) null, main.FC.getInt(ruta + "Cast_Range")).getLocation();
			if (l.getBlock().getType().isAir()) return;
			final LivingEntity cerdo = (LivingEntity) l.getWorld().spawnEntity(l.add(0, +1, 0), EntityType.PIG);

			int distanciaDetectable = main.FC.getInt(ruta + "Entity_Detection_Range");
			List<Entity> entidades = cerdo.getNearbyEntities(distanciaDetectable, distanciaDetectable, distanciaDetectable);
			entidades.remove(j);

			double menorDistancia = distanciaDetectable;
			LivingEntity leFinal = null;
			for (Entity en : entidades) {
				if (!(en instanceof LivingEntity le)) continue;
				double distancia = cerdo.getLocation().distance(le.getLocation());
				if (distancia < menorDistancia) {
					menorDistancia = distancia;
					leFinal = le;
				}
			}
			main.Cerdos.add(cerdo.getUniqueId());

			// teleportar cerdo
			if (leFinal != null) {
				((Creature) cerdo).setTarget(leFinal);
				teleportarCerdo(15, leFinal, cerdo);
				teleportarCerdo(30, leFinal, cerdo);
				teleportarCerdo(45, leFinal, cerdo);
			}

			// explotar cerdo
			new BukkitRunnable() {
				@Override
				public void run() {
					main.Cerdos.remove(cerdo.getUniqueId());
					if (!cerdo.isValid()) return;
					Location lCerdo = cerdo.getLocation();
					cerdo.remove();
					if (lCerdo.getWorld() != null) {
						lCerdo.getWorld().createExplosion(lCerdo.getX(), lCerdo.getY(), lCerdo.getZ(), main.FC.getInt(ruta + "Explosion_Power"), main.FC.getBoolean(ruta + "Ignite_Blocks"), main.FC.getBoolean(ruta + "Destroy_Blocks"));
					}
				}
			}.runTaskLater(main, 60L);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// Regeneration Aura
		if (NombreHechizo.equals("RegenerationAura")) {
			main.sch.temporizadorDeAuras(j, main.FC.getInt(ruta + "Aura_Duration"), main.FC.getInt(ruta + "Aura_Range"), main.FC.getInt(ruta + "Aura_Timing"), main.FC.getInt(ruta + "Buff_Power(REGENERATION)"), main.FC.getInt(ruta + "Buff_Duration(REGENERATION)"), "RegenerationAura");
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
			return;
		}

		// LightChains
		if (NombreHechizo.equals("LightChains")) {
			Projectile pro = j.launchProjectile(Snowball.class);
			Vector v = pro.getVelocity();
			pro.setVelocity(v.multiply(v.length() * main.FC.getInt(ruta + "Projectile_Speed") / 100.0));
			main.CadenasDeLuz.put(pro.getUniqueId(), ruta);
			ParticleUtils.attachProjectileTrail(main, pro, Particle.END_ROD, Particle.FLAME, 1L, 200);
			finalizarLanzamiento(j, NombreHechizo, CoolDown, CosteManá);
		}
	}

//============================================= Helpers di protezione WorldGuard, effetti e teletrasporto sicuro
	private boolean esUbicaciónPermitida(Location loc, String nombreHechizo, int nivelHechizo) {
		if (main.u_WG == null) return true;
		boolean checkWhitelist = main.FC.getBoolean("Enable_WorldGuard_Hook_For_Spells")
				&& !main.FC.getBoolean("Spells." + nombreHechizo + ".Level_" + nivelHechizo + ".Whitelisted_Spell");
		return !checkWhitelist || main.u_WG.localizaciónPermitidaParaHechizo(loc);
	}

	private boolean puedeAfectar(Player j, Entity target, String nombreHechizo, int nivelHechizo) {
		if (target == null || target.equals(j) || target.isDead() || target instanceof ArmorStand) return false;
		if (main.u_WG == null) return true;
		boolean checkWhitelist = main.FC.getBoolean("Enable_WorldGuard_Hook_For_Spells")
				&& !main.FC.getBoolean("Spells." + nombreHechizo + ".Level_" + nivelHechizo + ".Whitelisted_Spell");
		return main.u_WG.puedeAfectarEntidad(j, target, checkWhitelist, false);
	}

	private void aplicarKnockback(LivingEntity target, Location origin, double power, double yLift) {
		Vector push = target.getLocation().toVector().subtract(origin.toVector());
		push.setY(0);
		if (push.lengthSquared() < 0.001) {
			push = new Vector(0.1, 0, 0);
		}
		push.normalize().multiply(power);
		push.setY(yLift);
		target.setVelocity(push);
	}

	private void purificarEntidad(LivingEntity target) {
		List<PotionEffectType> negativos = new ArrayList<PotionEffectType>();
		for (PotionEffect effect : target.getActivePotionEffects()) {
			if (effect.getType().getCategory() == PotionEffectTypeCategory.HARMFUL) {
				negativos.add(effect.getType());
			}
		}
		for (PotionEffectType type : negativos) {
			target.removePotionEffect(type);
		}
		if (target.getFireTicks() > 0) target.setFireTicks(0);
		if (target.getFreezeTicks() > 0) target.setFreezeTicks(0);
		target.getWorld().spawnParticle(Particle.TOTEM_OF_UNDYING, target.getLocation().add(0, 1.0, 0), 16, 0.35, 0.45, 0.35, 0.08);
		target.getWorld().spawnParticle(Particle.END_ROD, target.getLocation().add(0, 1.0, 0), 8, 0.25, 0.4, 0.25, 0.03);
	}

	private Location findSafeBlinkLocation(Player j, int maxRange) {
		Location eye = j.getEyeLocation();
		Vector dir = eye.getDirection().normalize();
		World w = eye.getWorld();
		float yaw = j.getLocation().getYaw();
		float pitch = j.getLocation().getPitch();

		RayTraceResult hit = w.rayTraceBlocks(eye, dir, maxRange, FluidCollisionMode.NEVER, true);
		Location probe;
		double maxBacktrack;

		if (hit != null && hit.getHitBlock() != null) {
			Block hitBlock = hit.getHitBlock();
			BlockFace face = hit.getHitBlockFace();

			if (face == BlockFace.UP) {
				Location onTop = hitBlock.getLocation().add(0.5, 1.0, 0.5);
				onTop.setYaw(yaw);
				onTop.setPitch(pitch);
				if (isSafeForPlayer(onTop)) return onTop;
			} else if (face == BlockFace.DOWN) {
				Location below = hitBlock.getLocation().add(0.5, -2.0, 0.5);
				below.setYaw(yaw);
				below.setPitch(pitch);
				if (isSafeForPlayer(below)) return below;
			} else if (face != null) {
				Location adjacent = hitBlock.getRelative(face).getLocation().add(0.5, 0.0, 0.5);
				adjacent.setYaw(yaw);
				adjacent.setPitch(pitch);
				if (isSafeForPlayer(adjacent) && adjacent.distanceSquared(j.getLocation()) >= 0.25) return adjacent;
				Location adjacentDown = adjacent.clone().add(0, -1.0, 0);
				if (isSafeForPlayer(adjacentDown) && adjacentDown.distanceSquared(j.getLocation()) >= 0.25) return adjacentDown;
				Location adjacentUp = adjacent.clone().add(0, 1.0, 0);
				if (isSafeForPlayer(adjacentUp) && adjacentUp.distanceSquared(j.getLocation()) >= 0.25) return adjacentUp;
			}

			Vector hitPos = hit.getHitPosition();
			maxBacktrack = hitPos.distance(eye.toVector());
			probe = hitPos.toLocation(w).subtract(dir.clone().multiply(0.5));
		} else {
			maxBacktrack = maxRange;
			probe = eye.clone().add(dir.clone().multiply(maxRange));
		}

		Vector stepBack = dir.clone().multiply(-0.5);
		Location cur = probe.clone();
		for (double walked = 0.0; walked < maxBacktrack - 0.5; walked += 0.5) {
			cur.setYaw(yaw);
			cur.setPitch(pitch);
			if (isSafeForPlayer(cur) && cur.distanceSquared(j.getLocation()) >= 0.25) {
				return cur;
			}
			Location oneDown = cur.clone().add(0, -1.0, 0);
			if (isSafeForPlayer(oneDown) && oneDown.distanceSquared(j.getLocation()) >= 0.25) {
				return oneDown;
			}
			Location oneUp = cur.clone().add(0, 1.0, 0);
			if (isSafeForPlayer(oneUp) && oneUp.distanceSquared(j.getLocation()) >= 0.25) {
				return oneUp;
			}
			cur.add(stepBack);
		}
		return null;
	}

	private boolean isSafeForPlayer(Location loc) {
		if (loc == null || loc.getWorld() == null) return false;
		Block feet = loc.getBlock();
		Block head = loc.clone().add(0, 1.0, 0).getBlock();
		Block top = loc.clone().add(0, 1.75, 0).getBlock();
		return feet.isPassable() && head.isPassable() && top.isPassable();
	}

	private void activarInmunidadCaida(final String jn, int seconds) {
		if (seconds <= 0) return;
		final long expiry = Math.max(main.FallImmunityUntil.getOrDefault(jn, 0L), System.currentTimeMillis() + (seconds * 1000L));
		main.FallImmunityUntil.put(jn, expiry);
		if (!main.PrevenirDañoCaídas.contains(jn)) {
			main.PrevenirDañoCaídas.add(jn);
		}
		new BukkitRunnable() {
			@Override
			public void run() {
				Long currentExpiry = main.FallImmunityUntil.get(jn);
				if (currentExpiry == null || System.currentTimeMillis() >= currentExpiry) {
					main.FallImmunityUntil.remove(jn);
					main.PrevenirDañoCaídas.remove(jn);
				}
			}
		}.runTaskLater(main, Math.max(1L, seconds * 20L));
	}

	private void finalizarLanzamiento(Player j, String nombreHechizo, int coolDown, int costeMana) {
		main.hcd.CoolDown(coolDown, j, nombreHechizo);
		cobrarManá(j.getName(), costeMana);
		main.lch.enviarActionBar(j);
	}

//============================================= Calcular si el jugador tiene el maná necesario
	boolean comprobarManá(Player j, String nombreHechizo, int coste) {
		int manaActual = main.ManaActual.get(j.getName());
		if (manaActual >= coste) return true;
		main.lch.enviarActionBar(j);
		j.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("SpellCast.Not.Enough.Mana")
				.replaceAll("%currentMana", manaActual + "")
				.replaceAll("%neededMana", coste + "")
				.replaceAll("%spell", main.u_SelectorIdiomas.líneas.get("Spell.Name." + nombreHechizo)));
		return false;
	}

//============================================= Cobrar el maná
	void cobrarManá(String jn, int coste) {
		int manaActual = main.ManaActual.get(jn);
		int manaFinal = manaActual - coste;
		main.ManaActual.put(jn, manaFinal);
	}

//============================================= Serpiente de Fuego
	void comprobarBloques(final int rango, Location locVariable, final double x, final double z, Material viejo, Material nuevo, int tiempo) {
		locVariable.add(x, 0, z);
		for (int i = 0; i < rango; i++) {
			Block b = locVariable.add(x, 0, z).getBlock();
			if (b.getType() == viejo) modificadorDeBloques(tiempo, b, nuevo);
			tiempo += 2;
		}
	}

	void modificadorDeBloques(int tiempo, final Block b, final Material m) {
		new BukkitRunnable() {
			@Override
			public void run() {
				b.setType(m);
			}
		}.runTaskLater(main, Math.max(0L, tiempo));
	}

//============================================= Teleportar cerdo al objetivo
	void teleportarCerdo(int tiempo, final LivingEntity le, final LivingEntity cerdo) {
		new BukkitRunnable() {
			@Override
			public void run() {
				if (le == null || le.isDead() || !le.isValid()) return;
				if (cerdo == null || !cerdo.isValid() || cerdo.isDead()) return;
				cerdo.teleport(le);
				cerdo.getWorld().spawnParticle(Particle.HEART, cerdo.getLocation().add(0, 0.5, 0), 7, 0.4, 0.4, 0.4, 0.02);
				cerdo.getWorld().playSound(cerdo.getLocation(), Sound.ENTITY_PIG_DEATH, 1, 0);
			}
		}.runTaskLater(main, Math.max(1L, tiempo));
	}
}
