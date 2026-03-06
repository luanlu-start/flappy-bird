package flappybirds;

import java.awt.Rectangle;
import pkg2dgamesframework.Objects;

/**
 * Represents a collectible gift item in the game.
 * These gifts provide various power-ups when collected by the player.
 * @author Group 6 - SE1907
 */
public class Gift extends Objects {

    /** Gift type that increases player score */
    public static final int TYPE_SCORE = 1;
    
    /** Gift type that slows down the game speed */
    public static final int TYPE_SLOW = 2;
    
    /** Gift type that grants temporary immortality */
    public static final int TYPE_IMMORTAL = 3;
    
    /** Gift type that reduces game difficulty */
    public static final int TYPE_LEVEL_DOWN = 4;
    
    /** The type of this gift instance */
    private int type;
    
    /** Whether this gift has been collected by the player */
    private boolean isCollected = false;
    
    /** Collision rectangle for this gift */
    private Rectangle rect;

    /**
     * Creates a new gift with specified position, size, and type.
     *
     * @param x X position
     * @param y Y position
     * @param w Width
     * @param h Height
     * @param type Type of gift (1-4)
     */
    public Gift(int x, int y, int w, int h, int type) {
        super(x, y, w, h);
        this.type = type;
        this.rect = new Rectangle(x, y, w, h);
    }

    /**
     * Updates gift position based on game speed.
     *
     * @param gameSpeed Speed at which the gift moves horizontally
     */
    public void update(float gameSpeed) {
        setPosX(getPosX() - gameSpeed);
        this.rect.setLocation((int) getPosX(), (int) getPosY());
    }

    /**
     * Returns the collision rectangle.
     *
     * @return Rectangle for collision detection
     */
    public Rectangle getRect() {
        return rect;
    }

    /**
     * Returns the type of this gift.
     *
     * @return Gift type (1-4)
     */
    public int getType() {
        return type;
    }

    /**
     * Checks if this gift has been collected.
     *
     * @return True if collected, false otherwise
     */
    public boolean getIsCollected() {
       return isCollected; 
    }

    /**
     * Sets the collected state of this gift.
     *
     * @param isCollected True to mark as collected
     */
    public void setIsCollected(boolean isCollected) {
        this.isCollected = isCollected; 
    }
}
