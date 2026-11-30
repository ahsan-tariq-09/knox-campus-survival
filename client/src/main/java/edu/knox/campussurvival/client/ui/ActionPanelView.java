package edu.knox.campussurvival.client.ui;

import edu.knox.campussurvival.client.model.ClientAction;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ActionPanelView extends JPanel {
    private Consumer<String> actionHandler;
    private boolean actionsEnabled;
    private final List<JButton> actionButtons = new ArrayList<>();

    public ActionPanelView() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBorder(BorderFactory.createTitledBorder("Actions"));
        showActions(List.of(), false);
    }

    public void setActionHandler(Consumer<String> actionHandler) {
        this.actionHandler = actionHandler;
    }

    public void showActions(List<ClientAction> actions, boolean enabled) {
        removeAll();
        actionButtons.clear();
        actionsEnabled = enabled;
        if (actions == null || actions.isEmpty()) {
            add(new JLabel("Select a location."));
        } else {
            for (ClientAction action : actions) {
                JButton button = new JButton("<html><b>" + action.displayName + "</b><br><span style='font-size:9px'>"
                        + action.description + "</span></html>");
                button.setAlignmentX(Component.LEFT_ALIGNMENT);
                button.setEnabled(actionsEnabled);
                button.addActionListener(event -> {
                    if (actionHandler != null) {
                        actionHandler.accept(action.actionId);
                    }
                });
                actionButtons.add(button);
                add(button);
                add(Box.createVerticalStrut(8));
            }
        }
        revalidate();
        repaint();
    }

    public void setActionsEnabled(boolean enabled) {
        actionsEnabled = enabled;
        for (JButton button : actionButtons) {
            button.setEnabled(enabled);
        }
    }
}
