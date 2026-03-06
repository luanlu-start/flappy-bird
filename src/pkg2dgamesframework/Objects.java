/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package pkg2dgamesframework;

/**
 * Represents a basic game object with position and dimensions.
 * This class provides fundamental functionality for any game entity, including:
 * - Position management (x, y coordinates)
 * - Dimension properties (width, height)
 * - Basic collision detection with points and rectangles
 *
 * @author Istiak (Original author), Group 6 - SE1907 (Modifications)
 */
public class Objects {
    
    /** X-coordinate of the object's top-left corner */
    private float posX;
    
    /** Y-coordinate of the object's top-left corner */
    private float posY;
    
    /** Width of the object */
    private float w;
    
    /** Height of the object */
    private float h;
    
    /**
     * Default constructor that initializes all properties to zero.
     */
    public Objects() {
         posX = posY = w = h = 0;
    }
    
    /**
     * Creates an object with specified position and dimensions.
     *
     * @param x X-coordinate of the object's top-left corner
     * @param y Y-coordinate of the object's top-left corner
     * @param w Width of the object
     * @param h Height of the object
     */
    public Objects(float x, float y, float w, float h) {
        this.posX = x;
        this.posY = y;
        this.w = w;
        this.h = h;
    }
    
    /**
     * Checks if a point collides with this object.
     * A point is considered colliding if it is inside the object's bounds.
     *
     * @param x X-coordinate of the point to check
     * @param y Y-coordinate of the point to check
     * @return True if the point is inside this object, false otherwise
     */
    public boolean isCollisionHappenWith(float x, float y) {
        if (x > posX && x < posX + w && y > posY && y < posY + h) 
            return true;
        return false;
    }
    
    /**
     * Checks if a rectangle collides with this object.
     * Uses the standard AABB (Axis-Aligned Bounding Box) collision detection algorithm.
     *
     * @param x X-coordinate of the rectangle's top-left corner
     * @param y Y-coordinate of the rectangle's top-left corner
     * @param w Width of the rectangle
     * @param h Height of the rectangle
     * @return True if the rectangle overlaps with this object, false otherwise
     */
    public boolean isCollisionHappenWith(float x, float y, float w, float h) {
        if (x < posX + this.w && x + w > posX && y < posY + this.h && h + y > posY)
            return true;
        return false;
    }
    
    /**
     * Sets both x and y coordinates of this object.
     *
     * @param x New X-coordinate
     * @param y New Y-coordinate
     */
    public void setPos(float x, float y) {
        posX = x;
        posY = y;
    }
    
    /**
     * Sets the X-coordinate of this object.
     *
     * @param x New X-coordinate
     */
    public void setPosX(float x) {
        posX = x;
    }
    
    /**
     * Sets the Y-coordinate of this object.
     *
     * @param y New Y-coordinate
     */
    public void setPosY(float y) {
        posY = y;
    }
    
    /**
     * Gets the X-coordinate of this object.
     *
     * @return The current X-coordinate
     */
    public float getPosX() {
        return posX;
    }
    
    /**
     * Gets the Y-coordinate of this object.
     *
     * @return The current Y-coordinate
     */
    public float getPosY() {
        return posY;
    }
    
    /**
     * Gets the width of this object.
     *
     * @return The width
     */
    public float getW() {
        return w;
    }
    
    /**
     * Gets the height of this object.
     *
     * @return The height
     */
    public float getH() {
        return h;
    }
    
    /**
     * Increases the X-coordinate by the specified amount.
     * Useful for horizontal movement.
     *
     * @param m Amount to increase the X-coordinate by
     */
    public void increasePosX(float m) {
        posX += m;
    }
    
    /**
     * Increases the Y-coordinate by the specified amount.
     * Useful for vertical movement.
     *
     * @param m Amount to increase the Y-coordinate by
     */
    public void increasePosY(float m) {
        posY += m;
    }
}
