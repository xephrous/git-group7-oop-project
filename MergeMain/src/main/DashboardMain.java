package main;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

// Handles the Dashboard page without changing its JFrame design
public class DashboardMain {

    // Components received from the existing Dashboard JFrame
    private final JLabel lblTotalOrdersValue;
    private final JLabel lblPreparingValue;
    private final JLabel lblOutForDeliveryValue;
    private final JLabel lblDeliveredValue;
    private final JLabel lblSalesValue;

    private final JLabel lblPreparingStatus;
    private final JLabel lblOutForDeliveryStatus;
    private final JLabel lblDeliveredStatus;

    private final JTable tblRecentOrders;
    private final JScrollPane jScrollPane1;
    private final JPanel pnlTable;

    // File-handling classes
    private final DeliverySummaryFile summaryFile;
    private final RidersInformationFile riderFile;
    private final DeliveryStatusesFile statusFile;
    private final CustomerOrdersFile orderFile;

    // Stores rider names and delivery statuses
    private HashMap<String, String> riderNames;
    private HashMap<String, String> orderStatuses;

    private final HashMap<String, Integer> statusCounts;

    // Receives components from Dashboard JFrame
    public DashboardMain(
            JLabel lblTotalOrdersValue,
            JLabel lblPreparingValue,
            JLabel lblOutForDeliveryValue,
            JLabel lblDeliveredValue,
            JLabel lblSalesValue,
            JLabel lblPreparingStatus,
            JLabel lblOutForDeliveryStatus,
            JLabel lblDeliveredStatus,
            JTable tblRecentOrders,
            JScrollPane jScrollPane1,
            JPanel pnlTable) {

        this.lblTotalOrdersValue = lblTotalOrdersValue;
        this.lblPreparingValue = lblPreparingValue;
        this.lblOutForDeliveryValue = lblOutForDeliveryValue;
        this.lblDeliveredValue = lblDeliveredValue;
        this.lblSalesValue = lblSalesValue;

        this.lblPreparingStatus = lblPreparingStatus;
        this.lblOutForDeliveryStatus = lblOutForDeliveryStatus;
        this.lblDeliveredStatus = lblDeliveredStatus;

        this.tblRecentOrders = tblRecentOrders;
        this.jScrollPane1 = jScrollPane1;
        this.pnlTable = pnlTable;

        // Initialize file-handling classes
        summaryFile = new DeliverySummaryFile();
        riderFile = new RidersInformationFile();
        statusFile = new DeliveryStatusesFile();
        orderFile = new CustomerOrdersFile();

        // Initialize HashMaps
        riderNames = new HashMap<String, String>();
        orderStatuses = new HashMap<String, String>();
        statusCounts = new HashMap<String, Integer>();

        // Load dashboard information
        loadDashboardSummary();
        loadRecentOrders();
    }

    // LOAD DASHBOARD SUMMARY
    private void loadDashboardSummary() {

        // Default values
        lblTotalOrdersValue.setText("0");
        lblPreparingValue.setText("0");
        lblOutForDeliveryValue.setText("0");
        lblDeliveredValue.setText("0");
        lblSalesValue.setText("₱0.00");

        // Initialize HashMap
        statusCounts.clear();
        statusCounts.put("Preparing", 0);
        statusCounts.put("Out for Delivery", 0);
        statusCounts.put("Delivered", 0);

        try {

            // Read summary using DeliverySummaryFile
            String[] data = summaryFile.readSummary();

            if (data != null && data.length == 6) {

                // Read the values in the same order saved by Delivery Records
                int totalOrders = Integer.parseInt(data[0].trim());

                double totalSales = Double.parseDouble(data[1].trim());

                int preparing = Integer.parseInt(data[2].trim());

                int outForDelivery = Integer.parseInt(data[3].trim());

                int delivered = Integer.parseInt(data[4].trim());

                int cancelled = Integer.parseInt(data[5].trim());

                // Display the dashboard values
                lblTotalOrdersValue.setText(String.valueOf(totalOrders));

                lblPreparingValue.setText(String.valueOf(preparing));

                lblOutForDeliveryValue.setText(String.valueOf(outForDelivery));

                lblDeliveredValue.setText(String.valueOf(delivered));

                lblSalesValue.setText(String.format("₱%.2f", totalSales));

                // Store the status counts
                statusCounts.put("Preparing", preparing);

                statusCounts.put("Out for Delivery", outForDelivery);

                statusCounts.put("Delivered", delivered);

                // Update the status distribution
                updateStatusDistribution(totalOrders);
            }

        } catch (IOException e) {

            System.out.println("Unable to load dashboard summary: " + e.getMessage());

        } catch (NumberFormatException e) {

            System.out.println("Invalid dashboard summary: " + e.getMessage());
        }
    }

