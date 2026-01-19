package main.ui;

import main.model.Bed;
import main.model.VegetableType;
import main.model.GrowthMechanic;
import main.net.ClientConnection;
import main.net.HostServer;
import main.net.Protocol;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class GamePanelGUI extends JPanel {

    private BedGrid bedGrid;
    private BedRenderer bedRenderer;
    private GrassBackground grassBackground;

    private Bed[] beds;
    private GrowthMechanic growthMechanic;
    private int selectedBed = -1;

    private ClientConnection connection;
    private boolean isHostMode = false;
    private HostServer hostServer;

    public GamePanelGUI() {
        beds = new Bed[8];
        for (int i = 0; i < beds.length; i++) {
            beds[i] = new Bed();
        }

        growthMechanic = new GrowthMechanic(beds, () -> {
            sendStateToAllClients();
            repaint(); // UI обновляется при росте
        });

        bedGrid = new BedGrid(beds);
        bedRenderer = new BedRenderer();
        grassBackground = new GrassBackground("grass_tile.png");

        setPreferredSize(new Dimension(900, 700));

        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateLayout();
                repaint();
            }
        });

        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                handleMouseClick(e.getX(), e.getY());
            }
        });

        updateLayout();
    }

    private void updateLayout() {
        bedGrid.updateLayout(getWidth(), getHeight());
    }

    private void handleMouseClick(int x, int y) {
        int bedIndex = bedGrid.findBedAt(x, y);
        if (bedIndex != -1) {
            selectedBed = bedIndex;
            bedRenderer.setSelectedBed(bedIndex);
            System.out.println("Выбрана грядка: " + bedIndex);
            repaint();
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        grassBackground.draw(g2d, getWidth(), getHeight());
        bedGrid.draw(g2d, bedRenderer);
    }

    public void plantSelected(VegetableType type) {
        if (selectedBed == -1) {
            JOptionPane.showMessageDialog(null, "Выберите грядку!");
            return;
        }

        if (isHostMode) {
            if (beds[selectedBed].isEmpty()) {
                beds[selectedBed].plant(type);
                sendStateToAllClients();
            } else {
                JOptionPane.showMessageDialog(null, "Грядка уже занята!");
            }
        } else if (connection != null) {
            connection.send(Protocol.createPlantMessage(selectedBed, type));
        }
        repaint();
    }

    public void waterSelected() {
        if (selectedBed == -1) {
            JOptionPane.showMessageDialog(null, "Выберите грядку!");
            return;
        }

        if (isHostMode) {
            if (!beds[selectedBed].isEmpty() && beds[selectedBed].isNeedsWater()) {
                beds[selectedBed].water();
                sendStateToAllClients();
            } else if (beds[selectedBed].isEmpty()) {
                JOptionPane.showMessageDialog(null, "Грядка пуста!");
            } else {
                JOptionPane.showMessageDialog(null, "Грядка не нуждается в поливе!");
            }
        } else if (connection != null) {
            connection.send(Protocol.createWaterMessage(selectedBed));
        }
        repaint();
    }

    public void harvestSelected() {
        if (selectedBed == -1) {
            JOptionPane.showMessageDialog(null, "Выберите грядку!");
            return;
        }

        if (isHostMode) {
            if (!beds[selectedBed].isEmpty() && beds[selectedBed].getStage() == 4) {
                beds[selectedBed].harvest();
                sendStateToAllClients();
            } else if (beds[selectedBed].isEmpty()) {
                JOptionPane.showMessageDialog(null, "Грядка пуста!");
            } else {
                JOptionPane.showMessageDialog(null,
                        "Овощ еще не созрел!");
            }
        } else if (connection != null) {
            connection.send(Protocol.createHarvestMessage(selectedBed));
        }
        repaint();
    }

    private void sendStateToAllClients() {
        if (hostServer != null) {
            hostServer.sendStateToAllClients();
        }
    }

    public void setHostMode(boolean isHostMode) {
        this.isHostMode = isHostMode;
        if (isHostMode) {
            growthMechanic.start();
        } else {
            growthMechanic.stop();
        }
    }

    public void setHostServer(HostServer server) {
        this.hostServer = server;
        if (server != null) {
            server.setOnStateChanged(() -> {
                SwingUtilities.invokeLater(() -> {
                    repaint();
                    System.out.println("UI обновлен после действия клиента");
                });
            });
        }
    }

    public void setConnection(ClientConnection connection) {
        this.connection = connection;
    }

    public Bed[] getBeds() {
        return beds;
    }
}