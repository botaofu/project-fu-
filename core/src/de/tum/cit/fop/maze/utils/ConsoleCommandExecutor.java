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
                    console.log("Available commands:");
                    console.log("- heal: Restore full health");
                    console.log("- give <item>: key, shield, berserk");
                    console.log("- set speed <value>: Set move speed (default 5)");
                    console.log("- killall: Kill all enemies");
                    console.log("- next: Skip to next level (Survival)");
                    console.log("- god: Toggle god mode (invincible)");
                    break;

                case "heal":
                    if (getPlayer() != null) {
                        getPlayer().setHealth(100);
                        console.log("Player healed.");
                    }
                    break;

                case "god":
                    // 需要在 Player 里加个 godMode 字段，或者简单地把无敌时间设为无限
                    // 这里演示简单修改属性
                    if (getPlayer() != null) {
                        getPlayer().setHealth(9999);
                        console.log("God mode enabled (Health set to 9999).");
                    }
                    break;

                case "give":
                    if (parts.length < 2) {
                        console.log("Usage: give <item_name>");
                        return;
                    }
                    handleGive(parts[1].toLowerCase());
                    break;

                case "set":
                    if (parts.length < 3) {
                        console.log("Usage: set <variable> <value>");
                        return;
                    }
                    handleSet(parts[1].toLowerCase(), parts[2]);
                    break;

                case "killall":
                    gameController.getEnemies().clear();
                    console.log("All enemies removed.");
                    break;

                case "next":
                    // 强制触发胜利条件
                    gameController.getGameState().setVictory(true);
                    console.log("Level skipped.");
                    break;

                default:
                    console.log("Unknown command: " + command);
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
                // 如果需要同步打开出口
                if (gameController.getExit() != null) gameController.getExit().open();
                console.log("Given Key.");
                break;
            case "shield":
                p.activateShield();
                console.log("Given Shield.");
                break;
            case "berserk":
                p.activateBerserk(30f);
                console.log("Given Berserk Potion.");
                break;
            case "life":
                p.addLife();
                console.log("Given Extra Life.");
                break;
            default:
                console.log("Unknown item: " + item);
        }
    }

    private void handleSet(String variable, String valueStr) {
        Player p = getPlayer();
        if (p == null) return;

        try {
            float val = Float.parseFloat(valueStr);
            switch (variable) {
                case "speed":
                    // 需要在 Player 里加个 setMoveSpeed 方法，或者由于 moveSpeed 是 private
                    // 我们可以在这里利用反射，或者你在 Player 里加一个 setter
                    // 假设你在 Player 加了 public void setBaseSpeed(float s)
                    // p.setBaseSpeed(val);
                    console.log("Speed set to " + val + " (Not implemented in Player yet)");
                    break;
                case "score":
                    gameController.getGameState().addScore((int)val - gameController.getGameState().getScore());
                    console.log("Score set to " + (int)val);
                    break;
                default:
                    console.log("Unknown variable: " + variable);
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