# 🏙️ CIVITAS RP

> Een casual Dutch roleplay plugin voor Minecraft (Paper 1.21.4+)  
> Ontwikkeld door **PhoenixDev**

---

## 📸 Screenshots

### 🎮 Scoreboard
> *Voeg hier een screenshot toe van het scoreboard in-game*  
<!-- ![Scoreboard](docs/screenshots/scoreboard.png) -->

### 📋 Rol kiezen (`/rol`)
> *Voeg hier een screenshot toe van het rol-selectiemenu*  
<!-- ![Rol Menu](docs/screenshots/rol_menu.png) -->

### 👮 Politie Menu (`/politie`)
> *Voeg hier een screenshot toe van het politie GUI-menu*  
<!-- ![Politie Menu](docs/screenshots/politie_menu.png) -->

### 🚑 EMS Menu (`/ems`)
> *Voeg hier een screenshot toe van het EMS GUI-menu*  
<!-- ![EMS Menu](docs/screenshots/ems_menu.png) -->

### 📱 Telefoon (`/telefoon item`)
> *Voeg hier een screenshot toe van de telefoon GUI*  
<!-- ![Telefoon](docs/screenshots/telefoon.png) -->

### 🪪 ID-kaart
> *Voeg hier een screenshot toe van de ID-kaart GUI*  
<!-- ![ID Kaart](docs/screenshots/id_kaart.png) -->

### 💬 Chat systeem
> *Voeg hier een screenshot toe van de aangepaste chat*  
<!-- ![Chat](docs/screenshots/chat.png) -->

### ⚰️ Down systeem (EMS vereist)
> *Voeg hier een screenshot toe van een neergevallen speler*  
<!-- ![Down Systeem](docs/screenshots/down.png) -->

---

## ✨ Features

| Feature | Beschrijving |
|---|---|
| 🎭 **Rollen** | Burger, Politie, Ambulance, Gemeente |
| 📋 **GUI Menus** | Alles via klikbare menus, geen lange commands |
| ⚰️ **Down Systeem** | Spelers moeten op EMS wachten om te reanimeren |
| 💸 **Boetes** | Politie kan boetes uitschrijven via menu |
| 🚨 **Meldingen** | Noodoproepen via `/nood` of de telefoon |
| 📱 **Telefoon** | Custom item met noodoproep & locatie delen |
| 🪪 **ID-kaart** | Custom item met persoonlijke RP-informatie |
| 👮 **Handboeien** | Spelers vastzetten via linker muisknop |
| 💊 **Medkit** | EMS geneest spelers of reaniméert ze |
| 📢 **Megafoon** | Gemeente stuurt server-brede aankondigingen |
| 💬 **Custom Chat** | Rol-gekleurde chat met status-emoji's |
| 🏆 **Reputatie** | Systeem van -100 tot +100 |
| 🔒 **Anti-push** | Spelers kunnen elkaar niet duwen |
| 💾 **SQLite Database** | Lichtgewicht opslag voor spelers, boetes & meldingen |

---

## 🎭 Rollen

### 🧍 Burger
Standaardrol voor alle spelers. Kan noodmeldingen sturen, ID-kaart en telefoon gebruiken.

### 👮 Politie
- Politiebadge tonen aan omgeving
- Spelers vastzetten met handboeien (linker muisknop)
- Boetes uitschrijven via `/politie` menu
- Meldingen claimen en ernaar teleporteren
- Omroepberichten sturen

### 🚑 Ambulance
- Spelers genezen of reanimeren met medkit
- Moet naast het lichaam staan (≤5 blokken) om te reanimeren
- Ontvangt automatisch meldingen van neergevallen spelers

### 🏛️ Gemeente
- Server-brede aankondigingen via megafoon
- Toegang tot het beheer-menu (`/gemeente`)
- Events starten en configureren

---

## 📦 Installatie

