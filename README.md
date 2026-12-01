# Wizards — Paper / Spigot 1.21.2 (Java 21)

> **Porting moderno, motore particellare 1.21.2, HUD in Action Bar e nuovi incantesimi a cura di `BlazeLegend1981`**  
> *Plugin originale per Minecraft 1.6.4 di Jose Manuel Gassin Perez-Traverso.*

[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.2%2B-brightgreen.svg)](#requisiti)
[![Platform](https://img.shields.io/badge/Platform-Paper%20%2F%20Spigot-blue.svg)](#requisiti)
[![Java](https://img.shields.io/badge/Java-21-orange.svg)](#compilazione-da-sorgente)
[![Spells](https://img.shields.io/badge/Spells-43-purple.svg)](#elenco-completo-degli-incantesimi-43)

**Wizards** è un plugin RPG & Magic per Minecraft che permette ai giocatori di scegliere un percorso magico (*Wizard Path*), accumulare esperienza sconfiggendo mob, gestire il proprio mana tramite pozioni droppate dai nemici e lanciare **43 incantesimi diversi** usando un semplice libro come tomo magico.

---

## Caratteristiche principali

- **6 Percorsi da Mago configurabili**: `Fire_Wizard`, `Ice_Wizard`, `Storm_Wizard`, `Psychic_Wizard`, `White_Wizard` e `Admin_Wizard`.
- **43 Incantesimi suddivisi in 5 rami elementali**: 33 incantesimi classici restaurati e 10 nuovi incantesimi modernizzati per la 1.21.2.
- **Motore particellare moderno (`ParticleUtils`)**:
  - Scie continue sui proiettili (`FireBall`, `FireBlast`, `FrostBite`, `Bolt`, `LightChains`, `Meteor`, `IceJail`).
  - Raggi particellari dal mago al bersaglio (`EyesOfDoom`, `Hypothermia`, `SuperSoldier`, `GlacialLance`, `ChainLightning`).
  - Aure animate con anelli ed eliche indipendenti dal timer di danno (`FireAura`, `IceAura`, `StaticAura`, `StormChild`, `RegenerationAura`).
  - Onde d'urto espansive (`FusRoDah`, `Blizzard`, `HolyLight`, `AreaHealing`, `InfernoNova`, `FrostNova`, `Gravity`, `Sanctuary`, `Purify`).
  - Effetti speciali dedicati: incudine cadente su `PsychoWave`, cerchio di fiamme su `Meteor`, spirale convergente su `Void` e scioglimento automatico del ghiaccio di `IceWall` / `IceJail` (`Temporary_Ice_Seconds`).
- **HUD in Action Bar**: visualizzazione in tempo reale di `[Incantesimo Lv.X] | Mana: X/Y | Pronto / Cooldown (Ns)` tenendo il libro in mano.
- **Sistema EXP e Pozioni di Mana**: i mob rilasciano *Pozioni di Mana* e *Nether Star* di EXP assorbite automaticamente tramite `PersistentDataContainer`.
- **Integrazione WorldGuard 7 & Vault (opzionali)**: supporto a whitelist regionali, flag `PVP` / `INVINCIBILITY` e nessuna connessione di rete esterna all'avvio.
- **Multi-lingua**: supporto incluso per `english.lang`, `spanish.lang` e `german.lang`.

---

## Requisiti

- **Server**: Paper o Spigot **1.21.2+**
- **Java**: **Java 21**
- **Dipendenze opzionali (`softdepend`)**:
  - **WorldGuard 7 + WorldEdit** (per restrizioni regionali e protezione PvP/invincibilità degli incantesimi)
  - **Vault** (per integrazione economia opzionale)

---

## Installazione

1. Scarica o compila il file `Wizards-2.0-1.21.2.jar` dalla cartella `target/`.
2. Copia il `.jar` nella cartella `plugins/` del tuo server Paper/Spigot 1.21.2.
3. *(Opzionale)* Installa **WorldGuard**, **WorldEdit** e **Vault** se desideri usare le protezioni regionali o l'economia.
4. Avvia il server per generare `plugins/Wizards/config.yml` e i file `.lang`.

> **Nota di aggiornamento**: se aggiorni da una versione precedente, rigenera `config.yml` e i file `.lang` nella cartella `plugins/Wizards/` per includere le nuove voci degli incantesimi. Per profili `Admin_Wizard` già creati in precedenza, esegui `/wiz leave` (due volte) e `/wiz pick Admin_Wizard`.

---

## Come si gioca (Comandi e Controlli)

### Controlli in gioco
Prendi in **mano principale** un normale **Libro** (`Material.BOOK`):

| Azione | Effetto |
| :--- | :--- |
| **Click Destro** (aria o blocco) | Seleziona l'**incantesimo successivo** e aggiorna l'Action Bar |
| **Premi e rilascia `Shift`** | Seleziona l'**incantesimo precedente** e aggiorna l'Action Bar |
| **Click Sinistro** (aria o blocco) | **Lancia l'incantesimo** attualmente selezionato |
| **Click Destro** con *Mana Potion* | Beve la pozione e ripristina Mana (`+50` / `+100` / `+200`) |

### Comandi (`/wiz`)

| Comando | Permesso | Descrizione |
| :--- | :--- | :--- |
| `/wiz help` | `wizards.user` | Mostra l'elenco dei comandi disponibili |
| `/wiz list` | `wizards.user` | Elenca tutti i percorsi da mago configurati |
| `/wiz info [path]` | `wizards.user` | Mostra descrizione e incantesimi del tuo percorso (o di `[path]`) |
| `/wiz pick <path>` | `wizards.user` + `wizards.path.<path>` | Sceglie un percorso da mago (es. `/wiz pick Fire_Wizard`) |
| `/wiz mana` | `wizards.user` | Mostra il tuo mana attuale e massimo |
| `/wiz stats` | `wizards.user` | Mostra mana, esperienza, livello e EXP per il prossimo livello |
| `/wiz spell <nome>` | `wizards.user` | Mostra dettagli, costo mana e cooldown di un incantesimo *(case-sensitive)* |
| `/wiz leave` | `wizards.user` | Abbandona il percorso attuale resettando i progressi *(richiede doppia conferma)* |
| `/wiz regen` | `wizards.admin` | Ricarica al massimo il tuo mana |
| `/wiz reload` | `wizards.admin` | Ricarica `config.yml` e i file di lingua |

### Permessi principali

| Nodo Permesso | Default | Descrizione |
| :--- | :--- | :--- |
| `wizards.user` | `op` | Accesso ai comandi base del giocatore |
| `wizards.admin` | `op` | Accesso ai comandi amministrativi (`regen`, `reload`) |
| `wizards.path.<wizard_path>` | — | Permette di scegliere lo specifico percorso (in minuscolo, es. `wizards.path.fire_wizard`) |
| `wizards.mana.bypass` | — | Azzera il costo in mana di tutti gli incantesimi |
| `wizards.cooldown.bypass` | — | Azzera il cooldown di tutti gli incantesimi |

---

## Elenco completo degli incantesimi (43)

### Ramo Fuoco (`Fire_Wizard`)
- `FireBall`: lancia una sfera infuocata con scia di fuoco che incendia il bersaglio.
- `FireBlast`: sfera esplosiva ad impatto.
- `FlameDash` *(Nuovo)*: scatto in avanti con scia di fuoco che danneggia e incendia i nemici attraversati.
- `Destruction`: genera un'esplosione istantanea sul blocco mirato.
- `InfernoNova` *(Nuovo)*: onda d'urto infuocata ad area con danni, bruciatura e knockback.
- `FireAura`: aura animata che incendia periodicamente le entità vicine.
- `FireSnake`: striscia progressiva di fuoco che termina in un'esplosione.
- `EyesOfDoom`: raggio infuocato che applica una maledizione con esplosioni ripetute sul bersaglio.
- `Meteor`: evoca un meteorite dal cielo segnalato da un cerchio di fiamme sul punto d'impatto.

### Ramo Ghiaccio (`Ice_Wizard`)
- `FrostBite`: palla di neve magica con scia glaciale che rallenta e danneggia.
- `Hypothermia`: raggio gelido con danno nel tempo e rallentamento.
- `FrostNova` *(Nuovo)*: esplosione di particelle `SNOWFLAKE` che applica congelamento nativo (`freezeTicks`), danno e rallentamento ad area.
- `IceAura`: aura gelida che rallenta i nemici circostanti.
- `GlacialLance` *(Nuovo)*: raggio perforante istantaneo in linea retta che trafigge i nemici bloccandosi solo sui muri solidi.
- `IceJail`: imprigiona il bersaglio colpito in una gabbia di ghiaccio 3x3 temporanea.
- `IceWall`: erige un muro di ghiaccio 7x3 temporaneo sul punto mirato.
- `Blizzard`: tempesta di ghiaccio ad area con onda d'urto e forte rallentamento.

### Ramo Tuono (`Storm_Wizard`)
- `Bolt`: perla elettrica con danno periodico sul bersaglio.
- `Thunder`: evoca un fulmine sul blocco mirato.
- `TempestLeap` *(Nuovo)*: balzo in alto/avanti avvolto nel vento con immunità temporanea al danno da caduta.
- `ThunderBolt`: fulmine accompagnato da un'esplosione sul punto d'impatto.
- `ChainLightning` *(Nuovo)*: fulmine a catena che rimbalza su 2–4 nemici vicini collegandoli con `ELECTRIC_SPARK`.
- `StaticAura`: aura elettrica che danneggia periodicamente le entità vicine.
- `StormChild`: aura di tempesta che fa cadere fulmini sui nemici vicini.
- `LightningVeins`: teletrasporto al punto mirato con scarica di fulmini all'arrivo.

### Ramo Psichico (`Psychic_Wizard`)
- `Mobility`: conferisce Velocità, Salto potenziato e protezione da caduta.
- `Invisibility`: rende invisibile l'incantatore.
- `Blink` *(Nuovo)*: teletrasporto istantaneo verso il punto mirato con controllo anti-soffocamento nei muri.
- `NightVision`: conferisce Visione Notturna.
- `PsychoWave`: materializza un'incudine visiva sopra il bersaglio prima di colpirlo e respingerlo.
- `Telekinesis`: preleva un blocco preservando il `BlockData` e lo riposiziona altrove.
- `FusRoDah`: onda d'urto sonica ad area che scaglia lontano i nemici.
- `Gravity` *(Completato)*: applica Levitazione ai nemici circostanti e Caduta Lenta al mago.
- `Void`: genera un pulsar con spirale convergente che attira ed esplode ripetutamente.

### Ramo Bianco (`White_Wizard`)
- `SelfHeal`: cura istantaneamente una percentuale della vita massima del mago.
- `HolyLight`: fascio di luce ad area che acceca i nemici e incendia i non-morti.
- `Purify` *(Nuovo)*: rimuove effetti negativi, fuoco e congelamento dal mago e dagli alleati vicini.
- `SuperSoldier`: raggio dorato che potenzia un bersaglio con Forza, Resistenza e Resistenza al Fuoco.
- `Sanctuary` *(Nuovo)*: barriera protettiva visiva con `ABSORPTION` che respinge e incendia i non-morti vicini.
- `AreaHealing`: cura gli alleati nell'area mentre brucia i non-morti.
- `SwineFury`: evoca un maiale esplosivo che insegue il bersaglio più vicino.
- `RegenerationAura`: aura curativa che applica Rigenerazione nell'area.
- `LightChains`: proiettile luminoso che immobilizza, danneggia e incendia il bersaglio.

---

## Configurazione (`config.yml`)

Le impostazioni principali in [config.yml](src/main/resources/config.yml) includono:

- `Language`: lingua attiva (`english`, `spanish`, `german`).
- `Save_Data`: intervallo in secondi per il salvataggio periodico dei dati giocatore online.
- `Temporary_Ice_Seconds`: durata in secondi prima dello scioglimento dei blocchi di ghiaccio generati da `IceWall` e `IceJail` (`0` per ghiaccio permanente).
- `Enable_WorldGuard_Hook_For_Spells`, `Spell_Casting_Region_Whitelist`, `Spell_Casting_On_No_Region`: controllo regionale WorldGuard per gli incantesimi.
- `Anti_Farm_Utilities`: filtri anti-farm per spawner, cadute, fuoco e regioni blacklist per i drop.
- `Spells` e `Wizard_Paths`: personalizzazione completa di costi mana, cooldown, parametri specifici e livelli di sblocco per ogni percorso.

---

## Compilazione da sorgente

Assicurati di avere **Java 21** e **Apache Maven** installati:

```bash
mvn clean package
```

Il pacchetto compilato verrà generato in `target/Wizards-2.0-1.21.2.jar`.

---

## Crediti

- **Porting 1.21.2, Particle Engine, Action Bar HUD, WorldGuard 7 Integration & Nuovi Incantesimi**: **BlazeLegend1981**
- **Autore originale (Minecraft 1.6.4)**: Jose Manuel Gassin Perez-Traverso
