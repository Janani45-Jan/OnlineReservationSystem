
package com.reservation;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class Cancellation extends JFrame {

    JTextField pnrField;
    JTextArea details;

    JButton fetchButton;
    JButton cancelButton;

    long currentPNR = -1;

    public Cancellation() {

        setTitle("Ticket Cancellation");
        setSize(500, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        JPanel top = new JPanel(new GridLayout(2, 2, 10, 10));

        pnrField = new JTextField();

        fetchButton = new JButton("FETCH");

        top.add(new JLabel("Enter PNR Number:"));
        top.add(pnrField);
        top.add(new JLabel(""));
        top.add(fetchButton);

        details = new JTextArea();
        details.setEditable(false);
        details.setFont(new Font("Monospaced", Font.PLAIN, 13));

        cancelButton = new JButton("CONFIRM CANCELLATION");
        cancelButton.setEnabled(false);

        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(details), BorderLayout.CENTER);
        panel.add(cancelButton, BorderLayout.SOUTH);

        add(panel);

        fetchButton.addActionListener(e -> fetchBooking());

        cancelButton.addActionListener(e -> cancelBooking());

        setVisible(true);
    }

    private void fetchBooking() {

        String pnr = pnrField.getText().trim();

        if (!pnr.matches("\\d+")) {

            JOptionPane.showMessageDialog(this,
                    "Enter a valid PNR number!");

            return;
        }

        String sql = "SELECT * FROM reservations WHERE pnr=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, Long.parseLong(pnr));

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {

                currentPNR = rs.getLong("pnr");

                details.setText(
                        "BOOKING DETAILS\n\n" +
                                "PNR Number: " + currentPNR + "\n" +
                                "Passenger: " + rs.getString("passenger_name") + "\n" +
                                "Train Number: " + rs.getInt("train_number") + "\n" +
                                "Train Name: " + rs.getString("train_name") + "\n" +
                                "Class: " + rs.getString("class_type") + "\n" +
                                "Journey Date: " + rs.getDate("journey_date") + "\n" +
                                "Source: " + rs.getString("source_station") + "\n" +
                                "Destination: " + rs.getString("destination_station")
                );

                cancelButton.setEnabled(true);

            } else {

                currentPNR = -1;
                details.setText("No booking found!");

                cancelButton.setEnabled(false);

                JOptionPane.showMessageDialog(this,
                        "Invalid PNR Number!");
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this,
                    "Error: " + ex.getMessage());
        }
    }

    private void cancelBooking() {

        if (currentPNR == -1) {
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel this ticket?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        String sql = "DELETE FROM reservations WHERE pnr=?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setLong(1, currentPNR);

            int result = ps.executeUpdate();

            if (result > 0) {

                JOptionPane.showMessageDialog(this,
                        "Ticket Cancelled Successfully!");

                details.setText("Booking Cancelled.");

                pnrField.setText("");

                currentPNR = -1;

                cancelButton.setEnabled(false);

            } else {

                JOptionPane.showMessageDialog(this,
                        "Booking could not be cancelled.");
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this,
                    "Cancellation Error: " + ex.getMessage());
        }
    }
}
