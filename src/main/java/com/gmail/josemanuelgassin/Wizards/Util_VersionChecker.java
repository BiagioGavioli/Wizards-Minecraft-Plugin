package com.gmail.josemanuelgassin.Wizards;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.logging.Level;

/**
 * Controllo locale di allineamento versione per config.yml e file .lang.
 * Nessuna connessione di rete esterna viene effettuata all'avvio.
 */
class Util_VersionChecker {
	_Wizards main;
	Util_VersionChecker(_Wizards instance) { main = instance; }

//============================================= comprobar versión y guardar datos por defecto
	void configVersionChecker() {
		String version = main.getConfig().getString("Version");
		File conf = new File(main.getDataFolder(), "config.yml");
		boolean versionMala = !conf.exists() || version == null || !main.pdfFile.getVersion().equals(version);

		if (versionMala) {
			if (conf.exists()) {
				File oldconf = new File(main.getDataFolder(), "old_config.yml");
				try {
					Files.move(conf.toPath(), oldconf.toPath(), StandardCopyOption.REPLACE_EXISTING);
				} catch (IOException e) {
					conf.delete();
				}
			}
			main.saveDefaultConfig();
			main.reloadConfig();
			main.FC = main.getConfig();
			main.logger.log(Level.WARNING, "Fichero 'config.yml' anticuado, renombrado a 'old_config.yml' y creado fichero actualizado.");
		}
	}

	void langVersionChecker() {
		String version = main.u_SelectorIdiomas.líneas.get("Plugin.Version(Do.Not.Change)(Old.Language.Files.Will.Be.Renamed.To[Old_x.lang])");
		String nomFichero = main.u_SelectorIdiomas.líneas.get("Language.File(Do.Not.Change)");
		if (nomFichero == null || nomFichero.isEmpty()) {
			nomFichero = main.getConfig().getString("Language", "english") + ".lang";
		}
		File fichero = new File(main.getDataFolder(), nomFichero);
		boolean versionMala = !fichero.exists() || version == null || !main.pdfFile.getVersion().equals(version);

		if (versionMala) {
			if (fichero.exists()) {
				File oldconf = new File(main.getDataFolder(), "old_" + nomFichero);
				try {
					Files.move(fichero.toPath(), oldconf.toPath(), StandardCopyOption.REPLACE_EXISTING);
				} catch (IOException e) {
					fichero.delete();
				}
			}
			main.saveResource(nomFichero, true);
			try {
				main.u_SelectorIdiomas.leerIdioma(main.pdfFile);
			} catch (IOException e) {
				main.logger.log(Level.WARNING, "Error reloading language file " + nomFichero, e);
			}
			main.u_SelectorIdiomas.líneas.remove("Language.File(Do.Not.Change)");
			main.u_SelectorIdiomas.líneas.remove("Plugin.Version(Do.Not.Change)(Old.Language.Files.Will.Be.Renamed.To[Old_x.lang])");
			main.logger.log(Level.WARNING, "Fichero " + nomFichero + " anticuado, renombrado a old_" + nomFichero + " y creado fichero actualizado.");
		}
	}
}
