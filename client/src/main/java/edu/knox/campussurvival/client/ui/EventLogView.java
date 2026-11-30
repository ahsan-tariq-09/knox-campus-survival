package edu.knox.campussurvival.client.ui;

import edu.knox.campussurvival.client.model.ClientEventLogEntry;
import edu.knox.campussurvival.client.model.ClientGameState;

import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import java.awt.BorderLayout;

public class EventLogView extends javax.swing.JPanel {
    private final JTextArea textArea = new JTextArea(7, 80);

    public EventLogView() {
        super(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Event Log"));
        textArea.setEditable(false);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        add(new JScrollPane(textArea), BorderLayout.CENTER);
    }

    public void showMessage(String message) {
        if (message == null || message.isBlank()) {
            return;
        }
        textArea.append(message + System.lineSeparator());
        textArea.setCaretPosition(textArea.getDocument().getLength());
    }

    public void showStateLog(ClientGameState state) {
        textArea.setText("");
        if (state == null || state.recentEventLog == null) {
            return;
        }
        for (ClientEventLogEntry entry : state.recentEventLog) {
            textArea.append("Day " + entry.day + " | " + entry.locationName + " | " + entry.actionName
                    + " | " + entry.serverEventName + " | Money " + signed(entry.moneyChange)
                    + ", Grades " + signed(entry.gradesChange) + ", Stress " + signed(entry.stressChange)
                    + System.lineSeparator());
            textArea.append(entry.message + System.lineSeparator());
        }
        textArea.setCaretPosition(textArea.getDocument().getLength());
    }

    private String signed(int value) {
        return value >= 0 ? "+" + value : Integer.toString(value);
    }
}
