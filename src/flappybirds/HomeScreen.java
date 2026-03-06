/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package flappybirds;

import java.awt.Font;
import java.awt.Image;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import flappybirds.ScoreManager.PlayerScore;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;

/**
 * Represents the main menu screen of the Flappy Bird game. This screen provides
 * options to start a new game, view rankings, see instructions, and learn about
 * the creators.
 *
 * @author Group 6 - SE1907
 */
public class HomeScreen extends javax.swing.JFrame {

    /**
     * The background image for the ranking/leaderboard screen.
     */
    private BufferedImage rankingBackground;

    /**
     * Constructs the HomeScreen, initializes all GUI components, and sets up
     * the main window properties.
     */
    public HomeScreen() {
        initComponents(); // Initializes components designed in the NetBeans GUI builder.

        // Configure the main window (JFrame) properties.
        Image logo = new ImageIcon(this.getClass().getResource("/gamelogo.png")).getImage();
        this.setIconImage(logo);
        this.setTitle("Flappy Bird");
        this.setLocationRelativeTo(null); // Center the window on the screen.
        this.setResizable(false);

        // Load the background image for the ranking screen.
        try {
            rankingBackground = ImageIO.read(new File("Assets/ranking.png"));
        } catch (IOException ex) {
            System.err.println("Error loading ranking background image: " + ex.getMessage());
            rankingBackground = null;
        }
    }

    /**
     * Handles the process of starting a new game after a difficulty is chosen.
     * It prompts the user for a name, validates it, and then launches the game.
     *
     * @param difficulty The difficulty level for the new game.
     */
    private void startGame(int difficulty) {
        // Loop indefinitely until a valid player name is entered or the user cancels.
        while (true) {
            String playerName = JOptionPane.showInputDialog(
                    this, "Enter your name:", "Player Name", JOptionPane.PLAIN_MESSAGE);

            // If the user clicks "Cancel" or closes the dialog, playerName will be null.
            if (playerName == null) {
                break; // Exit the loop and return to the main menu.
            }

            // Check if the name is empty after trimming whitespace.
            if (playerName.trim().isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name cannot be empty!", "Error", JOptionPane.ERROR_MESSAGE);
                continue; // Ask for the name again.
            }

            // Check if the player name already exists.
            if (PlayerDataManager.playerExists(playerName.trim())) {
                int choice = JOptionPane.showConfirmDialog(
                        this,
                        "Name '" + playerName.trim() + "' already exists. Do you want to continue with this player?",
                        "Confirm Player",
                        JOptionPane.YES_NO_OPTION
                );

                if (choice == JOptionPane.YES_OPTION) {
                    // If user agrees, start the game.
                    new FlappyBirds(playerName.trim(), difficulty) {
                    };
                    dispose(); // Close the HomeScreen.
                    break; // Exit the loop.
                } else {
                    // If user disagrees, loop again to ask for a different name.
                    continue;
                }
            } else {
                // If the name is new, start the game immediately.
                new FlappyBirds(playerName.trim(), difficulty) {
                };
                dispose(); // Close the HomeScreen.
                break; // Exit the loop.
            }
        }
    }

