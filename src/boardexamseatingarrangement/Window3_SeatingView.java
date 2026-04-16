/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package boardexamseatingarrangement;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

// --- WINDOW 3: SEATING VISUALIZATION (Modified to JPanel) ---
class Window3_SeatingView {
    private JComboBox<String> cmbExams;
    private JPanel seatingPanel;
    private JPanel mainPanel; 

    public Window3_SeatingView() {
        mainPanel = new JPanel(new BorderLayout()); 
        
        JPanel topPanel = new JPanel();
        topPanel.setLayout(new FlowLayout());
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JLabel lblSelect = new JLabel("Select Exam:");
        cmbExams = new JComboBox<>();
        updateExamComboBox();

        JButton btnView = new JButton("View Seating");
        btnView.addActionListener(e -> displaySeating());

        topPanel.add(lblSelect);
        topPanel.add(cmbExams);
        topPanel.add(btnView);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        seatingPanel = new JPanel();
        seatingPanel.setBackground(Color.WHITE);
        mainPanel.add(new JScrollPane(seatingPanel), BorderLayout.CENTER);

        // --- Legend Panel ---
        JPanel legendPanel = new JPanel();
        legendPanel.setLayout(new FlowLayout(FlowLayout.CENTER, 20, 10)); 
        legendPanel.setBackground(new Color(240, 240, 240));

        // Load images for legend
        ImageIcon greenIcon = new ImageIcon();
        ImageIcon blackIcon = new ImageIcon();
        
        try {
            ImageIcon greenIconRaw = new ImageIcon(getClass().getResource("green.png"));
            Image greenImg = greenIconRaw.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            greenIcon = new ImageIcon(greenImg);

            ImageIcon blackIconRaw = new ImageIcon(getClass().getResource("black.png"));
            Image blackImg = blackIconRaw.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            blackIcon = new ImageIcon(blackImg);
        } catch (Exception e) {
            System.out.println("Legend icons not found.");
        }

        JLabel legend1 = new JLabel("Assigned", greenIcon, SwingConstants.LEFT);
        legend1.setFont(new Font("Arial", Font.BOLD, 14));
        legend1.setIconTextGap(10);

        JLabel legend2 = new JLabel("Empty", blackIcon, SwingConstants.LEFT);
        legend2.setFont(new Font("Arial", Font.BOLD, 14));
        legend2.setIconTextGap(10);

        legendPanel.add(legend1);
        legendPanel.add(legend2);
        mainPanel.add(legendPanel, BorderLayout.SOUTH);
    }
    
    public JPanel getPanel() {
        return mainPanel;
    }

    private void updateExamComboBox() {
        cmbExams.removeAllItems();
        for (ExamAssignment assignment : DataStorage.assignments) {
            cmbExams.addItem(assignment.examName + " - " + assignment.roomName);
        }
    }

    private void displaySeating() {
        int selectedIndex = cmbExams.getSelectedIndex();
        if (selectedIndex < 0) {
            JOptionPane.showMessageDialog(mainPanel, "No exam selected!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        ExamAssignment assignment = DataStorage.assignments.get(selectedIndex);

        String roomSize = DataStorage.rooms
                .stream()
                .filter(r -> r.roomName.equals(assignment.roomName))
                .findFirst()
                .get().roomSize;

        String[] sizeParts = roomSize.split("x");
        int rows = Integer.parseInt(sizeParts[0].trim());
        int cols = Integer.parseInt(sizeParts[1].trim());

        seatingPanel.removeAll();
        seatingPanel.setLayout(new GridLayout(rows, cols, 10, 10));
        
        for (int i = 0; i < assignment.assignedSeats.length; i++) {
            JButton seatBtn = new JButton("" + (i + 1));

            try {
                ImageIcon seatIcon = new ImageIcon(getClass().getResource("seat.png"));
                Image scaled = seatIcon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
                seatBtn.setIcon(new ImageIcon(scaled));
            } catch (Exception e) {
                // If image fails, just show text
            }

            seatBtn.setPreferredSize(new Dimension(60, 60));
            seatBtn.setHorizontalTextPosition(SwingConstants.CENTER);
            seatBtn.setVerticalTextPosition(SwingConstants.CENTER);
            
            if (assignment.assignedSeats[i] != null) {
                seatBtn.setBackground(new Color(100, 255, 100));
                seatBtn.setText("" + (i + 1));
                final int seatIndex = i;
                seatBtn.setToolTipText(assignment.assignedSeats[i]);
                seatBtn.addActionListener(e -> {
                    JOptionPane.showMessageDialog(mainPanel, 
                        "Seat " + (seatIndex + 1) + ": " + assignment.assignedSeats[seatIndex],
                        "Seat Info", JOptionPane.INFORMATION_MESSAGE);
                });
            } else {
                seatBtn.setBackground(Color.BLACK);
                seatBtn.setText("" + (i + 1));
                seatBtn.setForeground(Color.WHITE);
            }
            
            seatingPanel.add(seatBtn);
        }
        
        seatingPanel.revalidate();
        seatingPanel.repaint();
    }
}