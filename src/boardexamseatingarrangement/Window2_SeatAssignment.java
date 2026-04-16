/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package boardexamseatingarrangement;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;

// --- WINDOW 2: SEAT ASSIGNMENT (Modified to JPanel) ---
class Window2_SeatAssignment {
    private JComboBox<String> cmbExistingExams;
    private JTextField txtExamName;
    private JSpinner spinnerSeatNo;
    private JComboBox<String> cmbRoomNo;
    private DefaultListModel<String> listModel;
    private JList<String> assignmentList;
    private ExamAssignment currentAssignment;
    private JPanel availableSeatsPanel;
    private JScrollPane availableSeatsScrollPane;
    private JPanel mainPanel; 

    public Window2_SeatAssignment() {
        mainPanel = new JPanel(null); 
        mainPanel.setBackground(new Color(245, 245, 255));

        JLabel title = new JLabel("ASSIGNING OF ROOMS");
        title.setBounds(50, 20, 500, 40);
        title.setFont(new Font("Arial", Font.BOLD, 28));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        mainPanel.add(title);

        JPanel panel = new JPanel();
        panel.setBounds(100, 80, 400, 200); // Increased width
        panel.setBackground(new Color(255, 200, 124));
        panel.setLayout(null);
        panel.setBorder(BorderFactory.createLineBorder(Color.ORANGE.darker(), 1)); 

        // 1. Select Exam Row 
        JLabel lblSelectExam = new JLabel("Select Exam:");
        lblSelectExam.setBounds(20, 20, 120, 25);
        lblSelectExam.setFont(new Font("Arial", Font.BOLD, 14)); 
        panel.add(lblSelectExam);

        cmbExistingExams = new JComboBox<>();
        cmbExistingExams.setBounds(140, 20, 220, 25);
        cmbExistingExams.addActionListener(e -> loadSelectedExam());
        panel.add(cmbExistingExams);

        // 2. Name of Exam Row 
        JLabel lblExam = new JLabel("Name of Exam: ");
        lblExam.setBounds(20, 60, 300, 25);
        lblExam.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(lblExam);

        txtExamName = new JTextField();
        txtExamName.setBounds(140, 60, 220, 25);
        panel.add(txtExamName);

        // 3. Room No Row 
        JLabel lblRoom = new JLabel("Room No.:");
        lblRoom.setBounds(20, 100, 100, 25);
        lblRoom.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(lblRoom);

        cmbRoomNo = new JComboBox<>();
        cmbRoomNo.setBounds(140, 100, 220, 30);
        cmbRoomNo.setFont(new Font("Arial", Font.BOLD, 14));
        updateRoomComboBox(); 
        cmbRoomNo.addActionListener(e -> onRoomSelectionChanged());
        panel.add(cmbRoomNo);

        // 4. Seat No Row 
        JLabel lblSeat = new JLabel("Seat No:");
        lblSeat.setBounds(20, 145, 100, 25);
        lblSeat.setFont(new Font("Arial", Font.PLAIN, 14));
        panel.add(lblSeat);

        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(1, 1, 100, 1);
        spinnerSeatNo = new JSpinner(spinnerModel);
        spinnerSeatNo.setBounds(140, 145, 220, 30);
        spinnerSeatNo.setFont(new Font("Arial", Font.BOLD, 14));
        ((JSpinner.DefaultEditor) spinnerSeatNo.getEditor()).getTextField().setHorizontalAlignment(JTextField.CENTER);
        spinnerSeatNo.addChangeListener(e -> updateAvailableSeatsDisplay());
        panel.add(spinnerSeatNo);

        mainPanel.add(panel);
        updateExamDropdown(); 

        // Available Seats Section 
        availableSeatsPanel = new JPanel();
        availableSeatsPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 5, 5));
        availableSeatsPanel.setBackground(Color.WHITE);

        availableSeatsScrollPane = new JScrollPane(availableSeatsPanel);
        availableSeatsScrollPane.setBounds(100, 290, 400, 80); 
        availableSeatsScrollPane.setBorder(BorderFactory.createTitledBorder("Available Seats"));
        mainPanel.add(availableSeatsScrollPane);

        // Assigned List Section 
        listModel = new DefaultListModel<>();
        assignmentList = new JList<>(listModel);
        JScrollPane scrollPane = new JScrollPane(assignmentList);
        scrollPane.setBounds(100, 380, 400, 100); 
        scrollPane.setBorder(BorderFactory.createTitledBorder("Assigned Seats"));
        mainPanel.add(scrollPane);

        // Buttons 
        JButton btnAssign = new JButton("Assign Seat");
        btnAssign.setBounds(100, 490, 120, 35); 
        btnAssign.addActionListener(e -> assignSeat());
        mainPanel.add(btnAssign);

        JButton btnDelete = new JButton("Delete");
        btnDelete.setBounds(240, 490, 120, 35); 
        btnDelete.addActionListener(e -> deleteAssignment());
        mainPanel.add(btnDelete);

        JButton btnNew = new JButton("New Exam");
        btnNew.setBounds(380, 490, 120, 35); 
        btnNew.addActionListener(e -> createNewExam());
        mainPanel.add(btnNew);
    }
    
    public JPanel getPanel() {
        return mainPanel;
    }

    private void loadSelectedExam() {
        int index = cmbExistingExams.getSelectedIndex();
        if (index < 0) return;
        if (index >= DataStorage.assignments.size()) return;

        currentAssignment = DataStorage.assignments.get(index);
        txtExamName.setText(currentAssignment.examName);

        for (int i = 0; i < DataStorage.rooms.size(); i++) {
            if (DataStorage.rooms.get(i).roomName.equals(currentAssignment.roomName)) {
                cmbRoomNo.setSelectedIndex(i);
                break;
            }
        }
        updateAssignmentList();
    }

    private void updateExamDropdown() {
        ActionListener[] listeners = cmbExistingExams.getActionListeners();
        for (ActionListener listener : listeners) {
            cmbExistingExams.removeActionListener(listener);
        }

        cmbExistingExams.removeAllItems();
        for (ExamAssignment exam : DataStorage.assignments) {
            cmbExistingExams.addItem(exam.examName + " (" + exam.roomName + ")");
        }

        for (ActionListener listener : listeners) {
            cmbExistingExams.addActionListener(listener);
        }
    }

    private void updateRoomComboBox() {
        cmbRoomNo.removeAllItems();
        for (Room room : DataStorage.rooms) {
            cmbRoomNo.addItem(room.roomName + " (" + room.seatsAlloted + " seats)");
        }
    }

    private void onRoomSelectionChanged() {
        if (currentAssignment == null) return;
        
        int selectedIndex = cmbRoomNo.getSelectedIndex();
        if (selectedIndex < 0) return;
        
        Room selectedRoom = DataStorage.rooms.get(selectedIndex);
        
        if (!currentAssignment.roomName.equals(selectedRoom.roomName)) {
            int confirm = JOptionPane.showConfirmDialog(mainPanel,
                "Changing room will clear current seat assignments. Continue?",
                "Confirm Room Change",
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                currentAssignment.roomName = selectedRoom.roomName;
                currentAssignment.assignedSeats = new String[selectedRoom.seatsAlloted];
                
                SpinnerNumberModel model = (SpinnerNumberModel) spinnerSeatNo.getModel();
                model.setMaximum(selectedRoom.seatsAlloted);
                model.setValue(1);
                
                updateAssignmentList();
                updateAvailableSeatsDisplay();
                updateExamDropdown(); 
                JOptionPane.showMessageDialog(mainPanel, "Room changed successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                for (int i = 0; i < DataStorage.rooms.size(); i++) {
                    if (DataStorage.rooms.get(i).roomName.equals(currentAssignment.roomName)) {
                        cmbRoomNo.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }
    }
    
    private void updateAvailableSeatsDisplay() {
        availableSeatsPanel.removeAll();
        
        if (currentAssignment == null) {
            availableSeatsPanel.revalidate();
            availableSeatsPanel.repaint();
            return;
        }
        
        for (int i = 0; i < currentAssignment.assignedSeats.length; i++) {
            final int seatNumber = i + 1;
            JButton seatBtn = new JButton(String.valueOf(seatNumber));
            seatBtn.setPreferredSize(new Dimension(45, 35));
            seatBtn.setFont(new Font("Arial", Font.BOLD, 12));
            
            if (currentAssignment.assignedSeats[i] != null) {
                seatBtn.setBackground(new Color(255, 100, 100));
                seatBtn.setForeground(Color.WHITE);
                seatBtn.setToolTipText(currentAssignment.assignedSeats[i]);
            } else {
                seatBtn.setBackground(new Color(100, 255, 100));
                seatBtn.setToolTipText("Available");
                seatBtn.addActionListener(e -> {
                    spinnerSeatNo.setValue(seatNumber);
                });
            }
            
            availableSeatsPanel.add(seatBtn);
        }
        
        availableSeatsPanel.revalidate();
        availableSeatsPanel.repaint();
    }
    
    private void createNewExam() {
        if (DataStorage.rooms.isEmpty()) {
            JOptionPane.showMessageDialog(mainPanel, "Please create a room first!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String examName = txtExamName.getText().trim();
        if (examName.isEmpty()) {
            JOptionPane.showMessageDialog(mainPanel, "Please enter exam name!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        int selectedIndex = cmbRoomNo.getSelectedIndex();
        if (selectedIndex < 0) return;
        
        Room selectedRoom = DataStorage.rooms.get(selectedIndex);
        currentAssignment = new ExamAssignment(examName, selectedRoom.roomName, selectedRoom.seatsAlloted);
        DataStorage.assignments.add(currentAssignment);
        
        SpinnerNumberModel model = (SpinnerNumberModel) spinnerSeatNo.getModel();
        model.setMaximum(selectedRoom.seatsAlloted);
        model.setValue(1);
        
        listModel.clear();
        updateAvailableSeatsDisplay();
        
        updateExamDropdown(); 
        cmbExistingExams.setSelectedIndex(DataStorage.assignments.size() - 1);
        
        JOptionPane.showMessageDialog(mainPanel, "New exam created!", "Success", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void assignSeat() {
        if (currentAssignment == null) {
            JOptionPane.showMessageDialog(mainPanel, "Please create an exam first!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            int seatNo = (Integer) spinnerSeatNo.getValue();
            
            if (seatNo < 1 || seatNo > currentAssignment.assignedSeats.length) {
                JOptionPane.showMessageDialog(mainPanel, "Invalid seat number!", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            if (currentAssignment.assignedSeats[seatNo - 1] != null) {
                int confirm = JOptionPane.showConfirmDialog(mainPanel,
                    "Seat " + seatNo + " is already assigned to: " + currentAssignment.assignedSeats[seatNo - 1] + "\nReassign?",
                    "Seat Occupied",
                    JOptionPane.YES_NO_OPTION);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            
            String examineeName = JOptionPane.showInputDialog(mainPanel, "Enter examinee name for Seat " + seatNo + ":");
            if (examineeName != null && !examineeName.trim().isEmpty()) {
                currentAssignment.assignedSeats[seatNo - 1] = examineeName.trim();
                updateAssignmentList();
                updateAvailableSeatsDisplay();
                
                for (int i = seatNo; i < currentAssignment.assignedSeats.length; i++) {
                    if (currentAssignment.assignedSeats[i] == null) {
                        spinnerSeatNo.setValue(i + 1);
                        break;
                    }
                }
                
                JOptionPane.showMessageDialog(mainPanel, "Seat assigned successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(mainPanel, "Invalid seat number!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void deleteAssignment() {
        String selectedValue = assignmentList.getSelectedValue();
        
        if (selectedValue == null) {
            JOptionPane.showMessageDialog(mainPanel, "Please select a seat assignment to delete!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (currentAssignment == null) {
            JOptionPane.showMessageDialog(mainPanel, "No exam assignment found!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            String seatNumberStr = selectedValue.split(":")[0].replace("Seat ", "").trim();
            int seatNumber = Integer.parseInt(seatNumberStr);
            
            int confirm = JOptionPane.showConfirmDialog(mainPanel,
                "Delete " + selectedValue + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
            
            if (confirm == JOptionPane.YES_OPTION) {
                currentAssignment.assignedSeats[seatNumber - 1] = null;
                updateAssignmentList();
                updateAvailableSeatsDisplay();
                JOptionPane.showMessageDialog(mainPanel, "Seat assignment deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(mainPanel, "Error deleting assignment: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateAssignmentList() {
        listModel.clear();
        if (currentAssignment != null) {
            for (int i = 0; i < currentAssignment.assignedSeats.length; i++) {
                if (currentAssignment.assignedSeats[i] != null) {
                    listModel.addElement("Seat " + (i + 1) + ": " + currentAssignment.assignedSeats[i]);
                }
            }
        }
    }
}