    // UPDATE STATUS DISTRIBUTION
    private void updateStatusDistribution(int totalOrders) {

        int preparing = statusCounts.get("Preparing");
        int outForDelivery = statusCounts.get("Out for Delivery");
        int delivered = statusCounts.get("Delivered");

        // Calculate percentages
        double preparingPercent = 0;
        double outForDeliveryPercent = 0;
        double deliveredPercent = 0;

        if (totalOrders > 0) {

            preparingPercent = (preparing * 100.0) / totalOrders;

            outForDeliveryPercent = (outForDelivery * 100.0) / totalOrders;

            deliveredPercent = (delivered * 100.0) / totalOrders;
        }

        // Display count and percentage
        lblPreparingStatus.setText(
                preparing + " (" + String.format("%.1f", preparingPercent) + "%)");

        lblOutForDeliveryStatus.setText(
                outForDelivery + " (" + String.format("%.1f", outForDeliveryPercent) + "%)");

        lblDeliveredStatus.setText(
                delivered + " (" + String.format("%.1f", deliveredPercent) + "%)");
    }

    // LOAD RECENT ORDERS
    private void loadRecentOrders() {

        // Create table columns
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{
                    "Order ID",
                    "Customer",
                    "Rider",
                    "Date/Time",
                    "Total",
                    "Delivery Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Set table model
        tblRecentOrders.setModel(model);
        tblRecentOrders.setRowHeight(30);

        tblRecentOrders.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Use existing Design-generated scroll pane
        jScrollPane1.setViewportView(tblRecentOrders);
        jScrollPane1.setColumnHeaderView(tblRecentOrders.getTableHeader());

        try {

            // READ RIDER INFORMATION
            riderNames = riderFile.readRiders();

            // READ DELIVERY STATUSES
            orderStatuses = statusFile.readStatuses();

            // READ CUSTOMER ORDERS
            List<String> orders = orderFile.readOrders();

            int count = 0;

            // Read the latest 10 orders
            for (int i = orders.size() - 1; i >= 0 && count < 10; i--) {

                String[] data = orders.get(i).split("\\|", -1);

                if (data.length >= 10) {

                    String orderID = data[0].trim();
                    String customer = data[1].trim();
                    String riderID = data[4].trim();
                    String dateTime = data[5].trim();

                    double total = Double.parseDouble(data[8].trim());

                    // Retrieve rider name
                    String rider = riderNames.getOrDefault(riderID, "Unassigned");

                    // Retrieve delivery status
                    String status = orderStatuses.getOrDefault(orderID, "Preparing");

                    // Add order to table
                    model.addRow(new Object[]{
                        orderID,
                        customer,
                        rider,
                        dateTime,
                        String.format("₱%.2f", total),
                        status
                    });

                    count++;
                }
            }

        } catch (IOException e) {

            System.out.println("Unable to load recent orders: " + e.getMessage());

        } catch (NumberFormatException e) {

            System.out.println("Invalid order information: " + e.getMessage());
        }

        // Refresh existing components
        jScrollPane1.revalidate();
        jScrollPane1.repaint();

        pnlTable.revalidate();
        pnlTable.repaint();
    }
    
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
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(Dashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(Dashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(Dashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(Dashboard.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new Dashboard().setVisible(true);
            }
        });
    }
}
