/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package electricitybilling;

import java.awt.GridLayout;
import java.util.List;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;


/**
 *
 * @author MazenAlhadah
 */
public class AdminFrame extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(AdminFrame.class.getName());

    /**
     * Creates new form AdminFrame
     */
    
    public AdminFrame() {
        
    initComponents();
    loadPendingRegistrations();
    loadPendingReadings();
    loadUsers();
    loadStatistics(); 
    loadCurrentTariff();
    loadComplaints();
}
    
private void loadPendingRegistrations() {
        var model = (javax.swing.table.DefaultTableModel) tblRegistration.getModel();
        model.setRowCount(0);

        for (String meter : AppData.customerNames.keySet()) {
            if (!AppData.customerApproved.get(meter)) {
                model.addRow(new Object[]{
                    meter,
                    AppData.customerNames.get(meter),
                    AppData.customerRegions.get(meter),
                    AppData.customerEmails.get(meter),
                    AppData.customerContracts.get(meter)
                });
            }
        }
    }

    private void loadPendingReadings() {
        var model = (javax.swing.table.DefaultTableModel) jTable1.getModel();
        model.setRowCount(0);

        for (AppData.Reading r : AppData.readings) {
            if (!r.status.equals("PENDING")) continue;
            
            model.addRow(new Object[]{ r.id, r.meter, r.date, r.value, r.submittedBy });
        }
    }
    
    
private void loadUsers() {
    var model = (javax.swing.table.DefaultTableModel) jTable2.getModel();
    model.setRowCount(0);
    
    for (AppData.User u : AppData.users.values()) {
        model.addRow(new Object[]{ 
            u.username, 
            u.name, 
            u.role, 
            u.region 
        });
    }
}

private void addNewUser(String username, String name, String role, String region,String password) {
    String id = java.util.UUID.randomUUID().toString();
    AppData.User newUser = new AppData.User(id, username, name, role, region,password);
    AppData.users.put(id, newUser);
    AppData.saveUsers();
    loadUsers();
    JOptionPane.showMessageDialog(this, "User added successfully!");
}

private void deleteSelectedUser() {
    int row = jTable2.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Please select a user to delete!");
        return;
    }
    
    String username = (String) jTable2.getValueAt(row, 0);
    String name = (String) jTable2.getValueAt(row, 1);
    
    String userIdToDelete = null;
    for (AppData.User u : AppData.users.values()) {
        if (u.username.equals(username) && u.name.equals(name)) {
            userIdToDelete = u.id;
            break;
        }
    }
    
    if (userIdToDelete != null) {
        int confirm = JOptionPane.showConfirmDialog(this, 
                "Are you sure you want to delete user: " + name + "?", 
                "Confirm Delete", JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            AppData.users.remove(userIdToDelete);
            AppData.saveUsers();
            loadUsers();
            JOptionPane.showMessageDialog(this, "User deleted successfully!");
        }
    }
}

private void loadStatistics() {
    int totalCustomers = AppData.customerNames.size();
    int approvedCustomers = 0;
    int activeCustomers = 0;
    
    for (Boolean approved : AppData.customerApproved.values()) {
        if (approved) approvedCustomers++;
    }
    
    for (Boolean active : AppData.customerActive.values()) {
        if (active) activeCustomers++;
    }
    
    int pendingCustomers = totalCustomers - approvedCustomers;
    
    int totalBills = 0;
    double totalRevenue = 0;
    double pendingRevenue = 0;
    int paidBills = 0;
    int unpaidBills = 0;
    
    for (List<AppData.Bill> billList : AppData.bills.values()) {
        totalBills += billList.size();
        for (AppData.Bill bill : billList) {
            if (bill.paid) {
                totalRevenue += bill.amount;
                paidBills++;
            } else {
                pendingRevenue += bill.amount;
                unpaidBills++;
            }
        }
    }
    
    int totalReadings = AppData.readings.size();
    int pendingReadings = (int) AppData.readings.stream()
            .filter(r -> "PENDING".equals(r.status))
            .count();
    int approvedReadings = (int) AppData.readings.stream()
            .filter(r -> "APPROVED".equals(r.status))
            .count();
    
    String statsText = String.format(
        "<html><body style='font-size:12px;'>" +
        "<h3>System Statistics</h3>" +
        "<b>Customers:</b><br>" +
        "• Total: %d<br>" +
        "• Approved: %d<br>" +
        "• Pending: %d<br>" +
        "• Active: %d<br><br>" +
        
        "<b>Bills:</b><br>" +
        "• Total: %d<br>" +
        "• Paid: %d<br>" +
        "• Unpaid: %d<br>" +
        "• Total Revenue: $%.2f<br>" +
        "• Pending Revenue: $%.2f<br><br>" +
        
        "<b>Readings:</b><br>" +
        "• Total: %d<br>" +
        "• Pending: %d<br>" +
        "• Approved: %d<br>" +
        "</body></html>",
        totalCustomers, approvedCustomers, pendingCustomers, activeCustomers,
        totalBills, paidBills, unpaidBills, totalRevenue, pendingRevenue,
        totalReadings, pendingReadings, approvedReadings
    );
    
    jLabel5.setText(statsText);
}

