package com.gmail.josemanuelgassin.Wizards;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

/**
 * Utility per effetti particellari avanzati, scie, raggi, onde d'urto, spirali e barriere.
 *
 * @author BlazeLegend1981
 */
class ParticleUtils {

	private ParticleUtils() {}

	//============================================= Linea / Raggio di particelle tra due Location
	static void drawRay(Location start, Location end, Particle primary, Particle secondary, Particle.DustOptions dustOptions, double step) {
		if (start == null || end == null || start.getWorld() == null || !start.getWorld().equals(end.getWorld())) {
			return;
		}
		World world = start.getWorld();
		double safeStep = Math.max(0.2, step);
		double distance = Math.min(64.0, start.distance(end));
		if (distance <= 0.05) return;

		Vector direction = end.toVector().subtract(start.toVector()).normalize().multiply(safeStep);
		Location current = start.clone();
		int index = 0;
		for (double d = 0; d <= distance; d += safeStep) {
			if (dustOptions != null) {
				world.spawnParticle(Particle.DUST, current, 1, 0.02, 0.02, 0.02, 0.0, dustOptions);
			}
			if (primary != null) {
				world.spawnParticle(primary, current, 1, 0.04, 0.04, 0.04, 0.01);
			}
			if (secondary != null && index % 2 == 0) {
				world.spawnParticle(secondary, current, 1, 0.06, 0.06, 0.06, 0.01);
			}
			current.add(direction);
			index++;
		}
	}

	//============================================= Cerchio statico orizzontale
	static void drawCircle(Location center, double radius, int points, Particle particle, double extra) {
		if (center == null || center.getWorld() == null || particle == null || radius <= 0 || points <= 0) {
			return;
		}
		World world = center.getWorld();
		double increment = (2.0 * Math.PI) / points;
		for (int i = 0; i < points; i++) {
			double angle = i * increment;
			double x = center.getX() + (radius * Math.cos(angle));
			double z = center.getZ() + (radius * Math.sin(angle));
			world.spawnParticle(particle, x, center.getY(), z, 1, 0.0, 0.0, 0.0, extra);
		}
	}

	//============================================= Frame animato per Aure (anello + doppia spirale)
	static void drawAuraFrame(Location playerLoc, int stepIndex, String funcion) {
		if (playerLoc == null || playerLoc.getWorld() == null) return;
		World world = playerLoc.getWorld();

		Particle ringParticle;
		Particle spiralParticle;
		double ringRadius = 1.25;

		switch (funcion) {
			case "FireAura" -> {
				ringParticle = Particle.FLAME;
				spiralParticle = Particle.SMALL_FLAME;
			}
			case "IceAura" -> {
				ringParticle = Particle.SNOWFLAKE;
				spiralParticle = Particle.ITEM_SNOWBALL;
			}
			case "StaticAura" -> {
				ringParticle = Particle.ELECTRIC_SPARK;
				spiralParticle = Particle.CRIT;
			}
			case "StormChild" -> {
				ringParticle = Particle.CLOUD;
				spiralParticle = Particle.ELECTRIC_SPARK;
				ringRadius = 1.6;
			}
			case "RegenerationAura" -> {
				ringParticle = Particle.HAPPY_VILLAGER;
				spiralParticle = Particle.HEART;
			}
			default -> {
				ringParticle = Particle.ENCHANT;
				spiralParticle = Particle.CRIT;
			}
		}

		// Anello rotante ai piedi del mago
		double baseAngle = stepIndex * 0.35;
		int ringPoints = 12;
		double ringY = playerLoc.getY() + 0.15;
		for (int i = 0; i < ringPoints; i++) {
			double a = baseAngle + (2.0 * Math.PI * i / ringPoints);
			double rx = playerLoc.getX() + Math.cos(a) * ringRadius;
			double rz = playerLoc.getZ() + Math.sin(a) * ringRadius;
			world.spawnParticle(ringParticle, rx, ringY, rz, 1, 0.02, 0.02, 0.02, 0.005);
		}

		// Doppia elica ascendente attorno al corpo del mago
		double yProgress = ((stepIndex % 14) / 14.0) * 1.9 + 0.15;
		double helixRadius = 0.85;
		for (int arm = 0; arm < 2; arm++) {
			double angle = baseAngle * 1.6 + (arm * Math.PI);
			double hx = playerLoc.getX() + Math.cos(angle) * helixRadius;
			double hz = playerLoc.getZ() + Math.sin(angle) * helixRadius;
			int count = (spiralParticle == Particle.HEART && stepIndex % 2 != 0) ? 0 : 1;
			if (count > 0) {
				world.spawnParticle(spiralParticle, hx, playerLoc.getY() + yProgress, hz, count, 0.03, 0.03, 0.03, 0.005);
			}
		}
	}

