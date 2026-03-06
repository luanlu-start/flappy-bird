package flappybirds;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Random;
import javax.imageio.ImageIO;
import pkg2dgamesframework.QueueList;

/**
 * Manages the group of pipe obstacles in the Flappy Bird game. This class
 * handles the creation, movement, and rendering of pipes, ground elements, and
 * collectible gifts.
 *
 * @author Group 6 - SE1907
 */
public class ChimneyGroup {

    /**
     * Queue holding all pipe objects (both top and bottom).
     */
    private QueueList<Chimney> chimneys;

    /**
     * Images for the bottom pipe, top pipe, gift, and ground.
     */
    private BufferedImage chimneyImage_bottom, chimneyImage_top, giftImage, chimneyImage_ground;

    /**
     * Total number of pipe objects (both top and bottom).
     */
    public static int SIZE = 6;

    /**
     * Default Y-position of the top pipe.
     */
    private int topChimneyY = -350;

    /**
     * Default Y-position of the bottom pipe.
     */
    private int bottomChimneyY = 200;

    /**
     * Current collectible gift object.
     */
    private Gift gift;

    /**
     * Counter for pipe pairs passed, used to determine gift appearance.
     */
    private int pipeCounter = 0;

    /**
     * Number of pipe pairs that must pass before a new gift appears.
     */
    private final int GIFT_INTERVAL = 5;

    /**
     * Initial difficulty level of the game (1-Easy, 2-Normal, 3-Hard).
     */
    private int initialDifficulty;

    /**
     * X-positions for the two ground image segments to create a smooth
     * scrolling effect.
     */
    private float groundX1, groundX2;

    /**
     * Y-position of the ground.
     */
    private int groundY;

    // ================== VARIABLES FOR PIPE ANIMATION ==================
    /**
     * The current gap size between the top and bottom pipes.
     */
    private int currentGap = 160;

    /**
     * Flag to check if the conditions to start the animation have been met.
     */
    private static boolean animationTriggered = false;

    /**
     * The timestamp when the animation warning delay begins.
     */
    private static long animationDelayStartTime = 0;

    /**
     * The 3-second delay before the pipe closing animation starts.
     */
    private static final long ANIMATION_DELAY = 3000;

    /**
     * Flag to indicate if the on-screen warning message should be displayed.
     */
    private boolean showWarningOnScreen = false;

    /**
     * Timestamp when the on-screen warning message should disappear.
     */
    private long warningDisplayEndTime = 0;

    /**
     * Duration to display the warning message on screen (in milliseconds).
     */
    private static final long WARNING_DURATION = 3000;
    // ====================================================================

    /**
     * Gets a chimney object at the specified index from the queue.
     *
     * @param i The index of the chimney to retrieve.
     * @return The Chimney object at the given index.
     */
    public Chimney getChimney(int i) {
        return chimneys.get(i);
    }

    /**
     * Gets the current active gift object.
     *
     * @return The current Gift object, or null if no gift is active.
     */
    public Gift getGift() {
        return gift;
    }

    /**
     * Gets the Y-coordinate of the ground for collision detection.
     *
     * @return The integer Y-coordinate of the ground.
     */
    public int getYGround() {
        return this.groundY;
    }

    /**
     * Generates a random Y-offset for placing new pipes.
     *
     * @return A random integer value for the Y-offset.
     */
    public int getRandomY() {
        Random random = new Random();
        return random.nextInt(10) * 35;
    }

    /**
     * Checks if the on-screen warning message is currently active.
     *
     * * @return true if the warning should be displayed, false otherwise.
     */
    public boolean isWarningOnScreen() {
        return this.showWarningOnScreen;
    }

