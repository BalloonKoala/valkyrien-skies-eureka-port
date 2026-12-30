<div align="center">

# ⚓ Valkyrien Skies + Eureka · Unofficial Port

### Build a ship. Make it fly. Bring your friends.

Valkyrien Skies 2 and Eureka Ships, combined into **one Fabric mod for Minecraft 26.4.1 and 26.3**,<br>
with cannons that aim anywhere, wireless buttons, a 3D wiring screen, a preview before you assemble<br>
and a lot of fixes on top.

[![Download](https://img.shields.io/badge/Download-Minecraft_26.4.1_%7C_26.3-2ea44f?style=for-the-badge&logo=github)](https://github.com/BalloonKoala/valkyrien-skies-eureka-port/releases/latest)
[![Discord](https://img.shields.io/badge/Discord-Join_us-5865F2?style=for-the-badge&logo=discord&logoColor=white)](https://discord.gg/nbZ9nH3aBb)

![Minecraft 26.4.1 and 26.3](https://img.shields.io/badge/Minecraft-26.4.1_%7C_26.3-62B47A)
![Fabric](https://img.shields.io/badge/Loader-Fabric-DBD0B4)
![Java 25](https://img.shields.io/badge/Java-25-E76F00)
![License](https://img.shields.io/badge/License-LGPL--3.0-blue)
![Downloads](https://img.shields.io/github/downloads/BalloonKoala/valkyrien-skies-eureka-port/total?color=orange)

<img src="docs/images/airship-cannon-village.png" alt="A player sitting on a cushion on a small airship while its cannons fire on a village" width="100%">

</div>

> [!IMPORTANT]
> This is an **unofficial** port. It isn't made or supported by the Valkyrien Skies team, so please don't send them bug reports for it.
> Got a problem, a suggestion, or just want to chat? **[Join the Discord!](https://discord.gg/nbZ9nH3aBb)**

## 📥 Download and install

Every release has two files under *Assets*. Pick the one for your Minecraft version:

| Minecraft | File to download | Fabric API |
|---|---|---|
| **26.4.1** | the `.jar` ending in `mc26.4.1.jar` | `0.170.1+26.4.1` |
| **26.3** | the `.jar` ending in `mc26.3.jar` | `0.165.0+26.3` |

1. Install the latest **[Fabric Loader](https://fabricmc.net/use/installer/)** for your Minecraft version.
2. Download **[Fabric API](https://modrinth.com/mod/fabric-api)** for it, see the table.
3. Download the mod from **[Releases](https://github.com/BalloonKoala/valkyrien-skies-eureka-port/releases/latest)**.
4. Put both jars in your `mods` folder and start the game with **Java 25**.

Both files have the same features.

> [!NOTE]
> **The server and every player need it.**
> Fabric Language Kotlin and Forge Config API Port are already inside the jar, so you don't need to install them.
> **Don't** install the original Valkyrien Skies or Eureka next to this. It's all in this one jar.

## ⚓ Everything from Eureka is here

- Build a ship out of almost any blocks, then bring it to life with a **Ship Helm**
- **Balloons** lift it, **engines** burn fuel to drive it, and **anchors** hold it still
- **Floaters** and **ballast** help you balance it
- Real physics: ships tilt, turn, drift and crash
- Walk around on your ship while it moves

## ✨ What's new

### 🛳️ Rock-solid ships
Nothing on deck glitches anymore. Tested on a 36 m/s ship with 120 ms of ping:

- Fixed a crash that hit many Windows players as soon as a ship came into view (*Vertex buffer at slot 1 has been closed*)
- Players in survival are no longer pulled back while walking on a moving ship

- Players, mobs and items stay exactly where they're standing, even while the ship turns
- Mobs stop hopping and stop getting pulled across the deck
- Cows stay in their pens
- Mobs with no AI ride the ship instead of being left behind in the air
- Players with lag no longer shove things around from a spot they aren't really standing in

### ⚡ Lighter on the server
In a world with 21 ships and about 200 mobs and other entities, compared with update 8 on the same computer:

| | Update 8 | Now |
|---|---|---|
| Server work per tick | about 12.6 ms | about 8.3 ms |
| Memory the server goes through | about 187 MB/s | about 85 MB/s |

- Mobs can find their way to a spot on a ship's deck. Before, they never found a path there
- Everyone on a huge ship gets the positions of everyone else on it, also from one end to the other
- Getting off the helm of a fast ship puts you on the deck right by the seat, not a few blocks away or overboard

### ☸️ A proper captain's wheel
You stand on the deck with both hands on the wheel, not floating above it, and your mouse is no longer reversed while steering. Crouch and right click opens the helm even with something in your hands. Let go of left or right and the ship stops turning.

### 🎚️ Throttle
Ships have a throttle, shown above your XP bar while you drive (**Throttle: 45%**):

- Hold <kbd>W</kbd> and it goes up, about 50% a second
- Let go and it stays where it is. Step off the helm and the ship keeps going at that throttle
- Hold <kbd>S</kbd> and it comes down to 0%, waits there a moment, then goes into reverse

The throttle took the place of cruise control.

<img src="docs/images/throttle.jpg" alt="A player at the helm of an airship, with Throttle: 75% shown above the XP bar" width="100%">

### 🧭 Turning takes engines
A ship with no engine running doesn't turn at all. Every running engine turns it a bit faster, and a heavier ship gets less out of each engine, up to 90° a second:

| Ship | Engines | Turning |
|---|---|---|
| Tiny, 3×3 | 1 | about 15° a second |
| Tiny, 3×3 | 10 | about 65° a second |
| Medium, 7×40 | 10 | about 22° a second |
| Medium, 7×40 | 40 | about 55° a second |
| Huge, 15×300 | 150 | about 8° a second |

Long ships turn slower, so their far end never swings round faster than 30 blocks a second. Ships lean into a turn just a little, and no longer rock about.

### 🛋️ Cushions on ships
Cushions work properly on ships now. Sit on them, break them, and use them as seats anywhere on deck.

**Driver's seat:** put a cushion on the spot in front of a helm and sit down. You're driving, in a real sitting pose.

### 💥 Cannons
A new block: an iron barrel on a wooden carriage with wheels, sitting on a swivel, so it can point **any direction**.

1. Place it. The barrel points the way you're facing.
2. **Aim it:** sneak and left click it (with anything in your hand, it won't break), or sneak and right click it with an empty hand, then look where it should fire. The barrel follows your view, straight up and straight down included. Let go of sneak to keep it there.
3. Open it and load **cannonballs**. It has 9 slots like a dispenser, and it only fires cannonballs.
4. Fire it with a redstone pulse, or with a key from your seat (see the Wiring screen below). It fires the first cannonball in it out of the barrel.

There are three sizes, and each one has twice the explosion power of the one before:

| Cannonball | Explosion power | Blocks it blew out of a planks wall |
|---|---|---|
| Small | 3 | 6 |
| Medium | 6 | 21 |
| Large | 12 | 110 |

TNT has a power of 4, for comparison. Server owners can change all three in `vs_eureka.toml`. The recipes are [below](#recipes).

A cannonball explodes when it hits something, and it can blow holes in ships. It fires exactly where the barrel points, even while your ship is moving and turning. Each cannon only fires from a signal touching it, so cannons side by side or stacked stay separate.

### 📡 Wireless Buttons
A button you never touch, in all 12 wood types: oak, spruce, birch, jungle, acacia, dark oak, mangrove, cherry, pale oak, bamboo, crimson and warped. The top is that wood, with a small red rim that glows when it fires.

You can't press it by hand and arrows don't press it. It only fires from a key you set, and it sends a 2 tick redstone pulse. It works with anything redstone can do: cannons, doors, lights, bells, traps, you name it.

### 🔓 Detacher
A dark metal block with a big red circle on one face. It works on a redstone signal or its key from the helm, and it only ever holds other ships, never the ground.

**When it holds nothing, it grabs.** A metal pole shoots out of the red face, up to 5 blocks, like a piston:

- If the pole hits another ship, it pulls that ship in against the red face and it becomes part of your ship. The game then only has one ship to run, which saves memory and CPU
- A helm on the grabbed ship won't work while it's held
- If the pole hits nothing, or only the ground, it comes back empty
- If the other ship wouldn't fit against the red face, the pole comes back without it

<img src="docs/images/detacher-grab.jpg" alt="A Detacher on the side of an airship with its metal pole reaching out to grab a small lifeboat" width="100%">

**When it holds something, it lets go.** Whatever only hangs on through the red face becomes a ship of its own and gets pushed off the way the red face points. Its helm works again.

- Place it on any side of a block. The red face points away from the block you put it on, so it can face any way
- If that part is still held on some other way too, nothing happens
- Crouch and right click it, or right click it with an empty hand, to set how hard it pushes: from half a block to 6 blocks
- Wire it to a helm or cushion in the Wiring screen, like a cannon. It shows up as a purple dot

Tow a lifeboat home, pick up cargo, drop bombs, or split your ship in two.

### ⚖️ Electric Weight
A simple block that switches like a copper bulb: every redstone pulse flips it on or off.

- **Off:** it weighs as much as an oak log
- **On:** it lights up and weighs as much as a block of netherite

Use it as ballast you can switch, to sink a boat lower, trim a ship that leans, or bring an airship down.

<img src="docs/images/electric-weight.jpg" alt="A Detacher with its red face, an Electric Weight switched off, and an Electric Weight switched on and glowing" width="100%">

### 🗺️ The Wiring screen
Open your helm and click the new **Wiring** button. You'll fly around a live 3D view of your ship, like in Blender.

<img src="docs/images/wiring.jpg" alt="The Wiring screen over an airship: orange dots on two cannons, a purple dot on a Detacher and a blue dot on the helm, with lines showing what's wired to what" width="100%">

- 🟠 **Orange dots** are your cannons, no buttons needed
- 🟣 **Purple dots** are your detachers
- 🔴 **Red dots** are your wireless buttons
- 🔵 **Blue dots** are your contact points: every helm and cushion on that ship
- Dots show right through the walls, and lines show what's wired to what

| Control | What it does |
|---|---|
| <kbd>W</kbd> <kbd>A</kbd> <kbd>S</kbd> <kbd>D</kbd> | Fly |
| <kbd>Space</kbd> / <kbd>Shift</kbd> | Up / down |
| Right mouse drag | Look around |
| Left mouse drag | Rotate around the ship |
| Scroll wheel | Change flying speed |
| Sprint key | Fly faster |
| <kbd>Esc</kbd> | Done |

- **Set a key:** click an orange, purple or red dot, then press any key on your keyboard. Do the same to change it. <kbd>Esc</kbd> cancels.
- **Rewire it:** drag its dot onto a blue dot. Every cannon, detacher and button starts out wired to the helm.
- Pressing a cannon's key fires it straight away. Mashing the key fires about as fast as redstone would.

**Firing it:** a key only works when all of this is true:

- ✅ The contact point is on that ship
- ✅ You're sitting on that helm or cushion
- ✅ You press the key

That means every gunner can have their own seat and their own cannons, even with everyone using the same key. Sitting on a cushion in front of a helm counts as both the helm and that cushion.

### 🔎 Check before you assemble
Pressing **Assemble** on a helm doesn't build the ship straight away anymore. You get a **Ship Info** screen first:

- How many blocks will become the ship, and how big it is
- A 3D view of **only** those blocks. Drag to turn it, scroll to zoom
- If your boat is touching a dock, the ground or anything else, you'll see it right there

<img src="docs/images/ship-info.png" alt="The Ship Info screen: a 3D view of an airship, 199 blocks will become the ship, 13 wide, 5 high, 11 long, with Assemble and Cancel buttons" width="100%">

Press **Assemble** under the info to build the ship, or **Cancel** to go fix it. If it's touching the ground or something huge, the count turns red and Assemble is greyed out.

### 🧱 Only your own blocks become ships
The game remembers every block players place. A ship can only be made of those, so a boat can't grab the ground, a tree or a cave by accident:

- Blocks touching your boat that no player placed show up **red** in the Ship Info screen, and Assemble stays greyed out
- Break the red blocks and try again
- VS's creative Ship Assembler and Area Assembler tools follow the same rule
- Ships you take apart count as yours, so you can assemble them again
- Stone, dirt, gravel and the like normally stay behind so a ship never takes the ground, but the ones you placed come along, and so do rails sitting on them

In chunks from before this update the game can't tell who placed what, so there it only stops blocks nobody builds boats from, like ores and spawners.

### 🧹 Clean-up commands
For operators, the same as `/vs delete`:

| Command | What it does |
|---|---|
| `/vs build unassemble all` | Turns every ship back into blocks, right where it is |
| `/vs build unassemble 50` | The same, for ships within 50 blocks of you |
| `/vs build delete all` | Deletes every ship, with every block on it |
| `/vs build delete 50` | The same, for ships within 50 blocks of you |

Any number works in place of 50.

### 🚀 Engines that scale with your ship
Every engine makes you faster, and heavier ships get less out of each one. Every ship can reach the same top speed of 100 blocks/s, a big one just needs a lot more engines for it:

| Ship | Engines | Speed |
|---|---|---|
| Tiny, 3×3 | 1 | 25 blocks/s |
| Tiny, 3×3 | 10 | 83 blocks/s |
| Huge, 15×300 | 40 | 28 blocks/s and still speeding up |
| Huge, 15×300 | 150 | 75 blocks/s |
| Huge, 15×300 | 400 | 97 blocks/s |

Heavy ships also take longer to get up to speed. Ships hold themselves level harder when they go fast, so small fast ships don't tip over. Every number here is a setting in `vs_eureka.toml`.

### 🐋 Huge ships
Ships hundreds of blocks long work, in the air and on water:

- A ship loads as a whole as soon as any part of it is near a player. Before, a ship longer than about 256 blocks stayed frozen in the air
- The ground and water under the whole ship stay loaded, even under the far end where no player is near
- Big ships skip a block by block air drag calculation, which made the physics fall behind and the people on board stutter
- Engines on big boats push properly in water

### 🪂 Take off with an elytra
Jump off your ship and press jump again to glide, from a ship standing still or one flying at full speed. You keep the ship's speed when you leave it.

### ⏸️ Pause All engines
There's a new button in the engine screen. It stops every engine on the ship at once, and any engine can resume them all. Fuel and heat stay exactly where they are, so there's no more pulling coal out of each engine. The pause is saved with the ship.

### 🌍 Safe for your existing world
You can add this to the world you already have. A world made without the mod was opened with it and compared against the same world with no mod at all: every chest, furnace and placed entity matched, along with the seed and settings.

Coming from a **Paper 26.x** server? The mod copies the settings Fabric needs on the first start, and Paper's original files are left alone.

> [!TIP]
> Please still back up first. Ships are serious business.

### 👋 Welcome message
Everyone gets a quick hello with the credits and a Discord link when they join.

### 🎛️ Turn anything off
Everything this port adds can be switched off in `config/valkyrienskies/added-features.toml`. The server makes it by itself on the first start, with everything on. Set a line to `false` and save: the server picks it up within a couple of seconds and tells every player. Recipes change on `/reload` or a restart.

- **Blocks and items** (Cannon, cannonballs, Wireless Buttons, Detacher, Electric Weight): turned off they have no recipe, aren't in the creative tab or JEI, and can't be placed. Ones already built stop working but can still be broken and picked up. With cannonballs off, cannons fire TNT again.
- **Features** like the Info screen, only your own blocks becoming ships, the throttle, the Wiring screen, cushion seats, Pause All, elytra takeoff, the clean-up commands and the welcome message each have a switch too.
- **Movement:** turning off the new engine speed, turning, throttle or levelling brings back how Eureka 1.6.4 did it, cruise control included.

Every line in the file says what it does.

## 🧱 Every block

<img src="docs/images/all-blocks.png" alt="Every block in the mod: 12 wireless buttons, 8 ship helms, anchor, engine, two cannons, detacher, electric weight off and on, ballast, floater and 17 balloons" width="100%">

<a id="recipes"></a>
## 🛠️ Recipes

**All 32 original Eureka recipes are exactly the same as before.** If you know how to craft it in Eureka, you already know how to craft it here. The only additions are the Cannon, the Cannonballs, the Detacher, the Electric Weight and the Wireless Buttons. JEI shows every recipe in game.

### New recipes

**Cannon**

<img src="docs/images/recipes/cannon.png" alt="Cannon recipe" width="512">

**Cannonballs** (they stack to 64)

Small: TNT in the middle, iron ingots on the top, bottom and sides

<img src="docs/images/recipes/small_cannonball.png" alt="Small Cannonball recipe" width="512">

Medium: a small cannonball in the middle, iron ingots on the sides, gunpowder in the corners

<img src="docs/images/recipes/medium_cannonball.png" alt="Medium Cannonball recipe" width="512">

Large: a medium cannonball in the middle, iron ingots on the sides, TNT in the corners

<img src="docs/images/recipes/large_cannonball.png" alt="Large Cannonball recipe" width="512">

**Detacher**

<img src="docs/images/recipes/detacher.png" alt="Detacher recipe" width="512">

**Electric Weight**

<img src="docs/images/recipes/electric_weight.png" alt="Electric Weight recipe" width="512">

Iron ingots in the corners, redstone on the top and bottom, copper ingots on the sides, a block of iron in the middle

**Wireless Button**

<img src="docs/images/recipes/oak_wireless_button.png" alt="Wireless Button recipe" width="512">

This one is shapeless, so the items can go anywhere in the grid. Use any wooden button. The wood of the button decides which of the 12 Wireless Buttons you get.

### Original Eureka recipes

A **#** on an item means any type of it works, like any planks or any wool.

<details>
<summary><b>Ship Helm</b></summary>

<img src="docs/images/recipes/oak_ship_helm.png" alt="Ship Helm recipe" width="512">

Comes in 8 wood types: oak, spruce, birch, jungle, acacia, dark oak, crimson and warped. Use the fences and slab of the wood you want.
</details>

<details>
<summary><b>Engine</b></summary>

<img src="docs/images/recipes/engine.png" alt="Engine recipe" width="512">

The last slot in the middle row is a Glass Pane. It's see-through, so it's hard to spot.
</details>

<details>
<summary><b>Anchor</b></summary>

<img src="docs/images/recipes/anchor.png" alt="Anchor recipe" width="512">
</details>

<details>
<summary><b>Ballast</b></summary>

<img src="docs/images/recipes/ballast.png" alt="Ballast recipe" width="512">
</details>

<details>
<summary><b>Floater</b> (makes 16)</summary>

<img src="docs/images/recipes/floater.png" alt="Floater recipe" width="512">
</details>

<details>
<summary><b>Balloon</b> (paper, leather, wool or phantom membrane)</summary>

Four materials work, and they make different amounts.

Paper makes 2

<img src="docs/images/recipes/balloon_paper.png" alt="Balloon from paper" width="512">

Leather makes 4

<img src="docs/images/recipes/balloon_leather.png" alt="Balloon from leather" width="512">

Wool makes 4

<img src="docs/images/recipes/balloon_wool.png" alt="Balloon from wool" width="512">

Phantom Membrane makes 32

<img src="docs/images/recipes/balloon_membrane.png" alt="Balloon from phantom membrane" width="512">
</details>

<details>
<summary><b>Colored Balloon</b> (all 16 colors)</summary>

<img src="docs/images/recipes/red_balloon.png" alt="Colored balloon recipe" width="512">

Any balloon plus any dye. This one is shapeless too.
</details>

## 🧩 Compatible mods

**Played through and tested:**

| Mod | On 26.4.1 | On 26.3 | Notes |
|---|---|---|---|
| Sodium | 0.9.4 | 0.9.3-beta.1 | Full test with ships, wiring and cannons. Sodium for 26.3 is still a beta. |
| Sodium with Sodium Extra and Reese's Sodium Options | Not tested | 0.9.2, 0.9.4 and 2.2.5 | Tested together: ships and everything on them draw. |
| Entity Culling | 1.12.3 | 1.11.3 | Helm wheels, cannons, chests and signs on ships draw, they disappeared with it before update 5. |
| JEI | 32.5.0.18 beta | 31.17.0.108 | Shows all the items and recipes from this mod. On 26.4.1 JEI also needs the mod [MezzConfig](https://modrinth.com/mod/mezzconfig) (tested with 0.7.6). |
| Just Enough Resources | 1.11.0.68 alpha | 1.11.0.58 | Works, but its villager tab is empty. That's a JER issue, not one with this mod. |

**Built-in support, loads without errors, not fully played through:**

| Mod | On 26.4.1 | On 26.3 |
|---|---|---|
| Iris | 1.12.5 | 1.11.7 |
| CC: Tweaked | 1.123.0 beta | 1.120.3 |
| Entity Model Features | 3.3.16 | 3.3.12 |
| Entity Texture Features | 7.2.10 | 7.2.6 |
| Sound Physics Remastered | 1.5.5 beta | 1.5.2 |
| Echo Chest | 26.4.1 | 26.3.0 |

**Not supported:** Create, Flywheel and Hex Casting support isn't included, and the BlueMap integration is turned off.

## ⚠️ Good to know

- Always back up your world before adding a ship mod.
- Worlds from Paper versions before 26.1 keep the Nether and End in separate folders, so those won't carry over by themselves.
- A button fires everything it's touching, like any redstone. Keep each button touching only its own cannon, or skip the button and wire the cannon to a seat.
- A button on the deck also powers the block under it, so a cannon directly below that block will fire too.
- A ship only moves while every chunk under it is loaded. Very long ships need a big view distance on the server.
- Blocks moved by pistons, placed by dispensers or with `/setblock` don't count as placed by a player.

## ❤️ Credits

All the credit for the incredible mods this is built on goes to the people who made them. Go show them some love.

**Original mods**

- **[Valkyrien Skies 2](https://github.com/ValkyrienSkies/Valkyrien-Skies-2)** by Tri0de and Rubydesic (LGPL-3.0)
- **[Eureka](https://github.com/ValkyrienSkies/Eureka)** by ewoudje, Tri0de, Rubydesic and millennIumAMbiguity (Apache-2.0)
- With help from Copper, Anarava and the VS Discord

**Physics**

- **VS Core** and the **Krunch** physics engine by the Valkyrien Skies team, included unchanged. These are not open source and aren't covered by this project's license.
- Powered in part by **NVIDIA PhysX**

**Included libraries**

- **Forge Config API Port** by Fuzs (MPL-2.0)
- **Fabric Language Kotlin** by FabricMC (Apache-2.0)
- **Classmate** by FasterXML (Apache-2.0)

**Port and upgrades** by BalloonKoala

## 🔧 Building from source

You need JDK 25, Gradle 9.8 and the VS Core bundle described in [libs/README.md](libs/README.md). The [`main`](https://github.com/BalloonKoala/valkyrien-skies-eureka-port/tree/main) branch is the Minecraft 26.4.1 version and [`mc26.3`](https://github.com/BalloonKoala/valkyrien-skies-eureka-port/tree/mc26.3) is the 26.3 version. Each builds exactly its jar on the Releases page.

```
gradle build -x test
```

The mod ends up in `build/libs`. See [CHANGES.md](CHANGES.md) for everything that's different from the original mods.

## 📜 License

- This project is licensed under **LGPL-3.0-only**, see [LICENSE](LICENSE) and [LICENSE-GPL-3.0.txt](LICENSE-GPL-3.0.txt).
- The Eureka code stays under **Apache-2.0**, see [LICENSE-EUREKA.txt](LICENSE-EUREKA.txt).
- VS Core and the Krunch physics engine are closed source, belong to the Valkyrien Skies team and aren't part of this source. See [libs/README.md](libs/README.md).

<sub>Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.</sub>
