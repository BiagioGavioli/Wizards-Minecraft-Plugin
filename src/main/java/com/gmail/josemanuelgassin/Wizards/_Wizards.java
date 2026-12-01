package com.gmail.josemanuelgassin.Wizards;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.UUID;
import java.util.logging.Logger;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.data.BlockData;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

/**
 * Wizards RPG & Magic Plugin (Paper/Spigot 1.21.2 - Java 21)
 *
 * @author Jose Manuel Gassin Perez-Traverso (Original 1.6.4 Author)
 * @author BlazeLegend1981 (1.21.2 Port, Particle Engine, Action Bar HUD & New Spells)
 */
public class _Wizards extends JavaPlugin {
	Logger logger = Logger.getLogger("Minecraft");
	PluginDescriptionFile pdfFile;
	NamespacedKey expItemKey;

//============================================= Instancias
	_Wizards main = this;
	Util_VersionChecker u_VersionChecker = new Util_VersionChecker(main);
	Util_SelectorIdiomas u_SelectorIdiomas = new Util_SelectorIdiomas(main);
	Util_MetodosEspeciales u_MetodosEspeciales = new Util_MetodosEspeciales(main);
	Util_VaultEco u_VaultEco = null;
	Util_WG u_WG = null;
	Util_Goty u_Goty = new Util_Goty(main);
	Comandos co = new Comandos(main);
	Config_Jugador c_Jugador = new Config_Jugador(main);
	Handler_Auras sch = new Handler_Auras(main);
	Handler_CoolDown hcd = new Handler_CoolDown(main);
	Listener_CambioHechizos lch = new Listener_CambioHechizos(main);

//============================================= Cabeceras
	String label = ChatColor.DARK_RED + "[" + ChatColor.GOLD + " Wizards " + ChatColor.DARK_RED + "]" + ChatColor.WHITE + " - ";
	String prel = ChatColor.DARK_RED + "[" + ChatColor.GOLD;
	String posl = ChatColor.DARK_RED + "]" + ChatColor.WHITE + " - " + ChatColor.GREEN;

//============================================= Variables
	FileConfiguration FC;
	int pociones = 0;

//============================================= HashMaps y Listas
	// Datos de Mago Online
	HashMap<String, String> HechizoSeleccionado = new HashMap<String, String>();
	HashMap<String, Integer> ManaActual = new HashMap<String, Integer>();
	HashMap<String, Integer> ExpActual = new HashMap<String, Integer>();

	// Auras activas
	List<String> AuraDeFuego = new ArrayList<String>();
	List<String> AuraDeHielo = new ArrayList<String>();
	List<String> AuraEstatica = new ArrayList<String>();
	List<String> HijoDeLaTormenta = new ArrayList<String>();
	List<String> AuraRegeneradora = new ArrayList<String>();

	// Otros Efectos Activos
	List<String> PrevenirDañoCaídas = new ArrayList<String>();
	HashMap<String, Long> FallImmunityUntil = new HashMap<String, Long>();

	// datos de bloques de telequinesis
	HashMap<String, BlockData> TelekinesisBlockData = new HashMap<String, BlockData>();

	// proyectiles, entidades temporales, cancelar teleporte de enderpearl...
	HashMap<UUID, String> FireBlast = new HashMap<UUID, String>();
	HashMap<UUID, String> Meteoritos = new HashMap<UUID, String>();
	HashMap<UUID, String> FrostBite = new HashMap<UUID, String>();
	List<UUID> IceJail = new ArrayList<UUID>();
	HashMap<String, UUID> Bolt = new HashMap<String, UUID>(); 		// cancelar teleporte de enderpearl
	HashMap<UUID, String> BoltNivel = new HashMap<UUID, String>(); 	// este si contiene la ruta con el nivel correcto
	List<UUID> EnderCristals = new ArrayList<UUID>();
	List<UUID> Cerdos = new ArrayList<UUID>();
	HashMap<UUID, String> CadenasDeLuz = new HashMap<UUID, String>();

	// Caminos de mago
	Set<String> CaminosDeMago = new TreeSet<String>(String.CASE_INSENSITIVE_ORDER);

	// Regiones de WhiteList y hechizos afectados
	List<String> WhiteList_Regiones_Hechizos = new ArrayList<String>();

