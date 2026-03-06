/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package pkg2dgamesframework;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/**
 * Manages a sequence of animation frames and handles timing for frame transitions.
 * This class provides functionality to create, update, and render animations composed
 * of multiple frames from a sprite sheet.
 *
 * @author Istiak (Original author), Group 6 - SE1907 (Modifications)
 */
public class Animation {
    
    /** Time when the current animation sequence began. */
    private long beginTime = 0;
    
    /** Duration to display each frame in milliseconds. */
    private long mesure = 20;
    
    /** Array of animation frames that make up this animation. */
    private AFrameOnImage[] frames;
    
    /** Total number of frames in this animation. */
    private int NumOfFrame = 0;
    
    /** Index of the currently displayed frame. */
    private int CurrentFrame = 0;
    
    /**
     * Creates a new Animation with the specified frame duration.
     *
     * @param mesure Time in milliseconds to display each frame
     */
    public Animation(long mesure){
        this.mesure = mesure;
        frames = new AFrameOnImage[0]; // Initialize with empty array to prevent NullPointerException
    }
    
    /**
     * Updates the animation state based on elapsed time.
     * Advances to the next frame if enough time has passed.
     *
     * @param deltaTime Current game time in milliseconds
     */
    public void Update_Me(long deltaTime){
        if(NumOfFrame>0){
            if(deltaTime - beginTime > mesure){
                CurrentFrame++;
                if(CurrentFrame>=NumOfFrame) 
                    CurrentFrame = 0;
                beginTime = deltaTime;
            }
        }
    }
    
    /**
     * Adds a new frame to the animation sequence.
     *
     * @param sprite The frame to add to the animation
     */
    public void AddFrame(AFrameOnImage sprite){
        AFrameOnImage[] bufferSprites = frames;
        frames = new AFrameOnImage[NumOfFrame+1];
        for(int i = 0;i<NumOfFrame;i++) frames[i] = bufferSprites[i];
        frames[NumOfFrame] = sprite;
        NumOfFrame++;
    }
    
    /**
     * Draws the current frame of the animation.
     *
     * @param x The x-coordinate of the frame's position
     * @param y The y-coordinate of the frame's position
     * @param image The image buffer to draw on
     * @param g2 The graphics context to use for drawing
     * @param anchor The anchor point for positioning the frame
     * @param rotation The rotation angle for the frame
     */
    public void PaintAnims(int x, int y, BufferedImage image, Graphics2D g2, int anchor, float rotation){
        frames[CurrentFrame].paint(x, y, image, g2, anchor, rotation);
    }
}