    /**
     * Displays a simple pop-up dialog with text-based instructions on how to
     * play.
     */
    private void showHowToPlay() {
        String message = "<html><body>"
                + "<h2>How to Play Flappy Bird</h2>"
                + "<p><b>Goal:</b> Control the bird to fly through the pipes without hitting them.</p>"
                + "<p><b>Controls:</b> Press <b>ANY KEY</b> to make the bird fly up.</p>"
                + "<p><b>Scoring:</b> Each time you pass a pair of pipes, you get 1 point.</p>"
                + "<p><b>Difficulty:</b> The game gets faster over time. Try to achieve the highest score!</p>"
                + "</body></html>";
        JOptionPane.showMessageDialog(this, message, "How to Play", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Displays a pop-up window showing the "About Us" image.
     */
    private void showAboutUs() {
        JFrame popup = new JFrame("About Us");
        popup.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        try {
            BufferedImage img = ImageIO.read(new File("Assets/aboutus.jpg"));
            JLabel imgLabel = new JLabel(new ImageIcon(img));
            popup.getContentPane().add(imgLabel);
            popup.pack(); // Resize window to fit the image
            popup.setResizable(false);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Cannot load about us image!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        popup.setLocationRelativeTo(this); // Center popup relative to the main window
        popup.setVisible(true);
    }

    /**
     * Dynamically replaces the main menu UI with a ranking/leaderboard screen.
     */
    private void showRanking() {
        java.util.List<ScoreManager.PlayerScore> highScores = ScoreManager.getHighScores(10);
        if (highScores.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No scores recorded yet!", "Ranking", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Clear all components from the current screen (e.g., Play, About Us buttons).
        getContentPane().removeAll();
        getContentPane().repaint();

        // Create a new panel for the ranking screen with a custom background.
        JPanel rankingPanel = new JPanel(null) { // Using null layout for manual component positioning
            @Override
            protected void paintComponent(Graphics g) {
                if (rankingBackground != null) {
                    g.drawImage(rankingBackground, 0, 0, getWidth(), getHeight(), null);
                } else {
                    super.paintComponent(g); // Fallback to default background if image fails to load
                }
            }
        };
        rankingPanel.setPreferredSize(new Dimension(835, 629));

        // Create and position the "LEADERBOARD" title.
////        JLabel title = new JLabel("LEADERBOARD", JLabel.CENTER);
//        title.setFont(new Font("Arial", Font.BOLD, 38));
//        title.setForeground(Color.YELLOW);
//        title.setBounds(0, 40, 835, 60);
//        rankingPanel.add(title);

        // Prepare data for the JTable.
        String[] columnNames = {"Rank", "Name", "Score"};
        Object[][] data = new Object[highScores.size()][3];
        for (int i = 0; i < highScores.size(); i++) {
            data[i][0] = i + 1;
            data[i][1] = highScores.get(i).getName();
            data[i][2] = highScores.get(i).getScore();
        }

        // Create and style the high scores table.
        javax.swing.JTable table = new javax.swing.JTable(data, columnNames);
        table.setFont(new Font("Arial", Font.BOLD, 20));
        table.setRowHeight(36);
        table.setEnabled(false); // Make table read-only
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 22));
        table.getTableHeader().setBackground(new Color(51, 102, 204));
        table.getTableHeader().setForeground(Color.RED);
        table.setBackground(new Color(0, 0, 0, 180)); // Semi-transparent black
        table.setForeground(Color.WHITE);
        ((javax.swing.table.DefaultTableCellRenderer) table.getDefaultRenderer(Object.class)).setHorizontalAlignment(javax.swing.SwingConstants.CENTER);

        // Add the table to a scroll pane for a nice border and potential scrolling.
        javax.swing.JScrollPane scrollPane = new javax.swing.JScrollPane(table);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.setBorder(javax.swing.BorderFactory.createLineBorder(Color.YELLOW, 6, true));
        scrollPane.setBounds(167, 250, 500, 180);
        rankingPanel.add(scrollPane);

        // Create and position the "Back" button.
        JButton backButton = new JButton("Back");
        backButton.setFont(new Font("Tahoma", Font.BOLD, 18));
        backButton.setBackground(new Color(51, 102, 204));
        backButton.setForeground(Color.WHITE);
        backButton.setBorder(javax.swing.BorderFactory.createLineBorder(new Color(102, 153, 255), 3, true));
        backButton.setBounds(685, 520, 120, 35);
        backButton.addActionListener(e -> {
            AudioManager.getInstance().playClick();
            // To return, create a new HomeScreen instance and close the current one.
            new HomeScreen().setVisible(true);
            dispose();
        });
        rankingPanel.add(backButton);

        // Set the new ranking panel as the main content of the window.
        setContentPane(rankingPanel);
        revalidate();
        repaint();
    }

    /**
     * Displays a pop-up window showing the "How To Play" image.
     */
    private void showHowToPlayImage() {
        JFrame popup = new JFrame("How To Play");
        popup.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        try {
            BufferedImage img = ImageIO.read(new File("Assets/howtoplay1.jpg"));
            JLabel imgLabel = new JLabel(new ImageIcon(img));
            popup.getContentPane().add(imgLabel);
            popup.pack(); // Resize window to fit the image
            popup.setResizable(false);
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Cannot load instruction image!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        popup.setLocationRelativeTo(this);
        popup.setVisible(true);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        btnBack = new javax.swing.JButton();
        btnPlay = new javax.swing.JButton();
        btnHowToPlay = new javax.swing.JButton();
        btnAboutUs = new javax.swing.JButton();
        btnRanking = new javax.swing.JButton();
        Quit = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setTitle("Flappy Bird   [by Group 6 - SE1907]");
        setCursor(new java.awt.Cursor(java.awt.Cursor.DEFAULT_CURSOR));
        setLocation(new java.awt.Point(0, 0));
        setLocationByPlatform(true);
        setMaximumSize(null);
        setMinimumSize(new java.awt.Dimension(835, 629));
        setPreferredSize(new java.awt.Dimension(839, 629));
        getContentPane().setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        btnBack.setBackground(new java.awt.Color(153, 153, 255));
        btnBack.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnBack.setForeground(new java.awt.Color(255, 255, 255));
        btnBack.setIcon(new javax.swing.ImageIcon(getClass().getResource("/flappybirds/QuitButton.png"))); // NOI18N
        btnBack.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        btnBack.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnBackActionPerformed(evt);
            }
        });
        getContentPane().add(btnBack, new org.netbeans.lib.awtextra.AbsoluteConstraints(740, 10, 85, 40));

        btnPlay.setBackground(new java.awt.Color(0, 102, 102));
        btnPlay.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnPlay.setForeground(new java.awt.Color(255, 255, 255));
        btnPlay.setIcon(new javax.swing.ImageIcon(getClass().getResource("/flappybirds/playButton.png"))); // NOI18N
        btnPlay.setToolTipText("");
        btnPlay.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        btnPlay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnPlayActionPerformed(evt);
            }
        });
        getContentPane().add(btnPlay, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 290, 170, 45));

        btnHowToPlay.setBackground(new java.awt.Color(153, 153, 255));
        btnHowToPlay.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnHowToPlay.setForeground(new java.awt.Color(255, 255, 255));
        btnHowToPlay.setIcon(new javax.swing.ImageIcon(getClass().getResource("/flappybirds/HowToPlayButtonn.png"))); // NOI18N
        btnHowToPlay.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        btnHowToPlay.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnHowToPlayActionPerformed(evt);
            }
        });
        getContentPane().add(btnHowToPlay, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 350, 170, 45));

        btnAboutUs.setBackground(new java.awt.Color(153, 153, 255));
        btnAboutUs.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnAboutUs.setForeground(new java.awt.Color(255, 255, 255));
        btnAboutUs.setIcon(new javax.swing.ImageIcon(getClass().getResource("/flappybirds/AboutUs.png"))); // NOI18N
        btnAboutUs.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        btnAboutUs.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnAboutUsActionPerformed(evt);
            }
        });
        getContentPane().add(btnAboutUs, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 410, 170, 45));

        btnRanking.setBackground(new java.awt.Color(153, 153, 255));
        btnRanking.setFont(new java.awt.Font("Tahoma", 1, 18)); // NOI18N
        btnRanking.setForeground(new java.awt.Color(255, 255, 255));
        btnRanking.setIcon(new javax.swing.ImageIcon(getClass().getResource("/flappybirds/RankingButton.png"))); // NOI18N
        btnRanking.setBorder(javax.swing.BorderFactory.createEmptyBorder(1, 1, 1, 1));
        btnRanking.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                btnRankingActionPerformed(evt);
            }
        });
        getContentPane().add(btnRanking, new org.netbeans.lib.awtextra.AbsoluteConstraints(280, 470, 170, 45));

        Quit.setBackground(new java.awt.Color(102, 255, 255));
        Quit.setIcon(new javax.swing.ImageIcon(getClass().getResource("/flappybirds/homescreen.png"))); // NOI18N
        getContentPane().add(Quit, new org.netbeans.lib.awtextra.AbsoluteConstraints(0, 0, -1, -1));

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnBackActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBackActionPerformed
        // TODO add your handling code here:
        AudioManager.getInstance().playClick();
        System.exit(0);
    }//GEN-LAST:event_btnBackActionPerformed

    private void btnPlayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPlayActionPerformed
        // TODO add your handling code here:
        AudioManager.getInstance().playClick();
        new DifficultyScreen().setVisible(true); 
        dispose(); 
    }//GEN-LAST:event_btnPlayActionPerformed

    private void btnHowToPlayActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnHowToPlayActionPerformed
        // TODO add your handling code here:
        AudioManager.getInstance().playClick();
        new HowToPlayScreen().setVisible(true);
        dispose();

    }//GEN-LAST:event_btnHowToPlayActionPerformed

    private void btnAboutUsActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAboutUsActionPerformed
        // TODO add your handling code here:
        AudioManager.getInstance().playClick();
        new AboutUsScreen().setVisible(true);
        dispose();
    }//GEN-LAST:event_btnAboutUsActionPerformed

    private void btnRankingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRankingActionPerformed
        AudioManager.getInstance().playClick();
        showRanking();
    }//GEN-LAST:event_btnRankingActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(HomeScreen.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(HomeScreen.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(HomeScreen.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(HomeScreen.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(HomeScreen.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }

        java.awt.EventQueue.invokeLater(() -> {
            new HomeScreen().setVisible(true);
        });
    }
    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel Quit;
    private javax.swing.JButton btnAboutUs;
    private javax.swing.JButton btnBack;
    private javax.swing.JButton btnHowToPlay;
    private javax.swing.JButton btnPlay;
    private javax.swing.JButton btnRanking;
    // End of variables declaration//GEN-END:variables
}
