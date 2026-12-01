package com.gmail.josemanuelgassin.Wizards;

import java.util.List;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

/**
 * Gestione della selezione incantesimi e dell'HUD Action Bar.
 *
 * @author Jose Manuel Gassin Perez-Traverso
 * @author BlazeLegend1981 (1.21.2 Migration & Action Bar HUD)
 */
class Listener_CambioHechizos implements Listener {
	_Wizards main;
	Listener_CambioHechizos(_Wizards instance) { main = instance; }

//============================================= Cambio de Hechizo ASCENDENTE
	@EventHandler
	void hechizoSiguiente(PlayerInteractEvent e) {
		if (e.getAction() != Action.RIGHT_CLICK_AIR && e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
		if (e.getHand() != null && e.getHand() != EquipmentSlot.HAND) return;
		Player j = e.getPlayer();
		ItemStack mano = j.getInventory().getItemInMainHand();
		if (mano.getType() != Material.BOOK) return;
		if (!main.checkSeguro(j.getName())) return;

		List<String> hechizosDisponibles = main.c_Jugador.obtenerHechizos();
		if (hechizosDisponibles.isEmpty()) return;

		String HechizoSeleccionado = leerHechizoSeleccionado(j);
		String HechizoSiguiente = ObtenerSiguiente(HechizoSeleccionado, hechizosDisponibles);
		if (HechizoSiguiente.isEmpty()) {
			HechizoSiguiente = hechizosDisponibles.get(0);
		}

		main.HechizoSeleccionado.put(j.getName(), HechizoSiguiente);
		enviarActionBar(j);
	}

//===================== Obtener siguiente item de la lista
	String ObtenerSiguiente(String uid, List<String> hechizosDisponibles) {
		int idx = hechizosDisponibles.indexOf(uid);
		if (idx < 0 || idx + 1 == hechizosDisponibles.size()) return "";
		return hechizosDisponibles.get(idx + 1);
	}

//============================================= Cambio de Hechizo DESCENDENTE
	@EventHandler
	void hechizoAnterior(PlayerToggleSneakEvent e) {
		Player j = e.getPlayer();
		ItemStack mano = j.getInventory().getItemInMainHand();
		if (mano.getType() != Material.BOOK) return;
		if (e.isSneaking()) return;
		if (!main.checkSeguro(j.getName())) return;

		List<String> hechizosDisponibles = main.c_Jugador.obtenerHechizos();
		if (hechizosDisponibles.isEmpty()) return;
		int cantidadDeHechicosDisponibles = hechizosDisponibles.size();

		String HechizoSeleccionado = leerHechizoSeleccionado(j);
		String HechizoAnterior = ObtenerAnterior(HechizoSeleccionado, hechizosDisponibles);
		if (HechizoAnterior.isEmpty()) {
			HechizoAnterior = hechizosDisponibles.get(cantidadDeHechicosDisponibles - 1);
		}

		main.HechizoSeleccionado.put(j.getName(), HechizoAnterior);
		enviarActionBar(j);
	}

//===================== Obtener anterior item de la lista
	String ObtenerAnterior(String uid, List<String> hechizosDisponibles) {
		int idx = hechizosDisponibles.indexOf(uid);
		if (idx <= 0) return "";
		return hechizosDisponibles.get(idx - 1);
	}

//============================================= Action Bar HUD: [Incantesimo Selezionato] | Mana: X/Y | Stato
	void enviarActionBar(Player j) {
		if (j == null || !j.isOnline()) return;
		String jn = j.getName();
		if (!main.checkSeguro(jn)) return;

		String seleccion = leerHechizoSeleccionado(j);
		if (seleccion == null || seleccion.isEmpty()) return;

		String[] partes = seleccion.split(":");
		String nombreHechizo = partes[0];
		String nivelTexto = partes.length > 1 ? " Lv." + partes[1] : "";

		String nombreTraducido = main.u_SelectorIdiomas.líneas.getOrDefault("Spell.Name." + nombreHechizo, ChatColor.GOLD + nombreHechizo);
		int manaActual = main.ManaActual.getOrDefault(jn, 0);
		main.c_Jugador.cambiarJugador(jn);
		int maxMana = main.c_Jugador.obtenerManaMáximo();

		int cdSegundos = main.hcd.segundosRestantes(j, nombreHechizo);
		String estado = (cdSegundos > 0)
				? ChatColor.RED + "Cooldown (" + cdSegundos + "s)"
				: ChatColor.GREEN + "Pronto";

		String barra = ChatColor.DARK_GRAY + "[" + nombreTraducido + ChatColor.GRAY + nivelTexto + ChatColor.DARK_GRAY + "]"
				+ ChatColor.GRAY + " | "
				+ ChatColor.AQUA + "Mana: " + ChatColor.WHITE + manaActual + ChatColor.DARK_AQUA + "/" + ChatColor.AQUA + maxMana
				+ ChatColor.GRAY + " | "
				+ estado;

		j.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacyText(barra));
	}

//============================================= Comprobar y devolver el hechizo seleccionado
	String leerHechizoSeleccionado(Player j) {
		if (main.HechizoSeleccionado.containsKey(j.getName())) {
			return main.HechizoSeleccionado.get(j.getName()); // FireBall:1
		}
		main.HechizoSeleccionado.put(j.getName(), "");
		return "";
	}
}
