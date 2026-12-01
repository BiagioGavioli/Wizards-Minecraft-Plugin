package com.gmail.josemanuelgassin.Wizards;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

class Handler_CoolDown {
	_Wizards main;
	Handler_CoolDown(_Wizards instance) { main = instance; }

	private final Map<String, Long> cdExpirations = new HashMap<String, Long>();

//============================================= Meter a Cooldown
	void CoolDown(int cd, final Player j, final String hechizo) {
		if (cd <= 0 || j.hasPermission("wizards.cooldown.bypass")) return;
		final String jn = j.getName();
		final String clave = jn + ":" + hechizo;
		final long expiraEn = System.currentTimeMillis() + (cd * 1000L);
		cdExpirations.put(clave, expiraEn);

		new BukkitRunnable() {
			@Override
			public void run() {
				Long guardado = cdExpirations.get(clave);
				if (guardado != null && guardado.longValue() == expiraEn) {
					cdExpirations.remove(clave);
					if (j.isOnline() && j.getInventory().getItemInMainHand().getType() == Material.BOOK) {
						main.lch.enviarActionBar(j);
					}
				}
			}
		}.runTaskLater(main, cd * 20L);
	}

//============================================= Segundos restantes de CoolDown
	int segundosRestantes(Player j, String hechizo) {
		if (j.hasPermission("wizards.cooldown.bypass")) return 0;
		String clave = j.getName() + ":" + hechizo;
		Long expiraEn = cdExpirations.get(clave);
		if (expiraEn == null) return 0;
		long restanteMs = expiraEn - System.currentTimeMillis();
		if (restanteMs <= 0) {
			cdExpirations.remove(clave);
			return 0;
		}
		return Math.max(1, (int) Math.ceil(restanteMs / 1000.0));
	}

//============================================= Comprobar si está en CoolDown
	boolean mirarCD(Player j, String hechizo) {
		int restantes = segundosRestantes(j, hechizo);
		if (restantes > 0) {
			main.lch.enviarActionBar(j);
			j.sendMessage(main.label + main.u_SelectorIdiomas.líneas.get("Spell.On.CoolDown"));
			return false;
		}
		return true;
	}
}
