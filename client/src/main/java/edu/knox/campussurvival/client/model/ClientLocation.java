package edu.knox.campussurvival.client.model;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

public class ClientLocation {
    public String locationId;
    public String displayName;
    public int mapX;
    public int mapY;
    public int markerWidth;
    public int markerHeight;
    public List<ClientAction> availableActions = new ArrayList<>();

    public Rectangle markerBounds() {
        return new Rectangle(mapX, mapY, markerWidth, markerHeight);
    }
}
