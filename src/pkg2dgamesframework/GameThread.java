/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package pkg2dgamesframework;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JPanel;

/**
 * The core game loop implementation that manages timing, rendering, and updates.
 * This class extends JPanel to provide a drawing surface and implements Runnable
 * to support multi-threading for smooth game performance.
 * 
 * GameThread handles:
 * - The game loop timing and FPS control
 * - Double buffering for smooth rendering
 * - Dynamic scaling to support window resizing
 * - Delegating update and paint calls to the GameScreen
 *
 * @author Istiak (Original author), Group 6 - SE1907 (Modifications)
 */
public class GameThread extends JPanel implements Runnable {
    
    /** Reference to the parent GameScreen that contains game logic */
    private GameScreen context;
    
    /** Thread that runs the game loop */
    private Thread thread;
    
    /** Graphics context used for drawing */
    private Graphics ThisGraphics;
    
    /** Target frames per second for the game */
    public static int FPS = 70;
    
    /** Buffer image for double buffering to prevent screen tearing */
    private BufferedImage buffImage;
    
    /** Original width of the game screen, used for scaling calculations */
    private int MasterWidth;
    
    /** Original height of the game screen, used for scaling calculations */
    private int MasterHeight;
    
    /** Horizontal scaling factor when window is resized */
    public static float scaleX_ = 1;
    
    /** Vertical scaling factor when window is resized */
    public static float scaleY_ = 1;
    
    /**
     * Constructs a new GameThread with a reference to the parent GameScreen.
     * Initializes dimensions and creates the thread.
     *
     * @param context The parent GameScreen that provides game logic implementation
     */
    public GameThread(GameScreen context) {
        this.context = context;
        
        MasterWidth = context.CUSTOM_WIDTH;
        MasterHeight = context.CUSTOM_HEIGHT;
        
        this.thread = new Thread(this);
    }
    
    /**
     * Starts the game thread, which begins the game loop.
     */
    public void StartThread() {
        thread.start();
    }
    
    /**
     * Renders the game content to the screen.
     * This overrides the JPanel's paint method to implement double buffering.
     *
     * @param g The Graphics context to paint on
     */
    @Override
    public void paint(Graphics g) {
        // Fill the background with white
        g.setColor(Color.white);
        g.fillRect(0, 0, context.CUSTOM_WIDTH, context.CUSTOM_HEIGHT);
        
        // Cast to Graphics2D for advanced rendering
        Graphics2D g2 = (Graphics2D)g;
        
        // Draw the buffered image with proper scaling
        if(buffImage != null) {
            g2.scale(scaleX_, scaleY_);
            g2.drawImage(buffImage, 0, 0, this);
        }
    }

    /**
     * Updates the dimensions and scaling factors when the window is resized.
     * This ensures the game content scales properly to fit the window.
     */
    private void UpdateSize() {
        // Skip if width is invalid
        if(this.getWidth() <= 0) return;
        
        // Update dimensions
        context.CUSTOM_WIDTH = this.getWidth();
        context.CUSTOM_HEIGHT = this.getHeight();
        
        // Calculate scaling factors
        scaleX_ = (float)context.CUSTOM_WIDTH / (float)MasterWidth;
        scaleY_ = (float)context.CUSTOM_HEIGHT / (float)MasterHeight;
    }

    /**
     * The main game loop.
     * Handles timing, updates, rendering, and thread sleeping to maintain FPS.
     */
    @Override
    public void run() {
        // Calculate time per frame and buffer time
        long T = 1000 / FPS;
        long TimeBuffer = T / 2;
        
        long BeginTime = System.currentTimeMillis();
        long EndTime;
        long sleepTime;
        
        // Infinite loop for continuous game execution
        while(true) {
            // Check if window size has changed
            UpdateSize();
            
            // Update game state
            context.GAME_UPDATE(System.currentTimeMillis());
            
            try {
                // Create a new buffer image for rendering
                buffImage = new BufferedImage(MasterWidth, MasterHeight, BufferedImage.TYPE_INT_ARGB);
                if(buffImage == null) return;
                
                Graphics2D g2 = (Graphics2D) buffImage.getGraphics();
                
                // Delegate painting to the game screen
                if(g2 != null) {
                    context.GAME_PAINT(g2);
                }
            } catch(Exception myException) {
                myException.printStackTrace();
            }
            
            // Request repaint to show the updated buffer
            repaint();
            
            // Calculate sleep time to maintain FPS
            EndTime = System.currentTimeMillis();
            sleepTime = T - (EndTime - BeginTime);
            if(sleepTime < 0) sleepTime = TimeBuffer;
            
            try {
                // Sleep to maintain consistent frame rate
                Thread.sleep(sleepTime);
            } catch (InterruptedException ex) {
                // Ignore interruptions
            }
            
            // Update begin time for next frame
            BeginTime = System.currentTimeMillis();
        }
    }
}
