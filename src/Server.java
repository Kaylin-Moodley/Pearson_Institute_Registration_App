/*
 * Filename: Server.java
 * Author: Kaylin Moodley
 * Description: RMI Registry host for the Pearson Institute Registration Application.
 *              Exports the ConnectionImplement remote object and binds it on port 8080.
 */

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class Server {

    private static final int RMI_PORT = 8080;
    private static final int OBJECT_PORT = 8081;
    private static final String SERVICE_NAME = "ConnectInterface";

    public static void main(String[] args) {
        try {
            // Force RMI stubs to advertise localhost instead of a changing LAN IP like 192.168.1.26
            System.setProperty("java.rmi.server.hostname", "127.0.0.1");

            ConnectionImplement serviceImpl = new ConnectionImplement();

            // Export on a fixed port (8081) rather than random port 0
            ConnectInterface stub = (ConnectInterface) UnicastRemoteObject.exportObject(serviceImpl, OBJECT_PORT);

            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            registry.rebind(SERVICE_NAME, stub);

            System.out.println("Pearson Institute RMI Registration Server is ready on port " + RMI_PORT
                    + " (object port " + OBJECT_PORT + ")...");
        } catch (Exception e) {
            System.err.println("Server failed to start: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
