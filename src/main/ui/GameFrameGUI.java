package main.ui;

import main.model.VegetableType;

import javax.swing.*;
import java.awt.*;

public class GameFrameGUI extends JFrame {
    private GamePanelGUI gamePanelGUI;

    public GameFrameGUI() {
        setTitle("Дружный огород");
        setSize(1000, 750);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        gamePanelGUI = new GamePanelGUI();
        add(gamePanelGUI, BorderLayout.CENTER);

        JPanel controlPanel = createControlPanel();
        add(controlPanel, BorderLayout.SOUTH);

        setVisible(true);

        showWelcomeMessage();
    }

    private JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(new Color(240, 248, 255));


        JComboBox<VegetableType> vegetableBox = new JComboBox<>(VegetableType.values());
        vegetableBox.setFont(new Font("Arial", Font.BOLD, 14));

        panel.add(new JLabel("Овощ:"));
        panel.add(vegetableBox);
        panel.add(Box.createHorizontalStrut(20));

        JButton plantButton = createSimpleButton("Посадить", new Color(23, 149, 30));
        JButton waterButton = createSimpleButton("Полить", new Color(6, 136, 244));
        JButton harvestButton = createSimpleButton("Собрать", new Color(255, 152, 0));


        plantButton.addActionListener(e ->
                gamePanelGUI.plantSelected((VegetableType) vegetableBox.getSelectedItem()));
        waterButton.addActionListener(e -> gamePanelGUI.waterSelected());
        harvestButton.addActionListener(e -> gamePanelGUI.harvestSelected());

        panel.add(plantButton);
        panel.add(waterButton);
        panel.add(harvestButton);

        return panel;
    }

    private JButton createSimpleButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.BLACK);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(120, 40));
        button.setFocusPainted(false);
        return button;
    }

    private void showWelcomeMessage() {
        JOptionPane.showMessageDialog(this,
                "Инструкция:\n" +
                        "1) Выберите грядку кликом мыши\n" +
                        "2) Выберите овощ из списка\n" +
                        "3) Вырастите овощ с помощью заботы и внимания\n\n",
                "Добро пожаловать!",
                JOptionPane.INFORMATION_MESSAGE);
    }

    public GamePanelGUI getGamePanel() {
        return gamePanelGUI;
    }
}