    /**
     * Creates a new ChimneyGroup with a specified map type and difficulty.
     *
     * @param mapType The map/theme type (1-3), which affects visual assets.
     * @param initialDifficulty The initial difficulty level (1-3).
     */
    public ChimneyGroup(int mapType, int initialDifficulty) {
        this.initialDifficulty = initialDifficulty;
        try {
            giftImage = ImageIO.read(new File("Assets/gift.png"));
            String bottomPipeFile = "Assets/pipe" + mapType + "_bottom.png";
            String topPipeFile = "Assets/pipe" + mapType + "_top.png";
            String groundFile = "Assets/ground" + mapType + ".png";

            chimneyImage_ground = ImageIO.read(new File(groundFile));
            chimneyImage_bottom = ImageIO.read(new File(bottomPipeFile));
            chimneyImage_top = ImageIO.read(new File(topPipeFile));
        } catch (IOException ex) {
            System.err.println("Error loading images: " + ex.getMessage());
        }

        // Initialize ground positions for scrolling
        groundX1 = 0;
        groundY = 500;
        groundX2 = groundX1 + 800; // Assuming ground image width is 800px

        chimneys = new QueueList<>();
        resetChimneys();
    }

    /**
     * Resets all pipes and animation states to their initial values. Called at
     * the start of a new game.
     */
    public void resetChimneys() {
        chimneys.clear();
        pipeCounter = 0;
        gift = null;

        // Reset animation and warning states
        animationTriggered = false;
        currentGap = 160; // Reset gap to default
        showWarningOnScreen = false;

        // Create the initial set of pipes
        for (int i = 0; i < SIZE / 2; i++) {
            int deltaY = getRandomY();
            int initialDistance = 830 + i * 300;
            Chimney cnBottom = new Chimney(initialDistance, bottomChimneyY + deltaY, 74, 400);
            Chimney cnTop = new Chimney(initialDistance, topChimneyY + deltaY, 74, 400);
            chimneys.push(cnBottom);
            chimneys.push(cnTop);
        }
    }