private void printAllBillsReport() {
    try {
        String filename = "all_bills_report_" + java.time.LocalDate.now() + ".txt";
        java.io.PrintWriter writer = new java.io.PrintWriter(filename);
        
        writer.println("=== ALL BILLS REPORT ===");
        writer.println("Generated on: " + java.time.LocalDateTime.now());
        writer.println("=====================================");
        
        int totalBills = 0;
        double totalAmount = 0;
        double totalPaid = 0;
        
        for (Map.Entry<String, List<AppData.Bill>> entry : AppData.bills.entrySet()) {
            String meter = entry.getKey();
            String customerName = AppData.customerNames.getOrDefault(meter, "Unknown");
            
            writer.println("\nMeter: " + meter + " - Customer: " + customerName);
            writer.println("-------------------------------------");
            
            for (AppData.Bill bill : entry.getValue()) {
                writer.printf("Bill ID: %s | Amount: $%.2f | Due: %s | Paid: %s%n",
                    bill.id, bill.amount, bill.due, bill.paid ? "YES" : "NO");
                
                totalBills++;
                totalAmount += bill.amount;
                if (bill.paid) totalPaid += bill.amount;
            }
        }
        
        writer.println("\n=====================================");
        writer.printf("SUMMARY:%n");
        writer.printf("Total Bills: %d%n", totalBills);
        writer.printf("Total Amount: $%.2f%n", totalAmount);
        writer.printf("Total Paid: $%.2f%n", totalPaid);
        writer.printf("Pending Amount: $%.2f%n", totalAmount - totalPaid);
        
        writer.close();
        
        JOptionPane.showMessageDialog(this, 
            "Report generated successfully!\nFile: " + filename);
            
    } catch (Exception ex) {
        JOptionPane.showMessageDialog(this, 
            "Error generating report: " + ex.getMessage());
    }
}
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        tabTools = new javax.swing.JTabbedPane();
        jPanel1 = new javax.swing.JPanel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblRegistration = new javax.swing.JTable();
        jPanel2 = new javax.swing.JPanel();
        btnApproveNewReg = new javax.swing.JButton();
        btnApproveReg = new javax.swing.JButton();
        jButton5 = new javax.swing.JButton();
        tabReadings = new javax.swing.JPanel();
        jScrollPane2 = new javax.swing.JScrollPane();
        jTable1 = new javax.swing.JTable();
        jPanel3 = new javax.swing.JPanel();
        btnRejectReading = new javax.swing.JButton();
        btnApproveReading = new javax.swing.JButton();
        jButton4 = new javax.swing.JButton();
        jPanel4 = new javax.swing.JPanel();
        jPanel5 = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        tfSearchMeter = new javax.swing.JTextField();
        btnSearchMeter = new javax.swing.JButton();
        jLabel3 = new javax.swing.JLabel();
        cbRegionSearch = new javax.swing.JComboBox<>();
        btnSearchRegion = new javax.swing.JButton();
        jScrollPane3 = new javax.swing.JScrollPane();
        tblBillsSearch = new javax.swing.JTable();
        jPanel6 = new javax.swing.JPanel();
        btnPrint = new javax.swing.JButton();
        jButton9 = new javax.swing.JButton();
        jPanel7 = new javax.swing.JPanel();
        jLabel4 = new javax.swing.JLabel();
        tfStopMeter = new javax.swing.JTextField();
        btnStopMeter = new javax.swing.JButton();
        btnStartMeter = new javax.swing.JButton();
        jButton8 = new javax.swing.JButton();
        jPanel8 = new javax.swing.JPanel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTable2 = new javax.swing.JTable();
        jPanel10 = new javax.swing.JPanel();
        jButton1 = new javax.swing.JButton();
        jButton2 = new javax.swing.JButton();
        jButton7 = new javax.swing.JButton();
        jPanel9 = new javax.swing.JPanel();
        jPanel11 = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jButton3 = new javax.swing.JButton();
        jButton6 = new javax.swing.JButton();
        jPanel12 = new javax.swing.JPanel();
        jPanel13 = new javax.swing.JPanel();
        jLabel6 = new javax.swing.JLabel();
        tfResidentialTariff = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        tfCommercialTariff = new javax.swing.JTextField();
        btnUpdateTariff = new javax.swing.JButton();
        jButton10 = new javax.swing.JButton();
        jPanel14 = new javax.swing.JPanel();
        jPanel15 = new javax.swing.JPanel();
        btnResolveComplaint = new javax.swing.JButton();
        jButton13 = new javax.swing.JButton();
        jScrollPane5 = new javax.swing.JScrollPane();
        tblComplaints = new javax.swing.JTable();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setLayout(new java.awt.BorderLayout());

        tblRegistration.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "TempMeter", "Name", "Region", "Email", "Contract"
            }
        ));
        jScrollPane1.setViewportView(tblRegistration);

        jPanel1.add(jScrollPane1, java.awt.BorderLayout.CENTER);

        btnApproveNewReg.setText("Approve + New Meter");
        btnApproveNewReg.addActionListener(this::btnApproveNewRegActionPerformed);
        jPanel2.add(btnApproveNewReg);

        btnApproveReg.setText("Approve");
        btnApproveReg.addActionListener(this::btnApproveRegActionPerformed);
        jPanel2.add(btnApproveReg);

        jButton5.setText("Back");
        jButton5.addActionListener(this::jButton5ActionPerformed);
        jPanel2.add(jButton5);

        jPanel1.add(jPanel2, java.awt.BorderLayout.PAGE_END);

        tabTools.addTab("Pending Registrations", jPanel1);

        tabReadings.setLayout(new java.awt.BorderLayout());

        jTable1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "ID", "Meter", "Date", "KW/s", "Name"
            }
        ));
        jScrollPane2.setViewportView(jTable1);

        tabReadings.add(jScrollPane2, java.awt.BorderLayout.CENTER);

        btnRejectReading.setText("Reject Reading");
        btnRejectReading.addActionListener(this::btnRejectReadingActionPerformed);
        jPanel3.add(btnRejectReading);

        btnApproveReading.setText("Approve Reading");
        btnApproveReading.addActionListener(this::btnApproveReadingActionPerformed);
        jPanel3.add(btnApproveReading);

        jButton4.setText("Back");
        jButton4.addActionListener(this::jButton4ActionPerformed);
        jPanel3.add(jButton4);

        tabReadings.add(jPanel3, java.awt.BorderLayout.PAGE_END);

        tabTools.addTab("Pending Readings", tabReadings);

        jPanel4.setLayout(new java.awt.BorderLayout());

        jPanel5.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 10, 10, 10));
        jPanel5.add(jLabel1);

        jLabel2.setText("Enter Meter");
        jPanel5.add(jLabel2);

        tfSearchMeter.setColumns(5);
        tfSearchMeter.addActionListener(this::tfSearchMeterActionPerformed);
        jPanel5.add(tfSearchMeter);

        btnSearchMeter.setText("Search");
        btnSearchMeter.addActionListener(this::btnSearchMeterActionPerformed);
        jPanel5.add(btnSearchMeter);

        jLabel3.setText("Region");
        jPanel5.add(jLabel3);

        cbRegionSearch.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Giza", "Cairo", "Alex" }));
        cbRegionSearch.addActionListener(this::cbRegionSearchActionPerformed);
        jPanel5.add(cbRegionSearch);

        btnSearchRegion.setText("Search Region");
        btnSearchRegion.addActionListener(this::btnSearchRegionActionPerformed);
        jPanel5.add(btnSearchRegion);

        jPanel4.add(jPanel5, java.awt.BorderLayout.PAGE_START);

        tblBillsSearch.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "ID", "Meter", "Amount", "Due", "Paid"
            }
        ) {
            Class[] types = new Class [] {
                java.lang.String.class, java.lang.String.class, java.lang.Object.class, java.lang.String.class, java.lang.Boolean.class
            };

            public Class getColumnClass(int columnIndex) {
                return types [columnIndex];
            }
        });
        jScrollPane3.setViewportView(tblBillsSearch);

        jPanel4.add(jScrollPane3, java.awt.BorderLayout.CENTER);

        btnPrint.setText("Print Bill");
        btnPrint.addActionListener(this::btnPrintActionPerformed);
        jPanel6.add(btnPrint);

        jButton9.setText("Back");
        jButton9.addActionListener(this::jButton9ActionPerformed);
        jPanel6.add(jButton9);

        jPanel4.add(jPanel6, java.awt.BorderLayout.PAGE_END);

        tabTools.addTab("Bills Search", jPanel4);

        jLabel4.setText("Enter Meter to Stop");
        jPanel7.add(jLabel4);

        tfStopMeter.setColumns(12);
        tfStopMeter.addActionListener(this::tfStopMeterActionPerformed);
        jPanel7.add(tfStopMeter);

        btnStopMeter.setText("Stop Meter");
        btnStopMeter.addActionListener(this::btnStopMeterActionPerformed);
        jPanel7.add(btnStopMeter);

        btnStartMeter.setText("Start Meter");
        btnStartMeter.addActionListener(this::btnStartMeterActionPerformed);
        jPanel7.add(btnStartMeter);

        jButton8.setText("Back");
        jButton8.addActionListener(this::jButton8ActionPerformed);
        jPanel7.add(jButton8);

        tabTools.addTab("Tools", jPanel7);

        jPanel8.setLayout(new java.awt.BorderLayout());

        jTable2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "User", "Name", "Role", "Regoin"
            }
        ));
        jScrollPane4.setViewportView(jTable2);

        jPanel8.add(jScrollPane4, java.awt.BorderLayout.CENTER);

        jButton1.setText("Add User");
        jButton1.addActionListener(this::jButton1ActionPerformed);
        jPanel10.add(jButton1);

        jButton2.setText("Delete User");
        jButton2.addActionListener(this::jButton2ActionPerformed);
        jPanel10.add(jButton2);

        jButton7.setText("Back");
        jButton7.addActionListener(this::jButton7ActionPerformed);
        jPanel10.add(jButton7);

        jPanel8.add(jPanel10, java.awt.BorderLayout.PAGE_END);

        tabTools.addTab("Users", jPanel8);

        jPanel9.setLayout(new java.awt.BorderLayout());

        jLabel5.setFont(new java.awt.Font("Segoe UI", 0, 10)); // NOI18N
        jLabel5.setText("The All Bills : ");
        jLabel5.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent evt) {
                jLabel5AncestorAdded(evt);
            }
            public void ancestorMoved(javax.swing.event.AncestorEvent evt) {
            }
            public void ancestorRemoved(javax.swing.event.AncestorEvent evt) {
            }
        });

        jButton3.setText("Print The Bills");
        jButton3.addActionListener(this::jButton3ActionPerformed);

        jButton6.setText("Back");
        jButton6.addActionListener(this::jButton6ActionPerformed);

        javax.swing.GroupLayout jPanel11Layout = new javax.swing.GroupLayout(jPanel11);
        jPanel11.setLayout(jPanel11Layout);
        jPanel11Layout.setHorizontalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addGap(190, 190, 190)
                        .addComponent(jButton3)
                        .addGap(55, 55, 55)
                        .addComponent(jButton6))
                    .addGroup(jPanel11Layout.createSequentialGroup()
                        .addContainerGap()
                        .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 462, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addContainerGap(23, Short.MAX_VALUE))
        );
        jPanel11Layout.setVerticalGroup(
            jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel11Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel5, javax.swing.GroupLayout.DEFAULT_SIZE, 446, Short.MAX_VALUE)
                .addGap(18, 18, 18)
                .addGroup(jPanel11Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jButton6)
                    .addComponent(jButton3))
                .addGap(20, 20, 20))
        );

        jPanel9.add(jPanel11, java.awt.BorderLayout.CENTER);

        tabTools.addTab("Stat", jPanel9);

        jPanel12.setLayout(new java.awt.BorderLayout());

        jPanel13.setLayout(new java.awt.GridLayout(10, 3, 2, 10));

        jLabel6.setText("Residential Tariff (per kWh):");
        jPanel13.add(jLabel6);

        tfResidentialTariff.addActionListener(this::tfResidentialTariffActionPerformed);
        jPanel13.add(tfResidentialTariff);

        jLabel7.setText("Commercial Tariff (per kWh):");
        jPanel13.add(jLabel7);
        jPanel13.add(tfCommercialTariff);

        btnUpdateTariff.setText("Update Tariff");
        btnUpdateTariff.addActionListener(this::btnUpdateTariffActionPerformed);
        jPanel13.add(btnUpdateTariff);

        jButton10.setText("Back");
        jButton10.addActionListener(this::jButton10ActionPerformed);
        jPanel13.add(jButton10);

        jPanel12.add(jPanel13, java.awt.BorderLayout.CENTER);

        tabTools.addTab("The Value", jPanel12);

        jPanel14.setLayout(new java.awt.BorderLayout());

        btnResolveComplaint.setText("ResolveComplaint");
        btnResolveComplaint.addActionListener(this::btnResolveComplaintActionPerformed);
        jPanel15.add(btnResolveComplaint);

        jButton13.setText("Back");
        jButton13.addActionListener(this::jButton13ActionPerformed);
        jPanel15.add(jButton13);

        jPanel14.add(jPanel15, java.awt.BorderLayout.PAGE_END);

        jScrollPane5.setBorder(null);

        tblComplaints.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null},
                {null, null, null, null, null, null}
            },
            new String [] {
                "ID", "Meter", "Title", "Date", "Status", "Customer"
            }
        ));
        jScrollPane5.setViewportView(tblComplaints);

        jPanel14.add(jScrollPane5, java.awt.BorderLayout.CENTER);

        tabTools.addTab("Complains", jPanel14);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabTools, javax.swing.GroupLayout.PREFERRED_SIZE, 491, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(tabTools, javax.swing.GroupLayout.Alignment.TRAILING)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    
    
    private void btnApproveNewRegActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveNewRegActionPerformed

        int row = tblRegistration.getSelectedRow();
        if (row < 0) return;

        String oldMeter = (String) tblRegistration.getValueAt(row, 0);
        
        String customerName = AppData.customerNames.get(oldMeter);
        String customerEmail = AppData.customerEmails.get(oldMeter);
        String customerType = AppData.customerTypes.get(oldMeter);
        String region = AppData.customerRegions.get(oldMeter);
        
        String newMeter = "MTR-" + java.util.UUID.randomUUID().toString().substring(0,8);

        AppData.copyCustomer(oldMeter, newMeter);
        AppData.saveCustomers();
        
        System.out.println("=== ADMIN - CUSTOMER APPROVAL WITH NEW METER ===");
        System.out.println("Old Meter Number: " + oldMeter);
        System.out.println("New Meter Number: " + newMeter);
        System.out.println("Customer Name: " + customerName);
        System.out.println("Customer Email: " + customerEmail);
        System.out.println("Customer Type: " + customerType);
        System.out.println("Region: " + region);
        System.out.println("Approved By: ADMIN");
        System.out.println("Approval Date: " + java.time.LocalDate.now());
        System.out.println("Status: ACTIVE");
        System.out.println("=== END OF CONFIRMATION ===");
        loadPendingRegistrations();
        JOptionPane.showMessageDialog(this, "Approved with new meter: " + newMeter);

        // TODO add your handling code here:
    }//GEN-LAST:event_btnApproveNewRegActionPerformed

    private void btnApproveRegActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveRegActionPerformed
        int row = tblRegistration.getSelectedRow();
        if (row < 0) return;

        String meter = (String) tblRegistration.getValueAt(row, 0);

        String region = AppData.customerRegions.get(meter);
        String customerName = AppData.customerNames.get(meter);
        String customerEmail = AppData.customerEmails.get(meter);
        String customerType = AppData.customerTypes.get(meter);
       

        AppData.customerApproved.put(meter, true);
        AppData.customerActive.put(meter, true);
        AppData.saveCustomers();

        System.out.println("=== CUSTOMER APPROVAL CONFIRMATION ===");
        System.out.println("Meter Number: " + meter);
        System.out.println("Customer Name: " + customerName);
        System.out.println("Customer Email: " + customerEmail);
        System.out.println("Customer Type: " + customerType);
        System.out.println("Region: " + region);
        System.out.println("Approved By: ADMIN" );
        System.out.println("Approval Date: " + java.time.LocalDate.now());
        System.out.println("Status: ACTIVE");
        System.out.println("=== END OF CONFIRMATION ===");
    
        loadPendingRegistrations();
        JOptionPane.showMessageDialog(this, "Approved!");
    }//GEN-LAST:event_btnApproveRegActionPerformed

    private void btnRejectReadingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRejectReadingActionPerformed
        int row = jTable1.getSelectedRow();
        if (row < 0) return;

        String id = (String) jTable1.getValueAt(row, 0);

        for (AppData.Reading r : AppData.readings) {
            if (r.id.equals(id)) {
                r.status = "REJECTED";
                break;
            }
        }

        AppData.saveReadings();
        loadPendingReadings();
        JOptionPane.showMessageDialog(this, "Reading rejected.");
    }//GEN-LAST:event_btnRejectReadingActionPerformed

    private void btnApproveReadingActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnApproveReadingActionPerformed
        int row = jTable1.getSelectedRow();
        if (row < 0) return;

        String id = (String) jTable1.getValueAt(row, 0);
        String meter = (String) jTable1.getValueAt(row, 1);

        AppData.Reading target = null;
        for (AppData.Reading r : AppData.readings)
        if (r.id.equals(id)) target = r;

        if (target == null) return;

        double prev = AppData.lastApprovedReadingValue(meter);
        double consumption = Math.max(0, target.value - prev);
        AppData.Bill bill = AppData.createBillForMeter(meter, consumption);

        AppData.createBillForMeter(meter, bill.amount);

        target.status = "APPROVED";
        AppData.saveReadings();

        loadPendingReadings();
        JOptionPane.showMessageDialog(this, "Reading approved. Bill = " + bill.amount);
    }//GEN-LAST:event_btnApproveReadingActionPerformed

    private void tfSearchMeterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tfSearchMeterActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tfSearchMeterActionPerformed

    private void btnSearchMeterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchMeterActionPerformed

        String meter = tfSearchMeter.getText().trim();

        if (meter.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter meter number!");
            return;
        }

        var model = (javax.swing.table.DefaultTableModel) tblBillsSearch.getModel();
        model.setRowCount(0);

        if (!AppData.bills.containsKey(meter)) {
            JOptionPane.showMessageDialog(this, "No bills found for this meter.");
            return;
        }

        for (AppData.Bill b : AppData.bills.get(meter)) {
            model.addRow(new Object[]{
                b.id, b.meter, b.amount, b.due, b.paid
            });
        }
    }//GEN-LAST:event_btnSearchMeterActionPerformed

    private void cbRegionSearchActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cbRegionSearchActionPerformed

        String region = (String) cbRegionSearch.getSelectedItem();

        var model = (javax.swing.table.DefaultTableModel) tblBillsSearch.getModel();
        model.setRowCount(0);

        for (String meter : AppData.customerRegions.keySet()) {
            String r = AppData.customerRegions.get(meter);

            if (!r.equals(region)) continue;

            if (!AppData.bills.containsKey(meter)) continue;

            for (AppData.Bill b : AppData.bills.get(meter)) {
                model.addRow(new Object[]{
                    b.id, b.meter, b.amount, b.due, b.paid
                });
            }
        }
    }//GEN-LAST:event_cbRegionSearchActionPerformed

    private void btnSearchRegionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSearchRegionActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSearchRegionActionPerformed

    private void btnPrintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPrintActionPerformed

        int row = tblBillsSearch.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a bill first.");
            return;
        }

        String billId = (String) tblBillsSearch.getValueAt(row, 0);
        String meter = (String) tblBillsSearch.getValueAt(row, 1);

        AppData.Bill b = AppData.findBill(billId);

        if (b == null) {
            JOptionPane.showMessageDialog(this, "Error loading bill!");
            return;
        }

        String text = "Bill ID: " + b.id
        + "\nMeter: " + b.meter
        + "\nAmount: " + b.amount
        + "\nDue: " + b.due
        + "\nPaid: " + b.paid;

        try {
            String file = "bill_" + b.id + ".txt";
            java.io.PrintWriter pw = new java.io.PrintWriter(file);
            pw.print(text);
            pw.close();

            JOptionPane.showMessageDialog(this, "Bill saved: " + file);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Failed to save bill!");
        }
    }//GEN-LAST:event_btnPrintActionPerformed

    private void tfStopMeterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tfStopMeterActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tfStopMeterActionPerformed

    private void btnStopMeterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStopMeterActionPerformed
        String meter = tfStopMeter.getText().trim();

        if (meter.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a meter number.");
            return;
        }

        if (!AppData.customerNames.containsKey(meter)) {
            JOptionPane.showMessageDialog(this, "Meter not found!");
            return;
        }



        AppData.customerActive.put(meter, false);
        AppData.saveCustomers();

        JOptionPane.showMessageDialog(this, "Meter has been deactivated successfully.");
    }//GEN-LAST:event_btnStopMeterActionPerformed

    private void jButton3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton3ActionPerformed
