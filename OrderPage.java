package canteenmanagementsystemgui;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

/**
 * OrderPage.java
 * Main Order Dashboard of the Canteen Management System.
 *
 * Components: JFrame, JCheckBox (10), JTextField (10 qty + 1 studentId),
 *             JButton (Place Order only), JLabel (Subtotal, Tax, Total)
 *
 * Events:
 *   - ActionListener on each JCheckBox  -> live breakdown update
 *   - KeyAdapter on each qty JTextField -> live breakdown update
 *   - ActionListener on Place Order     -> stock check, saves to DB, shows receipt
 */
public class OrderPage extends JFrame {

    JCheckBox[] items;          // One checkbox per food item
    JTextField[] qty;           // Quantity field beside each item
    JTextField studentIdField;  // Student ID input

    // Prices matched by index to names[]
    int[] prices = {30, 20, 50, 40, 60, 25, 35, 45, 55, 70};

    // Food item names
    String[] names = {
        "Idli", "Coffee", "Sandwich", "Dosa", "Burger",
        "Tea", "Vada", "Pizza", "Noodles", "Fried Rice"
    };

    // Labels for live breakdown display
    JLabel lblSubtotal, lblTax, lblTotal;
    JButton placeOrderBtn;

    double finalTotal = 0;  // Stores computed total for Place Order

