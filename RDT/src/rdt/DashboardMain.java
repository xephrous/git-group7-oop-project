
package rdt;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.Path;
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

    // File paths
    private final Path summaryFile = Paths.get("DeliverySummary.txt");
    private final Path riderFile = Paths.get("RidersInformation.txt");
    private final Path statusFile = Paths.get("DeliveryStatuses.txt");
    private final Path orderFile = Paths.get("CustomerOrders.txt");

    // Stores rider names, delivery statuses, and status counts
    private final HashMap<String, String> riderNames;
    private final HashMap<String, String> orderStatuses;
    private final HashMap<String, Integer> statusCounts;

    // Receives the components already created in Dashboard JFrame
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

        //HashMap
        statusCounts.clear();
        statusCounts.put("Preparing", 0);
        statusCounts.put("Out for Delivery", 0);
        statusCounts.put("Delivered", 0);
        statusCounts.put("Cancelled", 0);

        try (BufferedReader reader = Files.newBufferedReader(summaryFile)) {

            String line = reader.readLine();

            if (line != null) {

                String[] data = line.split("\\|", -1);

                // Format: total|preparing|outForDelivery|delivered|sales
                if (data.length == 5) {

                    int totalOrders = Integer.parseInt(data[0]);
                    int preparing = Integer.parseInt(data[1]);
                    int outForDelivery = Integer.parseInt(data[2]);
                    int delivered = Integer.parseInt(data[3]);

                    double totalSales = Double.parseDouble(data[4]);

                    lblTotalOrdersValue.setText(
                            String.valueOf(totalOrders));

                    lblPreparingValue.setText(
                            String.valueOf(preparing));

                    lblOutForDeliveryValue.setText(
                            String.valueOf(outForDelivery));

                    lblDeliveredValue.setText(
                            String.valueOf(delivered));

                    lblSalesValue.setText(
                            String.format("₱%.2f", totalSales));

                    // Store status counts
                    statusCounts.put("Preparing", preparing);
                    statusCounts.put("Out for Delivery", outForDelivery);
                    statusCounts.put("Delivered", delivered);

                    // Update status distribution
                    updateStatusDistribution(totalOrders);
                }
            }

        } catch (Exception e) {
            System.out.println("Unable to load dashboard summary: "
                    + e.getMessage());
        }
    }

    // UPDATE STATUS DISTRIBUTION
    private void updateStatusDistribution(int totalOrders) {

        int preparing = statusCounts.get("Preparing");
        int outForDelivery = statusCounts.get("Out for Delivery");
        int delivered = statusCounts.get("Delivered");
        int cancelled = statusCounts.get("Cancelled");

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
                preparing + " (" +
                String.format("%.1f", preparingPercent) + "%)");

        lblOutForDeliveryStatus.setText(
                outForDelivery + " (" +
                String.format("%.1f", outForDeliveryPercent) + "%)");

        lblDeliveredStatus.setText(
                delivered + " (" +
                String.format("%.1f", deliveredPercent) + "%)");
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
        tblRecentOrders.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        // Use existing Design-generated scroll pane
        jScrollPane1.setViewportView(tblRecentOrders);
        jScrollPane1.setColumnHeaderView(
                tblRecentOrders.getTableHeader());

        // LOAD RIDER NAMES
        riderNames.clear();

        try {
            List<String> riderLines = Files.readAllLines(riderFile);

            for (String line : riderLines) {

                String[] data = line.split("\\|", -1);

                if (data.length == 5) {
                    riderNames.put(
                            data[0].trim(),
                            data[1].trim());
                }
            }

        } catch (IOException e) {
            System.out.println("Unable to load rider names: "
                    + e.getMessage());
        }

        // LOAD DELIVERY STATUSES
        orderStatuses.clear();

        try {
            List<String> statusLines = Files.readAllLines(statusFile);

            for (String line : statusLines) {

                String[] data = line.split("\\|", -1);

                if (data.length == 2) {
                    orderStatuses.put(
                            data[0].trim(),
                            data[1].trim());
                }
            }

        } catch (IOException e) {
            System.out.println("Unable to load delivery statuses: "
                    + e.getMessage());
        }

        // READ DELIVERY ORDERS
        try {
            List<String> orders = Files.readAllLines(orderFile);

            int count = 0;

            // Read the latest five orders
            for (int i = orders.size() - 1;
                    i >= 0 && count < 5; i--) {

                String[] data = orders.get(i).split("\\|", -1);

                if (data.length >= 10) {

                    String orderID = data[0].trim();
                    String customer = data[1].trim();
                    String riderID = data[4].trim();
                    String dateTime = data[5].trim();

                    double total = Double.parseDouble(data[8].trim());

                    String rider = riderNames.getOrDefault(
                            riderID, "Unassigned");

                    String status = orderStatuses.getOrDefault(
                            orderID, "Preparing");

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
            System.out.println("Unable to load recent orders: "
                    + e.getMessage());

        } catch (NumberFormatException e) {
            System.out.println("Invalid order total: "
                    + e.getMessage());
        }

        // Refresh existing components
        jScrollPane1.revalidate();
        jScrollPane1.repaint();

        pnlTable.revalidate();
        pnlTable.repaint();
    }
}
