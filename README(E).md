
# 🎮 Maze Runner

## 📖 Game Background Story

The moon in the sky is an illusion. The Demon King **Il Dottore** devoured the real moon while the gods were negligent, stealing its power. The Moon Goddess **Damselette** has summoned a brave **Knight**, asking him to traverse 10 dangerous mazes to ultimately defeat Dottore and restore the moon's radiance.

---

## 🚀 Quick Start Guide (Must-read for beginners)

### Environmental Requirements

1. **Java JDK 17 or higher**
    - Download link: [https://adoptium.net/](https://adoptium.net/)
    - Ensure the `JAVA_HOME` environment variable is set after installation.

2. **IntelliJ IDEA** (Recommended) or another Java IDE
    - Download link: [https://www.jetbrains.com/idea/download/](https://www.jetbrains.com/idea/download/)

### Step 1: Import the Project

1. Open IntelliJ IDEA.
2. Select `File` → `Open`.
3. Navigate to the project folder: `FoP项目-移动迷宫\1_fopws2526projectfop-xjzwescapecorps\fopws2526projectfop-xjzwescapecorps`
4. Click `OK` to open the project.
5. Wait for Gradle to automatically download dependencies (this may take a few minutes).

### Step 2: Run the Game

The project has pre-configured run settings and can be used directly:

1. Find the **"Run Game"** run configuration in the top right corner.
2. Click the green run button ▶️.
3. The game window will open.

> **Note**: If you encounter a "Could not create Java Virtual Machine" error, please check if the VM options in the run configuration are empty (Windows/Linux users must NOT have the `-XstartOnFirstThread` parameter).

### Manual Configuration (If needed)

If there is no pre-configured run setting:
1. Click `Run` → `Edit Configurations...`
2. Click the `+` icon and select `Application`.
3. Configure as follows:
    - **Name**: `Run Game`
    - **Main class**: `de.tum.cit.fop.maze.DesktopLauncher`
    - **Working directory**: `$MODULE_DIR$/../assets`
    - **Use classpath of module**: `desktop.main`
    - **VM options**: Leave blank (Windows/Linux) or `-XstartOnFirstThread` (macOS only).
4. Click `Apply` and then `OK`.

### Step 3: Start the Game

1. Click the green run button ▶️.
2. The game window will open.
3. Begin your adventure!

---

## 🎮 Game Controls

### Basic Controls

| Key | Function |
|------|------|
| ↑ / W | Move Up |
| ↓ / S | Move Down |
| ← / A | Move Left |
| → / D | Move Right |
| Shift + Direction | Sprint (consumes stamina) |
| Left Mouse Click | Attack enemy |
| ESC | Pause game / Open menu |
| I | Zoom in |
| O | Zoom out |
| Mouse Wheel | Zoom camera |
| Y | Open Developer Console |
| Q (while paused) | Save and return to Main Menu |

### Game Objectives

1. **Collect Keys** 🔑 - Find the key hidden in the maze.
2. **Avoid Traps** ⚠️ - Traps will deal damage.
3. **Defeat Enemies** 👾 - Or choose to evade them.
4. **Reach the Exit** 🚪 - The exit can only be opened after obtaining the key.

### Item Descriptions

| Item | Effect | Icon |
|------|------|------|
| ❤️ Heart | Restores 50 Health Points | Red Heart |
| 🛡️ Shield | Blocks one instance of damage | Blue Shield |
| 🧪 Berserk Potion | Increases movement speed for 30 seconds | Purple Potion Flask |

### Trap Descriptions

| Trap Type | Effect | Characteristics |
|----------|------|------|
| ⚠️ Normal Trap | Deals damage | Always visible |
| 👁️ Shadow Trap | Deals 30 damage | Only visible when approached, has a cooldown |

> **Tip**: Each level will randomly generate 2-4 hearts, 1-3 shields, 1-2 potions, and 1-5 shadow traps (scaling with level difficulty).

---

## 📁 Project Structure

```
fopws2526projectfop-xjzwescapecorps/
├── assets/                          # Game asset files
│   ├── maps/                        # Map files (.properties)
│   │   ├── level-1.properties       # Level 1
│   │   ├── level-2.properties       # Level 2
│   │   ├── ...
│   │   └── level-10.properties      # Level 10 (Final Boss Level)
│   ├── achievements.json            # Achievements configuration
│   ├── character.png                # Character sprite
│   ├── mobs.png                     # Enemy sprites
│   ├── objects.png                  # Item sprites
│   └── background.mp3               # Background music
├── core/                            # Core game code
│   └── src/de/tum/cit/fop/maze/
│       ├── MazeRunnerGame.java      # Main game class
│       ├── Framework/               # Game object classes
│       │   ├── Player.java          # Player class
│       │   ├── Enemy.java           # Enemy base class
│       │   ├── ChasingEnemy.java    # Chasing enemy
│       │   ├── PatrolEnemy.java     # Patrolling enemy
│       │   ├── EvadeEnemy.java      # Evading enemy
│       │   ├── Trap.java            # Trap class
│       │   ├── Key.java             # Key class
│       │   └── Collectible.java     # Collectible item class
│       ├── screens/                 # Game UI screens
│       │   ├── MenuScreen.java      # Main menu
│       │   ├── GameScreen.java      # Gameplay screen
│       │   ├── DialogueScreen.java  # Story dialogue screen
│       │   ├── SettingsScreen.java  # Settings screen
│       │   ├── SkillTreeScreen.java # Skill tree screen
│       │   └── ...
│       ├── game/                    # Game logic
│       │   ├── GameController.java  # Game controller
│       │   ├── GameState.java       # Game state
│       │   └── MazeGenerator.java   # Maze generator
│       └── utils/                   # Utility classes
│           ├── SaveManager.java     # Save management
│           ├── AchievementManager.java # Achievement management
│           ├── SkillManager.java    # Skill management
│           ├── HighScoreManager.java # Leaderboard management
│           └── DevConsole.java      # Developer console
└── desktop/                         # Desktop launcher
    └── src/.../DesktopLauncher.java
```

---

## 🎯 Feature List

### ✅ Core Features

- [x] 4-directional movement + Sprinting
- [x] Health system
- [x] Key collection mechanism
- [x] Exit unlocking mechanism
- [x] 3 types of obstacles (Traps, Chasing enemies, Patrolling enemies)
- [x] Visual damage feedback (screen turns red)
- [x] HUD display (Health, Key status, Exit arrow)
- [x] Game menu (ESC to pause)
- [x] Victory/Defeat screens

### ✅ Advanced Features

- [x] Save/Load system (JSON serialization)
- [x] Endless survival mode (Procedurally generated mazes)
- [x] Achievement system (External JSON config)
- [x] Developer console (Open with Y key)
- [x] Leaderboard system
- [x] Skill tree (Permanent upgrades)
- [x] Custom key bindings
- [x] Background music and sound effects
- [x] Camera zoom
- [x] 10 carefully designed levels
- [x] Story dialogue system

### ✅ Enemy AI Behaviors

- **Patrol**: Moves back and forth in a fixed area.
- **Chase**: Actively pursues the player upon spotting them.
- **Evade**: Runs away when the player gets too close.

---

## 🗺️ Map File Format

Maps use the Java Properties file format:

```properties
# Coordinate format: x,y=Type
# Type descriptions:
# 0 = Wall
# 1 = Entrance
# 2 = Exit
# 3 = Trap
# 4 = Enemy
# 5 = Key
# 7 = Heart (Health restoration)
# 8 = Shield (Blocks damage)
# 9 = Berserk Potion (Speed boost)
# 10 = Shadow Trap (Hidden trap)
# 
# Note: Items (7,8,9) and Shadow Traps (10) are automatically and randomly 
# generated in each level. No need to add them manually to the map.

Width=15
Height=15
0,0=0
0,1=1
14,14=2
7,7=5
...
```

---

## 🛠️ Developer Console Commands

Press `Y` to open the console, type a command, and press Enter to execute.

### Basic Commands

| Command | Action | Description |
|------|----------|----------|
| `help` | Help | Displays all available commands |
| `heal` | Full Heal | Restores health to 100 |
| `god` | God Mode | Sets health to 9999 |

### Item Commands

| Command | Action | Description |
|------|----------|----------|
| `give key` | Give Key | Grants a key and opens the exit |
| `give shield` | Give Shield | Activates a shield to block one instance of damage |
| `give berserk` | Give Berserk | Activates a 30-second speed boost |
| `give life` | Give Life | Adds one extra life |
| `give xp` | Give XP | Grants 100 experience points |

### Settings Commands

| Command | Action | Description |
|------|----------|----------|
| `set score <value>` | Set Score | Example: `set score 1000` |
| `set lives <value>` | Set Lives | Example: `set lives 5` |
| `set health <value>`| Set Health | Example: `set health 100` |

### Game Control Commands

| Command | Action | Description |
|------|----------|----------|
| `killall` | Clear Enemies | Removes all enemies from the map |
| `next` | Skip Level | Directly proceeds to the next level |
| `reveal` | Show Traps | Reveals all hidden shadow traps |
| `clear` | Clear Traps | Removes all traps from the map |

### Teleport & Spawn Commands

| Command | Action | Description |
|------|----------|----------|
| `tp <x> <y>` | Teleport | Teleports to specific coordinates, e.g.: `tp 10 10` |
| `spawn heart` | Spawn Heart | Spawns a heart next to the player |
| `spawn shield`| Spawn Shield | Spawns a shield next to the player |
| `spawn berserk`| Spawn Potion | Spawns a berserk potion next to the player |

> **Note**: The console font currently does not support Chinese characters; command annotations in the code are marked with Pinyin.

---

## 🏆 Achievement System

Achievements are defined in the `assets/achievements.json` file:

```json
[
  {
    "id": "first_blood",
    "name": "First Blood",
    "description": "Kill your first enemy",
    "conditionType": "ENEMY_KILLED",
    "targetValue": 1
  },
  ...
]
```

---

## 💾 Save System

The game automatically saves to the `savegame.json` file, which includes:
- Player position
- Lives and health
- Score
- Current level
- Item status

---

## 🎨 UML Class Diagram Overview

```text
                    ┌─────────────┐
                    │    Game     │
                    │ (libGDX)    │
                    └──────┬──────┘
                           │
                    ┌──────▼──────┐
                    │MazeRunnerGame│
                    └──────┬──────┘
                           │
        ┌──────────────────┼──────────────────┐
        │                  │                  │
┌───────▼───────┐  ┌───────▼───────┐  ┌───────▼───────┐
│  MenuScreen   │  │  GameScreen   │  │DialogueScreen │
└───────────────┘  └───────┬───────┘  └───────────────┘
                           │
                    ┌──────▼──────┐
                    │GameController│
                    └──────┬──────┘
                           │
        ┌──────────────────┼──────────────────┐
        │                  │                  │
┌───────▼───────┐  ┌───────▼───────┐  ┌───────▼───────┐
│    Player     │  │    Enemy      │  │  Collectible  │
│  (extends     │  │  (abstract)   │  │               │
│   Object)     │  └───────┬───────┘  └───────────────┘
└───────────────┘          │
                    ┌──────┴──────┐
                    │             │
            ┌───────▼───┐ ┌───────▼───┐
            │ChasingEnemy│ │PatrolEnemy│
            └───────────┘ └───────────┘
```

---

## ❓ FAQ

### Q: The game won't start?
A: Check the following:
1. Ensure JDK 17+ is installed.
2. Ensure the Working Directory is set to the `assets` folder.
3. Windows/Linux users must delete the `-XstartOnFirstThread` VM option.

### Q: Cannot find map files?
A: Ensure the Working Directory is correctly set to the `assets` folder.

### Q: The game is lagging?
A: Try pressing the `O` key to zoom out the camera and reduce the rendering scope.

### Q: How do I add new levels?
A: Create a new `.properties` file in the `assets/maps/` folder and write it according to the format mentioned above.

---

## 👥 Team Members

- [Add team member names here]

---

## 📜 License

This project is strictly for educational purposes as part of the TUM FoP course.

---

## 🎉 Enjoy the Game!

Traverse the maze, defeat Dottore, and restore the moon's radiance! 🌙