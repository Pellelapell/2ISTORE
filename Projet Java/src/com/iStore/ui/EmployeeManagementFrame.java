package com.iStore.ui;

import com.iStore.models.Employee;
import com.iStore.models.SessionManager;
import com.iStore.models.Store;
import com.iStore.repositories.EmployeeRepository;
import com.iStore.repositories.StoreRepository;
import com.iStore.repositories.UserRepository;
import com.iStore.models.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Frame pour gérer l'assignation des employés aux magasins
 */
public class EmployeeManagementFrame extends JFrame {
    private JTable employeeTable;
    private DefaultTableModel tableModel;
    private JButton addEmployeeBtn;
    private JButton removeEmployeeBtn;
    private JButton backBtn;
    private JLabel messageLabel;
    private JLabel infoLabel;
    private JComboBox<Store> storeComboBox;

    public EmployeeManagementFrame() {
        if (!SessionManager.getCurrentUserRole().equals("ADMIN")) {
            JOptionPane.showMessageDialog(null, "❌ Only admins can manage employees!");
            return;
        }

        setTitle("iStore - Employee Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 550);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top Panel - Store Selection with info
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));

        JPanel storePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        storePanel.add(new JLabel("Select Store:"));

        List<Store> stores = StoreRepository.readStores();
        if (stores.isEmpty()) {
            messageLabel = new JLabel("❌ No stores found! Create a store first.");
            messageLabel.setForeground(Color.RED);
            panel.add(messageLabel, BorderLayout.CENTER);
            add(panel);
            setVisible(true);
            return;
        }

        storeComboBox = new JComboBox<>(stores.toArray(new Store[0]));
        storeComboBox.addActionListener(e -> loadEmployees());
        storePanel.add(storeComboBox);

        infoLabel = new JLabel("Employees assigned to selected store:");
        infoLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        infoLabel.setForeground(new Color(100, 100, 100));

        topPanel.add(storePanel, BorderLayout.NORTH);
        topPanel.add(infoLabel, BorderLayout.SOUTH);
        panel.add(topPanel, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"Employee ID", "Username", "User Email", "User ID"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        employeeTable = new JTable(tableModel);
        employeeTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(employeeTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Message Label
        messageLabel = new JLabel("");
        messageLabel.setForeground(Color.GREEN);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        addEmployeeBtn = new JButton("Assign Employee to Store");
        addEmployeeBtn.setBackground(new Color(0, 153, 0));
        addEmployeeBtn.setForeground(Color.WHITE);
        addEmployeeBtn.addActionListener(e -> addEmployee());
        buttonPanel.add(addEmployeeBtn);

        removeEmployeeBtn = new JButton("Unassign Employee");
        removeEmployeeBtn.setBackground(new Color(204, 0, 0));
        removeEmployeeBtn.setForeground(Color.WHITE);
        removeEmployeeBtn.addActionListener(e -> removeEmployee());
        buttonPanel.add(removeEmployeeBtn);

        backBtn = new JButton("Back");
        backBtn.addActionListener(e -> dispose());
        buttonPanel.add(backBtn);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(messageLabel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(southPanel, BorderLayout.SOUTH);

        add(panel);
        loadEmployees();
        setVisible(true);
    }

    private void loadEmployees() {
        tableModel.setRowCount(0);
        Store selectedStore = (Store) storeComboBox.getSelectedItem();
        if (selectedStore == null) return;

        System.out.println("DEBUG: Loading employees for Store ID: " + selectedStore.getId());

        List<Employee> employees = EmployeeRepository.readEmployees();
        List<User> users = UserRepository.readUsers();

        int count = 0;
        for (Employee emp : employees) {
            if (emp.getStoreId() == selectedStore.getId()) {
                // Récupérer l'email de l'utilisateur
                String email = "Unknown";
                for (User user : users) {
                    if (user.getId() == emp.getUserId()) {
                        email = user.getEmail();
                        break;
                    }
                }
                tableModel.addRow(new Object[]{emp.getId(), emp.getUsername(), email, emp.getUserId()});
                count++;
            }
        }

        if (count == 0) {
            infoLabel.setText("No employees assigned to this store yet.");
            infoLabel.setForeground(new Color(200, 100, 0));
        } else {
            infoLabel.setText(count + " employee(s) assigned to store: " + selectedStore.getName());
            infoLabel.setForeground(new Color(0, 100, 0));
        }
    }

    private void addEmployee() {
        Store selectedStore = (Store) storeComboBox.getSelectedItem();
        if (selectedStore == null) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please select a store first!");
            return;
        }

        List<User> users = UserRepository.readUsers();
        if (users.isEmpty()) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ No users available! Create users first.");
            return;
        }

       // Filtrer les utilisateurs avec le rôle EMPLOYEE
       java.util.List<User> employeeUsers = new java.util.ArrayList<>();
       for (User user : users) {
            System.out.println("DEBUG: Checking user - Email: " + user.getEmail() + 
                 ", Role: '" + user.getRole() + "', Equals EMPLOYEE: " + "EMPLOYEE".equals(user.getRole()));
            if ("EMPLOYEE".equals(user.getRole())) {
                employeeUsers.add(user);
            }
        }

System.out.println("DEBUG: Found " + employeeUsers.size() + " EMPLOYEE users out of " + users.size() + " total users");

        if (employeeUsers.isEmpty()) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ No EMPLOYEE users available! Create employee accounts first.");
            return;
        }

        String[] userOptions = new String[employeeUsers.size()];
        for (int i = 0; i < employeeUsers.size(); i++) {
            User user = employeeUsers.get(i);
            userOptions[i] = user.getEmail() + " (" + user.getPseudo() + ") - ID: " + user.getId();
        }

        int userIndex = JOptionPane.showOptionDialog(this,
                "Select an EMPLOYEE user to assign to: " + selectedStore.getName(),
                "Assign Employee to Store",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, userOptions, userOptions[0]);

        if (userIndex >= 0) {
            User selectedUser = employeeUsers.get(userIndex);

            // Vérifier si cet utilisateur est déjà assigné à ce magasin
            List<Employee> existingEmployees = EmployeeRepository.readEmployees();
            for (Employee emp : existingEmployees) {
                if (emp.getUserId() == selectedUser.getId() && emp.getStoreId() == selectedStore.getId()) {
                    messageLabel.setForeground(Color.ORANGE);
                    messageLabel.setText("⚠️ This employee is already assigned to this store!");
                    return;
                }
            }

            Employee employee = new Employee(0, selectedUser.getPseudo(), selectedUser.getId(), selectedStore.getId());
            EmployeeRepository.createEmployee(employee);

            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("✅ Employee assigned successfully to " + selectedStore.getName() + "!");
            loadEmployees();
        }
    }

    private void removeEmployee() {
        int row = employeeTable.getSelectedRow();
        if (row < 0) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please select an employee to unassign.");
            return;
        }

        int employeeId = (int) tableModel.getValueAt(row, 0);
        String username = (String) tableModel.getValueAt(row, 1);
        String email = (String) tableModel.getValueAt(row, 2);
        Store selectedStore = (Store) storeComboBox.getSelectedItem();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Unassign " + email + " (" + username + ") from " + selectedStore.getName() + "?",
                "Confirm Unassign",
                JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            Employee employee = new Employee(employeeId, username, 0, 0);
            EmployeeRepository.deleteEmployee(employee);
            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("✅ Employee unassigned from " + selectedStore.getName() + "!");
            loadEmployees();
        }
    }
}