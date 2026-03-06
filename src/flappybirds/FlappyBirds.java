package flappybirds;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.JOptionPane;
import pkg2dgamesframework.AFrameOnImage;
import pkg2dgamesframework.Animation;
import pkg2dgamesframework.GameScreen;

// Ensure these imports exist and are correct
//import javafx.scene.media.Media;
//import javafx.scene.media.MediaPlayer;
//import java.net.URL;
//import javafx.embed.swing.JFXPanel; 
import static pkg2dgamesframework.GameScreen.KEY_PRESSED;
import static pkg2dgamesframework.GameScreen.MASTER_HEIGHT;
import static pkg2dgamesframework.GameScreen.MASTER_WIDTH;

/**
 * Main game class for Flappy Bird implementation. Handles game loop, rendering,
 * physics, collision detection and game state management.
 *
 * @author Group 6 - SE1907
 */
public class FlappyBirds extends GameScreen implements MouseListener {

    /**
     * Bird sprite sheet image
     */
    private BufferedImage birds;

    /**
     * Current player name
     */
    private String playerName;

    /**
     * Flag to prevent duplicate score saving
     */
    private boolean isScoreSaved = false;

    /**
     * Game images: background, game over screen, game title
     */
    private Image background, gameover, gametitle;

    /**
     * Bird animation handler
     */
    private Animation bird_anim;

    /**
     * Gravity constant for bird physics
     */
    public static float g = 0.15f;

    /**
     * Player-controlled bird object
     */
    private Bird bird;

    /**
     * Group of pipe obstacles
     */
    private ChimneyGroup chimneyGroup;

    /**
     * Current player score
     */
    private int Point = 0;

    // Game state constants
    /**
     * Start screen state identifier
     */
    private int BEGIN_SCREEN = 0;

    /**
     * Active gameplay state identifier
     */
    private int GAMEPLAY_SCREEN = 1;

    /**
     * Game over screen state identifier
     */
    private int GAMEOVER_SCREEN = 2;

    /**
     * Shop screen state identifier
     */
    private int SHOP_SCREEN = 3;

    /**
     * Current active screen
     */
    private int CurrentScreen = BEGIN_SCREEN;

    // Game logic variables
    /**
     * Selected difficulty level (1=Easy, 2=Normal, 3=Hard)
     */
    private int initialDifficulty;

    /**
     * Current game speed
     */
    private float gameSpeed;

    /**
     * Original game speed before slow-down effect
     */
    private float originalGameSpeed;

    /**
     * Rate at which game speed increases over time
     */
    private final float speedIncreaseRate = 0.001f;

    /**
     * Flag indicating if player is currently immortal
     */
    private boolean isImmortal = false;

    /**
     * System time when immortality effect ends
     */
    private long immortalityEndTime = 0;

    /**
     * Flag indicating if game is currently slowed down
     */
    private boolean isSlowed = false;

    /**
     * System time when slow-down effect ends
     */
    private long slowDownEndTime = 0;

    // Button hitboxes for different screens
    /**
     * Rectangle defining the Play Again button
     */
    private Rectangle playAgainButtonRect;

    /**
     * Rectangle defining the Shop button
     */
    private Rectangle shopButtonRect;

    /**
     * Rectangle defining the Return to Menu button
     */
    private Rectangle returnToMenuButtonRect;

    /**
     * Rectangle defining the Upgrade Immortality button
     */
    private Rectangle upgradeImmortalRect;

    /**
     * Rectangle defining the Upgrade Slow Motion button
     */
    private Rectangle upgradeSlowRect;

    /**
     * Rectangle defining the Buy Extra Life button
     */
    private Rectangle buyLifeRect;

    /**
     * Rectangle defining the Back from Shop button
     */
    private Rectangle backFromShopRect;

    /**
     * Rectangle defining the Revive button
     */
    private Rectangle reviveButtonRect;

    /**
     * MediaPlayer for death sound
     */
    //private MediaPlayer deathPlayer;

    /**
     * Current bird rotation angle
     */
    private float birdRotation = 0f;

    // Pending buff flags
    /**
     * Flag for pending immortality power-up
     */
    private boolean pendingImmortal = false;

    /**
     * Flag for pending slow-down power-up
     */
    private boolean pendingSlow = false;

    /**
     * Flag for pending extra life power-up
     */
    private boolean pendingExtraLife = false;

