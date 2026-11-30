package edu.knox.campussurvival.client.ui;

import edu.knox.campussurvival.client.model.ClientLocation;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class CampusMapView extends JPanel {
    private final Image mapImage;
    private final List<ClientLocation> locations = new ArrayList<>();
    private Consumer<String> locationClickHandler;
    private String selectedLocationId;
    private boolean markersEnabled;

    public CampusMapView() {
        mapImage = loadMapImage();
        setBackground(new Color(238, 240, 235));
        setPreferredSize(new Dimension(
                mapImage == null ? 900 : mapImage.getWidth(this),
                mapImage == null ? 600 : mapImage.getHeight(this)
        ));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (!markersEnabled) {
                    return;
                }
                locations.stream()
                        .filter(location -> location.markerBounds().contains(event.getPoint()))
                        .findFirst()
                        .ifPresent(location -> {
                            selectedLocationId = location.locationId;
                            repaint();
                            if (locationClickHandler != null) {
                                locationClickHandler.accept(location.locationId);
                            }
                        });
            }
        });
    }

    public void setLocations(List<ClientLocation> locations) {
        this.locations.clear();
        this.locations.addAll(locations);
        repaint();
    }

    public void setLocationClickHandler(Consumer<String> locationClickHandler) {
        this.locationClickHandler = locationClickHandler;
    }

    public void setSelectedLocationId(String selectedLocationId) {
        this.selectedLocationId = selectedLocationId;
        repaint();
    }

    public void setMarkersEnabled(boolean markersEnabled) {
        this.markersEnabled = markersEnabled;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        if (mapImage != null) {
            g.drawImage(mapImage, 0, 0, this);
        } else {
            g.setColor(new Color(226, 230, 219));
            g.fillRect(0, 0, getWidth(), getHeight());
            g.setColor(Color.DARK_GRAY);
            g.drawString("CampusMap.jpg was not found in resources/images.", 24, 32);
        }

        for (ClientLocation location : locations) {
            boolean selected = location.locationId != null && location.locationId.equals(selectedLocationId);
            g.setColor(selected ? new Color(255, 196, 46, 220) : new Color(32, 115, 185, 185));
            g.fillRoundRect(location.mapX, location.mapY, location.markerWidth, location.markerHeight, 8, 8);
            g.setStroke(new BasicStroke(selected ? 3f : 1.5f));
            g.setColor(selected ? Color.BLACK : Color.WHITE);
            g.drawRoundRect(location.mapX, location.mapY, location.markerWidth, location.markerHeight, 8, 8);
            drawCenteredCode(g, location);
        }
        g.dispose();
    }

    private void drawCenteredCode(Graphics2D g, ClientLocation location) {
        String code = location.locationId == null ? "?" : location.locationId.substring(0, Math.min(3, location.locationId.length()));
        FontMetrics metrics = g.getFontMetrics();
        int x = location.mapX + (location.markerWidth - metrics.stringWidth(code)) / 2;
        int y = location.mapY + (location.markerHeight + metrics.getAscent()) / 2 - 3;
        g.drawString(code, x, y);
    }

    private Image loadMapImage() {
        try {
            return ImageIO.read(CampusMapView.class.getResource("/images/CampusMap.jpg"));
        } catch (IOException | IllegalArgumentException ex) {
            return null;
        }
    }
}
