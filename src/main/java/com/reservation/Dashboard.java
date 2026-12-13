
package com.reservation;

import javax.swing.*;
import java.awt.*;

public class Dashboard extends JFrame {

    public Dashboard() {

        setTitle("Online Train Reservation System");
        setSize(750, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        Color blue = new Color(25, 70, 130);
        Color light = new Color(240, 245, 252);

        JPanel main = new JPanel(new BorderLayout(20, 20));
        main.setBackground(light);
        main.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        JLabel title = new JLabel(
                "ONLINE TRAIN RESERVATION SYSTEM",
                JLabel.CENTER
        );

        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(blue);

        JLabel subtitle = new JLabel(
                "Welcome! Manage your train bookings here.",
                JLabel.CENTER
        );

        subtitle.setFont(new Font("Arial", Font.PLAIN, 15));

        JPanel heading = new JPanel(new GridLayout(2, 1, 5, 5));
        heading.setBackground(light);
        heading.add(title);
        heading.add(subtitle);

        JButton book = new JButton("BOOK TICKET");
        JButton cancel = new JButton("CANCEL TICKET");
        JButton logout = new JButton("LOGOUT");

        styleButton(book, blue);
        styleButton(cancel, new Color(20, 140, 110));
        styleButton(logout, new Color(190, 55, 55));

        JPanel buttons = new JPanel(new GridLayout(3, 1, 20, 20));
        buttons.setBackground(light);
        buttons.setBorder(BorderFactory.createEmptyBorder(35, 100, 35, 100));

        buttons.add(book);
        buttons.add(cancel);
        buttons.add(logout);

        book.addActionListener(e -> new reservation());

        cancel.addActionListener(e -> new Cancellation());

        logout.addActionListener(e -> {
            dispose();
            new Login();
        });

        main.add(heading, BorderLayout.NORTH);
        main.add(buttons, BorderLayout.CENTER);

        add(main);

        setVisible(true);
    }

    private void styleButton(JButton button, Color color) {

        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 16));
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }
}
