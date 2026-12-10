/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.cardgame.ui;

/**
 *
 * @author unnud
 */

import com.mycompany.cardgame.engine.GameManager;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class MainMenuPanel extends JPanel {
    private final Runnable onStartGame;
    private final Consumer<Boolean> onSetBorderless;
    private final Supplier<Boolean> isBorderlessSupplier;
    private final BufferedImage backgroundImage;

    public MainMenuPanel(
            Runnable onStartGame,
            Consumer<Boolean> onSetBorderless,
            Supplier<Boolean> isBorderlessSupplier
    ) {
        this.onStartGame = onStartGame;
        this.onSetBorderless = onSetBorderless;
        this.isBorderlessSupplier = isBorderlessSupplier;
        this.backgroundImage = loadMenuBackground();

        this.setLayout(new GridBagLayout());
        this.setBackground(new Color(18, 15, 24));

        JPanel menuBox = new JPanel();
        menuBox.setLayout(new BoxLayout(menuBox, BoxLayout.Y_AXIS));
        menuBox.setBackground(new Color(22, 20, 28, 225));
        menuBox.setBorder(new EmptyBorder(32, 40, 32, 40));

        JLabel titleLabel = new JLabel("Card Dungeon Crawler", SwingConstants.CENTER);
        titleLabel.setForeground(new Color(255, 215, 115));
        titleLabel.setFont(new Font("Serif", Font.BOLD, 36));
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        menuBox.add(titleLabel);
        menuBox.add(Box.createVerticalStrut(28));

        JButton playButton = createStyledButton("Play", new Color(175, 75, 25), new Color(205, 95, 30));
        playButton.addActionListener(e -> {
            if (onStartGame != null) {
                onStartGame.run();
            }
        });
        menuBox.add(playButton);
        menuBox.add(Box.createVerticalStrut(14));

        JButton debugButton = createStyledButton("Debug Options", new Color(45, 50, 65), new Color(65, 75, 95));
        debugButton.addActionListener(e -> openDebugOptionsDialog());
        menuBox.add(debugButton);
        menuBox.add(Box.createVerticalStrut(14));

        JButton quitButton = createStyledButton("Quit", new Color(45, 50, 65), new Color(65, 75, 95));
        quitButton.addActionListener(e -> System.exit(0));
        menuBox.add(quitButton);

        this.add(menuBox);
    }

    private void openDebugOptionsDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(owner, "Debug Options", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);

        JPanel content = new JPanel(new GridLayout(0, 2, 12, 10));
        content.setBorder(new EmptyBorder(16, 18, 16, 18));

        JSpinner enemyCountSpinner = new JSpinner(new SpinnerNumberModel(GameManager.getEnemySpawnCount(), 0, 30, 1));
        JSpinner playerDmgBonusSpinner = new JSpinner(new SpinnerNumberModel(GameManager.getPlayerDamageBonus(), -10, 50, 1));
        JSpinner enemyDmgBonusSpinner = new JSpinner(new SpinnerNumberModel(GameManager.getEnemyDamageBonus(), -10, 50, 1));
        JSpinner tileDamageSpinner = new JSpinner(new SpinnerNumberModel(GameManager.getPlayerTrapDamage(), 0, 50, 1));
        JSpinner playerMaxHpSpinner = new JSpinner(new SpinnerNumberModel(GameManager.getPlayerMaxHealth(), 1, 200, 1));
        JSpinner enemyMaxHpSpinner = new JSpinner(new SpinnerNumberModel(GameManager.getEnemyMaxHealth(), 1, 200, 1));

        content.add(new JLabel("Enemy Count:"));
        content.add(enemyCountSpinner);

        content.add(new JLabel("Player Damage Bonus:"));
        content.add(playerDmgBonusSpinner);

        content.add(new JLabel("Enemy Damage Bonus:"));
        content.add(enemyDmgBonusSpinner);

        content.add(new JLabel("Tile (Trap) Damage:"));
        content.add(tileDamageSpinner);

        content.add(new JLabel("Player Max Health:"));
        content.add(playerMaxHpSpinner);

        content.add(new JLabel("Enemy Max Health:"));
        content.add(enemyMaxHpSpinner);

        JButton resetDefaultsBtn = new JButton("Reset Defaults");
        resetDefaultsBtn.addActionListener(e -> {
            enemyCountSpinner.setValue(3);
            playerDmgBonusSpinner.setValue(0);
            enemyDmgBonusSpinner.setValue(0);
            tileDamageSpinner.setValue(3);
            playerMaxHpSpinner.setValue(20);
            enemyMaxHpSpinner.setValue(15);
        });

        JButton saveBtn = new JButton("Save");
        saveBtn.addActionListener(e -> {
            int tileDmg = (Integer) tileDamageSpinner.getValue();
            GameManager.setEnemySpawnCount((Integer) enemyCountSpinner.getValue());
            GameManager.setPlayerDamageBonus((Integer) playerDmgBonusSpinner.getValue());
            GameManager.setEnemyDamageBonus((Integer) enemyDmgBonusSpinner.getValue());
            GameManager.setPlayerTrapDamage(tileDmg);
            GameManager.setEnemyTrapDamage(tileDmg);
            GameManager.setPlayerMaxHealth((Integer) playerMaxHpSpinner.getValue());
            GameManager.setEnemyMaxHealth((Integer) enemyMaxHpSpinner.getValue());
            dialog.dispose();
        });

        JButton cancelBtn = new JButton("Cancel");
        cancelBtn.addActionListener(e -> dialog.dispose());

        JPanel buttonRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttonRow.setBorder(new EmptyBorder(0, 18, 14, 18));
        buttonRow.add(resetDefaultsBtn);
        buttonRow.add(cancelBtn);
        buttonRow.add(saveBtn);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(content, BorderLayout.CENTER);
        wrapper.add(buttonRow, BorderLayout.SOUTH);

        dialog.setContentPane(wrapper);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    private JButton createStyledButton(String text, Color baseColor, Color hoverColor) {
        JButton button = new JButton(text);
        button.setPreferredSize(new Dimension(250, 44));
        button.setMinimumSize(new Dimension(250, 44));
        button.setMaximumSize(new Dimension(250, 44));
        button.setAlignmentX(Component.CENTER_ALIGNMENT);
        button.setFont(new Font("SansSerif", Font.BOLD, 14));
        button.setFocusPainted(false);
        button.setBackground(baseColor);
        button.setForeground(Color.WHITE);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(hoverColor);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
        });

        return button;
    }

    private BufferedImage loadMenuBackground() {
        List<String> candidates = List.of(
            "/images/dungeon_menu_bg.png",
            "/images/dungeon_menu_bg.jpg",
            "/images/temp_c9bc11_1.jpg",
            "/temp_c9bc11_1.jpg"
        );

        for (String path : candidates) {
            try (InputStream is = getClass().getResourceAsStream(path)) {
                if (is != null) {
                    BufferedImage img = ImageIO.read(is);
                    if (img != null) return img;
                }
            } catch (IOException ignored) {}
        }

        List<String> fileCandidates = List.of(
            "src/main/resources/images/dungeon_menu_bg.png",
            "src/main/resources/images/temp_c9bc11_1.jpg",
            "images/dungeon_menu_bg.png",
            "temp_c9bc11_1.jpg"
        );

        for (String filePath : fileCandidates) {
            File file = new File(filePath);
            if (file.exists() && file.isFile()) {
                try {
                    BufferedImage img = ImageIO.read(file);
                    if (img != null) return img;
                } catch (IOException ignored) {}
            }
        }

        return null;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g.create();
        int panelW = getWidth();
        int panelH = getHeight();

        if (backgroundImage != null) {
            int imgW = backgroundImage.getWidth();
            int imgH = backgroundImage.getHeight();

            double scale = Math.max((double) panelW / imgW, (double) panelH / imgH);
            int drawW = (int) Math.ceil(imgW * scale);
            int drawH = (int) Math.ceil(imgH * scale);
            int drawX = (panelW - drawW) / 2;
            int drawY = (panelH - drawH) / 2;

            g2d.drawImage(backgroundImage, drawX, drawY, drawW, drawH, null);
        } else {
            g2d.setColor(new Color(24, 20, 32));
            g2d.fillRect(0, 0, panelW, panelH);
        }

        RadialGradientPaint vignette = new RadialGradientPaint(
            new Point(panelW / 2, panelH / 2),
            Math.max(panelW, panelH) * 0.7f,
            new float[]{0.3f, 1.0f},
            new Color[]{new Color(0, 0, 0, 20), new Color(0, 0, 0, 140)}
        );
        g2d.setPaint(vignette);
        g2d.fillRect(0, 0, panelW, panelH);

        g2d.dispose();
    }
}