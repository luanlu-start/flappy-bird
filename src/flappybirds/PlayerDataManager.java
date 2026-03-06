package flappybirds;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import javax.swing.JOptionPane;

/**
 * Manages player data such as upgrades, coins, and extra lives.
 * Handles loading, saving, and updating player progress and upgrades.
 * @author Group 6 - SE1907
 */
public class PlayerDataManager {

    private static final String PLAYER_DATA_FOLDER = "PlayerData";
    private static final String PLAYER_DATA_FILE_SUFFIX = "_data.txt";

    // Keys for different upgrades

    /**
     *
     */
    public static final String IMMORTAL_LEVEL_KEY = "immortalLevel";

    /**
     *
     */
    public static final String SLOW_LEVEL_KEY = "slowLevel";

    /**
     *
     */
    public static final String COINS_KEY = "coins";

    /**
     *
     */
    public static final String EXTRA_LIVES_KEY = "extraLives";

    // Maximum upgrade levels
    private static final int MAX_IMMORTAL_LEVEL = 3; // Max level for immortality
    private static final int MAX_SLOW_LEVEL = 3;     // Max level for slow motion
    // Maximum number of extra lives
    private static final int MAX_EXTRA_LIVES = 10;   // Limit to 10 extra lives

    private static Map<String, Integer> currentPlayerData = new HashMap<>();
    private static String currentPlayerName;

    /**
     * Loads player data from file. If not found, initializes with default values.
     * @param playerName The player's name
     */
    public static void loadData(String playerName) {
        currentPlayerName = playerName;
        String filePath = PLAYER_DATA_FOLDER + File.separator + playerName + PLAYER_DATA_FILE_SUFFIX;
        currentPlayerData.clear();

        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("=");
                if (parts.length == 2) {
                    currentPlayerData.put(parts[0].trim(), Integer.parseInt(parts[1].trim()));
                }
            }
        } catch (IOException | NumberFormatException e) {
            // Initialize with default values if file not found or corrupted
            currentPlayerData.put(IMMORTAL_LEVEL_KEY, 1);
            currentPlayerData.put(SLOW_LEVEL_KEY, 1);
            currentPlayerData.put(COINS_KEY, 0);
            currentPlayerData.put(EXTRA_LIVES_KEY, 0);
        }
    }

    /**
     * Saves the current player's data to file.
     */
    public static void saveData() {
        // Ensure PlayerData folder exists
        File folder = new File(PLAYER_DATA_FOLDER);
        if (!folder.exists()) {
            folder.mkdirs();
        }

        String filePath = PLAYER_DATA_FOLDER + File.separator + currentPlayerName + PLAYER_DATA_FILE_SUFFIX;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filePath))) {
            for (Map.Entry<String, Integer> entry : currentPlayerData.entrySet()) {
                bw.write(entry.getKey() + "=" + entry.getValue());
                bw.newLine();
            }
        } catch (IOException e) {
            // Ignore save errors for now
        }
    }

    /**
     * Gets the upgrade level for a given key.
     * @param key The upgrade key
     * @return The current upgrade level
     */
    public static int getUpgradeLevel(String key) {
        return currentPlayerData.getOrDefault(key, 1);
    }

    /**
     * Attempts to level up a given upgrade. Shows a message if already at max level.
     * @param key The upgrade key
     * @return true if upgrade was successful, false if already at max level
     */
    public static boolean levelUp(String key) {
        int currentLevel = getUpgradeLevel(key);
        int maxLevel = 0;
        String buffName = "";

        if (key.equals(IMMORTAL_LEVEL_KEY)) {
            maxLevel = MAX_IMMORTAL_LEVEL;
            buffName = "Immortality";
        } else if (key.equals(SLOW_LEVEL_KEY)) {
            maxLevel = MAX_SLOW_LEVEL;
            buffName = "Slow Motion";
        } else {
            return false;
        }

        if (currentLevel < maxLevel) {
            currentPlayerData.put(key, currentLevel + 1);
            return true;
        }
        // Show message when reaching max level
        JOptionPane.showMessageDialog(null,
                "Buff " + buffName + " has reached the maximum level (" + maxLevel + ")!",
                "Upgrade failed",
                JOptionPane.INFORMATION_MESSAGE);
        return false;
    }

    /**
     * Gets the current number of coins.
     * @return The number of coins
     */
    public static int getCoins() {
        return currentPlayerData.getOrDefault(COINS_KEY, 0);
    }

    /**
     * Adds coins to the player's balance.
     * @param amount The amount to add
     */
    public static void addCoins(int amount) {
        currentPlayerData.put(COINS_KEY, getCoins() + amount);
    }

    /**
     * Attempts to spend coins. Shows a message if not enough coins.
     * @param amount The amount to spend
     * @return true if successful, false if not enough coins
     */
    public static boolean spendCoins(int amount) {
        if (getCoins() >= amount) {
            currentPlayerData.put(COINS_KEY, getCoins() - amount);
            return true;
        }
        JOptionPane.showMessageDialog(null, "Not enough coins to purchase!", "Error", JOptionPane.ERROR_MESSAGE);
        return false;
    }

    /**
     * Gets the current number of extra lives.
     * @return The number of extra lives
     */
    public static int getExtraLives() {
        return currentPlayerData.getOrDefault(EXTRA_LIVES_KEY, 0);
    }

    /**
     * Attempts to buy an extra life. Shows a message if already at max.
     * @return true if successful, false if already at max
     */
    public static boolean buyExtraLife() {
        if (getExtraLives() < MAX_EXTRA_LIVES) {
            currentPlayerData.put(EXTRA_LIVES_KEY, getExtraLives() + 1);
            return true;
        }
        // Show message when reaching max extra lives
        JOptionPane.showMessageDialog(null,
                "You have reached the maximum number of extra lives (" + MAX_EXTRA_LIVES + ")!",
                "Purchase failed",
                JOptionPane.INFORMATION_MESSAGE);
        return false;
    }

    /**
     * Uses one extra life if available.
     */
    public static void useExtraLife() {
        if (getExtraLives() > 0) {
            currentPlayerData.put(EXTRA_LIVES_KEY, getExtraLives() - 1);
        }
    }

    /**
     * Gets the duration of immortality based on upgrade level.
     * @return Duration in milliseconds
     */
    public static long getImmortalityDuration() {
        int level = getUpgradeLevel(IMMORTAL_LEVEL_KEY);
        switch (level) {
            case 1:
                return 3000; // 3 seconds
            case 2:
                return 4000; // 4 seconds
            case 3:
                return 6000; // 6 seconds
            default:
                return 3000;
        }
    }

    /**
     * Gets the duration of slow motion based on upgrade level.
     * @return Duration in milliseconds
     */
    public static long getSlowDuration() {
        int level = getUpgradeLevel(SLOW_LEVEL_KEY);
        switch (level) {
            case 1:
                return 6000; // 6 seconds
            case 2:
                return 8000; // 8 seconds
            case 3:
                return 12000; // 12 seconds
            default:
                return 6000;
        }
    }

    /**
     * Gets a random score bonus for collecting a gift.
     * @return A random bonus between 5 and 30
     */
    public static int getScoreBonus() {
        Random random = new Random();
        return random.nextInt(26) + 5; // 5 to 30
    }

    /**
     * Checks if a player data file exists for the given player name.
     * @param playerName The player's name
     * @return true if the player exists, false otherwise
     */
    public static boolean playerExists(String playerName) {
        String filePath = PLAYER_DATA_FOLDER + File.separator + playerName + PLAYER_DATA_FILE_SUFFIX;
        File file = new File(filePath);
        return file.exists();
    }
}