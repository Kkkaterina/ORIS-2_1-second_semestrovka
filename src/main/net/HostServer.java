package main.net;

import main.model.Bed;
import main.model.VegetableType;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

public class HostServer extends Thread {

    private Bed[] beds;
    private boolean running = true;
    private ServerSocket serverSocket;
    private List<ClientHandler> clientHandlers;
    private Runnable onStateChanged;
    private int playerCounter = 0;

    public HostServer(Bed[] beds) {
        this.beds = beds;
        this.clientHandlers = new CopyOnWriteArrayList<>();
    }

    @Override
    public void run() {
        try {
            serverSocket = new ServerSocket(5555);
            System.out.println("Хост запущен, ожидаем друзей");

            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    System.out.println("Новый друг подключился");

                    ClientHandler clientHandler = new ClientHandler(clientSocket);
                    clientHandler.start();
                    clientHandlers.add(clientHandler);

                } catch (IOException e) {
                    if (running) {
                        e.printStackTrace();
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private class ClientHandler extends Thread {
        private Socket clientSocket;
        private BufferedReader in;
        private PrintWriter out;
        private boolean connected = false;
        private String playerName;

        public ClientHandler(Socket socket) {
            this.clientSocket = socket;
        }

        @Override
        public void run() {
            try {
                in = new BufferedReader(
                        new InputStreamReader(clientSocket.getInputStream()));
                out = new PrintWriter(clientSocket.getOutputStream(), true);
                connected = true;

                playerCounter++;
                playerName = "Друг_" + playerCounter;
                System.out.println("Новый игрок: " + playerName);
                sendToAllClients(Protocol.createPlayerJoinedMessage(playerName));

                System.out.println("Клиент подключен. Всего клиентов: " + clientHandlers.size());

                sendState();

                String message;
                while ((message = in.readLine()) != null) {
                    handleMessage(message);
                }

            } catch (IOException e) {
                System.out.println("Клиент отключился: " + playerName);
            } finally {
                connected = false;
                removeDisconnectedClient(this);
                try {
                    if (clientSocket != null && !clientSocket.isClosed()) {
                        clientSocket.close();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }

        private void handleMessage(String msg) {
            System.out.println("[СЕРВЕР] Получено сообщение: " + msg);

            String[] parts = Protocol.parseMessage(msg);

            if (parts.length < 2) {
                return;
            }

            String command = parts[0];
            int bedIndex = Integer.parseInt(parts[1]);

            if (bedIndex < 0 || bedIndex >= beds.length) {
                System.err.println("Неверный индекс грядки: " + bedIndex);
                return;
            }

            Bed bed = beds[bedIndex];
            boolean stateChanged = false;

            switch (command) {
                case Protocol.CMD_PLANT:
                    if (parts.length < 3) {
                        System.err.println("Недостаточно аргументов для PLANT: " + msg);
                        return;
                    }
                    System.out.println("[СЕРВЕР] " + playerName + " посадил на грядке " + bedIndex);
                    if (bed.isEmpty()) {
                        try {
                            bed.plant(VegetableType.valueOf(parts[2]));
                            stateChanged = true;
                        } catch (IllegalArgumentException e) {
                            System.err.println("Неизвестный тип овоща: " + parts[2]);
                        }
                    }
                    break;

                case Protocol.CMD_WATER:
                    System.out.println("[СЕРВЕР] " + playerName + " полил грядку " + bedIndex);
                    if (!bed.isEmpty() && bed.isNeedsWater()) {
                        bed.water();
                        stateChanged = true;
                    }
                    break;

                case Protocol.CMD_HARVEST:
                    System.out.println("[СЕРВЕР] " + playerName + " собрал с грядки " + bedIndex);
                    if (!bed.isEmpty() && bed.getStage() == 4) {
                        bed.harvest();
                        stateChanged = true;
                    }
                    break;

                default:
                    System.err.println("Неизвестная команда: " + command);
            }

            if (stateChanged && onStateChanged != null) {
                onStateChanged.run();
            }
            sendStateToAllClients();
        }

        public void sendState() {
            if (!connected || out == null) return;

            String stateMessage = Protocol.encodeState(beds);
            out.println(stateMessage);
        }

        public boolean isConnected() {
            return connected;
        }
    }

    public void sendStateToAllClients() {
        for (ClientHandler handler : clientHandlers) {
            if (handler.isConnected()) {
                handler.sendState();
            }
        }
    }

    private void sendToAllClients(String message) {
        for (ClientHandler handler : clientHandlers) {
            if (handler.isConnected()) {
                handler.out.println(message);
                handler.out.flush();
            }
        }
    }

    public void stopServer() {
        running = false;
        try {
            for (ClientHandler handler : clientHandlers) {
                try {
                    if (handler.clientSocket != null && !handler.clientSocket.isClosed()) {
                        handler.clientSocket.close();
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

            if (serverSocket != null) {
                serverSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void setOnStateChanged(Runnable callback) {
        this.onStateChanged = callback;
    }

    private void removeDisconnectedClient(ClientHandler handler) {
        clientHandlers.remove(handler);
        System.out.println("Друг отключился. Осталось друзей: " + clientHandlers.size());
    }
}