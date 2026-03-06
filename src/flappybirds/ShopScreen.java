package flappybirds;

import java.awt.Color;
import java.awt.Font;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.BorderFactory;

/**
 * Represents the in-game shop screen where players can spend coins to purchase
 * upgrades and extra lives. This screen is typically accessed from the
 * GameOverScreen.
 * @author Group 6 - SE1907
 */
public class ShopScreen extends JFrame {

    /**
     * The name of the current player.
     */
    private String playerName;

    /**
     * The difficulty level of the last game played.
     */
    private int difficulty;

    /**
     * A reference to the GameOverScreen that opened this shop, to return to it.
     */
    private GameOverScreen gameOverScreen;

    /**
     * Label to display the player's current coin balance.
     */
    private JLabel coinsLabel;

    /**
     * Label to display the current level and cost of the Immortality upgrade.
     */
    private JLabel immortalLabel;

    /**
     * Label to display the current level and cost of the Slow Motion upgrade.
     */
    private JLabel slowLabel;

    /**
     * Label to display the cost and quantity of extra lives owned.
     */
    private JLabel livesLabel;

    /**
     * Constructs a new ShopScreen.
     *
     * @param playerName The name of the current player.
     * @param difficulty The difficulty of the game session.
     * @param gameOverScreen A reference to the parent GameOverScreen to allow
     * returning to it.
     */
    public ShopScreen(String playerName, int difficulty, GameOverScreen gameOverScreen) {
        this.playerName = playerName;
        this.difficulty = difficulty;
        this.gameOverScreen = gameOverScreen; // Store the reference to the previous screen

        // Load player data to ensure UI shows correct values
        PlayerDataManager.loadData(this.playerName);

        // --- Frame Setup ---
        setTitle("Upgrade Shop");
        setSize(850, 620);
        setLocationRelativeTo(null);
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(null);

        Image logo = new ImageIcon(this.getClass().getResource("/gamelogo.png")).getImage();
        this.setIconImage(logo);

        // --- UI Component Creation ---
        Font titleFont = new Font("Segoe UI", Font.BOLD, 36);
        Font infoFont = new Font("Segoe UI", Font.BOLD, 20);
        Font buttonFont = new Font("Segoe UI", Font.BOLD, 14);

        JLabel shopTitle = new JLabel();
        shopTitle.setFont(titleFont);
        shopTitle.setForeground(Color.YELLOW);
        shopTitle.setBounds(0, 50, 850, 50);

        coinsLabel = new JLabel();
        coinsLabel.setFont(infoFont);
        coinsLabel.setForeground(Color.WHITE);
        coinsLabel.setBounds(0, 120, 850, 30);
        coinsLabel.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        // --- Upgrade Items ---
        immortalLabel = new JLabel();
        immortalLabel.setFont(infoFont);
        immortalLabel.setForeground(Color.WHITE);
        immortalLabel.setBounds(150, 200, 400, 30);
        immortalLabel.setOpaque(true);
        immortalLabel.setBackground(new Color(40, 40, 80));
        immortalLabel.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));

        JButton btnUpgradeImmortal = new JButton("Upgrade");
        btnUpgradeImmortal.setFont(buttonFont);
        btnUpgradeImmortal.setBounds(550, 200, 150, 30);
        btnUpgradeImmortal.setBackground(new Color(60, 60, 120));
        btnUpgradeImmortal.setForeground(Color.WHITE);
        btnUpgradeImmortal.setBorder(BorderFactory.createLineBorder(Color.YELLOW, 2));

        slowLabel = new JLabel();
        slowLabel.setFont(infoFont);
        slowLabel.setForeground(Color.WHITE);
        slowLabel.setBounds(150, 270, 400, 30);
        slowLabel.setOpaque(true);
        slowLabel.setBackground(new Color(40, 40, 80));
        slowLabel.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));

        JButton btnUpgradeSlow = new JButton("Upgrade");
        btnUpgradeSlow.setFont(buttonFont);
        btnUpgradeSlow.setBounds(550, 270, 150, 30);
        btnUpgradeSlow.setBackground(new Color(60, 60, 120));
        btnUpgradeSlow.setForeground(Color.WHITE);
        btnUpgradeSlow.setBorder(BorderFactory.createLineBorder(Color.CYAN, 2));

        livesLabel = new JLabel();
        livesLabel.setFont(infoFont);
        livesLabel.setForeground(Color.WHITE);
        livesLabel.setBounds(150, 340, 400, 30);
        livesLabel.setOpaque(true);
        livesLabel.setBackground(new Color(40, 40, 80));
        livesLabel.setBorder(BorderFactory.createLineBorder(Color.GREEN, 2));

        JButton btnBuyLife = new JButton("Buy Extra Life");
        btnBuyLife.setFont(buttonFont);
        btnBuyLife.setBounds(550, 340, 150, 30);
        btnBuyLife.setBackground(new Color(60, 60, 120));
        btnBuyLife.setForeground(Color.WHITE);
        btnBuyLife.setBorder(BorderFactory.createLineBorder(Color.GREEN, 2));

        // --- Return Button ---
        JButton btnReturn = new JButton("RETURN");
        btnReturn.setFont(buttonFont);
        btnReturn.setBounds(350, 450, 150, 40);
        btnReturn.setBackground(new Color(200, 50, 50));
        btnReturn.setForeground(Color.WHITE);
        btnReturn.setBorder(BorderFactory.createLineBorder(Color.WHITE, 2));

        JLabel backgroundLabel = new JLabel();
        backgroundLabel.setIcon(new ImageIcon(getClass().getResource("/flappybirds/ShopScreen.png")));
        backgroundLabel.setBounds(0, 0, 850, 600);

        // --- Assigning Actions to Buttons ---
        btnUpgradeImmortal.addActionListener(e -> {
            int currentLevel = PlayerDataManager.getUpgradeLevel(PlayerDataManager.IMMORTAL_LEVEL_KEY);
            if (PlayerDataManager.spendCoins(50 * currentLevel) && PlayerDataManager.levelUp(PlayerDataManager.IMMORTAL_LEVEL_KEY)) {AudioManager.getInstance().playClick();
                PlayerDataManager.saveData();
                AudioManager.getInstance().playOK();
               
            }
        });

        btnUpgradeSlow.addActionListener(e -> {
            int currentLevel = PlayerDataManager.getUpgradeLevel(PlayerDataManager.SLOW_LEVEL_KEY);
            if (PlayerDataManager.spendCoins(30 * currentLevel) && PlayerDataManager.levelUp(PlayerDataManager.SLOW_LEVEL_KEY)) {AudioManager.getInstance().playClick();
                PlayerDataManager.saveData();
                AudioManager.getInstance().playOK();
               
                updateUI();
            }
        });

        btnBuyLife.addActionListener(e -> {
            if (PlayerDataManager.spendCoins(100) && PlayerDataManager.buyExtraLife()) {AudioManager.getInstance().playClick();
                PlayerDataManager.saveData();
                AudioManager.getInstance().playOK();
                
                updateUI();
            }
        });

        // This action listener allows returning to the previous screen
        btnReturn.addActionListener(e -> {
            AudioManager.getInstance().playOK();
            // Show the saved GameOverScreen again
            this.gameOverScreen.setVisible(true);
            // Close the Shop screen
            dispose();
        });

        // --- Add all components to the Frame ---
        add(shopTitle);
        add(coinsLabel);
        add(immortalLabel);
        add(btnUpgradeImmortal);
        add(slowLabel);
        add(btnUpgradeSlow);
        add(livesLabel);
        add(btnBuyLife);
        add(btnReturn);
        add(backgroundLabel);

        updateUI(); // Initial UI update
    }

    /**
     * Updates all labels in the UI to reflect the current player data. This
     * should be called after any purchase or upgrade.
     */
    private void updateUI() {
        coinsLabel.setText("Your Coins: " + PlayerDataManager.getCoins());

        int immortalLevel = PlayerDataManager.getUpgradeLevel(PlayerDataManager.IMMORTAL_LEVEL_KEY);
        immortalLabel.setText("Immortality Lvl " + immortalLevel + " (Cost: " + (50 * immortalLevel) + ")");

        int slowLevel = PlayerDataManager.getUpgradeLevel(PlayerDataManager.SLOW_LEVEL_KEY);
        slowLabel.setText("Slow Motion Lvl " + slowLevel + " (Cost: " + (30 * slowLevel) + ")");

        livesLabel.setText("Extra Life (Cost: 100) - Owned: " + PlayerDataManager.getExtraLives());
    }
}
