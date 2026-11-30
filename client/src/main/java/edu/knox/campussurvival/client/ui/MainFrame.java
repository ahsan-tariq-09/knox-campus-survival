package edu.knox.campussurvival.client.ui;

import edu.knox.campussurvival.client.controller.ActionController;
import edu.knox.campussurvival.client.controller.CampusMapController;
import edu.knox.campussurvival.client.controller.GameClientController;
import edu.knox.campussurvival.client.controller.ToolbarController;
import edu.knox.campussurvival.client.model.ClientGameState;
import edu.knox.campussurvival.client.model.ClientLocation;
import edu.knox.campussurvival.client.model.LeaderboardEntry;
import edu.knox.campussurvival.client.net.ApiClient;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;

public class MainFrame extends JFrame {
    private final TopToolbarView toolbarView = new TopToolbarView();
    private final StatsPanelView statsPanelView = new StatsPanelView();
    private final CampusMapView campusMapView = new CampusMapView();
    private final ActionPanelView actionPanelView = new ActionPanelView();
    private final EventLogView eventLogView = new EventLogView();
    private ClientGameState currentState;
    private boolean busy;

    public MainFrame() {
        super("Knox Campus Survival");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(8, 8));
        ((JPanel) getContentPane()).setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JScrollPane mapScrollPane = new JScrollPane(campusMapView);
        mapScrollPane.setPreferredSize(new Dimension(760, 520));
        statsPanelView.setPreferredSize(new Dimension(230, 520));
        actionPanelView.setPreferredSize(new Dimension(270, 520));

        add(toolbarView, BorderLayout.NORTH);
        add(statsPanelView, BorderLayout.WEST);
        add(mapScrollPane, BorderLayout.CENTER);
        add(actionPanelView, BorderLayout.EAST);
        add(eventLogView, BorderLayout.SOUTH);

        GameClientController gameController = new GameClientController(this, new ApiClient());
        new ToolbarController(toolbarView, gameController);
        new CampusMapController(campusMapView, gameController);
        new ActionController(actionPanelView, gameController);
        gameController.loadLocations();

        setMinimumSize(new Dimension(1100, 760));
        pack();
        setLocationRelativeTo(null);
    }

    public void showLocations(List<ClientLocation> locations) {
        campusMapView.setLocations(locations);
    }

    public void showState(ClientGameState state, String message) {
        currentState = state;
        statsPanelView.showState(state);
        campusMapView.setSelectedLocationId(state.currentLocationId);
        boolean markerEnabled = !busy && !"ENDED".equals(state.gameStatus);
        campusMapView.setMarkersEnabled(markerEnabled);
        boolean actionEnabled = !busy && "IN_PROGRESS".equals(state.gameStatus) && state.actionsLeft > 0;
        actionPanelView.showActions(state.availableActions, actionEnabled);
        toolbarView.setControlsEnabled(!busy, !"ENDED".equals(state.gameStatus));
        eventLogView.showStateLog(state);
        eventLogView.showMessage(message);
    }

    public void showLeaderboard(List<LeaderboardEntry> entries) {
        new LeaderboardDialog(this, entries).setVisible(true);
    }

    public void showEndScreen(ClientGameState state) {
        EndScreenDialog.show(this, state);
    }

    public void setBusy(boolean busy) {
        this.busy = busy;
        toolbarView.setControlsEnabled(!busy, currentState != null && !"ENDED".equals(currentState.gameStatus));
        campusMapView.setMarkersEnabled(!busy && currentState != null && !"ENDED".equals(currentState.gameStatus));
        boolean actionEnabled = !busy && currentState != null && "IN_PROGRESS".equals(currentState.gameStatus)
                && currentState.actionsLeft > 0;
        actionPanelView.setActionsEnabled(actionEnabled);
        setCursor(busy ? java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR) : java.awt.Cursor.getDefaultCursor());
    }
}
