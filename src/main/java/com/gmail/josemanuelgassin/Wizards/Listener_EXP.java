package com.gmail.josemanuelgassin.Wizards;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

class Listener_EXP implements Listener {
	_Wizards main;
	Listener_EXP(_Wizards instance) { main = instance; }

//============================================= Recoger EXP
	@EventHandler
	void recogerEXP(EntityPickupItemEvent e) {
		if (!(e.getEntity() instanceof Player j)) return;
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

		if (!main.checkSeguro(j.getName())) return;
		int expFinal = main.ExpActual.get(j.getName()) + exp;
		main.ExpActual.put(j.getName(), expFinal);
		j.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Getting.Exp").replaceAll("%exp", exp + ""));
		comprobarNivel(j, expFinal);
	}

	void comprobarNivel(Player j, int expActual) {
		String camino = main.c_Jugador.obtenerCamino();
		int base = main.FC.getInt("Wizard_Paths." + camino + ".Base_Leveling");
		int maxLevel = main.FC.getInt("Wizard_Paths." + camino + ".Max_Level");
		int tresNivelesMas = 2; // empieza en 3, ya que empiezas en nivel 0 + 3 = 3
		maxLevel++;
		int nivelFinal = 0;
		boolean primerNivel = true;
		int experienciaNecesitada = 0;

		// Comprobar que nivel le toca ("exp nivel anterior * (+3 niveles mas) / (nivel a conseguir)"), el primer nivel es = BASE * 2 niveles mas / nivel a conseguir
		for (int nivelLoop = 1; nivelLoop < maxLevel; nivelLoop++) {
			tresNivelesMas++;
			if (!primerNivel) experienciaNecesitada = (experienciaNecesitada * tresNivelesMas) / nivelLoop;
			if (primerNivel) {
				experienciaNecesitada = base * tresNivelesMas;
				primerNivel = false;
			}
			if (expActual >= experienciaNecesitada) nivelFinal = nivelLoop;
			if (expActual < experienciaNecesitada) break;
		}

		// dar nivel si es diferente al que tiene, establecer maná y experiencia en hashmaps y archivo.
		if (main.c_Jugador.obtenerNivelActual() < nivelFinal) {
			int manáPorNivel = main.FC.getInt("Wizard_Paths." + camino + ".Mana_per_Level");
			int manaASubir = manáPorNivel * nivelFinal;
			int manaInicial = main.FC.getInt("Wizard_Paths." + camino + ".Starting_Mana");
			int nuevoManáMáximo = manaInicial + manaASubir;

			int manaActual = main.ManaActual.get(j.getName());
			int nivelesSubidos = nivelFinal - main.c_Jugador.obtenerNivelActual();
			int manáActualFinal = manaActual + (nivelesSubidos * manáPorNivel);

			if (main.FC.getBoolean("Refill_Mana")) manáActualFinal = nuevoManáMáximo;

			List<String> hechizosFinales = new ArrayList<String>();
			List<String> hechizosAEliminar = new ArrayList<String>();

			int nivelesAComprobar = nivelFinal + 1;

			j.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Level.Up").replaceAll("%level", nivelFinal + ""));

			// aprender hechizos nuevos
			for (int i = 0; i < nivelesAComprobar; i++) {
				if (!main.FC.isSet("Wizard_Paths." + camino + ".Spells.Level_" + i)) continue;

				Iterator<String> iteradorDeHechizosPorNivel = main.FC.getStringList("Wizard_Paths." + camino + ".Spells.Level_" + i).iterator();
				while (iteradorDeHechizosPorNivel.hasNext()) {
					String[] HechizoYNivelAAprender = iteradorDeHechizosPorNivel.next().split(":");
					String NombreHechizoPorAprender = HechizoYNivelAAprender[0];
					int NivelHechizoPorAprender = Integer.parseInt(HechizoYNivelAAprender[1]);

					hechizosFinales.add(NombreHechizoPorAprender + ":" + NivelHechizoPorAprender);

					Iterator<String> iteradorDeHechizosFinales = hechizosFinales.iterator();
					while (iteradorDeHechizosFinales.hasNext()) {
						String[] HechizoYNivelFinal = iteradorDeHechizosFinales.next().split(":");
						String NombreHechizoFinal = HechizoYNivelFinal[0];
						int NivelHechizoFinal = Integer.parseInt(HechizoYNivelFinal[1]);

						if (NombreHechizoFinal.equals(NombreHechizoPorAprender) && NivelHechizoPorAprender > NivelHechizoFinal) {
							hechizosAEliminar.add(NombreHechizoFinal + ":" + NivelHechizoFinal);
						}
					}

					if (!hechizosAEliminar.isEmpty()) {
						for (String hechizoAEliminar : hechizosAEliminar) {
							hechizosFinales.remove(hechizoAEliminar);
						}
					}
					main.c_Jugador.levelUP(expActual, nivelFinal, nuevoManáMáximo, manáActualFinal, hechizosFinales);

					List<String> nombresDeHechizosViejos = new ArrayList<String>();
					HashMap<String, Integer> nombresYNivelesDeHechizosNuevos = new HashMap<String, Integer>();

					Iterator<String> iteradorDeHechizosQueSabíaDeAntes = main.c_Jugador.obtenerHechizos().iterator();
					while (iteradorDeHechizosQueSabíaDeAntes.hasNext()) {
						String[] HechizoYNivelDeAntes = iteradorDeHechizosQueSabíaDeAntes.next().split(":");
						String hechizoViejo = HechizoYNivelDeAntes[0];
						int nivelViejo = Integer.parseInt(HechizoYNivelDeAntes[1]);

						if (!nombresDeHechizosViejos.contains(hechizoViejo)) nombresDeHechizosViejos.add(hechizoViejo);

						Iterator<String> iteradorDeHechizosFinales2 = hechizosFinales.iterator();
						while (iteradorDeHechizosFinales2.hasNext()) {
							String[] HechizoYNivelFinal = iteradorDeHechizosFinales2.next().split(":");
							String hechizoNuevo = HechizoYNivelFinal[0];
							int nivelNuevo = Integer.parseInt(HechizoYNivelFinal[1]);

							if (!nombresYNivelesDeHechizosNuevos.containsKey(hechizoNuevo)) {
								nombresYNivelesDeHechizosNuevos.put(hechizoNuevo, nivelNuevo);
							}

							if (hechizoViejo.equals(hechizoNuevo) && nivelNuevo > nivelViejo) {
								j.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("New.Spell.Learned").replaceAll("%spell", hechizoNuevo).replaceAll("%level", nivelNuevo + ""));
							}
						}
					}

					for (String hechizoViejo : nombresDeHechizosViejos) {
						nombresYNivelesDeHechizosNuevos.remove(hechizoViejo);
					}
					for (String hechizoNuevo : nombresYNivelesDeHechizosNuevos.keySet()) {
						j.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("New.Spell.Learned").replaceAll("%spell", hechizoNuevo).replaceAll("%level", nombresYNivelesDeHechizosNuevos.get(hechizoNuevo) + ""));
					}
				}
			}
		}
	}
}