    OrderPage() {
        setTitle("Order Page");
        setSize(420, 690);
        setLayout(null);

        // Student ID
        JLabel sid = new JLabel("Student ID:");
        sid.setBounds(20, 10, 100, 25);
        add(sid);

        studentIdField = new JTextField();
        studentIdField.setBounds(120, 10, 150, 25);
        add(studentIdField);

        // Column headers
        JLabel hItem = new JLabel("Item");
        hItem.setFont(new Font("Arial", Font.BOLD, 12));
        hItem.setBounds(20, 42, 160, 20);
        add(hItem);

        JLabel hQty = new JLabel("Qty");
        hQty.setFont(new Font("Arial", Font.BOLD, 12));
        hQty.setBounds(200, 42, 50, 20);
        add(hQty);

        // Food item rows
        items = new JCheckBox[10];
        qty   = new JTextField[10];
        int y = 65;

        for (int i = 0; i < 10; i++) {
            items[i] = new JCheckBox(names[i] + " (Rs." + prices[i] + ")");
            items[i].setBounds(20, y, 170, 25);
            add(items[i]);

            qty[i] = new JTextField("0");
            qty[i].setBounds(200, y, 50, 25);
            add(qty[i]);

            // EVENT: checkbox toggle -> live update
            items[i].addActionListener(new ActionListener() {
                public void actionPerformed(ActionEvent e) {
                    updateBreakdown();
                }
            });

            // EVENT: key typed in qty -> live update
            qty[i].addKeyListener(new KeyAdapter() {
                public void keyReleased(KeyEvent e) {
                    updateBreakdown();
                }
            });

            y += 35;
        }

        // Bill Summary section
        int by = y + 12;

        JSeparator sep = new JSeparator();
        sep.setBounds(20, by, 370, 2);
        add(sep);
        by += 10;

        JLabel heading = new JLabel("Bill Summary");
        heading.setFont(new Font("Arial", Font.BOLD, 13));
        heading.setBounds(20, by, 200, 22);
        add(heading);
        by += 28;

        // Subtotal
        JLabel lbSub = new JLabel("Subtotal :");
        lbSub.setBounds(20, by, 120, 22);
        add(lbSub);
        lblSubtotal = new JLabel("Rs. 0.00");
        lblSubtotal.setBounds(160, by, 140, 22);
        add(lblSubtotal);
        by += 26;

        // Tax
        JLabel lbTax = new JLabel("Tax (5%) :");
        lbTax.setBounds(20, by, 120, 22);
        add(lbTax);
        lblTax = new JLabel("Rs. 0.00");
        lblTax.setBounds(160, by, 140, 22);
        add(lblTax);
        by += 26;

        // Total — bold
        JLabel lbTot = new JLabel("Total :");
        lbTot.setFont(new Font("Arial", Font.BOLD, 13));
        lbTot.setBounds(20, by, 120, 22);
        add(lbTot);
        lblTotal = new JLabel("Rs. 0.00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 13));
        lblTotal.setBounds(160, by, 140, 22);
        add(lblTotal);
        by += 36;

        // Place Order button
        placeOrderBtn = new JButton("Place Order");
        placeOrderBtn.setBounds(110, by, 180, 32);
        add(placeOrderBtn);

        placeOrderBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                saveOrder();
            }
        });

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setVisible(true);
    }

    /**
     * updateBreakdown() — called live on checkbox/key events.
     * Recomputes and displays Subtotal, Tax (5%), and Total.
     */
    void updateBreakdown() {
        int subtotal = 0;
        try {
            for (int i = 0; i < 10; i++) {
                if (items[i].isSelected()) {
                    int q = 1;
                    String t = qty[i].getText().trim();
                    if (!t.isEmpty()) q = Integer.parseInt(t);
                    if (q < 1) q = 1;
                    subtotal += q * prices[i];
                }
            }
            double tax   = subtotal * 0.05;
            double total = subtotal + tax;
            finalTotal   = total;

            lblSubtotal.setText(String.format("Rs. %.2f", (double) subtotal));
            lblTax.setText(String.format("Rs. %.2f", tax));
            lblTotal.setText(String.format("Rs. %.2f", total));
        } catch (Exception e) {
            // Non-numeric qty — skip silently
        }
    }

    /**
     * saveOrder() — called when Place Order is clicked.
     *
     * Steps:
     *  1. Validate Student ID and item selection.
     *  2. STOCK CHECK: query DB stock for each item.
     *     If ordered qty > available stock -> show "Insufficient Stock" error and STOP.
     *  3. INSERT order into 'orders' table.
     *  4. UPDATE (decrement) stock in 'items' table.
     *  5. Show College Canteen Receipt dialog.
     */
    void saveOrder() {

        String sid = studentIdField.getText().trim();
        if (sid.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please enter Student ID.", "Missing ID", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean anySelected = false;
        for (int i = 0; i < 10; i++) {
            if (items[i].isSelected()) { anySelected = true; break; }
        }
        if (!anySelected) {
            JOptionPane.showMessageDialog(this,
                "Please select at least one item.", "No Items", JOptionPane.WARNING_MESSAGE);
            return;
        }

        updateBreakdown();  // Refresh finalTotal before saving

        try {
            Connection con = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/canteen_db", "root", "1234");

            // ── STOCK VALIDATION ─────────────────────────
            // For every selected item, check DB stock BEFORE placing order.
            // If requested qty > available stock, show error and abort.
            for (int i = 0; i < 10; i++) {
                if (items[i].isSelected()) {
                    int q = 1;
                    String t = qty[i].getText().trim();
                    if (!t.isEmpty()) q = Integer.parseInt(t);

                    PreparedStatement psCheck = con.prepareStatement(
                        "SELECT stock FROM items WHERE name = ?");
                    psCheck.setString(1, names[i]);
                    ResultSet rs = psCheck.executeQuery();

                    if (rs.next()) {
                        int available = rs.getInt("stock");
                        if (q > available) {
                            // Insufficient stock — show error, do not place order
                            JOptionPane.showMessageDialog(this,
                                "Insufficient Stock!\n\n" +
                                "Item      : " + names[i] + "\n" +
                                "Requested : " + q + "\n" +
                                "Available : " + available + "\n\n" +
                                "Please reduce the quantity and try again.",
                                "Insufficient Stock",
                                JOptionPane.ERROR_MESSAGE);
                            con.close();
                            return;
                        }
                    }
                }
            }

            // ── INSERT order record ───────────────────────
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO orders(student_id, total_amount) VALUES(?, ?)");
            ps.setString(1, sid);
            ps.setDouble(2, finalTotal);
            ps.executeUpdate();

            // ── Build receipt + DECREMENT stock ──────────
            StringBuilder receipt = new StringBuilder();
            receipt.append("=====================================\n");
            receipt.append("       COLLEGE CANTEEN RECEIPT       \n");
            receipt.append("=====================================\n");
            receipt.append("Student ID : ").append(sid).append("\n");
            receipt.append("-------------------------------------\n");
            receipt.append(String.format("%-12s %4s  %10s\n", "Item", "Qty", "Amount"));
            receipt.append("-------------------------------------\n");

            int subtotal = 0;
            for (int i = 0; i < 10; i++) {
                if (items[i].isSelected()) {
                    int q = 1;
                    String t = qty[i].getText().trim();
                    if (!t.isEmpty()) q = Integer.parseInt(t);
                    int cost = q * prices[i];
                    subtotal += cost;

                    receipt.append(String.format("%-12s  x%-3d  Rs.%-8.2f\n",
                        names[i], q, (double) cost));

                    PreparedStatement ps2 = con.prepareStatement(
                        "UPDATE items SET stock = stock - ? WHERE name = ?");
                    ps2.setInt(1, q);
                    ps2.setString(2, names[i]);
                    ps2.executeUpdate();
                }
            }

            double tax       = subtotal * 0.05;
            double grandTotal = subtotal + tax;

            receipt.append("-------------------------------------\n");
            receipt.append(String.format("%-20s Rs.%.2f\n", "Subtotal :", (double) subtotal));
            receipt.append(String.format("%-20s Rs.%.2f\n", "Tax (5%) :", tax));
            receipt.append("=====================================\n");
            receipt.append(String.format("%-20s Rs.%.2f\n", "TOTAL PAYABLE :", grandTotal));
            receipt.append("=====================================\n");
            receipt.append("  Thank you! Enjoy your meal!  \n");
            receipt.append("=====================================\n");

            con.close();

            JOptionPane.showMessageDialog(this,
                receipt.toString(),
                "Order Placed Successfully!",
                JOptionPane.INFORMATION_MESSAGE);

            // Reset form for next order
            for (int i = 0; i < 10; i++) {
                items[i].setSelected(false);
                qty[i].setText("1");
            }
            studentIdField.setText("");
            finalTotal = 0;
            lblSubtotal.setText("Rs. 0.00");
            lblTax.setText("Rs. 0.00");
            lblTotal.setText("Rs. 0.00");

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}
