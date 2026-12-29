# Developer Console (Fabric, Minecraft 1.21.3 to 26.4)

A command console that drops down over the game and over any menu.

**Status:** not yet compiled against Minecraft or run in game. See "First launch checks".

## Build
Without installing tools: push this folder to a GitHub repository, open Actions > build, and download
`devconsole-26.3` (or your version). Locally, with JDK 25: `./gradlew build` builds 26.3,
`./gradlew build -Pmc=1.21.4` builds another, and `./build-all.sh` builds all of them into `dist/`.
Each version has its own jar. Put it in `mods/` with Fabric Loader and Fabric API.

Versions: 1.21.3 to 1.21.11 (each), 26.1 to 26.1.2 (one jar), 26.2, 26.3, 26.4 to 26.4.1 (one jar).

**Limit:** background blur does not work on 1.21.3, 1.21.4 or 1.21.5.

`blur` blurs only behind the console and `blurStrength` (1 to 20) sets how much. Lower
`backgroundOpacity` to see it. Over a menu that already blurs the world, the menu's own blur is kept.

## Use
| Key | Action |
|---|---|
| `` ` `` / `~` | Open (rebind under Options > Controls > Key Binds) |
| `` ` `` or Esc | Close |
| Shift + `` ` `` | Types `~` inside the console or a focused text box |
| Tab | Complete |
| Up / Down | Move through suggestions; on an empty line, history |
| Enter | Run |
| PageUp / PageDown | Scroll output |
| Ctrl+V / Ctrl+C | Paste / copy the line |

Commands work with or without `/`. Set `plainTextIsChat` to true to send text without `/` as chat.
The keys are physical positions, so on non-US layouts it is the key left of `1`.

## Customize
In the console, or in `config/devconsole.json` followed by `con reload`:

    con list
    con set prefix 1.7.1263: COD_WaW>
    con set prefixColor #FFFF55
    con set backgroundColor #000000
    con set backgroundOpacity 0.6
    con set borderColor #FF0000
    con set blur true

With [Mod Menu](https://modrinth.com/mod/modmenu) installed, the same options have a settings screen.
`borderWidth` accepts decimals such as 0.5.

`{version}` and `{player}` work in the prefix. Colors are `#RRGGBB` or `#AARRGGBB`.

## First launch checks
1. The game starts (a mixin error here means a game method differs from what was assumed).
2. Typing appears, in a world and on the title screen.
3. W, E and the mouse do nothing while the console is open.
4. Opening over a chest and closing leaves the chest open.
5. `con set blur true` works in a world and in the pause menu.
6. F1 (hidden HUD): the console still shows when opened in game.
