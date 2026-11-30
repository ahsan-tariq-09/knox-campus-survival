package edu.knox.campussurvival.client.ui;

import edu.knox.campussurvival.client.model.ClientGameState;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class StatsPanelView extends JPanel {
    private final JLabel gameIdLabel = new JLabel("-");
    private final JLabel playerLabel = new JLabel("-");
    private final JLabel dayLabel = new JLabel("-");
    private final JLabel actionsLabel = new JLabel("-");
    private final JLabel locationLabel = new JLabel("-");
    private final JLabel goalLabel = new JLabel("-");
    private final JLabel inventoryLabel = new JLabel("-");
    private final JLabel statusLabel = new JLabel("-");
    private final JProgressBar moneyBar = bar(0, 150);
    private final JProgressBar gradesBar = bar(0, 100);
    private final JProgressBar stressBar = bar(0, 100);

    public StatsPanelView() {
        super(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder("Stats"));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = 0;
        c.anchor = GridBagConstraints.WEST;
        c.insets = new Insets(4, 6, 4, 6);
        addRow(c, "Game", gameIdLabel);
        addRow(c, "Player", playerLabel);
        addRow(c, "Day", dayLabel);
        addRow(c, "Actions", actionsLabel);
        addRow(c, "Money", moneyBar);
        addRow(c, "Grades", gradesBar);
        addRow(c, "Stress", stressBar);
        addRow(c, "Location", locationLabel);
        addRow(c, "Goal", goalLabel);
        addRow(c, "Inventory", inventoryLabel);
        addRow(c, "Status", statusLabel);
    }

    public void showState(ClientGameState state) {
        if (state == null) {
            return;
        }
        gameIdLabel.setText(Long.toString(state.gameId));
        playerLabel.setText(state.playerName);
        dayLabel.setText(state.day + " / 7");
        actionsLabel.setText(Integer.toString(state.actionsLeft));
        locationLabel.setText(html(state.currentLocationName));
        goalLabel.setText(html(state.dailyGoalDescription));
        inventoryLabel.setText(html(inventoryText(state)));
        statusLabel.setText(state.resultType == null ? state.gameStatus : state.gameStatus + " - " + state.resultType);
        moneyBar.setValue(state.money);
        moneyBar.setString(Integer.toString(state.money));
        gradesBar.setValue(state.grades);
        gradesBar.setString(Integer.toString(state.grades));
        stressBar.setValue(state.stress);
        stressBar.setString(Integer.toString(state.stress));
    }

    private void addRow(GridBagConstraints c, String label, java.awt.Component value) {
        c.gridx = 0;
        c.weightx = 0;
        add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        add(value, c);
        c.gridy++;
        c.fill = GridBagConstraints.NONE;
    }

    private static JProgressBar bar(int min, int max) {
        JProgressBar bar = new JProgressBar(min, max);
        bar.setStringPainted(true);
        return bar;
    }

    private static String html(String text) {
        if (text == null) {
            return "-";
        }
        return "<html><body style='width:150px'>" + text + "</body></html>";
    }

    private static String inventoryText(ClientGameState state) {
        if (state.inventoryItems == null || state.inventoryItems.isEmpty()) {
            return "None";
        }
        return String.join("<br>", state.inventoryItems);
    }
}