printAllBillsReport();
    }//GEN-LAST:event_jButton3ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
    JTextField txtUsername = new JTextField();
    JTextField txtName = new JTextField();
    JPasswordField txtPassword = new JPasswordField();
    JComboBox<String> cbRole = new JComboBox<>(new String[]{"ADMIN", "OPERATOR"});
    JComboBox<String> cbRegion = new JComboBox<>(new String[]{"Giza", "Cairo", "Alex", "All"});
    
    JPanel panel = new JPanel(new GridLayout(0, 1));
    panel.add(new JLabel("Username:"));
    panel.add(txtUsername);
    panel.add(new JLabel("Full Name:"));
    panel.add(txtName);
    panel.add(new JLabel("Password:"));
    panel.add(txtPassword);
    panel.add(new JLabel("Role:"));
    panel.add(cbRole);
    panel.add(new JLabel("Region:"));
    panel.add(cbRegion);
    
    
    int result = JOptionPane.showConfirmDialog(this, panel, "Add New User", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    
    if (result == JOptionPane.OK_OPTION) {
        String username = txtUsername.getText().trim();
        String name = txtName.getText().trim();
        String password = new String(txtPassword.getPassword());
        String role = (String) cbRole.getSelectedItem();
        String region = (String) cbRegion.getSelectedItem();
        
        if (username.isEmpty() || name.isEmpty()|| password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }
        
        for (AppData.User u : AppData.users.values()) {
            if (u.username.equalsIgnoreCase(username)) {
                JOptionPane.showMessageDialog(this, "Username already exists!");
                return;
            }
        }
        
        addNewUser(username, name, role, region,password);
    }
    }//GEN-LAST:event_jButton1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