    /**
     * Score at last revival point
     */
    private int lastRevivePoint = 0;

    // Bird revival position variables
    /**
     * X-position where bird died (for revival)
     */
    private float lastDeathPosX;

    /**
     * Y-position where bird died (for revival)
     */
    private float lastDeathPosY;

    // Gift notification variables
    /**
     * Current gift notification message
     */
    private String currentGiftMessage = "";

    /**
     * System time when gift message should stop displaying
     */
    private long giftMessageDisplayEndTime = 0;

    /**
     * Duration to display gift messages in milliseconds
     */
    private final long GIFT_MESSAGE_DURATION = 2000;

    /**
     * Main constructor for the game. Initializes the game with player name and
     * difficulty level.
     *
     * @param playerName Player's name for score tracking
     * @param difficulty Game difficulty (1=Easy, 2=Normal, 3=Hard)
     */
    public FlappyBirds(String playerName, int difficulty) {
        super(800, 600);
        this.playerName = playerName;
        this.initialDifficulty = difficulty;
        this.setLocationRelativeTo(null);

        PlayerDataManager.loadData(this.playerName);

        // Special case for developer mode
        if ("vhkgod999".equalsIgnoreCase(this.playerName)) {
            if (PlayerDataManager.getCoins() < 99999) {
                PlayerDataManager.addCoins(99999 - PlayerDataManager.getCoins());
                PlayerDataManager.saveData();
            }
        }

        try {
            birds = ImageIO.read(new File("Assets/bird_sprite.png"));
            gameover = ImageIO.read(new File("Assets/gameover.png"));
            gametitle = ImageIO.read(new File("Assets/gametitle.png"));
        } catch (IOException ex) {
            System.err.println("Error loading basic images: " + ex.getMessage());
        }

        loadRandomMap();

        bird_anim = new Animation(70);
        AFrameOnImage f;
        f = new AFrameOnImage(0, 0, 60, 60);
        bird_anim.AddFrame(f);
        f = new AFrameOnImage(60, 0, 60, 60);
        bird_anim.AddFrame(f);
        f = new AFrameOnImage(120, 0, 60, 60);
        bird_anim.AddFrame(f);
        f = new AFrameOnImage(60, 0, 60, 60);
        bird_anim.AddFrame(f);

        bird = new Bird(350, 250, 50, 50);

        int buttonWidth = 150;
        int buttonHeight = 50;
        int yOffsetButtons = 420;
        shopButtonRect = new Rectangle((MASTER_WIDTH / 2) - (buttonWidth / 2), yOffsetButtons, buttonWidth, buttonHeight);
        playAgainButtonRect = new Rectangle(shopButtonRect.x - buttonWidth - 20, yOffsetButtons, buttonWidth, buttonHeight);
        returnToMenuButtonRect = new Rectangle(shopButtonRect.x + buttonWidth + 20, yOffsetButtons, buttonWidth, buttonHeight);
        reviveButtonRect = new Rectangle(shopButtonRect.x, shopButtonRect.y - buttonHeight - 10, buttonWidth, buttonHeight);
        upgradeImmortalRect = new Rectangle(200, 200, 450, 50);
        upgradeSlowRect = new Rectangle(200, 270, 450, 50);
        buyLifeRect = new Rectangle(200, 340, 450, 50);
        backFromShopRect = new Rectangle(325, 450, 200, 50);

        BeginGame();
        addMouseListener(this);
    }

    /**
     * Alternative constructor with option to start game immediately.
     *
     * @param playerName Player's name
     * @param difficulty Game difficulty
     * @param startDirectly If true, skips start screen and begins gameplay
     */
    public FlappyBirds(String playerName, int difficulty, boolean startDirectly) {
        this(playerName, difficulty);
        if (startDirectly) {
            this.CurrentScreen = GAMEPLAY_SCREEN;
            resetGame();
        }
    }

    /**
     * Loads a random background and creates corresponding chimney group.
     * Randomizes the game environment on each new game.
     */
    private void loadRandomMap() {
        try {
            java.util.Random random = new java.util.Random();
            int totalBackgrounds = 3;
            int bgNumber = random.nextInt(totalBackgrounds) + 1;
            String bgFileName = "Assets/background" + bgNumber + ".png";
            background = ImageIO.read(new File(bgFileName));
            chimneyGroup = new ChimneyGroup(bgNumber, this.initialDifficulty);
        } catch (IOException ex) {
            System.err.println("Error loading map assets: " + ex.getMessage());
        }
    }

