package com.gmail.josemanuelgassin.Wizards;

import java.util.UUID;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fireball;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;

class Listener_EfectoTerreno implements Listener {
	_Wizards main;
	Listener_EfectoTerreno(_Wizards instance) { main = instance; }

//============================================= Impedir que el yunque visual de PsychoWave se convierta en bloque real
	@EventHandler
	void anvilVisualPsychoWave(EntityChangeBlockEvent e) {
		UUID id = e.getEntity().getUniqueId();
		if (main.AnvilsVisuales.remove(id)) {
			e.setCancelled(true);
			e.getEntity().remove();
		}
	}

//============================================= explosión de FireBlast
	@EventHandler
	void fireBlast(ExplosionPrimeEvent e) {
		if (!(e.getEntity() instanceof Fireball bolaFuego)) return;
		UUID proID = bolaFuego.getUniqueId();
		if (main.FireBlast.containsKey(proID)) {
			String ruta = main.FireBlast.remove(proID);
			e.setCancelled(true);
			Location l = bolaFuego.getLocation();
			bolaFuego.getWorld().createExplosion(l.getX(), l.getY(), l.getZ(), main.FC.getInt(ruta + "Explosion_Power"), main.FC.getBoolean(ruta + "Ignite_Blocks"), main.FC.getBoolean(ruta + "Destroy_Blocks"));
		}
	}

//============================================= Meteoritos
	@EventHandler
	void meteorito(EntityExplodeEvent e) {
		Entity en = e.getEntity();
		if (!(en instanceof Fireball)) return;
		UUID proID = en.getUniqueId();
		if (!main.Meteoritos.containsKey(proID)) return;
		e.setCancelled(true);
		String ruta = main.Meteoritos.remove(proID);
		Location l = e.getLocation();
		en.remove();
		l.getWorld().createExplosion(l.getX(), l.getY(), l.getZ(), main.FC.getInt(ruta + "Explosion_Power"), main.FC.getBoolean(ruta + "Ignite_Blocks"), main.FC.getBoolean(ruta + "Destroy_Blocks"));
	}
}