	//============================================= Scia continua su proiettile
	static void attachProjectileTrail(_Wizards main, final Entity projectile, final Particle primary, final Particle secondary, final long periodTicks, final int maxTicks) {
		if (projectile == null || !projectile.isValid()) return;
		final long safePeriod = Math.max(1L, periodTicks);
		final int safeMaxTicks = Math.max(20, maxTicks);

		new BukkitRunnable() {
			int elapsed = 0;

			@Override
			public void run() {
				elapsed += (int) safePeriod;
				if (projectile == null || !projectile.isValid() || projectile.isDead() || elapsed > safeMaxTicks) {
					cancel();
					return;
				}
				Location loc = projectile.getLocation();
				World world = loc.getWorld();
				if (world == null) {
					cancel();
					return;
				}
				if (primary != null) {
					world.spawnParticle(primary, loc, 2, 0.06, 0.06, 0.06, 0.01);
				}
				if (secondary != null) {
					world.spawnParticle(secondary, loc, 1, 0.08, 0.08, 0.08, 0.01);
				}
			}
		}.runTaskTimer(main, 1L, safePeriod);
	}

	//============================================= Onda d'urto circolare espansiva fino a maxRadius
	static void spawnExpandingShockwave(_Wizards main, final Location origin, final double maxRadius, final Particle primary, final Particle secondary) {
		if (origin == null || origin.getWorld() == null || maxRadius <= 0) return;
		final Location center = origin.clone().add(0, 0.25, 0);
		final double radiusStep = Math.max(0.75, maxRadius / 12.0);
		final int maxTicks = 40;

		new BukkitRunnable() {
			double currentRadius = 0.8;
			int ticks = 0;

			@Override
			public void run() {
				ticks++;
				if (center.getWorld() == null || currentRadius > maxRadius || ticks > maxTicks) {
					cancel();
					return;
				}
				int points = Math.min(64, Math.max(16, (int) (currentRadius * 6.0)));
				drawCircle(center, currentRadius, points, primary, 0.01);
				if (secondary != null) {
					drawCircle(center.clone().add(0, 0.25, 0), currentRadius, Math.max(8, points / 3), secondary, 0.02);
				}
				currentRadius += radiusStep;
			}
		}.runTaskTimer(main, 0L, 1L);
	}

