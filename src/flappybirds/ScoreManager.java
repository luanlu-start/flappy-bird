package flappybirds;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Manages player scores for the Flappy Bird leaderboard.
 * Ensures each player only has their highest score recorded, and handles saving, 
 * loading, and querying scores.
 * @author Group 6 - SE1907
 */
public class ScoreManager {

    /** The file path where scores are stored. */
    private static final String SCORE_FILE_PATH = "Scores.txt";

    /**
     * Inner class to represent a player's score.
     * Implements Comparable to allow sorting of scores in descending order.
     */
    public static class PlayerScore implements Comparable<PlayerScore> {
        private String name;
        private int score;

        /**
         * Constructs a PlayerScore with a name and score.
         * @param name The player's name.
         * @param score The player's score.
         */
        public PlayerScore(String name, int score) {
            this.name = name;
            this.score = score;
        }

        /**
         * Gets the player's name.
         * @return The player's name.
         */
        public String getName() {
            return name;
        }

        /**
         * Gets the player's score.
         * @return The player's score.
         */
        public int getScore() {
            return score;
        }

        /**
         * Sets a new score for the player.
         * @param score The new score.
         */
        public void setScore(int score) {
            this.score = score;
        }

        /**
         * Compares this score to another for sorting in descending order.
         * @param other The other PlayerScore to compare to.
         * @return A negative integer, zero, or a positive integer as this score
         *         is greater than, equal to, or less than the specified score.
         */
        @Override
        public int compareTo(PlayerScore other) {
            // Sort in descending order by score (higher scores come first)
            return Integer.compare(other.score, this.score);
        }
    }

    /**
     * Loads all scores from the file, handling duplicates by keeping only the highest score for each player.
     * @return A sorted List of unique PlayerScore objects.
     */
    private static List<PlayerScore> loadUniqueHighScores() {
        // Use a Map to store the highest score for each player
        Map<String, PlayerScore> uniqueScores = new HashMap<>(); 
        
        try (BufferedReader br = new BufferedReader(new FileReader(SCORE_FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    try {
                        String name = parts[0].trim();
                        int score = Integer.parseInt(parts[1].trim());
                        
                        // Check if the player is already in the map
                        if (uniqueScores.containsKey(name)) {
                            // If the new score is higher than the existing one, update it
                            if (score > uniqueScores.get(name).getScore()) {
                                uniqueScores.get(name).setScore(score);
                            }
                        } else {
                            // If not present, add the new player to the map
                            uniqueScores.put(name, new PlayerScore(name, score));
                        }
                    } catch (NumberFormatException e) {
                        System.err.println("Skipping malformed line in scores file: " + line);
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("No score file found or cannot be read. A new one will be created.");
        }
        
        // Convert the Map values to a List to be sorted and returned
        List<PlayerScore> scoresList = new ArrayList<>(uniqueScores.values());
        Collections.sort(scoresList); // Sort by score (highest first)
        
        return scoresList;
    }
    
    /**
     * Writes the entire processed list of scores (unique and highest) to the file.
     * This method will OVERWRITE the old file.
     * @param scoresList The processed list of scores to write to the file.
     */
    private static void writeScoresToFile(List<PlayerScore> scoresList) {
        // false in FileWriter constructor means overwrite the file
        try (FileWriter fw = new FileWriter(SCORE_FILE_PATH, false); 
             BufferedWriter bw = new BufferedWriter(fw);
             PrintWriter out = new PrintWriter(bw)) {
            
            for (PlayerScore ps : scoresList) {
                out.println(ps.getName() + "," + ps.getScore());
            }
            
        } catch (IOException e) {
            System.err.println("Error: Could not write scores to file.");
            e.printStackTrace();
        }
    }

    /**
     * Saves a player's name and score.
     * This method loads all scores, updates the current player's highest score (if applicable)
     * or adds a new entry, then writes the cleaned list back to the file.
     * @param playerName The name of the player.
     * @param score The score achieved.
     */
    public static void saveScore(String playerName, int score) {
        // Load the processed list of high scores
        List<PlayerScore> highScores = loadUniqueHighScores(); 

        boolean playerFound = false;
        for (PlayerScore ps : highScores) {
            // Compare names case-insensitively
            if (ps.getName().equalsIgnoreCase(playerName.trim())) { 
                // If the new score is higher than the existing one
                if (score > ps.getScore()) { 
                    ps.setScore(score); // Update the score
                }
                playerFound = true;
                break; // Found and processed, exit the loop
            }
        }

        if (!playerFound) { // If the player is not in the list
            highScores.add(new PlayerScore(playerName.trim(), score)); // Add as a new entry
        }

        // Write the entire updated list back to the file
        writeScoresToFile(highScores); 
    }
    
    /**
     * Retrieves a list of the highest scores from the file.
     * @param limit The number of top scores to retrieve.
     * @return A sorted and limited List of PlayerScore objects.
     */
    public static List<PlayerScore> getHighScores(int limit) {
        // Load the unique, processed list of scores
        List<PlayerScore> scores = loadUniqueHighScores(); 

        // The list is already sorted in descending order by loadUniqueHighScores
        return scores.subList(0, Math.min(limit, scores.size()));
    }

    /**
     * Reads the Scores.txt file and returns a Set of all existing player names.
     * Uses a Set for efficient duplicate checking and stores names in lowercase.
     * @return A Set<String> containing player names.
     */
    public static Set<String> getAllPlayerNames() {
        Set<String> names = new HashSet<>();
        try (BufferedReader br = new BufferedReader(new FileReader(SCORE_FILE_PATH))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length > 0) {
                    names.add(parts[0].trim().toLowerCase()); // Add names to Set in lowercase
                }
            }
        } catch (IOException e) {
            System.out.println("No score file found. A new one will be created when the first player joins.");
        }
        return names;
    }
}