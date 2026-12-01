package com.gmail.josemanuelgassin.Wizards;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.logging.Level;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

class Config_Jugador{
_Wizards main;
Config_Jugador(_Wizards instance){main = instance;}

//===================================================================== CONFIGURACIÓN BASE
	File jugadorFile = null;
	FileConfiguration jugadorConfig = null;

//============== Cambiar usuario a leer
	void cambiarJugador(String jn){
		jugadorFile = new File(main.getDataFolder(), "/PlayerData/" + jn + ".yml");
	    jugadorConfig = YamlConfiguration.loadConfiguration(jugadorFile);
	}

//============== obtener
	FileConfiguration LEER_CONFIG(){
	    return jugadorConfig;
	}
	
//============== guardar
	void GUARDAR_CONFIG(){
	    if(jugadorFile == null || jugadorConfig == null)	return;
	    try{
	    	LEER_CONFIG().save(jugadorFile);
	    }catch(IOException ex){
	    	main.getLogger().log(Level.SEVERE, "Could not save config to " + jugadorFile, ex);
	    }
	}

//===================================================================== CONFIGURACIÓN ESPECÍFICA
//============== Comprobar existencia del fichero del jugador
	boolean jugadorExiste(){
		if(jugadorFile.exists())return true;
		return false;
	}

//============== Obtener camino de mago del jugador
	String obtenerCamino(){
		return LEER_CONFIG().getString("Wizard_Path");
	}
	
//============== Obtener hechizos disponibles para jugador
	List<String> obtenerHechizos(){
		return LEER_CONFIG().getStringList("Learned_Spells");
	}

//============== modificar hechizos
	void modificarHechizos(List<String> hechizos){
		this.LEER_CONFIG().set("Learned_Spells", hechizos);
	}
	
//============== crear fichero
	void crearJugador(String camino){
		LEER_CONFIG().set("Wizard_Path", camino);
		int mana = main.FC.getInt("Wizard_Paths." + camino + ".Starting_Mana");
		LEER_CONFIG().set("Max_Mana", mana);
		LEER_CONFIG().set("Current_Mana", mana);
		LEER_CONFIG().set("Experience", 0);
		LEER_CONFIG().set("Level", 0);
		LEER_CONFIG().set("Learned_Spells", main.FC.getStringList("Wizard_Paths." + camino + ".Spells.Level_0"));
		main.ManaActual.put(jugadorFile.getName().replace(".yml", ""), mana);
		main.ExpActual.put(jugadorFile.getName().replace(".yml", ""), 0);
		GUARDAR_CONFIG();
	}
	
//============== subir nivel/es
	void levelUP(int exp, int nivel, int manaMáximo, int manaActual, List<String> hechizos){
		this.modificarExp(exp);
		this.modificarManáMáximo(manaMáximo);
		this.modificarNivel(nivel);
		if(!hechizos.isEmpty())this.modificarHechizos(hechizos);
		this.modificarManá(manaActual);
		GUARDAR_CONFIG();
		main.ManaActual.put(jugadorFile.getName().replace(".yml", ""), manaActual);
		main.ExpActual.put(jugadorFile.getName().replace(".yml", ""), exp);
	}
	
//============== Borrar Fichero
	void borrarFichero(){
		if(jugadorFile.exists())jugadorFile.delete();
	}
	
//============== obtener mana máximo
	int obtenerManaMáximo(){
		return this.LEER_CONFIG().getInt("Max_Mana");
	}
	
//============== obtener mana actual
	int obtenerManaActual(){
		return this.LEER_CONFIG().getInt("Current_Mana");
	}
	
//============== obtener nivel máximo
	int obtenerNivelMáximo(String camino){
		return main.FC.getInt("Wizard_Paths." + camino + ".Max_Level");
	}
	
//============== obtener nivel actual
	int obtenerNivelActual(){
		return this.LEER_CONFIG().getInt("Level");
	}
	
//============== obtener exp actual
	int obtenerExpActual(){
		return this.LEER_CONFIG().getInt("Experience");
	}
	
//============== modificar nivel actual
	void modificarNivel(int nivel){
		this.LEER_CONFIG().set("Level", nivel);
	}
	
//============== modificar cantidad de maná
	void modificarManá(int manaFinal){
		this.LEER_CONFIG().set("Current_Mana", manaFinal);
	}
	
//============== modificar maná máximo
	void modificarManáMáximo(int manaFinal){
		this.LEER_CONFIG().set("Max_Mana", manaFinal);
	}
	
//============== modificar cantidad de exp
	void modificarExp(int expFinal){
		this.LEER_CONFIG().set("Experience", expFinal);
	}
	
}