	//============================================= Cerchio di fiamme sul punto d'impatto di Meteor
	static void spawnMeteorWarningCircle(_Wizards main, final Location targetBlockLoc, final Entity meteorEntity, final int maxTicks) {
		if (targetBlockLoc == null || targetBlockLoc.getWorld() == null) return;
		final Location center = targetBlockLoc.clone().add(0.5, 1.08, 0.5);
		final int safeMaxTicks = Math.max(20, maxTicks);

		new BukkitRunnable() {
			int elapsed = 0;
			double angleOffset = 0.0;

			@Override
			public void run() {
				elapsed += 2;
				if (center.getWorld() == null || meteorEntity == null || !meteorEntity.isValid() || meteorEntity.isDead() || elapsed > safeMaxTicks) {
					cancel();
					return;
				}
				World world = center.getWorld();
				drawCircle(center, 2.4, 24, Particle.FLAME, 0.005);

				// Spirale interna di avvertimento
				for (int i = 0; i < 4; i++) {
					double a = angleOffset + (i * Math.PI / 2.0);
					double rx = center.getX() + Math.cos(a) * 1.2;
					double rz = center.getZ() + Math.sin(a) * 1.2;
					world.spawnParticle(Particle.SOUL_FIRE_FLAME, rx, center.getY() + 0.05, rz, 1, 0.02, 0.02, 0.02, 0.005);
				}
				if (elapsed % 6 == 0) {
					world.spawnParticle(Particle.LAVA, center, 2, 0.5, 0.1, 0.5, 0.0);
				}
				angleOffset += 0.35;
			}
		}.runTaskTimer(main, 0L, 2L);
	}

	//============================================= Spirale convergente per Void (PORTAL / REVERSE_PORTAL)
	static void spawnVoidConvergingSpiral(_Wizards main, final Location centerLoc, final Entity pulsarCrystal, final double startRadius, final int maxTicks) {
		if (centerLoc == null || centerLoc.getWorld() == null || pulsarCrystal == null) return;
		final Location core = centerLoc.clone().add(0.5, 1.1, 0.5);
		final double outerRadius = Math.max(2.5, Math.min(8.0, startRadius));
		final int safeMaxTicks = Math.max(20, maxTicks);

		new BukkitRunnable() {
			int elapsed = 0;
			double phase = 0.0;

			@Override
			public void run() {
				elapsed += 2;
				if (core.getWorld() == null || !pulsarCrystal.isValid() || pulsarCrystal.isDead() || elapsed > safeMaxTicks) {
					cancel();
					return;
				}
				World world = core.getWorld();
				int arms = 3;
				int stepsPerArm = 10;

				for (int arm = 0; arm < arms; arm++) {
					double armBase = phase + (2.0 * Math.PI * arm / arms);
					for (int s = 0; s < stepsPerArm; s++) {
						// t va dall'esterno (1.0) verso il centro (0.08)
						double t = 1.0 - ((s + ((elapsed % 6) / 6.0)) / stepsPerArm);
						if (t < 0.08) t = 0.08;
						double r = outerRadius * t;
						double theta = armBase + (1.0 - t) * 4.2;
						double px = core.getX() + Math.cos(theta) * r;
						double pz = core.getZ() + Math.sin(theta) * r;
						double py = core.getY() + (1.0 - t) * 0.6 - 0.3;

						Particle p = (s % 2 == 0) ? Particle.REVERSE_PORTAL : Particle.PORTAL;
						world.spawnParticle(p, px, py, pz, 1, 0.03, 0.03, 0.03, 0.02);
					}
				}
				world.spawnParticle(Particle.WITCH, core, 3, 0.25, 0.25, 0.25, 0.01);
				phase += 0.28;
			}
		}.runTaskTimer(main, 0L, 2L);
	}

