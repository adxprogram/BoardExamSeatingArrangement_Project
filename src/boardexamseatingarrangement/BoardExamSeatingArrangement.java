/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package boardexamseatingarrangement;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

// Main Application Class
public class BoardExamSeatingArrangement {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new MainApplicationFrame().setVisible(true);
        });
    }
}

// Data Storage Class
class DataStorage {
    static ArrayList<Room> rooms = new ArrayList<>();
    static ArrayList<ExamAssignment> assignments = new ArrayList<>();
}

// Room Class
class Room {
    String roomName;
    String roomSize;
    int seatsAlloted;
    
    public Room(String name, String size, int seats) {
        this.roomName = name;
        this.roomSize = size;
        this.seatsAlloted = seats;
    }
}

// Exam Assignment Class
class ExamAssignment {
    String examName;
    String roomName;
    String[] assignedSeats; 
    
    public ExamAssignment(String exam, String room, int totalSeats) {
        this.examName = exam;
        this.roomName = room;
        this.assignedSeats = new String[totalSeats];
    }
}

// --- MAIN APPLICATION FRAME (The Single Window Container) ---
class MainApplicationFrame extends JFrame {
    private JPanel cardPanel;
    private CardLayout cardLayout;

    public MainApplicationFrame() {
        setTitle("Licensure Exam Seating System");
        setSize(950, 650); // Adjusted size for better view
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Set Icon
        try {
            ImageIcon image = new ImageIcon(getClass().getResource("BoardExamSeatingArrangementIcon.png"));
            this.setIconImage(image.getImage());
        } catch (Exception e) {
            System.out.println("Icon not found.");
        }

        // 1. Create the Card Layout Panel (The right side content area)
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        // 2. Add the functional windows/panels to the CardLayout
        cardPanel.add(new Window1_RoomSetup().getPanel(), "SETUP");
        cardPanel.add(new Window2_SeatAssignment().getPanel(), "ASSIGN");
        cardPanel.add(new Window3_SeatingView().getPanel(), "VIEW");

        // 3. Create the Menu/Navigation Panel (The left side)
        JPanel menuPanel = createMenuPanel();

        // 4. Combine them using JSplitPane
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, menuPanel, cardPanel);
        splitPane.setDividerLocation(220); // Width of the menu
        splitPane.setDividerSize(2); // Thin divider
        splitPane.setEnabled(false); // Lock the divider

        add(splitPane, BorderLayout.CENTER);
        
        // Load default content
        cardLayout.show(cardPanel, "SETUP"); 
    }
    
    private JPanel createMenuPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new GridLayout(5, 1, 10, 10)); // 5 rows for spacing
        panel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        panel.setBackground(new Color(50, 50, 50)); // Dark sidebar

        JLabel titleLabel = new JLabel("<html><center>EXAM<br>MANAGEMENT</center></html>", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(Color.WHITE);
        panel.add(titleLabel);

        JButton btnSetup = createMenuButton("1. Room Setup");
        JButton btnAssign = createMenuButton("2. Assign Seats");
        JButton btnView = createMenuButton("3. View Seating");
        
        btnSetup.addActionListener(e -> cardLayout.show(cardPanel, "SETUP"));
        
        btnAssign.addActionListener(e -> {
             // Refresh the Assign panel to ensure dropdowns are up to date
             cardPanel.add(new Window2_SeatAssignment().getPanel(), "ASSIGN");
             cardLayout.show(cardPanel, "ASSIGN");
        });
        
        btnView.addActionListener(e -> {
            // Reinitialize View Window every time it's clicked to ensure data is fresh
            cardPanel.add(new Window3_SeatingView().getPanel(), "VIEW"); 
            cardLayout.show(cardPanel, "VIEW");
        });

        panel.add(btnSetup);
        panel.add(btnAssign);
        panel.add(btnView);

        return panel;
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        btn.setBackground(new Color(240, 240, 240));
        return btn;
    }
}