/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


package boardexamseatingarrangement;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

// --- WINDOW 1: ROOM SETUP (Modified to JPanel) ---
class Window1_RoomSetup {
    private JTextField txtRoomName, txtRoomSize;
    private JLabel lblSeatsAlloted;
    private JPanel mainPanel; 

    public Window1_RoomSetup() {
        mainPanel = new JPanel(null); 
        mainPanel.setBackground(new Color(245, 245, 255)); // Light background

        JLabel title = new JLabel("LICENSURE EXAM ROOMS");
        title.setBounds(50, 30, 500, 40);
        title.setFont(new Font("Arial", Font.BOLD, 26));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(title); 

        JPanel panel = new JPanel();
        panel.setBounds(120, 100, 360, 200);
        panel.setBackground(new Color(255, 200, 124));
        panel.setLayout(null);
        panel.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));

        JLabel lblRoom = new JLabel("Room: ");
        lblRoom.setBounds(20, 30, 300, 25);
        lblRoom.setFont(new Font("Arial", Font.PLAIN, 16));
        panel.add(lblRoom);
        
        txtRoomName = new JTextField();
        txtRoomName.setBounds(90, 30, 230, 25);
        panel.add(txtRoomName);
        
        JLabel lblSize = new JLabel("Size: ");
        lblSize.setBounds(20, 70, 300, 25);
        lblSize.setFont(new Font("Arial", Font.PLAIN, 16));
        panel.add(lblSize);
        
        txtRoomSize = new JTextField("(e.g., 5x6)");
        txtRoomSize.setBounds(90, 70, 230, 25);
        txtRoomSize.setForeground(Color.GRAY);
        txtRoomSize.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) {
                if (txtRoomSize.getText().equals("(e.g., 5x6)")) {
                    txtRoomSize.setText("");
                    txtRoomSize.setForeground(Color.BLACK);
                }
            }
        });
        panel.add(txtRoomSize);
        
        JLabel lblSeats = new JLabel("Seats Alloted:");
        lblSeats.setBounds(20, 120, 150, 30);
        lblSeats.setFont(new Font("Arial", Font.PLAIN, 16));
        panel.add(lblSeats);
        
        lblSeatsAlloted = new JLabel("0");
        lblSeatsAlloted.setBounds(170, 115, 100, 40);
        lblSeatsAlloted.setFont(new Font("Arial", Font.BOLD, 20));
        lblSeatsAlloted.setBorder(BorderFactory.createLineBorder(Color.BLACK, 2));
        lblSeatsAlloted.setHorizontalAlignment(SwingConstants.CENTER);
        lblSeatsAlloted.setOpaque(true);
        lblSeatsAlloted.setBackground(new Color(255, 220, 150));
        panel.add(lblSeatsAlloted);
        
        mainPanel.add(panel);
        
        JButton btnSave = new JButton("SAVE ROOM");
        btnSave.setBounds(230, 380, 140, 40);
        btnSave.setBackground(new Color(100, 180, 255));
        btnSave.setFont(new Font("Arial", Font.BOLD, 14));
        btnSave.addActionListener(e -> saveRoom());
        mainPanel.add(btnSave);
        
        // Auto-calculate seats on room size change
        txtRoomSize.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                calculateSeats();
            }
        });
    }
    
    public JPanel getPanel() {
        return mainPanel;
    }

    private void calculateSeats() {
        try {
            String size = txtRoomSize.getText().trim();
            if (size.contains("x")) {
                String[] parts = size.split("x");
                int rows = Integer.parseInt(parts[0].trim());
                int cols = Integer.parseInt(parts[1].trim());
                lblSeatsAlloted.setText(String.valueOf(rows * cols));
            }
        } catch (Exception ex) {
            lblSeatsAlloted.setText("0");
        }
    }
    
    private void saveRoom() {
        String roomName = txtRoomName.getText().trim();
        String roomSize = txtRoomSize.getText().trim();
        
        if (roomName.isEmpty() || roomSize.isEmpty() || roomSize.equals("(e.g., 5x6)")) {
            JOptionPane.showMessageDialog(mainPanel, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (!roomSize.contains("x")) {
            JOptionPane.showMessageDialog(mainPanel, 
                "Invalid room size format!\nCorrect format: 5x6", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String[] parts = roomSize.split("x");
        if (parts.length < 2) {
            JOptionPane.showMessageDialog(mainPanel, 
                "Room size must have ROWS x COLUMNS\nExample: 5x6", 
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int rows = Integer.parseInt(parts[0].trim());
            int cols = Integer.parseInt(parts[1].trim());

            if (rows <= 0 || cols <= 0) {
                JOptionPane.showMessageDialog(mainPanel,
                    "Size numbers must be greater than 0!",
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(mainPanel,
                "Room size must contain numbers only!\nExample: 5x6",
                "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int seats = Integer.parseInt(lblSeatsAlloted.getText());
            if (seats <= 0) {
                JOptionPane.showMessageDialog(mainPanel, 
                    "Seats must be greater than 0!", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Room room = new Room(roomName, roomSize, seats);
            DataStorage.rooms.add(room);

            JOptionPane.showMessageDialog(mainPanel, 
                "Room saved successfully!", 
                "Success", JOptionPane.INFORMATION_MESSAGE);

            txtRoomName.setText("");
            txtRoomSize.setText("(e.g., 5x6)");
            txtRoomSize.setForeground(Color.GRAY);
            lblSeatsAlloted.setText("0");

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(mainPanel, 
                "Invalid input!", 
                "Error", JOptionPane.ERROR_MESSAGE);
        }        
    }
}