	//============================================= Incudine visiva discendente per PsychoWave
	static void spawnPsychoWaveAnvil(final _Wizards main, final LivingEntity target, final int impactDelayTicks) {
		if (target == null || target.isDead() || target.getWorld() == null) return;
		World world = target.getWorld();
		Location spawnLoc = target.getLocation().add(0, 3.2, 0);

		final FallingBlock anvil = world.spawnFallingBlock(spawnLoc, Material.ANVIL.createBlockData());
		anvil.setDropItem(false);
		anvil.setCancelDrop(true);
		anvil.setHurtEntities(false);
		anvil.setVelocity(new Vector(0, -0.32, 0));

		final UUID anvilId = anvil.getUniqueId();
		main.AnvilsVisuales.add(anvilId);

		final int safeMaxTicks = Math.max(1, impactDelayTicks);
		new BukkitRunnable() {
			int ticks = 0;

			@Override
			public void run() {
				ticks++;
				if (!anvil.isValid() || anvil.isDead() || ticks >= safeMaxTicks) {
					Location endLoc = anvil.getLocation();
					if (endLoc.getWorld() != null) {
						endLoc.getWorld().spawnParticle(Particle.CRIT, endLoc, 12, 0.35, 0.2, 0.35, 0.08);
						endLoc.getWorld().spawnParticle(Particle.SMOKE, endLoc, 8, 0.3, 0.2, 0.3, 0.03);
					}
					main.AnvilsVisuales.remove(anvilId);
					if (anvil.isValid()) {
						anvil.remove();
					}
					cancel();
					return;
				}
				anvil.getWorld().spawnParticle(Particle.WITCH, anvil.getLocation().add(0, 0.4, 0), 3, 0.2, 0.2, 0.2, 0.01);
			}
		}.runTaskTimer(main, 1L, 1L);
	}

	//============================================= Scioglimento automatico del ghiaccio temporaneo (IceWall / IceJail)
	static void scheduleTemporaryIce(final _Wizards main, final List<Block> placedIceBlocks, final int seconds) {
		if (placedIceBlocks == null || placedIceBlocks.isEmpty() || seconds <= 0) return;
		final List<Block> snapshot = new ArrayList<Block>(placedIceBlocks);
		main.BloquesHieloTemporal.addAll(snapshot);

		new BukkitRunnable() {
			@Override
			public void run() {
				Location soundLoc = null;
				for (Block block : snapshot) {
					main.BloquesHieloTemporal.remove(block);
					if (block.getType() == Material.ICE) {
						block.setType(Material.AIR);
						Location center = block.getLocation().add(0.5, 0.5, 0.5);
						if (center.getWorld() != null) {
							center.getWorld().spawnParticle(Particle.SNOWFLAKE, center, 6, 0.3, 0.3, 0.3, 0.02);
							if (soundLoc == null) soundLoc = center;
						}
					}
				}
				if (soundLoc != null && soundLoc.getWorld() != null) {
					soundLoc.getWorld().playSound(soundLoc, Sound.BLOCK_GLASS_BREAK, 0.5f, 1.4f);
				}
			}
		}.runTaskLater(main, seconds * 20L);
	}

	//============================================= Barriera visiva protettiva per Sanctuary
	static void spawnSanctuaryBarrier(final _Wizards main, final Player caster, final int durationTicks) {
		if (caster == null || !caster.isOnline() || !caster.isValid()) return;
		final int safeMaxTicks = Math.max(20, Math.min(120, durationTicks));

		new BukkitRunnable() {
			int elapsed = 0;
			double angleOffset = 0.0;

			@Override
			public void run() {
				elapsed += 4;
				if (!caster.isOnline() || !caster.isValid() || caster.isDead() || elapsed > safeMaxTicks) {
					cancel();
					return;
				}
				Location base = caster.getLocation();
				World world = base.getWorld();
				if (world == null) {
					cancel();
					return;
				}

				int points = 14;
				double radius = 1.45;
				for (int i = 0; i < points; i++) {
					double angle = angleOffset + (2.0 * Math.PI * i / points);
					double x = base.getX() + Math.cos(angle) * radius;
					double z = base.getZ() + Math.sin(angle) * radius;
					double yLow = base.getY() + 0.3;
					double yHigh = base.getY() + 1.4;
					world.spawnParticle(Particle.END_ROD, x, yLow, z, 1, 0.01, 0.01, 0.01, 0.0);
					if (i % 2 == 0) {
						world.spawnParticle(Particle.TOTEM_OF_UNDYING, x, yHigh, z, 1, 0.02, 0.05, 0.02, 0.01);
					}
				}
				angleOffset += 0.25;
			}
		}.runTaskTimer(main, 0L, 4L);
	}
}
