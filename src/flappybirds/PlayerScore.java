/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package flappybirds;

/**
 * Represents a player's score entry for the leaderboard.
 * Implements Comparable to allow sorting by score in descending order.
 * 
 * @author Group 6 - SE1907
 */
public class PlayerScore implements Comparable<PlayerScore> {
    /** The player's name */
    private String name;
    /** The player's score */
    private int score;

    /**
     * Constructs a PlayerScore with the specified name and score.
     * 
     * @param name  The player's name
     * @param score The player's score
     */
    public PlayerScore(String name, int score) {
        this.name = name;
        this.score = score;
    }

    /**
     * Gets the player's name.
     * 
     * @return The player's name
     */
    public String getName() {
        return name;
    }

    /**
     * Gets the player's score.
     * 
     * @return The player's score
     */
    public int getScore() {
        return score;
    }

    /**
     * Compares this PlayerScore to another for sorting.
     * Sorts in descending order (higher scores come first).
     * 
     * @param other The other PlayerScore to compare to
     * @return Negative if this score is higher, positive if lower, zero if equal
     */
    @Override
    public int compareTo(PlayerScore other) {
        // Sort in descending order (highest score first)
        return Integer.compare(other.score, this.score);
    }
}