package com.gmail.josemanuelgassin.Wizards;

import java.util.UUID;

import org.bukkit.Material;
import org.bukkit.entity.EnderCrystal;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerKickEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.event.player.PlayerTeleportEvent.TeleportCause;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

class Listener_General implements Listener {
	_Wizards main;
	Listener_General(_Wizards instance) { main = instance; }

//============================================= Cancelar Teleporte de EnderPearls de Hechizos
	@EventHandler
	void cancelarEnderTeleport(PlayerTeleportEvent e) {
		if (e.getCause() != TeleportCause.ENDER_PEARL) return;
		Player j = e.getPlayer();
		if (main.Bolt.containsKey(j.getName())) {
			main.Bolt.remove(j.getName());
			e.setCancelled(true);
		}
	}

//============================================= Cancelar daños a entidades de hechizos
	@EventHandler(priority = EventPriority.HIGHEST)
	void cancelarDañosAEntidadesDeHechizos(EntityDamageEvent e) {
		Entity en = e.getEntity();
		if (en instanceof EnderCrystal) {
			UUID uuid = en.getUniqueId();
			if (main.EnderCristals.contains(uuid)) e.setCancelled(true);
			return;
		}
		if (en instanceof Pig) {
			UUID uuid = en.getUniqueId();
			if (main.Cerdos.contains(uuid)) e.setCancelled(true);
		}
	}

//============================================= Join
	@EventHandler
	void jugadorJoin(PlayerJoinEvent e) {
		String jn = e.getPlayer().getName();
		main.checkSeguro(jn);
	}

//============================================= Salir
	@EventHandler
	void jugadorDesconexión(PlayerQuitEvent e) {
		limpiarSesionJugador(e.getPlayer().getName());
	}

//============================================= Kick
	@EventHandler
	void jugadorKick(PlayerKickEvent e) {
		limpiarSesionJugador(e.getPlayer().getName());
	}

	private void limpiarSesionJugador(String jn) {
		main.ExpActual.remove(jn);
		main.ManaActual.remove(jn);
		main.AuraDeFuego.remove(jn);
		main.AuraDeHielo.remove(jn);
		main.AuraEstatica.remove(jn);
		main.HijoDeLaTormenta.remove(jn);
		main.AuraRegeneradora.remove(jn);
		main.PrevenirDañoCaídas.remove(jn);
		main.FallImmunityUntil.remove(jn);
		main.TelekinesisBlockData.remove(jn);
	}

//============================================= Hopper traga nether star
	@EventHandler
	void hopperTragaNetherStart(InventoryPickupItemEvent e) {
		Entity en = e.getItem();
		if (en.getType() != EntityType.ITEM) return;
		ItemStack is = e.getItem().getItemStack();
		if (is.getType() != Material.NETHER_STAR) return;
		ItemMeta meta = is.getItemMeta();
		if (meta == null) return;
		int exp = meta.getPersistentDataContainer().getOrDefault(main.expItemKey, PersistentDataType.INTEGER, 0);
		if (exp <= 0) return;
		e.setCancelled(true);
		en.remove();
	}
}
