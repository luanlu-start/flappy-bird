/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package flappybirds;

import java.awt.Rectangle;
import pkg2dgamesframework.Objects;

/**
 * Represents the Bird object in the game. This class manages the bird's state,
 * position, and physical behaviors such as flying and falling.
 *
 * @author Group 6 - SE1907
 */
public class Bird extends Objects {

    /**
     * The bird's vertical velocity. A negative value means rising, a positive
     * value means falling.
     */
    private float vt = 0;

    /**
     * A flag indicating whether the bird is currently in an upward motion. Used
     * for animation.
     */
    private boolean isFlying = false;

    /**
     * The hitbox (collision area) of the bird, represented by a Rectangle.
     */
    private Rectangle rect;

    /**
     * The living state of the bird. Defaults to true (alive).
     */
    private boolean isLive = true;

    /**
     * Constructs a new Bird object.
     *
     * @param x The initial X-coordinate.
     * @param y The initial Y-coordinate.
     * @param w The width of the object.
     * @param h The height of the object.
     */
    public Bird(int x, int y, int w, int h) {
        super(x, y, w, h);
        // Shrink and center the hitbox to better match the bird's sprite,
        // making collision detection feel fairer to the player.
        rect = new Rectangle(x + 5, y + 5, w - 10, h - 10);
    }

    /**
     * Sets the living state of the bird.
     *
     * @param b true if the bird is alive, false if it is dead.
     */
    public void setLive(boolean b) {
        isLive = b;
    }

    /**
     * Gets the current living state of the bird.
     *
     * @return true if the bird is alive, otherwise false.
     */
    public boolean getLive() {
        return isLive;
    }

    /**
     * Gets the bird's hitbox for collision detection.
     *
     * @return The Rectangle object representing the bird's hitbox.
     */
    public Rectangle getRect() {
        return rect;
    }

    /**
     * Sets the bird's vertical velocity.
     *
     * @param vt The new velocity value.
     */
    public void setVt(float vt) {
        this.vt = vt;
    }

    /**
     * Updates the bird's state for each game frame. This method handles
     * gravity, screen boundaries, and position updates.
     *
     * @param deltaTime The time elapsed since the last update.
     */
    public void update(long deltaTime) {
        // Apply gravity to the vertical velocity
        vt += FlappyBirds.g;

        // Calculate the new Y-position based on the current velocity
        float newY = this.getPosY() + vt;

        // Prevent the bird from flying off the top of the screen
        if (newY < 0) {
            newY = 0;  // Set Y-position to the top edge
            vt = 0;    // Reset velocity to prevent getting "stuck" at the ceiling
        }

        // Prevent the bird from falling through the ground (assuming screen height is 600)
        int maxY = 600 - rect.height;
        if (newY > maxY) {
            newY = maxY; // Set Y-position to the ground level
            vt = 0;      // Reset velocity
        }

        // Update the bird's position
        this.setPosY(newY);
        // Update the hitbox's location to follow the bird
        this.rect.setLocation((int) this.getPosX(), (int) this.getPosY());

        // Update the isFlying state based on the velocity
        if (vt < 0) {
            isFlying = true;  // If velocity is negative, the bird is moving up
        } else {
            isFlying = false; // If velocity is positive, the bird is falling
        }
    }

    /**
     * Executes the "flap" action, causing the bird to fly upwards. This is
     * achieved by setting the vertical velocity to a negative value.
     */
    public void fly() {
        vt = -4; // The value -4 represents the upward "jump" force
    }

    /**
     * Checks if the bird is currently flying upwards.
     *
     * @return true if the bird is in an upward motion, otherwise false.
     */
    public boolean getIsFlying() {
        return isFlying;
    }
}