    /**
     * Sets the initial game speed based on difficulty level.
     *
     * @param difficulty The difficulty level (1-3)
     */
    private void setInitialSpeed(int difficulty) {
        switch (difficulty) {
            case 1:
                this.gameSpeed = 2.0f;
                break;
            case 2:
                this.gameSpeed = 3.0f;
                break;
            case 3:
                this.gameSpeed = 4.0f;
                break;
            default:
                this.gameSpeed = 2.0f;
                break;
        }
    }

    /**
     * Resets the game to starting state. Reinitializes bird position, score,
     * and active power-ups.
     */
    private void resetGame() {
        loadRandomMap();
        bird.setPos(350, 250);
        bird.setVt(0);
        bird.setLive(true);
        Point = 0;
        isScoreSaved = false;
        setInitialSpeed(this.initialDifficulty);
        lastRevivePoint = 0;

        if (pendingImmortal) {
            isImmortal = true;
            immortalityEndTime = System.currentTimeMillis() + PlayerDataManager.getImmortalityDuration();
            pendingImmortal = false;
        }
        if (pendingSlow) {
            isSlowed = true;
            originalGameSpeed = gameSpeed;
            gameSpeed = Math.max(1.5f, gameSpeed / 2);
            slowDownEndTime = System.currentTimeMillis() + PlayerDataManager.getSlowDuration();
            pendingSlow = false;
        }
    }

    /**
     * Revives the bird after death if player has extra lives. Positions the
     * bird slightly above its death location and activates temporary
     * immortality.
     */
    public void reviveBird() {
        bird.setLive(true);
        PlayerDataManager.useExtraLife();
        PlayerDataManager.saveData();
        bird.setPos(lastDeathPosX, lastDeathPosY - 50);
        bird.setVt(0);
        isScoreSaved = false;
        lastRevivePoint = Point;
        isImmortal = true;
        immortalityEndTime = System.currentTimeMillis() + 3500;

        if (pendingImmortal) {
            isImmortal = true;
            immortalityEndTime = System.currentTimeMillis() + PlayerDataManager.getImmortalityDuration();
            pendingImmortal = false;
        }
        if (pendingSlow) {
            isSlowed = true;
            originalGameSpeed = gameSpeed;
            gameSpeed = Math.max(1.5f, gameSpeed / 2);
            slowDownEndTime = System.currentTimeMillis() + PlayerDataManager.getSlowDuration();
            pendingSlow = false;
        }
        CurrentScreen = GAMEPLAY_SCREEN;
    }

    /**
     * Handles bird death event. Saves position for revival, triggers sound
     * effect, and saves score to leaderboard.
     */
    private void triggerDeath() {
        if (bird.getLive()) {
            lastDeathPosX = bird.getPosX();
            lastDeathPosY = bird.getPosY();
            bird.setLive(false);
            AudioManager.getInstance().playHit();

            if (!isScoreSaved) {
                int earned = Point - lastRevivePoint;
                if (earned > 0) {
                    System.out.println("Adding coins: " + earned);
                    PlayerDataManager.addCoins(earned);
                    PlayerDataManager.saveData();
                }
                ScoreManager.saveScore(this.playerName, this.Point);
                isScoreSaved = true;

                new GameOverScreen(this.playerName, this.initialDifficulty, this.Point, earned, this).setVisible(true);
                this.setVisible(false);
            }
        }
    }

    /**
     * Activates a gift power-up based on its type.
     *
     * @param type The gift type (score, slow, immortal, level down)
     */
    private void activateGift(int type) {
        String message = "";
        switch (type) {
            case Gift.TYPE_SCORE:
                AudioManager.getInstance().playG1();
                Point += PlayerDataManager.getScoreBonus();
                message = "Added " + PlayerDataManager.getScoreBonus() + " points!";
                break;
            case Gift.TYPE_SLOW:
                AudioManager.getInstance().playG2();
                isSlowed = true;
                originalGameSpeed = gameSpeed;
                gameSpeed = Math.max(1.5f, gameSpeed / 2);
                slowDownEndTime = System.currentTimeMillis() + PlayerDataManager.getSlowDuration();
                message = "Game slowed down!";
                break;
            case Gift.TYPE_IMMORTAL:
                AudioManager.getInstance().playG3();
                isImmortal = true;
                immortalityEndTime = System.currentTimeMillis() + PlayerDataManager.getImmortalityDuration();
                message = "You're immortal!";
                break;
            case Gift.TYPE_LEVEL_DOWN:
                AudioManager.getInstance().playG3();
                setInitialSpeed(1);
                message = "Game speed reduced!";
                break;
        }

        if (!message.isEmpty()) {
            currentGiftMessage = message;
            giftMessageDisplayEndTime = System.currentTimeMillis() + GIFT_MESSAGE_DURATION;
        }
    }

