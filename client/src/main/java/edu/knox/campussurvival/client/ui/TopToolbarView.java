package edu.knox.campussurvival.client.ui;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.FlowLayout;

public class TopToolbarView extends JPanel {
    private final JTextField playerNameField = new JTextField("Ahsan", 12);
    private final JComboBox<String> difficultyBox = new JComboBox<>(new String[]{"EASY", "NORMAL", "HARD"});
    private final JButton startButton = new JButton("Start");
    private final JButton saveButton = new JButton("Save");
    private final JButton loadButton = new JButton("Load");
    private final JButton refreshButton = new JButton("Refresh Stats");
    private final JButton endDayButton = new JButton("End Day");
    private final JButton leaderboardButton = new JButton("Leaderboard");

    public TopToolbarView() {
        super(new FlowLayout(FlowLayout.LEFT));
        difficultyBox.setSelectedItem("NORMAL");
        add(new JLabel("Player"));
        add(playerNameField);
        add(new JLabel("Difficulty"));
        add(difficultyBox);
        add(startButton);
        add(saveButton);
        add(loadButton);
        add(refreshButton);
        add(endDayButton);
        add(leaderboardButton);
        setGameButtonsEnabled(false);
    }

    public String getPlayerName() {
        return playerNameField.getText();
    }

    public String getDifficulty() {
        return (String) difficultyBox.getSelectedItem();
    }

    public JButton getStartButton() {
        return startButton;
    }

    public JButton getSaveButton() {
        return saveButton;
    }

    public JButton getLoadButton() {
        return loadButton;
    }

    public JButton getRefreshButton() {
        return refreshButton;
    }

    public JButton getEndDayButton() {
        return endDayButton;
    }

    public JButton getLeaderboardButton() {
        return leaderboardButton;
    }

    public void setGameButtonsEnabled(boolean enabled) {
        saveButton.setEnabled(enabled);
        refreshButton.setEnabled(enabled);
        endDayButton.setEnabled(enabled);
    }

    public void setControlsEnabled(boolean enabled, boolean gameButtonsEnabled) {
        playerNameField.setEnabled(enabled);
        difficultyBox.setEnabled(enabled);
        startButton.setEnabled(enabled);
        loadButton.setEnabled(enabled);
        leaderboardButton.setEnabled(enabled);
        saveButton.setEnabled(enabled && gameButtonsEnabled);
        refreshButton.setEnabled(enabled && gameButtonsEnabled);
        endDayButton.setEnabled(enabled && gameButtonsEnabled);
    }
}
