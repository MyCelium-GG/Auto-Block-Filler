![AutoBlockRefiller](docs/img/page/title.png)

<p align="center">
  <a href="https://www.curseforge.com/minecraft/mc-mods/auto-block-refiller"><img src="https://img.shields.io/curseforge/dt/1726228?style=flat-square&logo=curseforge&logoColor=white&label=downloads&color=F16436" alt="CurseForge downloads"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/auto-block-refiller/files"><img src="https://img.shields.io/badge/Minecraft-26.1%20--%2026.4-62B47A?style=flat-square" alt="Minecraft 26.1 to 26.4"></a>
  <img src="https://img.shields.io/badge/loaders-Fabric%2C%20Forge%2C%20NeoForge-1E88E5?style=flat-square" alt="Fabric, Forge, NeoForge">
  <img src="https://img.shields.io/badge/side-server%20only-8E44AD?style=flat-square" alt="Server only">
  <img src="https://img.shields.io/badge/Java-25-E76F00?style=flat-square&logo=openjdk&logoColor=white" alt="Java 25">
  <a href="https://www.curseforge.com/minecraft/mc-mods/mycel"><img src="https://img.shields.io/badge/requires-Mycel-F16436?style=flat-square&logo=curseforge&logoColor=white" alt="Requires Mycel"></a>
  <a href="https://wiki.mycelium-gg.org/autoblockrefiller/"><img src="https://img.shields.io/badge/docs-wiki-0A7BBB?style=flat-square" alt="Docs on the wiki"></a>
  <a href="https://github.com/MyCelium-GG/Auto-Block-Filler/blob/main/LICENSE"><img src="https://img.shields.io/github/license/MyCelium-GG/Auto-Block-Filler?style=flat-square&color=F2C14E" alt="License"></a>
</p>

<p align="center">
  <a href="https://wiki.mycelium-gg.org/autoblockrefiller/"><img src="docs/img/page/b-wiki.png" alt="Wiki" height="45"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/mycel"><img src="docs/img/page/b-mycel.png" alt="Get Mycel" height="45"></a>
</p>

![The inventory before and after the refill: a stack moves from the main inventory to the hotbar](docs/img/page/refill-inventory.png)

![What it does](docs/img/page/h-what-it-does.png)

You're building a wall, the stack in your hand runs out, and you have to stop, open your inventory and drag over the next one. AutoBlockRefiller does that for you. The moment you place the last block, a fresh stack of the same block slides into the empty slot.

It works for both hands: the hotbar slot you're using and your offhand.

![The last oak plank is placed and a stack of 64 fills the empty hotbar slot](docs/img/page/refill-hotbar.png)

![More than blocks](docs/img/page/h-more-than-blocks.png)

Things you use up by right-clicking refill too: snowballs, eggs, ender pearls, firework rockets, bone meal and splash potions. Only exactly the same item counts, so a renamed or enchanted one is never used by mistake.

![Straight from your shulker boxes](docs/img/page/h-straight-from-your-shulker-boxes.png)

When your inventory has no loose stack left, the refill comes out of a shulker box you carry. Fill a box with stone bricks, keep it in your inventory and just keep building. Loose stacks are used first, and only one stack at a time leaves the box.

![You stay in control](docs/img/page/h-you-stay-in-control.png)

Armor and the items in your offhand are never taken as a refill. A note above your hotbar tells you when the last stack goes in, or when you've run out.

If you don't want it, `/autoblockrefiller toggle` turns it off just for you. In winter, every refill also gives a small puff of snowflakes and a sleigh bell, which can be turned off.

![Commands](docs/img/page/h-commands.png)

- `/autoblockrefiller` or `/abr`: shows every setting. Operators click a value to change it
- `/abr toggle`: turns refilling on or off just for you
- `/abr set shulkerBoxes false`: leaves shulker boxes alone (operators)
- `/abr set winter false`: no snowflakes and bells (operators)

![How to install](docs/img/page/h-how-to-install.png)

Put AutoBlockRefiller and Mycel, the small library all our mods use, into your mods folder. On Fabric you also need Fabric API. On a server, only the server needs it. In singleplayer, put it into your own game.

- **Minecraft**: 26.1 to 26.4
- **Loaders**: Fabric, Forge and NeoForge
- **Java**: 25
- **Languages**: English, German, Spanish, French, Dutch, Brazilian Portuguese, Russian, Polish, Italian, Japanese, Simplified Chinese

![Settings](docs/img/page/h-settings.png)

The settings are in `config/autoblockrefiller.json`. You can also change them in game: from the mod list, on Fabric with Mod Menu, or with `/mycel set autoblockrefiller`.

| Key | Default | What it does |
| --- | --- | --- |
| `enabled` | `true` | Master switch. Set it to `false` and the mod does nothing at all until you flip it back. |
| `searchHotbar` | `false` | Allow refills from the other hotbar slots. The main inventory is always searched either way. Turn this on if you keep backup stacks in your hotbar and want them used. |
| `refillItems` | `true` | Also refill items used up by right-clicking: snowballs, eggs, ender pearls, firework rockets, bone meal and the like. They must match exactly. Off means blocks only. |
| `shulkerBoxes` | `true` | When no loose stack is left, take the refill out of a shulker box you carry in your inventory or hotbar. Loose stacks always go first. |
| `refillSound` | `true` | A quiet pickup sound on each refill, heard only by that player. |
| `runningLowWarning` | `true` | A note above the hotbar when the last stack goes in, and when nothing is left to refill with. |
| `playerToggle` | `true` | Lets every player turn refilling off for themselves with `/autoblockrefiller toggle`. |
| `winter` | `true` | The winter update: snowflakes and a sleigh-bell chime on refills, and snowballs always refill. |

![Anonymous stats](docs/img/page/h-anonymous-stats.png)

AutoBlockRefiller can send anonymous stats and errors in its own code. In your own game a screen asks you first, and nothing is sent before you agree. On servers it is on unless the owner sets `shareStats` and `shareErrors` to `false` in `config/mycel.json`. Nothing is sent on the very first start. [What is sent](https://wiki.mycelium-gg.org/privacy#stats-autoblockrefiller)

Every detail is on the wiki.

<p align="center">
  <a href="https://wiki.mycelium-gg.org/autoblockrefiller/"><img src="docs/img/page/b-wiki.png" alt="Wiki" height="45"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/mycel"><img src="docs/img/page/b-mycel.png" alt="Get Mycel" height="45"></a>
</p>

![More from MyCelium](docs/img/page/h-more-from-mycelium.png)

<p align="center">
  <a href="https://www.curseforge.com/minecraft/mc-mods/bedrock-placing"><img src="docs/img/page/b-bedrockplacing.png" alt="BedrockPlacing" height="45"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/instant-xp-pickup"><img src="docs/img/page/b-instantxp.png" alt="InstantXP" height="45"></a>
  <a href="https://www.curseforge.com/minecraft/mc-mods/item-highlighter-mod"><img src="docs/img/page/b-itemhighlighter.png" alt="ItemHighlighter" height="45"></a>
</p>
