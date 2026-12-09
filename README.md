# reJello

SigmaJello ported to **Minecraft 26.3** on **Fabric**, combining the original 1.8 MCP client with the
**Sigma Reborn 1.18** module set.

The port targets the unobfuscated 26.3 Mojang names, Fabric Loader 0.20.1 and Fabric API 0.167.0+26.3.
The buildable mod is in `JelloFabric/`. The original 1.8 source is the public
[EnderDrago0/SigmaJello](https://github.com/EnderDrago0/SigmaJello) repository; the Reborn 1.18 jar is
decompiled with Vineflower and its module list is what the 72 registered modules below come from.

## Build

```sh
cd JelloFabric
./gradlew build
```

The jar is written to `JelloFabric/build/libs/`. Requires Java 25 or newer.

## Run (development)

```sh
cd JelloFabric
./gradlew runClient
```

## Modules (241)

**Movement** AirWalk, BlockFly, BunnyHop, ClickTP, Eagle, FastSneak, Fly, HighJump, InvMove, JelloBot,
LongJump, NoSlow, Phase, Speed, Sprint, Step

**Player** AntiAtlas, AntiCheat, AntiVoid, AutoRegister, AutoTool, Blink, Derp, Disabler, FastUse, NoFall,
ServerCrasher, Sigmeme

**Combat** AimAssist, AntiBot, AntiKnockback, AutoClicker, Criticals, HvHAura, InfiniteAura, KillAura,
Reach, Regen, TargetStrafe

**Item** AutoArmor, AutoPot, ChestStealer, InvCleaner, InvManager

**Render** ActiveMods, Animations, Camera No Clip, Chams, ClickGUI, Compass, ESP, Freecam, FullBright,
ItemPhysics, KeyStrokes, MiniMap, NameProtect, NoHurtCam, Notifications, TabGUI, TargetHUD, Tracers,
WorldTime, Test

**World** FastPlace, Nuker, Timer

**Misc** AntiCrash, AutoPlay, NoRotateSet, ResetVL, RiderGod, idk

The ClickGUI, HUD (logo, TabGUI, KeyStrokes, mini map, compass, active-module list, notifications),
TTF fonts, dot commands, mode/boolean/number settings and the offline alt manager are included.

The registry also contains 139 modules imported from
[Meteor Client](https://github.com/MeteorDevelopment/meteor-client) (MIT) and 30 exclusive hacks from
[Wurst7](https://github.com/Wurst-Imperium/Wurst7) (GPL-3.0), both targeting the same 26.3 APIs. Meteor
modules that duplicate an existing module are not listed twice: the existing module gets a `Source`
setting with `Sigma` and `Meteor` modes that select genuinely different behaviour (target selection,
packet handling, timers, ranges, ...). Wurst hacks live in the `wurst` package and are registered by
`WurstModules.registerAll()`.

## Commands

| Command | Description |
|---|---|
| `.help` | list commands |
| `.bind <module> <key>` | bind a module (e.g. `.bind KillAura R`) |
| `.unbind <module>` | clear a module's key |
| `.toggle <module>` | toggle a module |
| `.modules [category]` | list modules |
| `.enabled` | list enabled modules |
| `.settings <module>` | show a module's settings |
| `.set <module> <setting> <value>` | change a setting (e.g. `.set KillAura Rotation Mode Lock`) |
| `.gui` | open the ClickGUI |
| `.config save\|load` | save or load the module config |
| `.alt add\|list\|login\|remove` | manage offline profiles |

`Menu` is hidden from the category panels and also opens the ClickGUI with **right shift**.

## Porting notes

- Settings: `BooleanValue`, `NumberValue` and the Reborn `ModeValue` (cycle dropdown) are supported and
  persisted in `Jello/Modules.txt` / `Jello/Settings.txt`.
- The ClickGUI/HUD follow the original **SigmaJello** UI, not the Sigma 5.0 dark theme: the shipped
  `jellopanel.png` is drawn as a nine-patch (soft shadow, grey `#99989A` title bar, white body), module rows
  are flat 15 px strips with the SigmaJello blue `#2AA5FF`, text is black on white and white on blue, and
  the settings popup is the same panel scaled to the value list. TabGUI is the opaque black strip with white
  labels, and the minimap and keystrokes sit underneath it like the 1.8 client. The world stays crisp
  behind the menu: no blur or dim overlay. Panels remain on a fixed virtual canvas in a 4+3 grid so all
  seven categories stay on screen.
- Modules that depend on 1.8/1.18 packet exploits or server-specific anti-cheat behaviour (Disabler,
  ServerCrasher, AutoPlay, JelloBot, Timer, Freecam, Chams, ItemPhysics, Animations) are registered with
  their settings and categories but are intentionally not given a destructive implementation.
- Account switching uses offline profiles (Mojang password login was retired in 2022); Microsoft accounts
  are handled by the launcher.
- The original music player depended on a third-party API key and convertmp3.io, both gone, so it is not ported.
