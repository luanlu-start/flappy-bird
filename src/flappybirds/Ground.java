/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package flappybirds;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * Represents the scrolling ground element in the Flappy Bird game.
 * Manages two ground image segments that move continuously from right to left
 * to create an infinite scrolling effect. The ground also serves as a collision
 * boundary for the bird.
 *
 * @author Group 6 - SE1907
 */
public class Ground {

    /** The image used for the ground texture */
    private BufferedImage groundImage;

    /** X and Y positions for the first ground segment */
    private int x1, y1;
    
    /** X and Y positions for the second ground segment */
    private int x2, y2;

    /**
     * Creates a new Ground object and loads the ground image.
     * Initializes two ground segments positioned side by side.
     */
    public Ground() {
        try {
            groundImage = ImageIO.read(new File("Assets/ground.png"));
        } catch (IOException ex) {
            // Log the error if image loading fails
            System.err.println("Error loading ground image: " + ex.getMessage());
        }

        // Initialize ground segment positions
        x1 = 0;
        y1 = 500;
        x2 = x1 + 830; // Second segment positioned immediately after the first
        y2 = 500;
    }

    /**
     * Updates the ground positions to create a scrolling effect.
     * When a ground segment moves completely off-screen to the left,
     * it is repositioned to follow the other segment.
     *
     * @param gameSpeed The speed at which the ground should scroll
     */
    public void Update(float gameSpeed) {
        x1 -= gameSpeed;
        x2 -= gameSpeed;

        // Reposition ground segments when they move off-screen
        if (x2 < 0) {
            x1 = x2 + 830;
        }
        if (x1 < 0) {
            x2 = x1 + 830;
        }
    }

    /**
     * Draws both ground segments to the screen.
     *
     * @param g2 The Graphics2D context to draw on
     */
    public void Paint(Graphics2D g2) {
        g2.drawImage(groundImage, x1, y1, null);
        g2.drawImage(groundImage, x2, y2, null);
    }

    /**
     * Returns the Y position of the ground.
     * Used for collision detection with the bird.
     *
     * @return The Y coordinate of the ground's upper edge
     */
    public int getYGround() {
        return y1;
    }
}
