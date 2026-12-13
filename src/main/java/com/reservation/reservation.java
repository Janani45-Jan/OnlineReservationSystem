
package com.reservation;

import javax.swing.*;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class reservation extends JFrame {

    JTextField passengerName;
    JTextField trainNumber;
    JTextField trainName;
    JTextField journeyDate;
    JTextField source;
    JTextField destination;

    JComboBox<String> classType;

    public reservation() {

        setTitle("Ticket Reservation");
        setSize(500, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));

        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        passengerName = new JTextField();
        trainNumber = new JTextField();
        trainName = new JTextField();
        journeyDate = new JTextField();
        source = new JTextField();
        destination = new JTextField();

        trainName.setEditable(false);

        classType = new JComboBox<>(new String[]{
                "Sleeper",
                "AC 3 Tier",
                "AC 2 Tier",
                "AC First Class",
                "Second Sitting"
        });

        JButton findTrain = new JButton("Find Train");
        JButton bookButton = new JButton("BOOK TICKET");

        panel.add(new JLabel("Passenger Name:"));
        panel.add(passengerName);

        panel.add(new JLabel("Train Number:"));
        panel.add(trainNumber);

        panel.add(new JLabel("Train Name:"));
        panel.add(trainName);

        panel.add(new JLabel("Find Train:"));
        panel.add(findTrain);

        panel.add(new JLabel("Class Type:"));
        panel.add(classType);

        panel.add(new JLabel("Journey Date (YYYY-MM-DD):"));
        panel.add(journeyDate);

        panel.add(new JLabel("Source Station:"));
        panel.add(source);

        panel.add(new JLabel("Destination Station:"));
        panel.add(destination);

        panel.add(new JLabel("Reservation:"));
        panel.add(bookButton);

        add(panel);

        findTrain.addActionListener(e -> findTrainName());

        trainNumber.addActionListener(e -> findTrainName());

        bookButton.addActionListener(e -> bookTicket());

        setVisible(true);
    }

    private void findTrainName() {

        String number = trainNumber.getText().trim();

        if (!number.matches("\\d+")) {
            JOptionPane.showMessageDialog(this,
                    "Enter a valid numeric train number!");
            return;
        }

        String name = TrainDetails.getTrainName(
                Integer.parseInt(number)
        );

        if (name != null) {

            trainName.setText(name);

        } else {

            trainName.setText("");

            JOptionPane.showMessageDialog(this,
                    "Train not found!");
        }
    }

    private void bookTicket() {

        String passenger = passengerName.getText().trim();
        String number = trainNumber.getText().trim();
        String train = trainName.getText().trim();
        String date = journeyDate.getText().trim();
        String from = source.getText().trim();
        String to = destination.getText().trim();

        String selectedClass = (String) classType.getSelectedItem();

        if (passenger.isEmpty() ||
                number.isEmpty() ||
                train.isEmpty() ||
                date.isEmpty() ||
                from.isEmpty() ||
                to.isEmpty()) {

            JOptionPane.showMessageDialog(this,
                    "Please fill all required fields!");
            return;
        }

        if (!number.matches("\\d+")) {
            JOptionPane.showMessageDialog(this,
                    "Train number must be numeric!");
            return;
        }

        if (from.equalsIgnoreCase(to)) {
            JOptionPane.showMessageDialog(this,
                    "Source and destination must be different!");
            return;
        }

        LocalDate travelDate;

        try {

            travelDate = LocalDate.parse(date);

            if (travelDate.isBefore(LocalDate.now())) {
                JOptionPane.showMessageDialog(this,
                        "Journey date cannot be in the past!");
                return;
            }

        } catch (DateTimeParseException ex) {

            JOptionPane.showMessageDialog(this,
                    "Enter date in YYYY-MM-DD format!");
            return;
        }

        int trainNo = Integer.parseInt(number);

        // Verify train exists in database
        String actualTrainName = TrainDetails.getTrainName(trainNo);

        if (actualTrainName == null ||
                !actualTrainName.equals(train)) {

            JOptionPane.showMessageDialog(this,
                    "Please select a valid train!");
            return;
        }

        String sql = "INSERT INTO reservations " +
                "(passenger_name, train_number, train_name, " +
                "class_type, journey_date, source_station, destination_station) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, passenger);
            ps.setInt(2, trainNo);
            ps.setString(3, actualTrainName);
            ps.setString(4, selectedClass);
            ps.setDate(5, Date.valueOf(travelDate));
            ps.setString(6, from);
            ps.setString(7, to);

            int result = ps.executeUpdate();

            if (result > 0) {

                try (ResultSet keys = ps.getGeneratedKeys()) {

                    if (keys.next()) {

                        long pnr = keys.getLong(1);

                        JOptionPane.showMessageDialog(this,
                                "BOOKING SUCCESSFUL!\n\n" +
                                        "PNR Number: " + pnr +
                                        "\nPassenger: " + passenger +
                                        "\nTrain: " + actualTrainName +
                                        "\nTrain Number: " + trainNo +
                                        "\nClass: " + selectedClass +
                                        "\nJourney Date: " + date +
                                        "\nFrom: " + from +
                                        "\nTo: " + to);

                        dispose();
                    }
                }
            }

        } catch (SQLException ex) {

            JOptionPane.showMessageDialog(this,
                    "Booking Error: " + ex.getMessage());
        }
    }
}
