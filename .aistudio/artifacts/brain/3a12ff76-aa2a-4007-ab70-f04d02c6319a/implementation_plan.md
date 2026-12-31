# Emerald Vale — Character Overhaul Plan

Upgrade the hero, villagers, and monsters of Emerald Vale with expressive pixel-art poses, live armor and weapon visuals directly on the hero sprite, richer enemy combat animations with retro alert emotes, larger framed pixel portraits, and a persisted Stat Points and Passive Perks growth system.

---

### User Review & Critical Decisions

> [!IMPORTANT] All core preferences from your answers are locked in below. Review the plan and tap **Proceed** to start building.

- **Confirmed Decision 1 — Character Focus**: Expressive hero poses with live gear visuals, plus richer enemy animations and floating pixel alert emotes.
- **Confirmed Decision 2 — Live Equipment Appearance**: Equipped armor and shields visibly transform the hero sprite in real time (no separate cosmetic wardrobe needed), paired with live weapon swings matching the equipped blade.
- **Confirmed Decision 3 — Sprite & Portrait Fidelity**: Retain crisp 24×24 (and 48×48 boss) world sprites upgraded with dedicated action poses, and introduce large, high-detail framed pixel portraits for the hero and every NPC inside dialogue and character screens.
- **Confirmed Decision 4 — RPG Growth System**: Earn unspent Stat Points on every level-up to invest into four core attributes and unlock six passive combat perks, all saved permanently in local storage with full backward-compatible migration for existing saves.

---

### 1. Overview & Core Concept

- **What It Does**: Brings every character in Emerald Vale to life visually and mechanically. The hero shifts appearance as you upgrade from Traveler Tunic to Leather Mail and Forest Plate, holds distinct poses for slashing, blocking, casting, dashing, and recoil, and can grow stronger through player-chosen stat builds and passive perks. Enemies gain distinct idle, patrol, wind-up telegraph, lunge/attack, and hurt silhouettes, plus punchy pixel emote bubbles (`!`, `?`, `Zzz`, stun stars) that make combat and exploration instantly readable.
- **Target Audience / Persona**: Players of Emerald Vale who love classic 16-bit Zelda-style action RPGs and want deeper character identity, visual payoff for gear upgrades, and meaningful build choices.
- **Key Value**: Every level-up, weapon purchase, armor upgrade, and NPC conversation feels tangible and rewarding instead of invisible numeric changes.

---

### 2. User Experience & Visual Design

- **Key User Flows**:
  1. **Live Hero Gear & Action Feel**: Equip a new sword or armor piece in the Inventory — immediately upon closing the bag, the hero's tunic, shoulder guards, cape trim, back shield, and weapon silhouette update in the game world. Slashing shows a leaned forward attack pose, blocking raises a braced shield stance, casting lifts a glowing arcane palm, and dashing tilts into a low sprint silhouette.
  2. **Expressive Dialogue with Large Portraits**: Talk to the Elder, Blacksmith, Herbalist, Captain Tomas, or Little Pip — the dialogue box now displays a large, ornate wood-and-gold framed pixel portrait (`48×48` logical pixels scaled crisp with nearest-neighbor filtering) showing each character's personality, along with subtle animated idle blink/breath.
  3. **Enemy Readability & Pixel Emotes**: Approach a goblin, slime, bat, wisp, or skeleton — enemies pop a crisp pixel `!` alert emote when spotting you, display a coiled wind-up pose before lunging, show spinning stun stars after a Perfect Parry, and display `?` when losing track of you. Both bosses (Ancient Golem & Crystal Warden) gain distinct heavy breathing/levitation, slam wind-up, and glowing enraged visual phases under 50% HP.
  4. **Hero Growth & Passive Perks Sheet**: Tap the **Hero Level Crest** in the top-left HUD (which pulses softly with a golden `+N` dot whenever unspent Stat Points are ready). Inside the ornate Character Sheet modal, players inspect a **large live Hero Portrait** wearing their currently equipped armor, spend Stat Points on **Might**, **Guard**, **Vitality**, and **Spirit** (`48.dp` `+` steppers), and unlock **6 Passive Perks** as they reach attribute thresholds.

