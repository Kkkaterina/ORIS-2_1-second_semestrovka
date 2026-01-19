package main.net;

import main.model.Bed;

import java.io.*;
import java.net.Socket;

public class ClientConnection extends Thread {

    private Socket socket;
    private BufferedReader in;
    private PrintWriter out;
    private Bed[] beds;
    private Runnable onUpdate;

    public ClientConnection(String host, Bed[] beds, Runnable onUpdate) {
        this.beds = beds;
        this.onUpdate = onUpdate;

        try {
            socket = new Socket(host, 5555);
            in = new BufferedReader( new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void run() {
        try {
            String message;
            while ((message = in.readLine()) != null) {

                if (Protocol.isStateMessage(message)) {
                    String stateData = Protocol.extractStateData(message);
                    Protocol.decodeAndApplyState(stateData, beds);
                    onUpdate.run();

                } else if (Protocol.isPlayerJoinedMessage(message)) {
                    String playerName = Protocol.extractPlayerName(message);
                    System.out.println("Новый друг присоединился: " + playerName);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void send(String msg) { out.println(msg); }
}