deleteSelectedUser();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void jButton4ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton4ActionPerformed
new RoleSelectionFrame().setVisible(true);
    this.dispose();   
    // TODO add your handling code here:
    }//GEN-LAST:event_jButton4ActionPerformed

    private void jButton5ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton5ActionPerformed
new RoleSelectionFrame().setVisible(true);
    this.dispose();    }//GEN-LAST:event_jButton5ActionPerformed

    private void jButton6ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton6ActionPerformed
new RoleSelectionFrame().setVisible(true);
    this.dispose();
    }//GEN-LAST:event_jButton6ActionPerformed

    private void jButton7ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton7ActionPerformed
new RoleSelectionFrame().setVisible(true);
    this.dispose();
    }//GEN-LAST:event_jButton7ActionPerformed

    private void jButton8ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton8ActionPerformed
new RoleSelectionFrame().setVisible(true);
    this.dispose();
    }//GEN-LAST:event_jButton8ActionPerformed

    private void jButton9ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton9ActionPerformed
new RoleSelectionFrame().setVisible(true);
    this.dispose();    }//GEN-LAST:event_jButton9ActionPerformed

    private void tfResidentialTariffActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_tfResidentialTariffActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_tfResidentialTariffActionPerformed

    private void btnUpdateTariffActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnUpdateTariffActionPerformed

        try {
        double residential = Double.parseDouble(tfResidentialTariff.getText());
        double commercial = Double.parseDouble(tfCommercialTariff.getText());
        
        if (residential <= 0 || commercial <= 0) {
            JOptionPane.showMessageDialog(this, "Tariff must be positive!");
            return;
        }
        
        AppData.residentialTariff = residential;
        AppData.commercialTariff = commercial;
        AppData.saveTariff();
        
        JOptionPane.showMessageDialog(this, "Tariff updated successfully!");
        loadCurrentTariff();
        } catch (NumberFormatException ex) {
        JOptionPane.showMessageDialog(this, "Please enter valid numbers!");
    }
    }//GEN-LAST:event_btnUpdateTariffActionPerformed

    private void jLabel5AncestorAdded(javax.swing.event.AncestorEvent evt) {//GEN-FIRST:event_jLabel5AncestorAdded
        // TODO add your handling code here:
    }//GEN-LAST:event_jLabel5AncestorAdded

    private void jButton10ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton10ActionPerformed
