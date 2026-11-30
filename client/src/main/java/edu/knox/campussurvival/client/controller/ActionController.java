package edu.knox.campussurvival.client.controller;

import edu.knox.campussurvival.client.ui.ActionPanelView;

public class ActionController {
    public ActionController(ActionPanelView actionPanelView, GameClientController gameController) {
        actionPanelView.setActionHandler(gameController::takeAction);
    }
}
