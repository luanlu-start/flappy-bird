package flappybirds;

import java.awt.Rectangle;
import pkg2dgamesframework.Objects;

/**
 * Represents a pipe obstacle in the Flappy Bird game.
 * The chimney can move horizontally from right to left and
 * optionally move up and down within a specified range.
 * @author Group 6 - SE1907
 */
public class Chimney extends Objects{
    
    /** The hitbox rectangle for collision detection. */
    private Rectangle rect;
    
    /** Flag indicating if the bird has passed this chimney. */
    private boolean isBehindBird = false;
    
    /** Speed at which the chimney moves up and down. */
    private float moveSpeed = 0.5f;
    
    /** Direction of vertical movement (1 for down, -1 for up). */
    private int direction = 1;
    
    /** The original Y position to center the vertical movement. */
    private int originalY;
    
    /** Maximum distance the chimney can move up or down from original position. */
    private final int moveRange = 20;

    /**
     * Constructs a Chimney object with specified position and size.
     * The hitbox is slightly narrower than the visual representation.
     * 
     * @param x X position
     * @param y Y position
     * @param w Width
     * @param h Height
     */
    public Chimney(int x, int y, int w, int h){
        super(x, y, w, h);
        rect = new Rectangle(x + 5, y, w - 10, h);
        this.originalY = y; // Store the initial Y position
    }

    /**
     * Updates the chimney's position based on game speed and movement settings.
     * The chimney always moves horizontally to the left, and optionally moves 
     * up and down if shouldMove is true.
     * 
     * @param gameSpeed The speed at which the chimney moves horizontally
     * @param shouldMove Whether the chimney should move up and down
     */
    public void update(float gameSpeed, boolean shouldMove) {
        // Move to the left
        setPosX(getPosX() - gameSpeed);

        // Move up and down if required
        if (shouldMove) {
            setPosY(getPosY() + moveSpeed * direction);
            if (getPosY() > originalY + moveRange || getPosY() < originalY - moveRange) {
                direction *= -1; // Reverse direction
            }
        }
        
        rect.setLocation((int) this.getPosX() + 5, (int) this.getPosY());
    }
    
    /**
     * Returns the hitbox rectangle for collision detection.
     * 
     * @return The hitbox rectangle
     */
    public Rectangle getRect(){
        return rect;
    }

    /**
     * Sets whether the bird has passed this chimney.
     * 
     * @param b true if the bird has passed, false otherwise
     */
    public void setIsBehindBird(boolean b){
        isBehindBird = b;
    }
    
    /**
     * Returns whether the bird has passed this chimney.
     * 
     * @return true if the bird has passed, false otherwise
     */
    public boolean getIsBehindBird(){
        return isBehindBird;
    }
}