- **Visual Identity & Theme**:
  - *Aesthetic Direction*: Warm classic 16-bit fantasy RPG matching Emerald Vale's existing carved-wood, brass rivet, and parchment pixel UI (both English and Arabic RTL supported seamlessly).
  - *Color Palette & Mood*: Existing hue-shifted theme tokens (`HarvestGold`, `EmeraldCrest`, `CeruleanGem`, `CrimsonHeart`, `WarmWood`, `DarkWood`, `Parchment`, `SoftCream`, `PixelInk`) paired with distinct armor palettes:
    - **Traveler Tunic**: Classic emerald cloth with leather belt and wooden buckler.
    - **Leather Mail**: Warm chestnut studded vest, brass shoulder trim, and iron kite shield.
    - **Forest Plate**: Deep moss-steel cuirass, gilded pauldrons, emerald hero cape, and runic heater shield.
  - *Typography & Hierarchy*: Uses the app's existing retro pixel display/label hierarchy with crisp tabular numerals for stats, bonuses, and point counters (`+4 ATK`, `+12 HP`).
  - *Component Styling & Layout*: Ornate double-bordered wood-and-gold panels respecting `safeDrawing` insets and `48.dp` minimum touch targets on every `+` stat button, perk card, and close button. Optimized for landscape split-pane view: **Left pane** shows the large live-geared Hero Portrait, level bar, derived totals, and active perk count; **Right pane** switches cleanly between **Attributes** and **Perks** tabs.

- **Interactive Feedback & Motion**:
  - Golden pulse glow + badge on the top-left Hero Level Crest when unspent points exist.
  - Crisp particle burst, subtle floating text (`+MIGHT!`, `PERK UNLOCKED!`), and spring scale feedback when investing points or unlocking perks.
  - Pixelated emote pop-in with quick upward bounce over alerted/stunned enemies and friendly villagers (occasional floating music note / sparkle / heart).
  - Boss enraged transition triggers a pulsing crimson/violet aura and glowing visor shift below half HP.

---

### 3. Key Product Decisions & Trade-Offs

- **Decision 1 — Dynamic Layered Gear Rendering vs. Separate Hardcoded Sheet per Armor**
  - *Chosen Approach*: Compose the hero pixel sprite dynamically by swapping armor palette ramps and toggling layered details (pauldrons, cape, back shield tier) during build and caching per `(armorId, direction, pose, frame)`.
  - *Why*: Guarantees zero runtime lag inside the 240p software framebuffer while supporting every direction, walk frame, and action pose across all armor tiers effortlessly.
  - *Alternatives Considered*: Pre-drawing dozens of unrelated static sprites would balloon maintenance and risk inconsistent silhouettes.

- **Decision 2 — Retro Pixel Alert Emotes Drawn in the 240p World Buffer**
  - *Chosen Approach*: Render tiny crisp pixel speech bubbles (`!`, `?`, stun stars, happy note, angry vein) directly into the 240p virtual framebuffer right above characters.
  - *Why*: Stays 100% locked to the pixel grid with zero blurry scaling, matching classic SNES/GBA action RPGs.
  - *Alternatives Considered*: Compose overlay widgets would float awkwardly off the pixel grid and cost extra recompositions.

