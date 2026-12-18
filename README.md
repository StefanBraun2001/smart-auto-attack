# Smart Auto Attack

Client-side Fabric mod. Auto-attacks whatever's under your crosshair, with
conditions on top so it doesn't overflow farms, break your sword, or hit
things you didn't mean to.

Current build: **0.5.10** (beta, SemVer from now on), **MC 26.4 and 26.4.1 only** (26.3 and
26.2 support were dropped once newer versions released; 1.20.4 support was
dropped earlier, as of A0.4). Older 26.3 and 26.2 builds remain available on
the [Releases](../../releases) page for anyone still on those versions. Grab a
built jar from the [Releases](../../releases) page, or build from source
with `./gradlew build` inside `26.4/`. See [docs/GUIDE.md](docs/GUIDE.md)
for a full walkthrough of every setting.

**This mod is made for mob farms, not PVP.** Its purpose is to make AFK
sessions at mob farms easier and safer. By default it doesn't target
players. You can turn that protection off, **at your own risk - on
multiplayer servers this can get you banned** (see "Player targeting"
below).

**GitHub-only, not on Modrinth.** A subsequent, silent change to
Modrinth's rules disqualifies this mod from that platform, so GitHub
Releases is the only distribution channel going forward.

## Install

Needs Fabric Loader + **Fabric API**. **Cloth Config API** (in-game config
screen) and **Mod Menu** are optional: without Cloth Config the mod still
runs, and you can edit `config/smartautoattack.json` with the standalone
[config editor](tools/config-editor.html).

## Features

- Toggle keybind (default **J**), Cloth Config screen (optional) + Mod Menu entry, or the standalone
  [HTML config editor](tools/config-editor.html) when Cloth Config isn't installed.
- Attack cadence: vanilla-cooldown-timed (default), fixed interval, or
  random interval, with an "always fully charge" safeguard against weak/
  discharged hits.
- Spear support: correctly triggers the spear's piercing thrust (vanilla
  uses a different attack path for it than every other weapon) and always
  waits for a full attack-cooldown charge first, since an uncharged spear
  stab does nothing at all rather than just landing a weaker hit.
- Night-only mode, timed to the Creaking Heart's actual awake window
  (world time 12600-23400, not the generic 13000-23000 night range), with
  Nether/End and duration-freeze options, plus a feedback message whenever
  it pauses/resumes so a forgotten toggle doesn't look like a bug.
- **Adjust to Creakings**: while your crosshair is on a Creaking, temporarily
  switches to the ideal Creaking setup (100-tick interval, night only,
  ignoring Nether/End day-night) without touching your saved settings, then
  reverts the moment it isn't. Announces both transitions.
- **Throttle**: alternates attacking for a configured duration, then pausing
  for another, with an option to freeze the max-duration timer during the
  pause. Takes priority over Night only (which hides itself in the config
  screen while Throttle is on), and is itself ignored while Adjust to
  Creakings is actively overriding for a detected Creaking.
- Stop conditions: max hits, max duration, min durability (absolute/%),
  hunger safety stop, health safety stop.
- Health safety stop can either hard-disable (default) or, with **Eat food
  to regenerate health** on, pause everything (including all timers),
  force-feed until hunger is full, and wait for health to climb 2 hearts
  above the threshold before resuming - only giving up after 45 seconds.
  Both hunger and health safety can also be set to ignore themselves
  entirely while you have Regeneration (e.g. near a beacon); a **Paranoia
  switch** overrides that specifically for the eat-to-recover path, so
  hunger never goes untended even while regenerating.
- "Use more tools": rotates to another hotbar weapon when the current one's
  durability guard trips - by keyword (default `sword`), by weapon
  category (any material), or requiring an exact item match.
- Entity blacklist/whitelist, with an optional one-click exclusion for every
  boat/minecart variant under blacklist mode, and player protection that is
  on by default (see below).
- **Protect villagers and iron golems** (on by default): see
  [Villager and iron golem protection](#villager-and-iron-golem-protection).
- **Skip invisible entities** (on by default): never attacks or swings at
  anything invisible under your crosshair, in blind-swing mode too.
- Auto-eat with a configurable hunger threshold, either from one fixed
  slot or the first eligible food anywhere in the hotbar, and a choice of
  how much to eat per trigger: one bite, as much as won't waste nutrition
  past a full bar, or straight to full regardless of waste.
- **Presets**: named bundles of duration/durability/tool-rotation/cadence/
  night-only/auto-eat settings, managed from their own config tab
  (apply/save/delete by name, applied on the screen's Save & Done). Ships
  with `Regular_TP_AEHP`, `Regular_MT_TP_AEHP`, `Creaking_FT_TP_AEHP`, and
  `Creaking_MT_FT_TP_AEHP` - see [docs/GUIDE.md](docs/GUIDE.md#presets)
  for what each one sets.
- Auto-resumes after a reconnect handled by the separate
  [Smart Auto Reconnect](https://github.com/StefanBraun2001/smart-auto-reconnect)
  mod; optional "resume after manual reconnect" toggle for reconnects you
  initiate yourself.
- Auto-stop sound feedback, defaulting to a bundled custom twin-bell ring
  (any other sound event ID works too).
- Durability warning (main-hand/offhand + armor) has moved to
  [Smart Auto Mine](https://github.com/StefanBraun2001/smart-auto-mine) -
  it's no longer part of this mod, to avoid duplicating the same
  always-on watchdog across both.

Full feature/config documentation lives in [docs/GUIDE.md](docs/GUIDE.md).

## Player targeting

The primary intent of this mod is mob farming, not PVP. **Prevent player
targeting** (Targeting tab, on by default) stops the mod from attacking a
player under your crosshair, and from swinging at one at all. It applies in
blind-swing mode too, and the blacklist/whitelist can't override it.

You can turn it off. Players are then treated like any other entity: with
the default blacklist mode and an empty list, they **will** be attacked
unless you add `minecraft:player` to the list.

**Turning this protection off is at your own risk.** On multiplayer servers,
automated combat against other players is very likely to break the rules
and be flagged by anti-cheat, and **can lead to a ban**. Only do it on
servers you own or where you have explicit permission.

The protection checks what is under your crosshair. A spear thrust can also
hit other entities along its line, so even with the protection on, don't
rely on it to spare a player standing behind your target.

The older separate `_AP` ("attacks players") builds are no longer
maintained. Their past releases remain on the
[Releases](../../releases) page.

## Villager and iron golem protection

**Protect villagers and iron golems** (Targeting tab, on by default) stops
the mod from attacking or swinging at a villager, wandering trader or iron
golem under your crosshair. It applies in blind-swing mode too, and the
blacklist/whitelist can't override it. Turn it off to attack any of them.
Zombie villagers aren't covered.

**It is not a complete safeguard.** It only checks what is under your
crosshair: a sword's sweep attack can still damage a protected mob close to
your target, and a spear thrust can hit one along its line.

## Building from source

```
cd 26.4
./gradlew build
```

Built jar lands in `26.4/build/libs/`. Needs JDK 25.

## Credits

Feature set inspired by Toro Bolin's Auto Attack mod - this is an
independent reimplementation (no shared code), built from scratch with
extra safety/scheduling features layered on top.

## AI disclosure

This mod's code was generated by Claude (Sonnet 5, medium reasoning
effort), based on feature requests and iterative in-game testing feedback
from the repository owner.

## License

MIT - see [LICENSE](LICENSE).
