/*
 * Filename: Client.java
 * Author: Kaylin Moodley
 * Description: Swing desktop GUI client for the Pearson Institute Registration Application.
 *              Collects and validates student registration fields, invokes the remote RMI
 *              service over port 8080, and displays confirmation or error dialogs.
 */

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;

public class Client extends JFrame implements ActionListener {

    private static final String RMI_HOST = "localhost";
    private static final int RMI_PORT = 8080;
    private static final String SERVICE_NAME = "ConnectInterface";

    private static final String[] DEGREE_OPTIONS = {
        "BSc IT",
        "BSc Computer Science",
        "Higher Certificate in IT",
        "BSc Biomedicine",
        "Bachelor of Commerce",
        "Bachelor of Arts"
    };

    private final JTextField txtID;
    private final JTextField txtName;
    private final JTextField txtSurname;
    private final JTextField txtAge;
    private final JTextField txtCell;
    private final JComboBox<String> cmbDegree;
    private final JButton btnRegister;

    public Client() {
        setTitle("Pearson Institute Registration App");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // Initialize labels and input controls
        JLabel lblAppName = new JLabel("PIHE Registration App v1.0");
        JLabel lblDev = new JLabel("Developer: Kaylin Moodley");
        JLabel lblID = new JLabel("ID Number:");
        JLabel lblName = new JLabel("First Name:");
        JLabel lblSurname = new JLabel("Surname:");
        JLabel lblAge = new JLabel("Age:");
        JLabel lblCell = new JLabel("Cell Number:");
        JLabel lblDegree = new JLabel("Select Degree:");

        txtID = new JTextField();
        txtName = new JTextField();
        txtSurname = new JTextField();
        txtAge = new JTextField();
        txtCell = new JTextField();

        cmbDegree = new JComboBox<>(DEGREE_OPTIONS);
        DefaultListCellRenderer centerRenderer = new DefaultListCellRenderer();
        centerRenderer.setHorizontalAlignment(DefaultListCellRenderer.CENTER);
        cmbDegree.setRenderer(centerRenderer);

        btnRegister = new JButton("Register");
        btnRegister.addActionListener(this);

        // Arrange form components in a padded 2-column grid
        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        panel.add(lblAppName);
        panel.add(lblDev);
        panel.add(lblID);
        panel.add(txtID);
        panel.add(lblName);
        panel.add(txtName);
        panel.add(lblSurname);
        panel.add(txtSurname);
        panel.add(lblAge);
        panel.add(txtAge);
        panel.add(lblCell);
        panel.add(txtCell);
        panel.add(lblDegree);
        panel.add(cmbDegree);
        panel.add(new JLabel()); // Spacer cell to align Register button under inputs
        panel.add(btnRegister);

        add(panel, BorderLayout.CENTER);
        setSize(420, 320);
        setLocationRelativeTo(null); // Center window on screen
        setVisible(true);
    }

    @Override
    public void actionPerformed(ActionEvent ae) {
        if (!"Register".equals(ae.getActionCommand())) {
            return;
        }

        // 1. Read raw text inputs and check for empty fields first
        String rawId = txtID.getText().trim();
        String name = txtName.getText().trim();
        String surname = txtSurname.getText().trim();
        String rawAge = txtAge.getText().trim();
        String rawCell = txtCell.getText().trim();
        String degree = cmbDegree.getSelectedItem() != null ? cmbDegree.getSelectedItem().toString() : "";

        if (rawId.isEmpty() || name.isEmpty() || surname.isEmpty() || rawAge.isEmpty() || rawCell.isEmpty() || degree.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill in all fields before registering.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 2. Parse numeric inputs safely with clear user feedback
        int id;
        int age;
        int cell;
        try {
            id = Integer.parseInt(rawId);
            age = Integer.parseInt(rawAge);
            cell = Integer.parseInt(rawCell);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID Number, Age, and Cell Number must contain valid numeric values.", "Invalid Number Format", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (age < 16 || age > 120) {
            JOptionPane.showMessageDialog(this, "Please enter a valid student age (16 - 120).", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // 3. Look up the remote RMI object and submit registration details
        try {
            Registry registry = LocateRegistry.getRegistry(RMI_HOST, RMI_PORT);
            ConnectInterface stub = (ConnectInterface) registry.lookup(SERVICE_NAME);
            stub.insert(id, name, surname, age, cell, degree);

            JOptionPane.showMessageDialog(this, "Student has been registered successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
            clearForm();
        } catch (Exception ex) {
            System.err.println("Client registration error: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, "Registration failed: " + ex.getMessage(), "Server Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Resets input fields after a successful registration.
     */
    private void clearForm() {
        txtID.setText("");
        txtName.setText("");
        txtSurname.setText("");
        txtAge.setText("");
        txtCell.setText("");
        cmbDegree.setSelectedIndex(0);
    }

    public static void main(String[] args) {
        // Launch Swing UI on the Event Dispatch Thread
        SwingUtilities.invokeLater(Client::new);
    }
}
