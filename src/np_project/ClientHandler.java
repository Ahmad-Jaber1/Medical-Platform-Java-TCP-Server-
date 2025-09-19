/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package np_project;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

class ClientHandler implements Runnable {
    private Socket nextClient;
    private Server server;

    public ClientHandler(Socket nextClient, Server server) {
        this.nextClient = nextClient;
        this.server = server;
    }

    @Override
    public void run() {
        try (ObjectOutputStream dout = new ObjectOutputStream(nextClient.getOutputStream());
             ObjectInputStream din = new ObjectInputStream(nextClient.getInputStream())) {

            int choice = din.readInt(); // Doctor or Patient choice
            if (choice == 1) { // Doctor
                server.handleDoctor(din, dout, server);
            } else if (choice == 2) { // Patient
                server.handlePatient(din, dout, server, nextClient);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