new RoleSelectionFrame().setVisible(true);
    this.dispose();
    }//GEN-LAST:event_jButton10ActionPerformed

    private void jButton13ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton13ActionPerformed
new RoleSelectionFrame().setVisible(true);
    this.dispose();
    }//GEN-LAST:event_jButton13ActionPerformed

    private void btnResolveComplaintActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnResolveComplaintActionPerformed
    int row = tblComplaints.getSelectedRow();
    if (row < 0) {
        JOptionPane.showMessageDialog(this, "Please select a complaint!");
        return;
    }
    String complaintId = (String) tblComplaints.getValueAt(row, 0);
    
    JTextArea txtResponse = new JTextArea(5, 20);
    JScrollPane scrollPane = new JScrollPane(txtResponse);
    
    int result = JOptionPane.showConfirmDialog(this, scrollPane, "Enter Response",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
    
    if (result == JOptionPane.OK_OPTION) {
        String response = txtResponse.getText().trim();
        AppData.updateComplaintStatus(complaintId, "RESOLVED", response);
        loadComplaints();
        JOptionPane.showMessageDialog(this, "Complaint resolved successfully!");
    }
    }//GEN-LAST:event_btnResolveComplaintActionPerformed

    private void btnStartMeterActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnStartMeterActionPerformed
