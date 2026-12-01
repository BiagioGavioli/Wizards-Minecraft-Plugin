package com.gmail.josemanuelgassin.Wizards;

import org.bukkit.Color;
import org.bukkit.Effect;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

class Listener_Pociones implements Listener {
	_Wizards main;
	Listener_Pociones(_Wizards instance) { main = instance; }

//============================================= Beber poción de maná
	@EventHandler
	void beberPoción(PlayerInteractEvent e) {
		if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
		if (e.getHand() != null && e.getHand() != EquipmentSlot.HAND) return;
		Player j = e.getPlayer();
		ItemStack is = j.getInventory().getItemInMainHand();
		if (is.getType() != Material.POTION) return;
		if (!main.checkSeguro(j.getName())) return;
		if (enviarPociones(is, j)) e.setCancelled(true);
	}

	// Detectar posibles pociones
	boolean enviarPociones(ItemStack is, Player j) {
		if (!is.hasItemMeta()) return false;
		if (!is.getItemMeta().hasDisplayName()) return false;
		for (int i = 1; i < main.pociones; i++) {
			String pocion = "Mana_Potions.Potion_" + i;
			if (!main.FC.contains(pocion)) continue;
			String nombreConfig = main.FC.getString(pocion + ".Name", "").replace("&", "§");
			if (nombreConfig.equals(is.getItemMeta().getDisplayName())) {
				j.getWorld().playEffect(j.getLocation(), Effect.POTION_BREAK, Color.BLUE);
				int mana = main.ManaActual.get(j.getName());
				int manaRecuperar = main.FC.getInt(pocion + ".Recover");
				int manaFinal = mana + manaRecuperar;
				int maxMana = main.c_Jugador.obtenerManaMáximo();
				if (manaFinal > maxMana) manaFinal = maxMana;
				main.ManaActual.put(j.getName(), manaFinal);
				j.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Drink.Mana.Potion")
						.replaceAll("%mana", manaRecuperar + "")
						.replaceAll("%currentMana", manaFinal + ""));
				int cantidad = is.getAmount() - 1;
				if (cantidad <= 0) {
					j.getInventory().setItemInMainHand(new ItemStack(Material.AIR));
				} else {
					is.setAmount(cantidad);
					j.getInventory().setItemInMainHand(is);
				}
				return true;
			}
		}
		return false;
	}
}