    /**
     * Main update method called by game loop. Handles movement, collision
     * detection, and game state changes.
     *
     * @param deltaTime Time elapsed since last update
     */
    @Override
    public void GAME_UPDATE(long deltaTime) {
        if (CurrentScreen == GAMEPLAY_SCREEN) {
            if (bird.getLive()) {
                bird_anim.Update_Me(deltaTime);
            }

            if (!isSlowed) {
                gameSpeed += speedIncreaseRate;
            }
            if (isImmortal && System.currentTimeMillis() > immortalityEndTime) {
                isImmortal = false;
            }
            if (isSlowed && System.currentTimeMillis() > slowDownEndTime) {
                isSlowed = false;
                gameSpeed = originalGameSpeed;
            }

            float targetRotation = bird.getIsFlying() ? -1.1f : 0.9f;
            float rotationSpeed = 0.08f;
            birdRotation += (targetRotation - birdRotation) * rotationSpeed;

            bird.update(deltaTime);
            chimneyGroup.update(gameSpeed, Point);

            Gift gift = chimneyGroup.getGift();
            if (gift != null && !gift.getIsCollected() && bird.getRect().intersects(gift.getRect())) {
                activateGift(gift.getType());
                gift.setIsCollected(true);
            }

            if (!isImmortal && bird.getLive()) {
                for (int i = 0; i < ChimneyGroup.SIZE; i++) {
                    if (bird.getRect().intersects(chimneyGroup.getChimney(i).getRect())) {
                        triggerDeath();
                        CurrentScreen = GAMEOVER_SCREEN;
                        return;
                    }
                }
                // Ground collision detection
                if (bird.getPosY() + bird.getRect().height > chimneyGroup.getYGround()) {
                    triggerDeath();
                    CurrentScreen = GAMEOVER_SCREEN;
                    return;
                }
            }
            // Ground collision even after death (to prevent bird falling through ground)
            if (!bird.getLive() && bird.getPosY() + bird.getRect().height >= chimneyGroup.getYGround() - 10) {
                CurrentScreen = GAMEOVER_SCREEN;
            }

            if (bird.getLive()) {
                for (int i = 0; i < ChimneyGroup.SIZE; i++) {
                    if (bird.getPosX() > chimneyGroup.getChimney(i).getPosX() && !chimneyGroup.getChimney(i).getIsBehindBird() && i % 2 != 0) {
                        Point++;
                        AudioManager.getInstance().playScore();
                        chimneyGroup.getChimney(i).setIsBehindBird(true);
                        chimneyGroup.getChimney(i - 1).setIsBehindBird(true);
                    }
                }
            }
        }
    }

    /**
     * Main rendering method called by game loop. Draws game elements, UI, and
     * notifications.
     *
     * @param g2 Graphics context for drawing
     */
    @Override
    public void GAME_PAINT(Graphics2D g2) {
        g2.drawImage(background, 0, 0, MASTER_WIDTH, MASTER_HEIGHT, null);
        chimneyGroup.paint(g2); // This draws both pipes and ground

        if (isImmortal) {
            g2.setColor(new Color(255, 255, 0, 100));
            g2.fillOval((int) bird.getPosX() - 10, (int) bird.getPosY() - 10, bird.getRect().width + 20, bird.getRect().height + 20);
        }

        bird_anim.PaintAnims((int) bird.getPosX(), (int) bird.getPosY(), birds, g2, 0, birdRotation);

        if (CurrentScreen == BEGIN_SCREEN) {
            drawBeginUI(g2);
        }

        g2.setColor(Color.RED);
        g2.setFont(new Font("Arial", Font.BOLD, 22));
        g2.drawString("Score: " + Point, 20, 40);

        if (System.currentTimeMillis() < giftMessageDisplayEndTime) {
            g2.setColor(Color.YELLOW);
            g2.setFont(new Font("Arial", Font.BOLD, 28));
            int textWidth = g2.getFontMetrics().stringWidth(currentGiftMessage);
            g2.drawString(currentGiftMessage, (MASTER_WIDTH - textWidth) / 2, 100);
        }

        if (chimneyGroup.isWarningOnScreen()) {
            String warningMessage = "Cảnh báo: Ống sắp di chuyển!";
            g2.setColor(Color.ORANGE);
            g2.setFont(new Font("Arial", Font.BOLD, 32));
            int textWidth = g2.getFontMetrics().stringWidth(warningMessage);
            // Vẽ chữ ở giữa màn hình, phía trên một chút
            g2.drawString(warningMessage, (MASTER_WIDTH - textWidth) / 2, 150);
        }
    }