String meter = tfStopMeter.getText().trim();

    if (meter.isEmpty()) {
        JOptionPane.showMessageDialog(this, "Please enter a meter number.");
        return;
    }

    if (!AppData.customerNames.containsKey(meter)) {
        JOptionPane.showMessageDialog(this, "Meter not found!");
        return;
    }

    AppData.customerActive.put(meter, true);
    AppData.saveCustomers();

    JOptionPane.showMessageDialog(this, "Meter has been activated successfully!");
    }//GEN-LAST:event_btnStartMeterActionPerformed

    private void loadCurrentTariff() {
    tfResidentialTariff.setText(String.valueOf(AppData.residentialTariff));
    tfCommercialTariff.setText(String.valueOf(AppData.commercialTariff));
}
    
    private void loadComplaints() {
    var model = (javax.swing.table.DefaultTableModel) tblComplaints.getModel();
    model.setRowCount(0);
    
    for (List<AppData.Complaint> complaints : AppData.complaints.values()) {
        for (AppData.Complaint c : complaints) {
            String customerName = AppData.customerNames.getOrDefault(c.meter, "Unknown");
            model.addRow(new Object[]{
                c.id, c.meter, c.title, c.date, c.status, customerName
            });
        }
    }
}
    
    
    
    
    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new AdminFrame().setVisible(true));
    }
    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnApproveNewReg;
    private javax.swing.JButton btnApproveReading;
    private javax.swing.JButton btnApproveReg;
    private javax.swing.JButton btnPrint;
    private javax.swing.JButton btnRejectReading;
    private javax.swing.JButton btnResolveComplaint;
    private javax.swing.JButton btnSearchMeter;
    private javax.swing.JButton btnSearchRegion;
    private javax.swing.JButton btnStartMeter;
    private javax.swing.JButton btnStopMeter;
    private javax.swing.JButton btnUpdateTariff;
    private javax.swing.JComboBox<String> cbRegionSearch;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton10;
    private javax.swing.JButton jButton13;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JButton jButton6;
    private javax.swing.JButton jButton7;
    private javax.swing.JButton jButton8;
    private javax.swing.JButton jButton9;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel10;
    private javax.swing.JPanel jPanel11;
    private javax.swing.JPanel jPanel12;
    private javax.swing.JPanel jPanel13;
    private javax.swing.JPanel jPanel14;
    private javax.swing.JPanel jPanel15;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JPanel jPanel5;
    private javax.swing.JPanel jPanel6;
    private javax.swing.JPanel jPanel7;
    private javax.swing.JPanel jPanel8;
    private javax.swing.JPanel jPanel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JTable jTable1;
    private javax.swing.JTable jTable2;
    private javax.swing.JPanel tabReadings;
    private javax.swing.JTabbedPane tabTools;
    private javax.swing.JTable tblBillsSearch;
    private javax.swing.JTable tblComplaints;
    private javax.swing.JTable tblRegistration;
    private javax.swing.JTextField tfCommercialTariff;
    private javax.swing.JTextField tfResidentialTariff;
    private javax.swing.JTextField tfSearchMeter;
    private javax.swing.JTextField tfStopMeter;
    // End of variables declaration//GEN-END:variables

}

