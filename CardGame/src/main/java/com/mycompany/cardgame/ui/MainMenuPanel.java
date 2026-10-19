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

import javax.swing.*;
import java.awt.*;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class MainMenuPanel extends JPanel {

    private final Consumer<Boolean> onToggleBorderless;
    private final Supplier<Boolean> isBorderlessSupplier;

    // Volume settings state (0 to 100%)
    private int musicVolume = 50;
    private int sfxVolume = 50;

    public MainMenuPanel(Runnable onStartGame, Consumer<Boolean> onToggleBorderless, Supplier<Boolean> isBorderlessSupplier) {
        this.onToggleBorderless = onToggleBorderless;
        this.isBorderlessSupplier = isBorderlessSupplier;

        this.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridx = 0;

        JLabel titleLabel = new JLabel("CARD-PLAYING DUNGEON CRAWLER");
        titleLabel.setFont(new Font("Serif", Font.BOLD, 22));
        gbc.gridy = 0;
        this.add(titleLabel, gbc);

        // Play Button
        JButton playButton = new JButton("Play Game");
        playButton.setPreferredSize(new Dimension(160, 40));
        playButton.addActionListener(e -> onStartGame.run());
        gbc.gridy = 1;
        this.add(playButton, gbc);

        // Options Button
        JButton optionsButton = new JButton("Options");
        optionsButton.setPreferredSize(new Dimension(160, 40));
        optionsButton.addActionListener(e -> showOptionsDialog());
        gbc.gridy = 2;
        this.add(optionsButton, gbc);
    }

    private void showOptionsDialog() {
        JDialog optionsDialog = new JDialog((Frame) null, "Game Options", true);
        optionsDialog.setLayout(new BorderLayout(10, 10));
        optionsDialog.setSize(340, 200);
        optionsDialog.setLocationRelativeTo(this);

        JPanel buttonsPanel = new JPanel(new GridLayout(3, 1, 10, 10));
        buttonsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JButton volumeBtn = new JButton("Volume Options");
        volumeBtn.addActionListener(e -> showVolumeOptionsDialog(optionsDialog));

        JButton visualBtn = new JButton("Visual Options");
        visualBtn.addActionListener(e -> showVisualOptionsDialog(optionsDialog));

        JButton gameBtn = new JButton("Game Options");
        gameBtn.addActionListener(e -> showGameOptionsDialog(optionsDialog));

        buttonsPanel.add(volumeBtn);
        buttonsPanel.add(visualBtn);
        buttonsPanel.add(gameBtn);

        optionsDialog.add(buttonsPanel, BorderLayout.CENTER);
        optionsDialog.setVisible(true);
    }

    private void showVolumeOptionsDialog(JDialog parentDialog) {
        JDialog volumeDialog = new JDialog(parentDialog, "Volume Options", true);
        volumeDialog.setLayout(new BorderLayout(10, 10));
        volumeDialog.setSize(380, 200);
        volumeDialog.setLocationRelativeTo(parentDialog);

        JPanel slidersPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        slidersPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Music Volume Slider
        JPanel musicPanel = new JPanel(new BorderLayout(5, 5));
        JLabel musicLabel = new JLabel(" Music Volume: ");
        JSlider musicSlider = new JSlider(0, 100, musicVolume);
        musicSlider.setMajorTickSpacing(25);
        musicSlider.setPaintTicks(true);
        musicSlider.setPaintLabels(true);
        musicSlider.addChangeListener(e -> musicVolume = musicSlider.getValue());
        musicPanel.add(musicLabel, BorderLayout.WEST);
        musicPanel.add(musicSlider, BorderLayout.CENTER);

        // SFX Volume Slider
        JPanel sfxPanel = new JPanel(new BorderLayout(5, 5));
        JLabel sfxLabel = new JLabel(" SFX Volume:    ");
        JSlider sfxSlider = new JSlider(0, 100, sfxVolume);
        sfxSlider.setMajorTickSpacing(25);
        sfxSlider.setPaintTicks(true);
        sfxSlider.setPaintLabels(true);
        sfxSlider.addChangeListener(e -> sfxVolume = sfxSlider.getValue());
        sfxPanel.add(sfxLabel, BorderLayout.WEST);
        sfxPanel.add(sfxSlider, BorderLayout.CENTER);

        slidersPanel.add(musicPanel);
        slidersPanel.add(sfxPanel);

        volumeDialog.add(slidersPanel, BorderLayout.CENTER);
        volumeDialog.setVisible(true);
    }

    private void showVisualOptionsDialog(JDialog parentDialog) {
        JDialog visualDialog = new JDialog(parentDialog, "Visual Options", true);
        visualDialog.setLayout(new BorderLayout(10, 10));
        visualDialog.setSize(320, 130);
        visualDialog.setLocationRelativeTo(parentDialog);

        JPanel contentPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        JCheckBox borderlessCheckBox = new JCheckBox("Borderless Windowed Mode");
        borderlessCheckBox.setSelected(isBorderlessSupplier.get());
        borderlessCheckBox.addActionListener(e -> onToggleBorderless.accept(borderlessCheckBox.isSelected()));
        contentPanel.add(borderlessCheckBox);

        visualDialog.add(contentPanel, BorderLayout.CENTER);
        visualDialog.setVisible(true);
    }

    private void showGameOptionsDialog(JDialog parentDialog) {
        JDialog gameDialog = new JDialog(parentDialog, "Game Options", true);
        gameDialog.setLayout(new BorderLayout(10, 10));
        gameDialog.setSize(400, 220);
        gameDialog.setLocationRelativeTo(parentDialog);

        JPanel mainPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        // Player Trap Damage Slider
        JPanel playerTrapPanel = new JPanel(new BorderLayout(5, 5));
        JLabel playerTrapLabel = new JLabel(" Player Trap Damage: ");
        JSlider playerTrapSlider = new JSlider(1, 10, GameManager.getPlayerTrapDamage());
        playerTrapSlider.setMajorTickSpacing(1);
        playerTrapSlider.setMinorTickSpacing(1);
        playerTrapSlider.setPaintTicks(true);
        playerTrapSlider.setPaintLabels(true);
        playerTrapSlider.setSnapToTicks(true);
        playerTrapSlider.addChangeListener(e -> GameManager.setPlayerTrapDamage(playerTrapSlider.getValue()));
        playerTrapPanel.add(playerTrapLabel, BorderLayout.WEST);
        playerTrapPanel.add(playerTrapSlider, BorderLayout.CENTER);

        // Enemy Trap Damage Slider
        JPanel enemyTrapPanel = new JPanel(new BorderLayout(5, 5));
        JLabel enemyTrapLabel = new JLabel(" Enemy Trap Damage:  ");
        JSlider enemyTrapSlider = new JSlider(1, 10, GameManager.getEnemyTrapDamage());
        enemyTrapSlider.setMajorTickSpacing(1);
        enemyTrapSlider.setMinorTickSpacing(1);
        enemyTrapSlider.setPaintTicks(true);
        enemyTrapSlider.setPaintLabels(true);
        enemyTrapSlider.setSnapToTicks(true);
        enemyTrapSlider.addChangeListener(e -> GameManager.setEnemyTrapDamage(enemyTrapSlider.getValue()));
        enemyTrapPanel.add(enemyTrapLabel, BorderLayout.WEST);
        enemyTrapPanel.add(enemyTrapSlider, BorderLayout.CENTER);

        mainPanel.add(playerTrapPanel);
        mainPanel.add(enemyTrapPanel);

        gameDialog.add(mainPanel, BorderLayout.CENTER);
        gameDialog.setVisible(true);
    }
}