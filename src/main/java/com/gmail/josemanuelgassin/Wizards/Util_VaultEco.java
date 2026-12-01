package com.gmail.josemanuelgassin.Wizards;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;

import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;

class Util_VaultEco {
	_Wizards main;
	Util_VaultEco(_Wizards instance) { main = instance; }

	Economy pluginEconómico = null;

//============================================= Util de Hook con Vault para Operaciones Económicas
//================= Hook Inicial con Vault y plugin Económico
	boolean setupEconomy() {
		if (main.getServer().getPluginManager().getPlugin("Vault") == null) {
			main.logger.info("Vault dependency not found; economy integration disabled.");
			return false;
		}
		RegisteredServiceProvider<Economy> rsp = main.getServer().getServicesManager().getRegistration(Economy.class);
		if (rsp == null) {
			main.logger.warning("No Vault-compatible Economy provider found; economy integration disabled.");
			return false;
		}
		this.pluginEconómico = rsp.getProvider();
		return this.pluginEconómico != null;
	}

//================= Cobro del servidor.
	@SuppressWarnings("deprecation")
	boolean cobrarServer(double pagar, String jn) {
		if (pluginEconómico == null) return false;
		if (pagar != 0.0) {
			OfflinePlayer jugador = Bukkit.getOfflinePlayer(jn);
			double dineroJugador = pluginEconómico.getBalance(jugador);
			if (pagar > dineroJugador) return false;
			EconomyResponse r = pluginEconómico.withdrawPlayer(jugador, pagar);
			if (!r.transactionSuccess()) {
				Bukkit.broadcastMessage(main.label + ChatColor.RED + "Vault Error; Can't Withdraw Money from Player!");
			}
			return true;
		}
		return false;
	}

//================= Transacción de jugador a jugador.
	@SuppressWarnings("deprecation")
	boolean cobrarJugador(double pagar, String pagador, String cobrador) {
		if (pluginEconómico == null) return false;
		if (pagar != 0.0) {
			OfflinePlayer opPagador = Bukkit.getOfflinePlayer(pagador);
			OfflinePlayer opCobrador = Bukkit.getOfflinePlayer(cobrador);
			double dineroJugador = pluginEconómico.getBalance(opPagador);
			if (pagar > dineroJugador) return false;
			// Cobrar
			EconomyResponse r = pluginEconómico.withdrawPlayer(opPagador, pagar);
			if (!r.transactionSuccess()) {
				Bukkit.broadcastMessage(main.label + ChatColor.RED + "Vault Error; Can't Withdraw Money from Player!");
			}
			// Pagar
			EconomyResponse r2 = pluginEconómico.depositPlayer(opCobrador, pagar);
			if (!r2.transactionSuccess()) {
				Bukkit.broadcastMessage(main.label + ChatColor.RED + "Vault Error; Can't Deposit Money to Player!");
			}
			return true;
		}
		return false;
	}
}
