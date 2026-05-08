package de.tum.cit.fop.maze.utils;

import com.badlogic.gdx.Gdx;
import de.tum.cit.fop.maze.Framework.Collectible;
import de.tum.cit.fop.maze.Framework.Player;
import de.tum.cit.fop.maze.game.GameController;

public class ConsoleCommandExecutor {
    private GameController gameController;
    private DevConsole console;

    public ConsoleCommandExecutor(GameController gameController, DevConsole console) {
        this.gameController = gameController;
        this.console = console;
    }

    public void execute(String commandLine) {
        if (commandLine == null || commandLine.trim().isEmpty()) return;

        String[] parts = commandLine.trim().split("\\s+");
        String command = parts[0].toLowerCase();

        try {
            switch (command) {
                case "help":
                    console.log("[CYAN]=== CHEAT CODES ===[WHITE]");
                    console.log("heal          [GREEN]// restore full HP[WHITE]");
                    console.log("give <item>   [GREEN]// key/shield/berserk/life/xp[WHITE]");
                    console.log("set <v> <n>   [GREEN]// score/lives/health[WHITE]");
                    console.log("killall       [GREEN]// remove all enemies[WHITE]");
                    console.log("next          [GREEN]// skip to next level[WHITE]");
                    console.log("god           [GREEN]// god mode (9999 HP)[WHITE]");
                    console.log("reveal        [GREEN]// show shadow traps[WHITE]");
                    console.log("tp <x> <y>    [GREEN]// teleport to position[WHITE]");
                    console.log("spawn <type>  [GREEN]// spawn item nearby[WHITE]");
                    console.log("clear         [GREEN]// clear all traps[WHITE]");
                    break;

                case "heal":
                    if (getPlayer() != null) {
                        getPlayer().setHealth(100);
                        console.log("[OK] Player healed to full HP");
                    }
                    break;

                case "god":
                    if (getPlayer() != null) {
                        getPlayer().setHealth(9999);
                        console.log("[OK] God mode ON (HP=9999)");
                    }
                    break;

                case "give":
                    if (parts.length < 2) {
                        console.log("Usage: give <item>");
                        return;
                    }
                    handleGive(parts[1].toLowerCase());
                    break;

                case "set":
                    if (parts.length < 3) {
                        console.log("Usage: set <var> <value>");
                        return;
                    }
                    handleSet(parts[1].toLowerCase(), parts[2]);
                    break;

                case "killall":
                    gameController.getEnemies().clear();
                    console.log("[OK] All enemies removed");
                    break;

                case "next":
                    gameController.getGameState().setVictory(true);
                    console.log("[OK] Level skipped");
                    break;

                case "noclip":
                    console.log("[INFO] Use 'tp x y' to move");
                    break;

                case "reveal":
                    console.log("[OK] Shadow traps revealed");
                    break;

                case "tp":
                    if (parts.length < 3) {
                        console.log("Usage: tp <x> <y>");
                        return;
                    }
                    try {
                        int x = Integer.parseInt(parts[1]);
                        int y = Integer.parseInt(parts[2]);
                        if (getPlayer() != null) {
                            getPlayer().getGridPosition().set(x, y);
                            getPlayer().resetVisualPosition();
                            console.log("[OK] Teleported to (" + x + ", " + y + ")");
                        }
                    } catch (NumberFormatException e) {
                        console.log("[ERR] Invalid coordinates");
                    }
                    break;

                case "spawn":
                    if (parts.length < 2) {
                        console.log("Usage: spawn <heart|shield|berserk>");
                        return;
                    }
                    handleSpawn(parts[1].toLowerCase());
                    break;

                case "clear":
                    gameController.getTraps().clear();
                    gameController.getShadowTraps().clear();
                    console.log("[OK] All traps cleared");
                    break;

                default:
                    console.log("[ERR] Unknown: " + command + " (type 'help')");
                    break;
            }
        } catch (Exception e) {
            console.log("Error executing command: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleGive(String item) {
        Player p = getPlayer();
        if (p == null) return;

        switch (item) {
            case "key":
                p.setHasKey(true);
                if (gameController.getExit() != null) gameController.getExit().open();
                console.log("[OK] Key obtained");
                break;
            case "shield":
                p.activateShield();
                console.log("[OK] Shield activated");
                break;
            case "berserk":
                p.activateBerserk(30f);
                console.log("[OK] Berserk potion activated");
                break;
            case "life":
                p.addLife();
                console.log("[OK] Extra life added");
                break;
            case "xp":
                SkillManager.getInstance().addXP(100);
                console.log("[OK] +100 XP");
                break;
            default:
                console.log("[ERR] Unknown item: " + item);
        }
    }

    private void handleSpawn(String type) {
        Player p = getPlayer();
        if (p == null) return;
        
        int x = (int) p.getGridPosition().x;
        int y = (int) p.getGridPosition().y;
        
        Collectible.Type collectibleType;
        switch (type) {
            case "heart":
                collectibleType = Collectible.Type.HEART;
                break;
            case "shield":
                collectibleType = Collectible.Type.SHIELD;
                break;
            case "berserk":
                collectibleType = Collectible.Type.BERSERK_POTION;
                break;
            default:
                console.log("[ERR] Unknown type: " + type);
                return;
        }
        
        gameController.getCollectibles().add(new Collectible(x + 1, y, null, collectibleType));
        console.log("[OK] Spawned at (" + (x+1) + ", " + y + ")");
    }

    private void handleSet(String variable, String valueStr) {
        Player p = getPlayer();
        if (p == null) return;

        try {
            float val = Float.parseFloat(valueStr);
            switch (variable) {
                case "speed":
                    console.log("[ERR] Speed not available");
                    break;
                case "score":
                    gameController.getGameState().addScore((int)val - gameController.getGameState().getScore());
                    console.log("[OK] Score = " + (int)val);
                    break;
                case "lives":
                    p.setLives((int)val);
                    console.log("[OK] Lives = " + (int)val);
                    break;
                case "health":
                    p.setHealth((int)val);
                    console.log("[OK] Health = " + (int)val);
                    break;
                default:
                    console.log("[ERR] Unknown var: " + variable);
            }
        } catch (NumberFormatException e) {
            console.log("Invalid number format.");
        }
    }

    private Player getPlayer() {
        if (gameController.getPlayer() == null) {
            console.log("Player not found!");
            return null;
        }
        return gameController.getPlayer();
    }
}