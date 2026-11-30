package edu.knox.campussurvival.client.ui;

import edu.knox.campussurvival.client.model.ClientGameState;

import javax.swing.JOptionPane;
import java.awt.Component;

public final class EndScreenDialog {
    private EndScreenDialog() {
    }

    public static void show(Component parent, ClientGameState state) {
        int score = state.grades + state.money - state.stress;
        JOptionPane.showMessageDialog(parent,
                "Result: " + state.resultType + System.lineSeparator()
                        + "Final score: " + score + System.lineSeparator()
                        + "Money: " + state.money + ", Grades: " + state.grades + ", Stress: " + state.stress,
                "Game Finished",
                JOptionPane.INFORMATION_MESSAGE);
    }
}
