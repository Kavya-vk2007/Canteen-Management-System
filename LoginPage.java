package canteenmanagementsystemgui;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import java.sql.*;

/**
 * LoginPage.java
 * Starting window of the Canteen Management System.
 * Takes Username and Password, validates against the 'users' table in MySQL.
 * On success: opens OrderPage and closes itself.
 * On failure: shows 'Invalid Login' dialog.
 *
 * Components used: JFrame, JLabel, JTextField, JPasswordField, JButton
 * Events: ActionListener on Login button
 */
public class LoginPage extends JFrame implements ActionListener {

    JLabel l1, l2;          // Labels for Username and Password
    JTextField t1;           // Username input field
    JPasswordField t2;       // Password input (characters hidden)
    JButton login;           // Login button

    LoginPage() {
        setTitle("Login Page");
        setSize(300, 200);
        setLayout(null);     // Absolute positioning

        // Username label
        l1 = new JLabel("Username:");
        l1.setBounds(20, 30, 80, 25);
        add(l1);

        // Username text field
        t1 = new JTextField();
        t1.setBounds(100, 30, 150, 25);
        add(t1);

        // Password label
        l2 = new JLabel("Password:");
        l2.setBounds(20, 70, 80, 25);
        add(l2);

        // JPasswordField masks the password with dots
        t2 = new JPasswordField();
        t2.setBounds(100, 70, 150, 25);
        add(t2);

        // Login button — registered with this ActionListener
        login = new JButton("Login");
        login.setBounds(100, 110, 80, 25);
        add(login);
        login.addActionListener(this);

        setVisible(true);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    /**
     * actionPerformed - triggered when Login button is clicked.
     * Connects to MySQL, queries 'users' table with PreparedStatement.
     */
    public void actionPerformed(ActionEvent e) {
        String username = t1.getText();
        String password = new String(t2.getPassword());
        try {
            // Load MySQL JDBC driver
            Class.forName("com.mysql.jdbc.Driver");

            // Connect to canteen_db
            Connection con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/canteen_db",
                    "root",
                    "1234"
            );

            // PreparedStatement prevents SQL injection
            PreparedStatement ps = con.prepareStatement(
                    "SELECT * FROM users WHERE username=? AND password=?"
            );
            ps.setString(1, username); // Set username parameter
            ps.setString(2, password); // Set password parameter
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                // Credentials matched
                JOptionPane.showMessageDialog(this, "Login Successful");
                new OrderPage();   // Open Order Dashboard
                dispose();         // Close Login window
            } else {
                JOptionPane.showMessageDialog(this, "Invalid Login");
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] args) {
        new LoginPage(); // Launch the application
    }
}
