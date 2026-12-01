package com.gmail.josemanuelgassin.Wizards;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

/**
 * Gestione delle aure magiche con task grafico separato e logica periodica.
 *
 * @author Jose Manuel Gassin Perez-Traverso
 * @author BlazeLegend1981 (1.21.2 Migration & Animated Aura Rings/Spirals)
 */
class Handler_Auras {
	_Wizards main;
	private final Map<String, BukkitTask> tareasGraficas = new HashMap<String, BukkitTask>();

	Handler_Auras(_Wizards instance) { main = instance; }

//============================================= Handler de Auras // duración, rango, timing, daño/potencia de efecto, tiempo de efecto(fuego/pocion), función
	void temporizadorDeAuras(final Player j, final int duración, int rango, int timing, int daño, int tiempoEfecto, String función) {
		String jn = j.getName();
		boolean yaActiva = tieneAuraActiva(jn, función);

		if (función.equals("FireAura") && !main.AuraDeFuego.contains(jn))				main.AuraDeFuego.add(jn);
		if (función.equals("IceAura") && !main.AuraDeHielo.contains(jn))				main.AuraDeHielo.add(jn);
		if (función.equals("StaticAura") && !main.AuraEstatica.contains(jn))			main.AuraEstatica.add(jn);
		if (función.equals("StormChild") && !main.HijoDeLaTormenta.contains(jn))		main.HijoDeLaTormenta.add(jn);
		if (función.equals("RegenerationAura") && !main.AuraRegeneradora.contains(jn))	main.AuraRegeneradora.add(jn);

		// Task grafico separato (ogni 3 tick) per anelli e spirali attorno al player
		iniciarTaskGraficoAura(j, duración, función);

		// Avvia il timer di danno/effetto solo se non era già in esecuzione per evitare duplicazioni
		if (!yaActiva) {
			efectosDeAuras(j, rango, timing, daño, tiempoEfecto, función);
		}
		terminadorDeAuras(j, duración, función);
	}

	private boolean tieneAuraActiva(String jn, String función) {
		return switch (función) {
			case "FireAura" -> main.AuraDeFuego.contains(jn);
			case "IceAura" -> main.AuraDeHielo.contains(jn);
			case "StaticAura" -> main.AuraEstatica.contains(jn);
			case "StormChild" -> main.HijoDeLaTormenta.contains(jn);
			case "RegenerationAura" -> main.AuraRegeneradora.contains(jn);
			default -> false;
		};
	}

	private void iniciarTaskGraficoAura(final Player j, final int duración, final String función) {
		final String jn = j.getName();
		final String clave = jn + ":" + función;

		BukkitTask previa = tareasGraficas.remove(clave);
		if (previa != null) {
			previa.cancel();
		}

		final int maxTicks = Math.max(20, duración * 20);
		BukkitTask nuevaTarea = new BukkitRunnable() {
			int ticksTranscurridos = 0;
			int frame = 0;

			@Override
			public void run() {
				ticksTranscurridos += 3;
				if (j == null || !j.isOnline() || !j.isValid() || !tieneAuraActiva(jn, función) || ticksTranscurridos > maxTicks) {
					tareasGraficas.remove(clave);
					cancel();
					return;
				}
				ParticleUtils.drawAuraFrame(j.getLocation(), frame++, función);
			}
		}.runTaskTimer(main, 0L, 3L);

		tareasGraficas.put(clave, nuevaTarea);
	}

	void terminadorDeAuras(final Player j, int duración, final String función) {
		final String jn = j.getName();
		final String clave = jn + ":" + función;
		new BukkitRunnable() {
			@Override
			public void run() {
				if (función.equals("FireAura"))			main.AuraDeFuego.remove(jn);
				if (función.equals("IceAura"))			main.AuraDeHielo.remove(jn);
				if (función.equals("StaticAura"))		main.AuraEstatica.remove(jn);
				if (función.equals("StormChild"))		main.HijoDeLaTormenta.remove(jn);
				if (función.equals("RegenerationAura"))	main.AuraRegeneradora.remove(jn);

				BukkitTask task = tareasGraficas.remove(clave);
				if (task != null) {
					task.cancel();
				}
			}
		}.runTaskLater(main, Math.max(1L, duración * 20L));
	}

	void efectosDeAuras(final Player j, int rango, int timing, int daño, int tiempoEfecto, String función) {
		if (j == null || !j.isOnline() || !j.isValid()) return;
		// obtener entidades cercanas
		List<Entity> entidades = j.getNearbyEntities(rango, rango, rango);
		Location l = j.getLocation();

		// pulso visual en el tick de aplicación del efecto
		if (función.equals("FireAura"))			l.getWorld().playEffect(l, Effect.MOBSPAWNER_FLAMES, null, 10);
		if (función.equals("IceAura"))			l.getWorld().playEffect(l, Effect.POTION_BREAK, Color.BLUE);
		if (función.equals("StaticAura"))		l.getWorld().playEffect(l, Effect.POTION_BREAK, Color.ORANGE);
		if (función.equals("StormChild"))		l.getWorld().playEffect(l, Effect.POTION_BREAK, Color.ORANGE);
		if (función.equals("RegenerationAura"))	l.getWorld().playEffect(l, Effect.POTION_BREAK, Color.FUCHSIA);

		// causar efectos a las entidades circundantes (logica di danno/effetto invariata)
		for (Entity en : entidades) {
			if (!(en instanceof LivingEntity le)) continue;
			if (función.equals("FireAura")) le.setFireTicks(tiempoEfecto * 20);
			if (función.equals("IceAura")) le.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, tiempoEfecto * 20, daño));
			if (función.equals("StaticAura")) le.damage(daño);
			if (función.equals("StormChild")) le.getWorld().strikeLightning(le.getLocation());
			if (función.equals("RegenerationAura")) {
				le.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, tiempoEfecto * 20, daño));
				j.addPotionEffect(new PotionEffect(PotionEffectType.REGENERATION, tiempoEfecto * 20, daño));
			}
		}

		// Si el mago sigue teniendo el aura, volver a ejecutar según Aura_Timing
		repetidor(j, rango, timing, daño, tiempoEfecto, función);
	}

	void repetidor(final Player j, final int rango, final int timing, final int daño, final int tiempoEfecto, final String función) {
		final String jn = j.getName();
		new BukkitRunnable() {
			@Override
			public void run() {
				if (j == null || !j.isOnline() || !j.isValid()) return;
				if (tieneAuraActiva(jn, función)) {
					efectosDeAuras(j, rango, timing, daño, tiempoEfecto, función);
				}
			}
		}.runTaskLater(main, Math.max(1L, timing * 20L));
	}
}
