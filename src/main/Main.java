package main;

import main.net.ClientConnection;
import main.net.HostServer;
import main.ui.GameFrameGUI;

public class Main {
    public static void main(String[] args) {
        GameFrameGUI frame = new GameFrameGUI();
        System.out.println("Запускаем игру");

        if (args.length > 0 && args[0].equals("host")) {
            HostServer server = new HostServer(frame.getGamePanel().getBeds());

            frame.getGamePanel().setHostServer(server);
            frame.getGamePanel().setHostMode(true);

            server.start(); // Запускаем сервер

            System.out.println("Сервер запущен");
            System.out.println("Ожидаем подключения друга");

        } else {
            String hostAddress = "localhost";
            if (args.length > 0) {
                hostAddress = args[0];
            }

            System.out.println("Подключение к друга: " + hostAddress);

            try {
                ClientConnection connection = new ClientConnection(
                        hostAddress,
                        frame.getGamePanel().getBeds(),
                        frame::repaint // callback для обновления UI клиента
                );
                frame.getGamePanel().setConnection(connection);
                connection.start();
                System.out.println("Подключение установлено!");
            } catch (Exception e) {
                System.err.println("Ошибка подключения: " + e.getMessage());
            }
        }
    }
}