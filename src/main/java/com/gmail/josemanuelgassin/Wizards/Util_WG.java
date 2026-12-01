package com.gmail.josemanuelgassin.Wizards;

import java.util.Iterator;

import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.Flags;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import com.sk89q.worldguard.protection.regions.RegionQuery;

/**
 * Integrazione con WorldGuard 7 per whitelist regionali, PvP e invincibilità.
 *
 * @author BlazeLegend1981 (WorldGuard 7 Migration & Entity/Location Protection)
 */
class Util_WG {
	_Wizards main;
	Util_WG(_Wizards instance) { main = instance; }

	private boolean isWorldGuardEnabled() {
		return main.getServer().getPluginManager().isPluginEnabled("WorldGuard");
	}

//================== Comprobar si el jugador está en una región permitida
	boolean jugadorEnRegión(Player j) {
		if (j == null) return true;
		return localizaciónPermitidaParaHechizo(j.getLocation());
	}

//================== Comprobar si una localización está dentro de la whitelist de hechizos
	boolean localizaciónPermitidaParaHechizo(Location l) {
		if (!isWorldGuardEnabled() || l == null || l.getWorld() == null) {
			return true;
		}
		RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
		RegionQuery query = container.createQuery();
		ApplicableRegionSet applicableRegions = query.getApplicableRegions(BukkitAdapter.adapt(l));
		Iterator<ProtectedRegion> regiones = applicableRegions.iterator();
		if (!regiones.hasNext()) {
			return main.getConfig().getBoolean("Spell_Casting_On_No_Region");
		}
		if (main.WhiteList_Regiones_Hechizos.isEmpty()) return false;
		while (regiones.hasNext()) {
			ProtectedRegion región = regiones.next();
			if (main.WhiteList_Regiones_Hechizos.contains(región.getId())) return true;
		}
		return false;
	}

//================== Comprobar si un hechizo puede afectar a una entidad (whitelist + flags PvP / Invincibility)
	boolean puedeAfectarEntidad(Player caster, Entity target, boolean checkWhitelist, boolean isWhitelistedSpell) {
		if (target == null || target.getLocation().getWorld() == null) return false;
		Location targetLoc = target.getLocation();

		if (checkWhitelist && !isWhitelistedSpell && !localizaciónPermitidaParaHechizo(targetLoc)) {
			return false;
		}
		if (!isWorldGuardEnabled()) {
			return true;
		}

		RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
		RegionQuery query = container.createQuery();
		com.sk89q.worldedit.util.Location wgLoc = BukkitAdapter.adapt(targetLoc);

		if (query.queryState(wgLoc, (com.sk89q.worldguard.protection.association.RegionAssociable) null, Flags.INVINCIBILITY) == StateFlag.State.ALLOW) {
			return false;
		}

		if (target instanceof Player && caster != null && !target.equals(caster)) {
			LocalPlayer localCaster = WorldGuardPlugin.inst().wrapPlayer(caster);
			if (query.queryState(wgLoc, localCaster, Flags.PVP) == StateFlag.State.DENY) {
				return false;
			}
			// Anche il lato caster può trovarsi in una zona no-PvP
			com.sk89q.worldedit.util.Location casterWgLoc = BukkitAdapter.adapt(caster.getLocation());
			if (query.queryState(casterWgLoc, localCaster, Flags.PVP) == StateFlag.State.DENY) {
				return false;
			}
		}
		return true;
	}

//================== Comprobar si una entidad está en una región específica denegada (drops)
	boolean localizaciónEnRegiónDenegada(Location l) {
		if (!isWorldGuardEnabled() || l == null || l.getWorld() == null) {
			return false;
		}
		RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
		RegionQuery query = container.createQuery();
		ApplicableRegionSet applicableRegions = query.getApplicableRegions(BukkitAdapter.adapt(l));
		Iterator<ProtectedRegion> regiones = applicableRegions.iterator();
		if (!regiones.hasNext()) return false;
		while (regiones.hasNext()) {
			String regiónIterada = regiones.next().getId();
			if (main.BlackList_Regiones_Drops.contains(regiónIterada)) return true;
		}
		return false;
	}
}
