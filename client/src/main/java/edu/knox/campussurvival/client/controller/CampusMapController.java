package edu.knox.campussurvival.client.controller;

import edu.knox.campussurvival.client.ui.CampusMapView;

public class CampusMapController {
    public CampusMapController(CampusMapView mapView, GameClientController gameController) {
        mapView.setLocationClickHandler(gameController::move);
    }
}
