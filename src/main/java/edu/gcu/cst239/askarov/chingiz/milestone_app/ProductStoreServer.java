package edu.gcu.cst239.askarov.chingiz.milestone_app;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.file.Path;

import edu.gcu.cst239.askarov.chingiz.milestone_app.services.FileService;
import edu.gcu.cst239.askarov.chingiz.milestone_app.services.InventoryManager;
import edu.gcu.cst239.askarov.chingiz.milestone_app.services.InventoryService;

/**
 * Product Store server. Accepts clients on a TCP port and starts one
 * ProductStoreServerWorker thread for each client.
 */
public class ProductStoreServer {

    /** The port the server listens on and the client connects to. */
    public static final int PORT = 6060;

    private final InventoryService inventoryService;

    /**
     * Creates the server.
     *
     * @param inventoryService the inventory shared by every client
     */
    public ProductStoreServer(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    /**
     * Listens on the port and starts a new worker thread for every client.
     *
     * @param port the TCP port to listen on
     */
    public void start(int port) {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Chingiz Askarov - Product Store server listening on port " + port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                Runnable worker = new ProductStoreServerWorker(clientSocket, inventoryService);
                new Thread(worker).start();
            }
        } catch (IOException ex) {
            System.err.println("Server stopped: " + ex.getMessage());
        }
    }

    /**
     * Loads the inventory from JSON and starts the server.
     *
     * @param args command line arguments, they are not used
     * @throws IOException when a JSON file cannot be read
     */
    public static void main(String[] args) throws IOException {
        InventoryService inventoryService = new InventoryManager(new FileService().loadInventory(
                Path.of("src", "main", "resources", "data", "categories.json"),
                Path.of("src", "main", "resources", "data", "products.json")));
        System.out.println("Loaded " + inventoryService.getAllInventoryItems().size() + " products from JSON.");
        new ProductStoreServer(inventoryService).start(PORT);
    }
}