	// Otros
	List<String> BlackList_Regiones_Drops = new ArrayList<String>();
	List<UUID> Entidades_De_Spawner = new ArrayList<UUID>();
	Set<UUID> AnvilsVisuales = new HashSet<UUID>();
	Set<Block> BloquesHieloTemporal = new HashSet<Block>();

//============================================= Enumeradores y Listas
	@SuppressWarnings("serial")
	List<String> ListaHechizos = new ArrayList<String>() {{
		// rama de fuego
		add("FireBall");
		add("FireBlast");
		add("FlameDash");
		add("Destruction");
		add("InfernoNova");
		add("FireAura");
		add("FireSnake");
		add("EyesOfDoom");
		add("Meteor");
		// rama de hielo
		add("FrostBite");
		add("Hypothermia");
		add("FrostNova");
		add("IceAura");
		add("GlacialLance");
		add("IceJail");
		add("IceWall");
		add("Blizzard");
		// rama de trueno
		add("Bolt");
		add("Thunder");
		add("TempestLeap");
		add("ThunderBolt");
		add("ChainLightning");
		add("StaticAura");
		add("StormChild");
		add("LightningVeins");
		// rama psíquica
		add("Mobility");
		add("Invisibility");
		add("Blink");
		add("NightVision");
		add("PsychoWave");
		add("Telekinesis");
		add("FusRoDah");
		add("Gravity");
		add("Void");
		// rama blanca
		add("SelfHeal");
		add("HolyLight");
		add("Purify");
		add("SuperSoldier");
		add("Sanctuary");
		add("AreaHealing");
		add("SwineFury");
		add("RegenerationAura");
		add("LightChains");
	}};

//============================================= DISABLE / ENABLE
	@Override
	public void onDisable() {
		actualizarManaExp();
		limpiarEfectosTemporales();
		if (pdfFile != null) {
			this.logger.info("<<[ " + pdfFile.getName() + " ]>>  [ Version ]=[ " + pdfFile.getVersion() + " ] [ Disabled! ]");
		}
	}

	private void limpiarEfectosTemporales() {
		for (Block b : BloquesHieloTemporal) {
			if (b != null && b.getType() == Material.ICE) {
				b.setType(Material.AIR);
			}
		}
		BloquesHieloTemporal.clear();

		for (World w : getServer().getWorlds()) {
			for (Entity e : w.getEntities()) {
				if (AnvilsVisuales.contains(e.getUniqueId())
						|| EnderCristals.contains(e.getUniqueId())
						|| Cerdos.contains(e.getUniqueId())) {
					e.remove();
				}
			}
		}
		AnvilsVisuales.clear();
		EnderCristals.clear();
		Cerdos.clear();
	}

