/*
 * To change this license header header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package pkg2dgamesframework;

import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.image.BufferedImage;
import javax.swing.ImageIcon;
import javax.swing.JFrame;

/**
 * Abstract base class for creating game screens in the 2D game framework.
 * This class provides a JFrame window that handles the basic game loop,
 * rendering, and keyboard input processing.
 * 
 * Games should extend this class and implement the abstract methods to
 * handle game logic, rendering, and keyboard input.
 *
 * @author Istiak (Original author), Group 6 - SE1907 (Modifications)
 */
public abstract class GameScreen extends JFrame implements KeyListener {

    /** Constant indicating a key press event */
    public static int KEY_PRESSED = 0;
    
    /** Constant indicating a key release event */
    public static int KEY_RELEASED = 1;

    /**
     * Legacy method, not used in current implementation.
     * @throws UnsupportedOperationException Always thrown since this method is not implemented
     */
    public static void FlappyBirds() {
        throw new UnsupportedOperationException("Not supported yet.");
    }
    
    /** Custom width for the game window */
    public int CUSTOM_WIDTH = 500;
    
    /** Custom height for the game window */
    public int CUSTOM_HEIGHT = 500;
    
    /** Main game thread that handles the game loop */
    private GameThread G_Thread;
    
    /** Static master width used by all game screens */
    public static int MASTER_WIDTH = 500;
    
    /** Static master height used by all game screens */
    public static int MASTER_HEIGHT = 500;
    
    /**
     * Constructs a default game screen with standard dimensions (500x500).
     * Initializes the game thread and screen properties.
     */
    public GameScreen() {
        InitThread();
        InitScreen();
        Image logo = new ImageIcon(this.getClass().getResource("/gamelogo.png")).getImage();
        setIconImage(logo);
        setTitle("Flappy Bird   -by Group 6 - SE1907");
    }
    
    /**
     * Registers an image resource with a specific ID for later retrieval.
     * 
     * Note: This method is a stub and does not currently implement any functionality.
     * 
     * @param id The unique identifier for the image
     * @param image The BufferedImage to register
     */
    public void RegisterImage(int id, BufferedImage image) {
        // Not implemented in this version
    }
    
    /**
     * Retrieves an image that was previously registered with the given ID.
     * 
     * Note: This method is a stub and currently always returns null.
     * 
     * @param id The unique identifier of the image to retrieve
     * @return The BufferedImage associated with the ID, or null if not found
     */
    public BufferedImage getImageWithID(int id) {
        return null;
    }
    
    /**
     * Constructs a game screen with custom dimensions.
     * Initializes the game thread and screen properties.
     *
     * @param w The desired width of the game window
     * @param h The desired height of the game window
     */
    public GameScreen(int w, int h) {
        setLocationByPlatform(true);
        this.CUSTOM_WIDTH = w;
        this.CUSTOM_HEIGHT = h;
        MASTER_WIDTH = CUSTOM_WIDTH;
        MASTER_HEIGHT = CUSTOM_HEIGHT;
        InitThread();
        InitScreen();
        Image logo = new ImageIcon(this.getClass().getResource("/gamelogo.png")).getImage();
        this.setIconImage(logo);
        setTitle("Flappy Bird   [by Group 6 - SE1907]");
    }
    
    /**
     * Initializes the JFrame properties for the game window.
     * Sets up window size, close behavior, and key listener.
     */
    private void InitScreen() {
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.addKeyListener(this);
        setSize(CUSTOM_WIDTH, CUSTOM_HEIGHT);
        setVisible(true);
    }
    
    /**
     * Starts the game loop by initiating the game thread.
     * Call this method after the game screen is fully set up.
     */
    public void BeginGame() {
        G_Thread.StartThread();
    }
    
    /**
     * Initializes the game thread and adds it to the frame.
     * The game thread handles the game loop timing and rendering.
     */
    private void InitThread() {
        G_Thread = new GameThread(this);
        add(G_Thread);
    }
    
    /**
     * KeyListener implementation for key typed events.
     * This method is empty as the framework uses keyPressed and keyReleased instead.
     *
     * @param e The key event
     */
    @Override
    public void keyTyped(KeyEvent e) {
        // Not used in this implementation
    }

    /**
     * KeyListener implementation for key pressed events.
     * Forwards the event to the abstract KEY_ACTION method with KEY_PRESSED flag.
     *
     * @param e The key event
     */
    @Override
    public void keyPressed(KeyEvent e) {
        KEY_ACTION(e, GameScreen.KEY_PRESSED);
    }

    /**
     * KeyListener implementation for key released events.
     * Forwards the event to the abstract KEY_ACTION method with KEY_RELEASED flag.
     *
     * @param e The key event
     */
    @Override
    public void keyReleased(KeyEvent e) {
        KEY_ACTION(e, GameScreen.KEY_RELEASED);
    }
    
    /**
     * Updates the game state based on the elapsed time.
     * Game logic such as physics, AI, and state changes should be implemented here.
     *
     * @param deltaTime The time elapsed since the last update in milliseconds
     */
    public abstract void GAME_UPDATE(long deltaTime);
    
    /**
     * Renders the game to the screen.
     * All drawing operations should be implemented here.
     *
     * @param g2 The Graphics2D context to draw on
     */
    public abstract void GAME_PAINT(Graphics2D g2);
    
    /**
     * Handles keyboard input events.
     * This method should implement game-specific responses to keyboard input.
     *
     * @param e The key event
     * @param Event The type of event (KEY_PRESSED or KEY_RELEASED)
     */
    public abstract void KEY_ACTION(KeyEvent e, int Event);
}
