package edu.gcu.cst239.askarov.chingiz.milestone_app;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import edu.gcu.cst239.askarov.chingiz.milestone_app.services.InventoryService;
import edu.gcu.cst239.askarov.chingiz.milestone_app.services.ProductCommandService;

/**
 * Runs one client session on its own thread. Every worker gets the same
 * shared InventoryService, so all clients see the same inventory.
 */
public class ProductStoreServerWorker implements Runnable {

    private final Socket clientSocket;
    private final ProductCommandService commandService;

    /**
     * Creates a worker for one connected client.
     *
     * @param clientSocket     the socket of the connected client
     * @param inventoryService the inventory shared by all clients
     */
    public ProductStoreServerWorker(Socket clientSocket, InventoryService inventoryService) {
        this.clientSocket = clientSocket;
        this.commandService = new ProductCommandService(inventoryService);
    }

    /**
     * Reads commands from the client until it sends "." or disconnects,
     * and answers each one with one line of JSON.
     */
    @Override
    public void run() {
        System.out.println("Client connected: " + clientSocket.getRemoteSocketAddress());
        try (Socket socket = clientSocket;
                BufferedReader input = new BufferedReader(
                        new InputStreamReader(socket.getInputStream()));
                PrintWriter output = new PrintWriter(socket.getOutputStream(), true)) {
            String message;
            while ((message = input.readLine()) != null) {
                System.out.println(Thread.currentThread().getName() + " request: " + message);
                if (message.equals(".")) {
                    output.println("Goodbye");
                    break;
                }
                output.println(commandService.processMessage(message));
            }
        } catch (IOException ex) {
            System.err.println("Client session failed: " + ex.getMessage());
        }
        System.out.println("Client disconnected");
    }
}