1. Download de laatste versie van de plugin (`.jar`)
2. Plaats het bestand in de `/plugins` map van je server
3. Start of herstart de server
4. Wijs permissions toe via je permissions-plugin (bijv. LuckPerms)

### Vereisten
- **Server:** Paper 1.21.4+
- **Java:** 21+

---

## 🔑 Permissions

| Permission | Beschrijving | Standaard |
|---|---|---|
| `civitasrp.politie` | Toegang tot politie commando's | `false` |
| `civitasrp.ems` | Toegang tot EMS commando's | `false` |
| `civitasrp.gemeente` | Toegang tot gemeente commando's | `false` |
| `civitasrp.admin` | Toegang tot admin commando's | `op` |

---

## 💻 Commands

### Alle spelers
| Command | Beschrijving |
|---|---|
| `/help` | Toon beschikbare commando's & plugin info |
| `/rol` | Kies je RP-rol |
| `/status` | Bekijk je huidige status, rol en reputatie |
| `/nood <bericht>` | Stuur een noodmelding naar politie & EMS |

### Politie (`civitasrp.politie`)
| Command | Beschrijving |
|---|---|
| `/politie` | Open het politie GUI-menu |

### Ambulance (`civitasrp.ems`)
| Command | Beschrijving |
|---|---|
| `/ems` | Open het EMS GUI-menu |

### Gemeente (`civitasrp.gemeente`)
| Command | Beschrijving |
|---|---|
| `/gemeente` | Open het gemeente GUI-menu |

### Admin (`civitasrp.admin`)
| Command | Beschrijving |
|---|---|
| `/civitas` | Open het admin beheer-menu |

---

## 🎒 Custom Items

| Item | Materiaal | Rol | Gebruik |
|---|---|---|---|
| 📱 Telefoon | Klok | Allen | Noodoproep, status, locatie delen |
| 🪪 ID-kaart | Papier | Allen | Persoonlijke RP-informatie tonen |
| 👮 Politiebadge | Goudklompje | Politie | Badge tonen aan omgeving (10 blokken) |
| ⛓ Handboeien | Ketting | Politie | Speler vastzetten / vrijlaten |
| 💊 Medkit | Rode kleurstof | Ambulance | Speler genezen of reanimeren |
| 📢 Megafoon | Bel | Gemeente | Server-brede aankondiging sturen |

---

## ⚰️ Down Systeem

Wanneer een speler sterft:
1. Drops worden gewist, geen ervaringsverlies
2. Speler verschijnt op de doedplek in **Adventure Mode** (zichtbaar lichaam)
3. Speler kan **niet bewegen** en krijgt een actionbar-melding
4. Politie, EMS en Gemeente ontvangen een **noodmelding**
5. Een EMS-medewerker moet **naast het lichaam staan** (≤5 blokken) en de **medkit** gebruiken om te reanimeren
6. Na reanimatie: speler keert terug naar Survival Mode met vol leven

---

## 💬 Chat Formaat

```
[👮 Politie] SpelerNaam » Hallo daar!
[🧍 Burger] SpelerNaam » Ik heb hulp nodig
[DOWN] [🧍 Burger] SpelerNaam » Help me...
```

Kleuren per rol:
- 🧍 **Burger** → Grijs
- 👮 **Politie** → Blauw
- 🚑 **Ambulance** → Rood
- 🏛️ **Gemeente** → Goud

Status-emoji's:
- 🙂 Normaal → geen prefix
- 😐 Verdacht → emoji-prefix in chat
- 😡 Gezocht → naam wordt **rood**

---

## 🗄️ Database

SQLite database met 3 tabellen:

**`players`** — Spelerdata (uuid, naam, rol, reputatie, status)  
**`fines`** — Boetes (id, speler, bedrag, reden, betaald)  
**`calls`** — Meldingen (id, speler, bericht, geclaimd door, actief)

---

## 👨‍💻 Over de ontwikkelaar

**CIVITAS RP** is ontwikkeld door **PhoenixDev**.

---

*Typ `/help` in-game voor een overzicht van alle commando's.*
