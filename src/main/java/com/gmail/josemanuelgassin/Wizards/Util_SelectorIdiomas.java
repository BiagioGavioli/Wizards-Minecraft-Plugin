package com.gmail.josemanuelgassin.Wizards;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;

import org.bukkit.plugin.PluginDescriptionFile;

class Util_SelectorIdiomas {
	_Wizards main;
	Util_SelectorIdiomas(_Wizards instance) { main = instance; }

	// Hashmap con String de Entrada y String de Texto para la Entrada "Hola=Hola que tal!"
	HashMap<String, String> líneas = new HashMap<String, String>();

// ============================================= Lectura/Generación de Fichero de Idiomas
	void leerIdioma(PluginDescriptionFile pdfFile) throws IOException {
		// Copiar ficheros por defecto del jar si no existieran en el directorio del plugin
		if (!new File(main.getDataFolder(), "english.lang").exists()) main.saveResource("english.lang", false);
		if (!new File(main.getDataFolder(), "spanish.lang").exists()) main.saveResource("spanish.lang", false);
		if (!new File(main.getDataFolder(), "german.lang").exists()) main.saveResource("german.lang", false);

		// Seleccionar fichero de idiomas a leer
		File idioma = new File(main.getDataFolder(), main.getConfig().getString("Language", "english") + ".lang");

		líneas.clear();
		try (BufferedReader bufreader = new BufferedReader(new InputStreamReader(new FileInputStream(idioma), StandardCharsets.UTF_8))) {
			String linea;
			while ((linea = bufreader.readLine()) != null) {
				final String[] split = linea.split("=", 2);
				if (split.length < 2) continue;
				líneas.put(split[0], split[1].replace("&", "§"));
			}
		}
	}
}