	@Override
	public void onEnable() {
		// Cargar Configuración, Vault y WorldGuard (softdepend)
		logger = this.getLogger();
		pdfFile = this.getDescription();
		expItemKey = new NamespacedKey(this, "wizard_exp");

		if (getServer().getPluginManager().getPlugin("Vault") != null) {
			u_VaultEco = new Util_VaultEco(main);
			u_VaultEco.setupEconomy();
		} else {
			this.logger.info("Vault not found - economy hook disabled.");
		}

		if (getServer().getPluginManager().getPlugin("WorldGuard") != null) {
			u_WG = new Util_WG(main);
		}

		cargarCFG(true);

		// Cargar Listeners
		PluginManager pm = getServer().getPluginManager();
		pm.registerEvents(new Listener_CambioHechizos(this), this);
		pm.registerEvents(new Listener_LanzarHechizos(this), this);
		pm.registerEvents(new Listener_EfectoEntidades(this), this);
		pm.registerEvents(new Listener_General(this), this);
		pm.registerEvents(new Listener_Drops(this), this);
		pm.registerEvents(new Listener_Pociones(this), this);
		pm.registerEvents(new Listener_EfectoTerreno(this), this);
		pm.registerEvents(new Listener_EXP(this), this);
		pm.registerEvents(new Listener_Chat(this), this);

		// Cargar Comandos
		if (getCommand("wiz") != null) {
			getCommand("wiz").setExecutor(co);
		}

		// Otros Métodos a Cargar
		temporizadorDeDatos();
		iniciarActualizadorActionBar();
		this.logger.info("<<[ " + pdfFile.getName() + " ]>>  [ Version ]=[ " + pdfFile.getVersion() + " ] [ 1.21.2 Port & Enhancements by BlazeLegend1981 ] [ Successfully Loaded! ]");
	}

//============================================= Actualizador HUD Action Bar para magos con libro en mano
	void iniciarActualizadorActionBar() {
		new BukkitRunnable() {
			@Override
			public void run() {
				for (Player p : getServer().getOnlinePlayers()) {
					if (!p.isOnline() || !p.isValid()) continue;
					if (p.getInventory().getItemInMainHand().getType() != Material.BOOK) continue;
					String sel = HechizoSeleccionado.get(p.getName());
					if (sel == null || sel.isEmpty()) continue;
					lch.enviarActionBar(p);
				}
			}
		}.runTaskTimer(this, 10L, 10L);
	}

//============================================= Cargar Configuración
	void cargarCFG(boolean inicio) {
		if (inicio) this.saveDefaultConfig();
		if (!inicio) this.reloadConfig();
		FC = this.getConfig();
		try {
			u_SelectorIdiomas.leerIdioma(pdfFile);
		} catch (IOException e) {
			e.printStackTrace();
		}
		u_VersionChecker.configVersionChecker();
		u_VersionChecker.langVersionChecker();

		cantidadDePociones();
		recargarCaminosDeMago();
		if (FC.getBoolean("Enable_WorldGuard_Hook_For_Spells")) {
			WhiteList_Regiones_Hechizos = FC.getStringList("Spell_Casting_Region_Whitelist");
		}
		if (FC.getBoolean("Anti_Farm_Utilities.Disable_Drops_in_WorldGuard_Regions.Enabled")) {
			BlackList_Regiones_Drops = FC.getStringList("Anti_Farm_Utilities.Disable_Drops_in_WorldGuard_Regions.Regions");
		}
	}

//============================================= Comprobar cuantas pociones hay en la config
	void cantidadDePociones() {
		int loop = 0;
		while (true) {
			loop++;
			String pocion = "Mana_Potions.Potion_" + loop;
			if (!getConfig().contains(pocion)) break;
		}
		pociones = loop; //pociones existentes +1, ya que el loop se guarda antes de cancelarlo
	}

//============================================= Guardar Datos de Jugadores Online
	void temporizadorDeDatos() {
		long ticks = getConfig().getLong("Save_Data") * 20L;
		getServer().getScheduler().scheduleSyncRepeatingTask(this, new Runnable() {
			public void run() {
				actualizarManaExp();
			}
		}, ticks, ticks);
	}

	void actualizarManaExp() {
		Collection<? extends Player> jugadoresOnline = getServer().getOnlinePlayers();
		if (jugadoresOnline.isEmpty()) return;

		for (Player jugador : jugadoresOnline) {
			String jn = jugador.getName();
			// Check Seguro (pasar maná a hashmap, cargar usuario...)
			if (!checkSeguro(jn)) continue;
			c_Jugador.modificarManá(ManaActual.get(jn));
			c_Jugador.modificarExp(ExpActual.get(jn));
			c_Jugador.GUARDAR_CONFIG();
		}
	}

//============================================= Recargar Lista de Caminos de Mago Disponibles
	void recargarCaminosDeMago() {
		if (!CaminosDeMago.isEmpty()) CaminosDeMago.clear();
		List<String> listaCaminos = FC.getStringList("Available_Wizard_Paths");
		Iterator<String> iterador = listaCaminos.iterator();
		while (iterador.hasNext()) {
			CaminosDeMago.add(iterador.next());
		}
	}

//============================================= Obtener Nombre del camino tal y como está en la config
	String obtenerCaminoCorrecto(String camino) {
		String caminoCorrecto = null;
		Iterator<String> iterador = CaminosDeMago.iterator();
		while (iterador.hasNext()) {
			caminoCorrecto = iterador.next();
			if (caminoCorrecto.equalsIgnoreCase(camino)) break;
		}
		return caminoCorrecto;
	}

//============================================= Check de Seguridad, si el jugador no existe en hashmap, leer sus datos de config, si no tiene datos de config, crearlo de nuevo.
	boolean checkSeguro(String jn) {
		c_Jugador.cambiarJugador(jn);
		if (!c_Jugador.jugadorExiste()) return false;
		if (ManaActual.containsKey(jn) && ExpActual.containsKey(jn)) return true;
		ManaActual.put(jn, c_Jugador.obtenerManaActual());
		ExpActual.put(jn, c_Jugador.obtenerExpActual());
		return true;
	}
}
