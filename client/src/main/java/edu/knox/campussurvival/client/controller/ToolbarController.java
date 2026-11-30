package edu.knox.campussurvival.client.controller;

import edu.knox.campussurvival.client.ui.TopToolbarView;

import javax.swing.JOptionPane;

public class ToolbarController {
    public ToolbarController(TopToolbarView toolbarView, GameClientController gameController) {
        toolbarView.getStartButton().addActionListener(event ->
                gameController.startGame(toolbarView.getPlayerName(), toolbarView.getDifficulty()));
        toolbarView.getSaveButton().addActionListener(event -> gameController.save());
        toolbarView.getRefreshButton().addActionListener(event -> gameController.refresh());
        toolbarView.getEndDayButton().addActionListener(event -> gameController.endDay());
        toolbarView.getLeaderboardButton().addActionListener(event -> gameController.showLeaderboard());
        toolbarView.getLoadButton().addActionListener(event -> {
            String input = JOptionPane.showInputDialog(toolbarView, "Game ID");
            if (input == null || input.isBlank()) {
                return;
            }
            try {
                gameController.load(Long.parseLong(input.trim()));
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(toolbarView, "Game ID must be a number.");
            }
        });
    }
}
