package com.gmail.josemanuelgassin.Wizards;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

class Listener_Chat implements Listener{
_Wizards main;
Listener_Chat(_Wizards instance){main = instance;}

//============================================= Formato de Chat
	@EventHandler
	void playerChat(AsyncPlayerChatEvent e){
		if(!main.FC.getBoolean("Enable_Chat_Prefixes"))return;
		Player j = e.getPlayer();
		main.c_Jugador.cambiarJugador(j.getName());
		if(!main.c_Jugador.jugadorExiste())return;
		
		String formato = main.FC.getString("Wizard_Chat_Format").replaceAll("&", "§").replaceAll("%player", j.getName()).replaceAll("%path", main.c_Jugador.obtenerCamino()).replaceAll("%level", main.c_Jugador.obtenerNivelActual()+"");
		
		// cambiar el formato total del mensaje
		e.setFormat(formato + e.getMessage());
	}
}