package edu.knox.campussurvival.client.ui;

import edu.knox.campussurvival.client.model.LeaderboardEntry;

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.util.List;

public class LeaderboardDialog extends JDialog {
    public LeaderboardDialog(JFrame owner, List<LeaderboardEntry> entries) {
        super(owner, "Leaderboard", true);
        String[] columns = {"Player", "Score", "Result", "Difficulty", "Money", "Grades", "Stress", "Completed"};
        Object[][] rows = entries.stream()
                .map(entry -> new Object[]{
                        entry.playerName,
                        entry.finalScore,
                        entry.resultType,
                        entry.difficulty,
                        entry.finalMoney,
                        entry.finalGrades,
                        entry.finalStress,
                        entry.completedAt
                })
                .toArray(Object[][]::new);
        add(new JScrollPane(new JTable(rows, columns)), BorderLayout.CENTER);
        setSize(850, 320);
        setLocationRelativeTo(owner);
    }
}