- **Decision 3 — Backwards-Compatible Local Persistence for RPG Progression**
  - *Chosen Approach*: Extend the local player progress database table from version 2 to version 3 with an explicit migration supplying safe defaults for existing players (plus retro-granting bonus Stat Points equal to `2 × (currentLevel - 1)` if upgrading an existing higher-level save so loyal players aren't shortchanged!).
  - *Why*: Preserves existing progress, gold, chests, and gear completely offline with zero data loss.

- **Decision 4 — 6 Impactful Passive Perks Tied to Attributes**
  - *Chosen Approach*: Unlock perks automatically or via one tap once players invest enough Stat Points in the matching attribute:
    1. **Swift Stride** (Might 2): +12% movement speed & shorter dash cooldown.
    2. **Whirlwind Edge** (Might 4): Faster Spin Attack charge & +25% spin damage.
    3. **Iron Counter** (Guard 2): Wider Perfect Parry window & stronger counter knockback.
    4. **Stalwart Wall** (Guard 4): Shield block reduces damage by 88% & grants brief armor poise.
    5. **Lifebloom** (Vitality 3): Sword hits occasionally restore HP and hearts heal +25% more.
    6. **Arcane Flow** (Spirit 3): Faster passive MP regen & -20% spell mana cost.
  - *Why*: Every single attribute feels genuinely exciting and transforms how the game plays, without overwhelming players with a sprawling 50-node tree.

---

### 4. Technical Architecture & Data Strategy

- **Architecture & Component Diagram**:
```text
┌────────────────────────────────────────────────────────────────┐
│                  Local Room Persistence (v3)                   │
│  statPoints, might, guard, vitality, spirit, unlockedPerkIds   │
└───────────────────────────────┬────────────────────────────────┘
                                │ (load / save on change)
┌───────────────────────────────▼────────────────────────────────┐
│                Shared State & Perk Calculator                  │
│  Derived ATK / DEF / MaxHP / MaxMP + Active Perk Modifiers     │
└──────────────┬────────────────────────────────┬────────────────┘
               │                                │
┌──────────────▼──────────────┐  ┌──────────────▼────────────────┐
│   Real-Time Game Engine     │  │     Pixel Sprite & Portrait   │
│ • Hero Pose State Machine   │  │            Atlases            │
│ • Enemy AI + Emote Triggers │  │ • Gear-Layered 24×24 Hero     │
│ • Boss Phase 2 Enrage       │  │ • Multi-Pose Enemies/Bosses   │
│ • Perk Combat Hooks         │  │ • 48×48 Framed NPC & Hero     │
└──────────────┬──────────────┘  │   Portraits + Emote Icons     │
               │                 └──────────────┬────────────────┘
               └────────────────┬───────────────┘
                                │
┌───────────────────────────────▼────────────────────────────────┐
│             240p Virtual Buffer & Compose UI                   │
│ • Crisp nearest-neighbor world with live gear, poses & emotes  │
│ • Dialogue Overlay with large framed speaking portrait         │
│ • Ornate Character Sheet Modal (Portrait, Stats & Perks tabs)  │
│ • Pulsing Hero Level Crest badge on Top-Left HUD               │
└────────────────────────────────────────────────────────────────┘
```

- **Data Model & State**:
  - **Attributes & Perks**: `statPoints`, `mightPoints`, `guardPoints`, `vitalityPoints`, `spiritPoints`, and `unlockedPerkIds` added to player progress (persisted locally via schema migration v2 → v3). Each level-up awards **+2 Stat Points**.
  - **Derived Combat Stats**: Calculated cleanly from level + equipped weapon/armor + invested attribute points:
    - Each **Might** = `+2 ATK`
    - Each **Guard** = `+1 DEF` and tighter chip reduction
    - Each **Vitality** = `+10 Max HP` (and heals +10 on invest)
    - Each **Spirit** = `+10 Max MP` and `+2 Spell Power`
  - **Hero Visual State**: Exposes current pose (`IDLE`, `WALK`, `ATTACK`, `SPIN`, `BLOCK`, `CAST`, `DASH`, `HURT`), facing direction, and equipped armor/weapon IDs to the renderer.
  - **Character Emote Events**: Lightweight timed pixel emotes attached to enemies and NPCs (`ALERT`, `CONFUSED`, `STUNNED`, `ANGRY`, `HAPPY`, `SPARKLE`).

- **Interactive Component & State Mapping**:
  - **Top-Left Hero Level Crest** → Opens the new **Character Sheet Modal**; displays a pulsing golden badge showing available `statPoints`.
  - **Character Sheet `+` Buttons** → Validate `statPoints > 0`, decrement points, increment chosen attribute, recalculate derived stats immediately, apply HP/MP top-up for Vitality/Spirit, play feedback chime, and persist to local database.
  - **Perks Tab Cards** → Show locked/ready/unlocked states clearly with exact milestone requirements (e.g., `Might 2`), bilingual EN/AR titles and descriptions, and one-tap activation when unlocked.
  - **Dialogue Overlay** → Maps the active speaker ID (`elder`, `smith`, `herbalist`, `guard`, `child`) to its matching large pixel portrait beside the dialogue text, keeping RTL/LTR alignment crisp in both English and Arabic.
  - **Combat Hooks** → Engine reads active perks directly when computing player speed, dash cooldown, spin charge rate, block mitigation, parry timing window, spell cost, passive MP regeneration, and vampiric HP recovery on hit.

- **Key Sequences & Scope Check**:
  - All new UI labels, attributes, perk names, descriptions, and feedback toasts will be provided in **both English and Arabic**.
  - Zero new external dependencies or network services; runs 100% offline with instant nearest-neighbor pixel rendering.
