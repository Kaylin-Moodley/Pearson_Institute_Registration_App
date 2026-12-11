/*
 * Filename: ConnectInterface.java
 * Author: Kaylin Moodley
 * Description: Remote RMI interface defining student registration operations
 *              exposed by the server to Swing desktop clients.
 */

import java.rmi.Remote;
import java.rmi.RemoteException;

public interface ConnectInterface extends Remote {

    /**
     * Persists a new student registration record in the database.
     *
     * @throws RemoteException if a communication or database error occurs
     */
    void insert(int id, String name, String surname, int age, int cellNum, String degree) throws RemoteException;
}