    /**
     * Draws the start screen UI elements.
     *
     * @param g2 Graphics context for drawing
     */
    private void drawBeginUI(Graphics2D g2) {
        g2.drawImage(gametitle, 250, 200, null);
        g2.setColor(Color.black);
        g2.setFont(new Font("Arial", Font.BOLD, 24));
        g2.drawString("PRESS ANY KEY TO START", 250, 450);
    }

    /**
     * Handles keyboard input events.
     *
     * @param e KeyEvent object
     * @param Event Key action type (pressed, released, etc)
     */
    @Override
    public void KEY_ACTION(KeyEvent e, int Event) {
        if (Event == KEY_PRESSED && CurrentScreen == BEGIN_SCREEN) {
            CurrentScreen = GAMEPLAY_SCREEN;
            resetGame();
        } else if (Event == KEY_PRESSED && CurrentScreen == GAMEPLAY_SCREEN) {
            if (bird.getLive()) {
                bird.fly();
                AudioManager.getInstance().playFly();
            }
        }
    }

    /**
     * Handles mouse press events for buttons.
     *
     * @param e MouseEvent object
     */
    @Override
    public void mousePressed(MouseEvent e) {
        if (CurrentScreen == GAMEOVER_SCREEN) {
            if (PlayerDataManager.getExtraLives() > 0 && reviveButtonRect.contains(e.getPoint())) {
                reviveBird();
                return;
            }
            if (playAgainButtonRect.contains(e.getPoint())) {
                pendingExtraLife = false;
                resetGame();
                CurrentScreen = GAMEPLAY_SCREEN;
                return;
            } else if (shopButtonRect.contains(e.getPoint())) {
                CurrentScreen = SHOP_SCREEN;
            } else if (returnToMenuButtonRect.contains(e.getPoint())) {
                new HomeScreen().setVisible(true);
                dispose();
            }
        } else if (CurrentScreen == SHOP_SCREEN) {
            int immortalLevel = PlayerDataManager.getUpgradeLevel(PlayerDataManager.IMMORTAL_LEVEL_KEY);
            if (upgradeImmortalRect.contains(e.getPoint()) && PlayerDataManager.spendCoins(50 * immortalLevel)) {
                PlayerDataManager.levelUp(PlayerDataManager.IMMORTAL_LEVEL_KEY);
                PlayerDataManager.saveData();
                pendingImmortal = true;
            }

            int slowLevel = PlayerDataManager.getUpgradeLevel(PlayerDataManager.SLOW_LEVEL_KEY);
            if (upgradeSlowRect.contains(e.getPoint()) && PlayerDataManager.spendCoins(30 * slowLevel)) {
                PlayerDataManager.levelUp(PlayerDataManager.SLOW_LEVEL_KEY);
                PlayerDataManager.saveData();
                pendingSlow = true;
            }

            if (buyLifeRect.contains(e.getPoint()) && PlayerDataManager.spendCoins(100)) {
                PlayerDataManager.buyExtraLife();
                PlayerDataManager.saveData();
                pendingExtraLife = true;
            }

            if (backFromShopRect.contains(e.getPoint())) {
                CurrentScreen = GAMEOVER_SCREEN;
            }
        }
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mouseReleased(MouseEvent e) {
    }

    @Override
    public void mouseEntered(MouseEvent e) {
    }

    @Override
    public void mouseExited(MouseEvent e) {
    }
}
