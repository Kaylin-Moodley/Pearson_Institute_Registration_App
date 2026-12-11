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
    private static final String SERVICE_NAME = "ConnectInterface";

    public static void main(String[] args) {
        try {
            // Instantiate and export the remote service object
            ConnectionImplement serviceImpl = new ConnectionImplement();
            ConnectInterface stub = (ConnectInterface) UnicastRemoteObject.exportObject(serviceImpl, 0);

            // Start the RMI registry on port 8080 and bind the remote stub
            Registry registry = LocateRegistry.createRegistry(RMI_PORT);
            registry.rebind(SERVICE_NAME, stub);

            System.out.println("Pearson Institute RMI Registration Server is ready on port " + RMI_PORT + "...");
        } catch (Exception e) {
            System.err.println("Server failed to start: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
