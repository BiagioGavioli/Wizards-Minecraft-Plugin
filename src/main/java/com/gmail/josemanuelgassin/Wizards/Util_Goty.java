package com.gmail.josemanuelgassin.Wizards;


import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

class Util_Goty{
_Wizards main;
Util_Goty(_Wizards instance){main = instance;}

// Última Edición 07/08/2013

List<String> enCoolDown = new ArrayList<String>();

//============================================= Métodos de Goty
//================= Comprobar si el sender tiene permiso
	boolean noPerm(CommandSender s, String p){
		if(s.hasPermission(p))return true;
		s.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Missing.Permission"));
		return false;
	}
	
//================= Mensaje de ayuda
	void mensajeAyuda(CommandSender s){
		s.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Help.With.Commands"));
	}

//================= Reload de Configuración
	void reload(CommandSender s){
		main.cargarCFG(false);
		s.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Success.Reload"));
	}
	
//================= Comparar CommandSender
	boolean esJugador(CommandSender s){
		if(s instanceof Player)return true;
		s.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Command.Only.Players"));
		return false;
	}

	boolean esJugador(String s){
		try{
			main.getServer().getPlayer(s).getName();
			return true;
		}catch(Exception ex){return false;}
	}
	
//================= Comprobar si un string es integer
	boolean esInt(String a){
		try{
			Integer.parseInt(a);
			return true;
		}catch(Exception e){return false;}
	}
	
//================= String es Double
	boolean esDouble(String a){
		try{
			Double.parseDouble(a);
		}catch(Exception e){return false;}
		return true;
	}
	
//================= Comprobar si un string es boleano
	boolean esBoleano(String a){
		a = a.toLowerCase();
		if(a.equals("true") || a.endsWith("false"))return true;
		return false;
	}
	
//================= Que boleano contiene el String?
	boolean obtenerBoleano(String a){
		a = a.toLowerCase();
		if(a.equals("true"))	return true;
		if(a.endsWith("false"))	return false;
		return false;
	}
	
//================= Devolver Aleatorio de 1 a Máximo pedido
	int aleatorioDe1AMax(int max){
		return (int)(Math.random()*max);		
	}
	
//================= Devolver Aleatorio entre 2 números
	int aleatorioEntre2(int max, int min){
		return (int)(Math.random()*(max-min))+min;		
	}
	
//================= Redondear Decimales
	double redondearDecimales(double d){
        DecimalFormat formato = new DecimalFormat("#.##");
        return Double.valueOf(formato.format(d));
	}

//================= Superación de probabilidades (si la probabilidad es superior al random = true)
	boolean probabilidades(int probabilidades){
		if(probabilidades >= (int)(Math.random()*100))return true;
		return false;
	}
	
//================= CoolDown General
	void iniciarCoolDown(final String clave, int cooldown){	// clave = nombre jugador + x
		enCoolDown.add(clave);
	    main.getServer().getScheduler().scheduleSyncDelayedTask(main, new Runnable(){public void run(){
	        if(enCoolDown.contains(clave))enCoolDown.remove(clave);
		}}, cooldown * 20);
	}
	
//================= Ha pasado el tiempo?
	boolean haPasadoElTiempo(long pasado, long período){
	    long ahora = new Date().getTime();
		long diferencia = ahora - pasado;
		if(diferencia >= período)return true;
		return false;
		/* (Milisegundos, long)
		 * Segundo = 1000
		 * Minuto = 60.000
		 * Hora = 3.600.000
		 * Día = 864.00.000
		 * Mes (30 días) = 2.592.000.000
		 */
	}
	
//================= Colorizar
	String formatearString(String textoSinFormato){
		return textoSinFormato.replaceAll("&", "§");
	}
}
