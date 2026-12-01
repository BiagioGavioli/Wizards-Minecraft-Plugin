package com.gmail.josemanuelgassin.Wizards;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

class Comandos implements CommandExecutor{
_Wizards main;
Comandos(_Wizards instance){main = instance;}

List<String> ConfirmaciónLeave = new ArrayList<String>();

//============================================= BLOQUE DE COMANDOS
	public boolean onCommand(CommandSender sender, Command cmd, String comando, String[] args){
		if(comando.equalsIgnoreCase("wiz")){
			if(args.length == 0){
				main.u_Goty.main.u_Goty.mensajeAyuda(sender);
				return true;
			}
			if(args.length == 1){
//================= Reload
				if(args[0].equalsIgnoreCase("reload")){
					if(!main.u_Goty.noPerm(sender, "wizards.admin"))return true;
					main.u_Goty.reload(sender);
					return true;
				}
//================= Regen
				if(args[0].equalsIgnoreCase("regen")){
					if(!main.u_Goty.noPerm(sender, "wizards.admin"))return true;
					if(!main.u_Goty.esJugador(sender))return true;
					String jn = ((Player)sender).getName();
					// Check Seguro (pasar maná a hashmap, cargar usuario...)
					main.checkSeguro(jn);
					if(!main.c_Jugador.jugadorExiste()){
						sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Error.No.Wizard.Path"));
						return true;
					}
					int maxMana = main.c_Jugador.obtenerManaMáximo();
					main.ManaActual.put(jn, maxMana);
					sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Success.Regen").replaceAll("%mana", maxMana+""));
					return true;
				}
//================= mana
				if(args[0].equalsIgnoreCase("mana")){
					if(!main.u_Goty.noPerm(sender, "wizards.user"))return true;
					if(!main.u_Goty.esJugador(sender))return true;
					String jn = ((Player)sender).getName();
					main.checkSeguro(jn);
					if(!main.c_Jugador.jugadorExiste()){
						sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Error.No.Wizard.Path"));
						return true;
					}
					int mana = main.ManaActual.get(jn);
					int maxMana = main.c_Jugador.obtenerManaMáximo();
					sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Success.Mana").replaceAll("%mana", mana+"").replaceAll("%max_mana", maxMana+""));
					return true;
				}
//================= stats
				if(args[0].equalsIgnoreCase("stats")){
					if(!main.u_Goty.noPerm(sender, "wizards.user"))return true;
					if(!main.u_Goty.esJugador(sender))return true;
					String jn = ((Player)sender).getName();
					main.checkSeguro(jn);
					if(!main.c_Jugador.jugadorExiste()){
						sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Error.No.Wizard.Path"));
						return true;
					}
					String camino = main.c_Jugador.obtenerCamino();
					int mana = main.ManaActual.get(jn);
					int expActual = main.ExpActual.get(jn);
					int maxLevel = main.c_Jugador.obtenerNivelMáximo(camino);
					int maxMana = main.c_Jugador.obtenerManaMáximo();
					int nivel = main.c_Jugador.obtenerNivelActual();
					
					// Comprobar que nivel le toca ("exp nivel anterior * (+3 niveles mas) / (nivel a conseguir)"), el primer nivel es = BASE * 2 niveles mas / nivel a conseguir
					int base = main.FC.getInt("Wizard_Paths." + camino + ".Base_Leveling");
					int tresNivelesMas = 2; // empieza en 3, ya que empiezas en nivel 0 + 3 = 3
					maxLevel++;
					boolean primerNivel = true;
					int experienciaNecesitada = 0;
					
					for(int nivelLoop = 1; nivelLoop < maxLevel; nivelLoop++){
						tresNivelesMas++;
						if(!primerNivel)experienciaNecesitada = (experienciaNecesitada * tresNivelesMas) / nivelLoop;
						if(primerNivel){
							experienciaNecesitada = base * tresNivelesMas;
							primerNivel = false;
						}
						if(expActual < experienciaNecesitada)break;
					}
					sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Success.Stats1"));
					sender.sendMessage(ChatColor.GOLD + " > " + main.u_SelectorIdiomas.líneas.get("Command.Success.Stats2").replaceAll("%mana", mana+"").replaceAll("%max_mana", maxMana+""));
					sender.sendMessage(ChatColor.GOLD + " > " + main.u_SelectorIdiomas.líneas.get("Command.Success.Stats3").replaceAll("%exp", expActual+"").replaceAll("%xp_to_level", experienciaNecesitada+""));
					sender.sendMessage(ChatColor.GOLD + " > " + main.u_SelectorIdiomas.líneas.get("Command.Success.Stats4").replaceAll("%level", nivel+"").replaceAll("%max_level", (maxLevel-1)+""));
					return true;
				}
//================= list
				if(args[0].equalsIgnoreCase("list")){
					if(!main.u_Goty.noPerm(sender, "wizards.user"))return true;
					sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Success.List"));
					Iterator<String> iterador = main.CaminosDeMago.iterator();
					int contador = 0;
					while(iterador.hasNext()){
						contador++;
						sender.sendMessage(ChatColor.GOLD + " > " + ChatColor.DARK_RED + "[" + ChatColor.GOLD + contador + ChatColor.DARK_RED + "]" + " " + ChatColor.AQUA + iterador.next());
					}
					return true;
				}
//================= leave
				if(args[0].equalsIgnoreCase("leave")){
					if(!main.u_Goty.noPerm(sender, "wizards.user"))return true;
					if(!main.u_Goty.esJugador(sender))return true;
					String jn = ((Player)sender).getName();
					main.checkSeguro(jn);
					if(!main.c_Jugador.jugadorExiste()){
						sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Error.No.Wizard.Path"));
						return true;
					}
					if(ConfirmaciónLeave.contains(jn)){
						ConfirmaciónLeave.remove(jn);
						if(main.ManaActual.containsKey(jn))main.ManaActual.remove(jn);
						if(main.ExpActual.containsKey(jn))main.ExpActual.remove(jn);
						if(main.HechizoSeleccionado.containsKey(jn))main.HechizoSeleccionado.remove(jn);
						main.c_Jugador.borrarFichero();
						sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Success.Leave").replaceAll("%path", main.c_Jugador.obtenerCamino()));
						return true;
					}
					sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Leave.Confirmation").replaceAll("%path", main.c_Jugador.obtenerCamino()));
					ConfirmaciónLeave.add(jn);
					return true;
				}
//================= info a si mismo
				if(args[0].equalsIgnoreCase("info")){
					if(!main.u_Goty.noPerm(sender, "wizards.user"))return true;
					if(!main.u_Goty.esJugador(sender))return true;
					String jn = ((Player)sender).getName();
					main.c_Jugador.cambiarJugador(jn);
					String camino = "";
					if(main.c_Jugador.jugadorExiste()){
						camino = main.c_Jugador.obtenerCamino();
						sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Success.InfoA").replaceAll("%path", camino));
						sender.sendMessage(ChatColor.GOLD + " > " + main.u_SelectorIdiomas.líneas.get("Command.Success.Info1") + " " + ChatColor.AQUA + main.FC.getString("Wizard_Paths." + camino + ".Description").replaceAll("&", "§"));
						sender.sendMessage(ChatColor.GOLD + " > " + main.u_SelectorIdiomas.líneas.get("Command.Success.Info2"));
						List<String> hechizos = new ArrayList<String>();
						for(int i = 0; i < (main.FC.getInt("Wizard_Paths." + camino + ".Max_Level")+1); i++){
							if(!main.FC.isSet(("Wizard_Paths." + camino + ".Spells.Level_" + i)))continue;
							hechizos.addAll(main.FC.getStringList(("Wizard_Paths." + camino + ".Spells.Level_" + i)));
						}
						Iterator<String> iterador = hechizos.iterator();
						while(iterador.hasNext()){
							sender.sendMessage(" - " + ChatColor.BLUE + iterador.next());
						}
						return true;
					}
					sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Error.No.Wizard.Path"));
					return true;
				}
//================= help
				if(args[0].equalsIgnoreCase("help")){
					if(!main.u_Goty.noPerm(sender, "wizards.user"))return true;
					ayuda(sender);
					return true;
				}
				main.u_Goty.mensajeAyuda(sender);
				return true;
			}
			if(args.length == 2){
//================= pick
				if(args[0].equalsIgnoreCase("pick")){
					if(!main.u_Goty.noPerm(sender, "wizards.user"))return true;
					if(!main.u_Goty.esJugador(sender))return true;
					String jn = ((Player)sender).getName();
					String camino = args[1];
					if(!main.CaminosDeMago.contains(camino)){
						sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Error2.Pick"));
						return true;
					}
					main.c_Jugador.cambiarJugador(jn);
					if(main.c_Jugador.jugadorExiste()){
						camino = main.c_Jugador.obtenerCamino();
						sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Error1.Pick").replaceAll("%path", camino));
						return true;
					}
					// no tiene permisos
					if(!sender.hasPermission("wizards.path." + camino.toLowerCase())){
						sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Pick.NoPerm"));
						return true;
					}
					camino = main.obtenerCaminoCorrecto(camino);
					main.c_Jugador.crearJugador(camino);
					sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Success.Pick").replaceAll("%path", camino));
					return true;
				}
//================= spell
				if(args[0].equalsIgnoreCase("spell")){
					if(!main.u_Goty.noPerm(sender, "wizards.user"))return true;
					String hechizo = args[1];
					if(!main.ListaHechizos.contains(hechizo)){
						sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Error.Spell"));
						return true;
					}
					sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Success.Spell1").replaceAll("%spell", hechizo));
					sender.sendMessage(ChatColor.GOLD + " > " + main.u_SelectorIdiomas.líneas.get("Command.Success.Spell2") + " " + ChatColor.AQUA + main.u_SelectorIdiomas.líneas.get("Spell.Description." + hechizo));

					for(int i = 1; i < Integer.MAX_VALUE; i++){
						if(!main.FC.isSet("Spells." + hechizo + ".Level_" + i + ".Mana_Cost"))break;
						sender.sendMessage(main.u_SelectorIdiomas.líneas.get("Command.Success.Spell5").replaceAll("%level", i+""));
						sender.sendMessage(ChatColor.GOLD + " > " + main.u_SelectorIdiomas.líneas.get("Command.Success.Spell3") + " " + ChatColor.AQUA + main.FC.getInt("Spells." + hechizo + ".Level_" + i + ".Mana_Cost"));
						sender.sendMessage(ChatColor.GOLD + " > " + main.u_SelectorIdiomas.líneas.get("Command.Success.Spell4") + " " + ChatColor.AQUA + main.FC.getInt("Spells." + hechizo + ".Level_" + i + ".CoolDown"));
					}
					return true;
				}
//================= info
				if(args[0].equalsIgnoreCase("info")){
					if(!main.u_Goty.noPerm(sender, "wizards.user"))return true;
					String camino = args[1];
					if(!main.CaminosDeMago.contains(camino)){
						sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Error2.Pick"));
						return true;
					}
					camino = main.obtenerCaminoCorrecto(camino);
					sender.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Success.InfoB").replaceAll("%path", camino));
					sender.sendMessage(ChatColor.GOLD + " > " + main.u_SelectorIdiomas.líneas.get("Command.Success.Info1") + " " + ChatColor.AQUA + main.FC.getString("Wizard_Paths." + camino + ".Description").replaceAll("&", "§"));
					sender.sendMessage(ChatColor.GOLD + " > " + main.u_SelectorIdiomas.líneas.get("Command.Success.Info2"));
					List<String> hechizos = new ArrayList<String>();
					for(int i = 0; i < (main.FC.getInt("Wizard_Paths." + camino + ".Max_Level")+1); i++){
						if(!main.FC.isSet(("Wizard_Paths." + camino + ".Spells.Level_" + i)))continue;
						hechizos.addAll(main.FC.getStringList(("Wizard_Paths." + camino + ".Spells.Level_" + i)));
					}
					Iterator<String> iterador = hechizos.iterator();
					while(iterador.hasNext()){
						sender.sendMessage(" - " + ChatColor.BLUE + iterador.next());
					}
					return true;
				}
				main.u_Goty.mensajeAyuda(sender);
				return true;
			}
		}
		main.u_Goty.mensajeAyuda(sender);
		return false;
	}

//============================================= Métodos Genéricos
//================= Lista de Comandos
	void ayuda(CommandSender s){
		s.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Help.Header"));
		s.sendMessage(main.prel + " 1 " + main.posl + "/wiz list : "				+ main.u_SelectorIdiomas.líneas.get("Command.Help.List"));
		s.sendMessage(main.prel + " 2 " + main.posl + "/wiz info [wizard path] : "	+ main.u_SelectorIdiomas.líneas.get("Command.Help.Info"));
		s.sendMessage(main.prel + " 3 " + main.posl + "/wiz pick <wizard path> : "	+ main.u_SelectorIdiomas.líneas.get("Command.Help.Pick"));
		s.sendMessage(main.prel + " 4 " + main.posl + "/wiz mana : "				+ main.u_SelectorIdiomas.líneas.get("Command.Help.Mana"));
		s.sendMessage(main.prel + " 5 " + main.posl + "/wiz stats : "				+ main.u_SelectorIdiomas.líneas.get("Command.Help.Stats"));
		s.sendMessage(main.prel + " 6 " + main.posl + "/wiz leave : "				+ main.u_SelectorIdiomas.líneas.get("Command.Help.Leave"));
		s.sendMessage(main.prel + " 7 " + main.posl + "/wiz spell <spell> : "		+ main.u_SelectorIdiomas.líneas.get("Command.Help.Spell"));
		s.sendMessage(main.prel + " 8 " + main.posl + "/wiz regen : "				+ main.u_SelectorIdiomas.líneas.get("Command.Help.Regen"));
		s.sendMessage(main.prel + " 9 " + main.posl + "/wiz reload : "				+ main.u_SelectorIdiomas.líneas.get("Command.Help.Reload"));
	}
}