    /**
     * Updates the positions and states of all pipes, gifts, and ground
     * elements.
     *
     * @param gameSpeed The current horizontal speed of the game.
     * @param score The current player score, used to trigger events.
     */
    public void update(float gameSpeed, int score) {

        // Turn off the warning message after its duration expires
        if (showWarningOnScreen && System.currentTimeMillis() > warningDisplayEndTime) {
            showWarningOnScreen = false;
        }

        // Update ground positions for a scrolling effect
        groundX1 -= gameSpeed;
        groundX2 -= gameSpeed;
        if (groundX1 <= -800) {
            groundX1 = groundX2 + 800;
        }
        if (groundX2 <= -800) {
            groundX2 = groundX1 + 800;
        }

        // --- Pipe Closing Animation Logic ---
        boolean isHard = (initialDifficulty == 3);

        // Trigger the animation warning once when the score threshold is met
        if (!animationTriggered && ((score >= 40) || (isHard && score >= 20))) {
            animationTriggered = true;
            animationDelayStartTime = System.currentTimeMillis();
            System.out.println("Warning: Pipes will start moving in 3 seconds!");

            // Activate the on-screen warning message
            showWarningOnScreen = true;
            warningDisplayEndTime = System.currentTimeMillis() + WARNING_DURATION;
        }

        // Check if the animation should be active (i.e., after the 3-second delay)
        boolean shouldAnimateGap = animationTriggered
                && (System.currentTimeMillis() - animationDelayStartTime > ANIMATION_DELAY);

        int minSafeGap = 80; // Minimum safe gap, adjustable
        int normalGap = 160;

        if (shouldAnimateGap) {
            // Create a smooth opening/closing effect using a sine wave
            double oscillation = Math.sin(System.currentTimeMillis() / 2000.0); // Cycle of about 4 seconds
            int gapRange = normalGap - minSafeGap;
            currentGap = (int) (minSafeGap + (gapRange / 2.0) + (oscillation * gapRange / 2.0));

            // Ensure the gap is never smaller than the minimum safe gap
            if (currentGap < minSafeGap) {
                currentGap = minSafeGap;
            }
        } else {
            currentGap = normalGap; // Keep the gap normal if not animating
        }

        // --- Vertical Pipe Movement Logic ---
        // Determine if pipes should move up and down based on difficulty and score
        int moveThreshold;
        switch (initialDifficulty) {
            case 1:
                moveThreshold = 20;
                break;
            case 2:
                moveThreshold = 10;
                break;
            default:
                moveThreshold = 0;
                break; // Case 3 (Hard) and others
        }
        boolean shouldMove = (score >= moveThreshold);

        // Apply the dynamic gap animation to all existing pipes
        if (shouldAnimateGap) {
            for (int i = 0; i < SIZE; i += 2) {
                if (i + 1 < chimneys.size()) {
                    Chimney bottomPipe = chimneys.get(i);
                    Chimney topPipe = chimneys.get(i + 1);

                    // Find the vertical center point of the original gap
                    float centerY = (bottomPipe.getPosY() + (topPipe.getPosY() + 400)) / 2.0f;

                    // Reposition pipes around the center with the new dynamic gap
                    bottomPipe.setPosY(centerY + currentGap / 2.0f);
                    topPipe.setPosY(centerY - 400 - currentGap / 2.0f);
                }
            }
        }

        // Update all individual pipe positions (horizontal and vertical oscillation)
        for (int i = 0; i < SIZE; i++) {
            chimneys.get(i).update(gameSpeed, shouldMove);
        }

        // Update gift position if it exists
        if (gift != null && !gift.getIsCollected()) {
            gift.update(gameSpeed);
        }

        // Recycle pipes that have moved off-screen
        if (chimneys.get(0).getPosX() < -74) {
            pipeCounter++;
            int deltaY = getRandomY();
            Chimney cn_bottom = chimneys.pop();
            Chimney cn_top = chimneys.pop();

            // Calculate a new position for the recycled pipes
            Random random = new Random();
            int randomDistance = 280 + random.nextInt(100);
            float newPipeX = chimneys.get(3).getPosX() + randomDistance;

            // Set the new pipe positions using the current dynamic gap
            int centerY = (bottomChimneyY + deltaY + topChimneyY + deltaY + 400) / 2;

            cn_bottom.setPosX(newPipeX);
            cn_bottom.setPosY(centerY + currentGap / 2.0f);
            cn_bottom.setIsBehindBird(false);

            cn_top.setPosX(newPipeX);
            cn_top.setPosY(centerY - 400 - currentGap / 2.0f);
            cn_top.setIsBehindBird(false);

            chimneys.push(cn_bottom);
            chimneys.push(cn_top);

            // Create a new gift after a set number of pipes have passed
            if (pipeCounter >= GIFT_INTERVAL) {
                pipeCounter = 0;
                int giftType = random.nextInt(4) + 1;
                float giftY = cn_top.getPosY() + cn_top.getRect().height + 60;
                gift = new Gift((int) newPipeX + 27, (int) giftY, 30, 30, giftType);
            }
        }
    }

    /**
     * Renders all pipes, gifts, and ground elements to the screen.
     *
     * @param g2 The Graphics2D context to draw on.
     */
    public void paint(Graphics2D g2) {
        // Draw all pipes
        for (int i = 0; i < SIZE; i++) {
            if (i % 2 == 0) {
                g2.drawImage(chimneyImage_bottom, (int) chimneys.get(i).getPosX(), (int) chimneys.get(i).getPosY(), null);
            } else {
                g2.drawImage(chimneyImage_top, (int) chimneys.get(i).getPosX(), (int) chimneys.get(i).getPosY(), null);
            }
        }

        // Draw the gift if it exists and hasn't been collected
        if (gift != null && !gift.getIsCollected()) {
            g2.drawImage(giftImage, (int) gift.getPosX(), (int) gift.getPosY(), gift.getRect().width, gift.getRect().height, null);
        }

        // Draw the two ground images for a seamless scrolling effect
        if (chimneyImage_ground != null) {
            g2.drawImage(chimneyImage_ground, (int) groundX1, groundY, null);
            g2.drawImage(chimneyImage_ground, (int) groundX2, groundY, null);
        }
    }
}
