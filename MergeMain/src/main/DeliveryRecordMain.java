//LEEJOE PART

/*
!!! CHANGE THIS INTO UR PROJECT PACKAGE BEFORE MAKING UR PARTS!!!
*/
package main;
/*
!!! CHANGE THIS INTO UR PROJECT PACKAGE BEFORE MAKING UR PARTS!!!
*/

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

//handles the Delivery Records page without changing its JFrame design
public class DeliveryRecordMain {

    private final JTable tblRecords;
    private final JTextField txtSearch;
    private final JComboBox<String> cbRider;
    private final JComboBox<String> cbStatusFilter;
    private final JComboBox<String> cbChangeStatus;
    private final JButton btnStartDate;
    private final JButton btnEndDate;
    private final JButton btnClear;
    private final JButton btnReceipt;
    private final JLabel lblOrdersFound;
    private final JLabel lblDeliveredOrders;
    private final JLabel lblDeliveredSales;
    private final JLabel lblDateTime;

    //files are shared with the Create Delivery Order page
    private final Path orderFile = Paths.get("CustomerOrders.txt");
    private final Path riderFile = Paths.get("RidersInformation.txt");

    //delivery status is saved separately so the existing order file stays unchanged
    private final Path statusFile = Paths.get("DeliveryStatuses.txt");

    //this file is for the Dashboard to read later
    private final Path summaryFile = Paths.get("DeliverySummary.txt");

    private final ArrayList<DeliveryOrder> allOrders;
    private final HashMap<String, String> riderNames;
    private final HashMap<String, String> orderStatuses;

    private LocalDate startDate;
    private LocalDate endDate;
    private boolean updatingStatusBox;

    //receives the components already created in DeliveryRecord frame
    public DeliveryRecordMain(
            JTable tblRecords,
            JTextField txtSearch,
            JComboBox<String> cbRider,
            JComboBox<String> cbStatusFilter,
            JComboBox<String> cbChangeStatus,
            JButton btnStartDate,
            JButton btnEndDate,
            JButton btnClear,
            JButton btnReceipt,
            JLabel lblOrdersFound,
            JLabel lblDeliveredOrders,
            JLabel lblDeliveredSales,
            JLabel lblDateTime) {

        this.tblRecords = tblRecords;
        this.txtSearch = txtSearch;
        this.cbRider = cbRider;
        this.cbStatusFilter = cbStatusFilter;
        this.cbChangeStatus = cbChangeStatus;
        this.btnStartDate = btnStartDate;
        this.btnEndDate = btnEndDate;
        this.btnClear = btnClear;
        this.btnReceipt = btnReceipt;
        this.lblOrdersFound = lblOrdersFound;
        this.lblDeliveredOrders = lblDeliveredOrders;
        this.lblDeliveredSales = lblDeliveredSales;
        this.lblDateTime = lblDateTime;

        allOrders = new ArrayList<DeliveryOrder>();
        riderNames = new HashMap<String, String>();
        orderStatuses = new HashMap<String, String>();

        startDate = null;
        endDate = null;
        updatingStatusBox = false;

        setupTable();
        setupStatusChoices();
        connectEvents();
        loadAllRecords();
        startDateTime();
    }
    
    private void startDateTime(){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy | hh:mm:ss a");

        Timer timer = new Timer(1000, e -> {
            LocalDateTime now = LocalDateTime.now();
            lblDateTime.setText(now.format(formatter));
        });

        lblDateTime.setText(LocalDateTime.now().format(formatter));
        timer.start();
    }

    //sets the table columns and prevents direct typing into its cells
    private void setupTable() {
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{
                    "Order ID", 
                    "Customer", 
                    "Rider", 
                    "Date/Time",
                    "Total", 
                    "Delivery Status"}, 0) {
                        
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblRecords.setModel(model);
        tblRecords.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblRecords.setRowHeight(32);
    }

    //sets the choices for the status dropdown beside the table
    private void setupStatusChoices() {
        btnStartDate.setText("MM-dd-yyyy");
        btnEndDate.setText("MM-dd-yyyy");

        cbChangeStatus.removeAllItems();
        cbChangeStatus.addItem("Preparing");
        cbChangeStatus.addItem("Out for Delivery");
        cbChangeStatus.addItem("Delivered");
        cbChangeStatus.addItem("Cancelled");

        cbChangeStatus.setEnabled(false);
        btnReceipt.setEnabled(false);
    }

    //connects the search field, dropdowns, and buttons to their actions
    private void connectEvents() {
        txtSearch.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                filterRecords();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                filterRecords();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                filterRecords();
            }
        });

        cbRider.addActionListener(e -> filterRecords());
        cbStatusFilter.addActionListener(e -> filterRecords());

        tblRecords.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                showSelectedStatus();
            }
        });

        cbChangeStatus.addActionListener(e -> updateSelectedStatus());

        btnStartDate.addActionListener(e -> chooseStartDate());
        btnEndDate.addActionListener(e -> chooseEndDate());
        btnClear.addActionListener(e -> clearFilters());

        //receipt display will be connected when ReceiptFrame is created
        //opens the receipt of the selected delivery order
        btnReceipt.addActionListener(e -> showSelectedReceipt());
    }
    
    //displays the receipt of the selected delivery order
    private void showSelectedReceipt() {

        //get the selected row from the table
        int selectedRow = tblRecords.getSelectedRow();

        //check if the user selected an order
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(null, "Please select an order first.");
            return;
        }

        //convert the selected row to the correct model row
        int modelRow = tblRecords.convertRowIndexToModel(selectedRow);

        //get the Order ID from the selected row
        String selectedOrderID = tblRecords.getModel().getValueAt(modelRow, 0).toString();

        //search for the selected order in the saved order list
        for (DeliveryOrder order : allOrders) {
            //compare the selected Order ID
            if (order.orderId.equals(selectedOrderID)) {

                //create the Customer Receipt JFrame
                CustomerReceipt receipt = new CustomerReceipt();

                //transfer the selected order information to the receipt
                receipt.getReceiptMain().displayReceipt(
                    order.orderId,
                    order.customerName,
                    order.riderName,
                    formatDateTimeForDisplay(order.dateTime),
                    order.itemsText,
                    order.subtotal,
                    order.deliveryFee,
                    order.totalAmount,
                    order.status
                );

                //display the receipt window
                receipt.setVisible(true);

                return;
            }
        }

        //display an error if the order cannot be found
        JOptionPane.showMessageDialog(null, "The selected order could not be found.");
    }
    
    //converts the saved date and time into the required display format.
    private String formatDateTimeForDisplay(String dateTime) {
        try {
            LocalDateTime date = LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss"));
            return date.format(DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss"));

        } catch (DateTimeParseException e) {
            return dateTime;
        }
    }

    //reads rider IDs and names from the same file used by Create Delivery Order
    private void loadRiderNames() {
        riderNames.clear();

        if (!Files.exists(riderFile)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(riderFile)) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", -1);

                //rider file format: RiderID|Name|Contact|MaxOrders|Status
                if (data.length == 5) {
                    riderNames.put(data[0].trim(), data[1].trim());
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Unable to read rider information.\n" + e.getMessage());
        }
    }

    //reads the saved status for each order
    private void loadStatuses() {
        orderStatuses.clear();

        if (!Files.exists(statusFile)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(statusFile)) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", -1);

                if (data.length == 2) {
                    orderStatuses.put(data[0].trim(), data[1].trim());
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Unable to read delivery statuses.\n" + e.getMessage());
        }
    }

    //loads all orders created by the Create Delivery Order page
    private void loadAllRecords() {
        allOrders.clear();

        loadRiderNames();
        loadStatuses();

        if (!Files.exists(orderFile)) {
            refreshTable();
            saveDashboardSummary();
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(orderFile)) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] data = line.split("\\|", -1);

                //ID|Customer|Contact|Address|RiderID|DateTime|Subtotal|DeliveryFee|Total|Items
                if (data.length >= 10) {
                    try {
                        DeliveryOrder order = new DeliveryOrder();

                        order.orderId = data[0].trim();
                        order.customerName = data[1].trim();
                        order.contactNumber = data[2].trim();
                        order.address = data[3].trim();
                        order.riderId = data[4].trim();
                        order.dateTime = data[5].trim();
                        order.subtotal = Double.parseDouble(data[6].trim());
                        order.deliveryFee = Double.parseDouble(data[7].trim());
                        order.totalAmount = Double.parseDouble(data[8].trim());
                        order.itemsText = data[9].trim();

                        order.riderName = riderNames.containsKey(order.riderId) ? riderNames.get(order.riderId) : order.riderId;
                        order.status = orderStatuses.containsKey(order.orderId) ? orderStatuses.get(order.orderId) : "Preparing";

                        allOrders.add(order);
                    } catch (NumberFormatException e) {
                        System.out.println("Skipped invalid order record: " + line);
                    }
                }
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Unable to read customer orders.\n" + e.getMessage());
        }

        refreshTable();
        saveDashboardSummary();
    }

    //shows the selected order's current status in the dropdown
    private void showSelectedStatus() {
        int row = tblRecords.getSelectedRow();

        if (row < 0) {
            cbChangeStatus.setEnabled(false);
            btnReceipt.setEnabled(false);
            return;
        }

        cbChangeStatus.setEnabled(true);
        btnReceipt.setEnabled(true);

        String status = tblRecords.getValueAt(row, 5).toString();

        updatingStatusBox = true;
        cbChangeStatus.setSelectedItem(status);
        updatingStatusBox = false;
    }

    //changes the status of the selected order and saves it
    private void updateSelectedStatus() {
        if (updatingStatusBox) {
            return;
        }

        int selectedRow = tblRecords.getSelectedRow();

        if (selectedRow < 0 || cbChangeStatus.getSelectedItem() == null) {
            return;
        }

        String orderId = tblRecords.getValueAt(selectedRow, 0).toString();
        String newStatus = cbChangeStatus.getSelectedItem().toString();

        orderStatuses.put(orderId, newStatus);

        //update the order in memory
        for (DeliveryOrder order : allOrders) {
            if (order.orderId.equals(orderId)) {
                order.status = newStatus;
                break;
            }
        }

        if (saveStatuses()) {
            filterRecords();
            saveDashboardSummary();
        }
    }

    //saves all order statuses in a separate text file
    private boolean saveStatuses() {
        try (BufferedWriter writer = Files.newBufferedWriter( statusFile, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {

            for (DeliveryOrder order : allOrders) {
                writer.write(order.orderId + "|" + order.status);
                writer.newLine();
            }

            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Unable to save delivery status.\n" + e.getMessage());
            return false;
        }
    }

    //rebuilds the rider filter using the riders found in the saved orders
    private void refreshRiderChoices() {
        String previousChoice = cbRider.getSelectedItem() == null ? "All Riders" : cbRider.getSelectedItem().toString();

        cbRider.removeAllItems();
        cbRider.addItem("All Riders");

        ArrayList<String> names = new ArrayList<String>();

        for (DeliveryOrder order : allOrders) {
            if (!names.contains(order.riderName)) {
                names.add(order.riderName);
            }
        }

        for (String name : names) {
            cbRider.addItem(name);
        }

        cbRider.setSelectedItem(previousChoice);
        if (cbRider.getSelectedItem() == null) {
            cbRider.setSelectedIndex(0);
        }
    }

    //displays only the orders that match the selected filters
    private void filterRecords() {
        String searchText = txtSearch.getText().trim().toLowerCase();
        String selectedRider = cbRider.getSelectedItem() == null ? "All Riders" : cbRider.getSelectedItem().toString();
        String selectedStatus = cbStatusFilter.getSelectedItem() == null ? "All statuses" : cbStatusFilter.getSelectedItem().toString();

        DefaultTableModel model = (DefaultTableModel) tblRecords.getModel();
        model.setRowCount(0);

        int ordersFound = 0;
        int deliveredOrders = 0;
        double deliveredSales = 0.0;

        for (DeliveryOrder order : allOrders) {
            boolean matchesSearch = order.orderId.toLowerCase().contains(searchText) || order.customerName.toLowerCase().contains(searchText)
                    || order.riderName.toLowerCase().contains(searchText);

            boolean matchesRider = selectedRider.equals("All Riders") || order.riderName.equalsIgnoreCase(selectedRider);
            boolean matchesStatus = selectedStatus.equalsIgnoreCase("All statuses") || order.status.equalsIgnoreCase(selectedStatus);
            boolean matchesDate = isWithinDateRange(order.dateTime);

            if (matchesSearch && matchesRider && matchesStatus && matchesDate) {
                model.addRow(new Object[]{
                    order.orderId,
                    order.customerName,
                    order.riderName,
                    formatDateTimeForDisplay(order.dateTime),
                    String.format("₱%.2f", order.totalAmount),
                    order.status
                });

                ordersFound++;

                if (order.status.equalsIgnoreCase("Delivered")) {
                    deliveredOrders++;
                    deliveredSales += order.totalAmount;
                }
            }
        }

        lblOrdersFound.setText(String.valueOf(ordersFound));
        lblDeliveredOrders.setText(String.valueOf(deliveredOrders));
        lblDeliveredSales.setText(String.format("₱%.2f", deliveredSales));
    }

    //checks whether the order date is inside the selected date range
    private boolean isWithinDateRange(String dateTime) {
        try {
            LocalDate orderDate = LocalDateTime.parse(dateTime, DateTimeFormatter.ofPattern("yyyy-dd-MM HH:mm:ss")
            ).toLocalDate();

            if (startDate != null && orderDate.isBefore(startDate)) {
                return false;
            }

            if (endDate != null && orderDate.isAfter(endDate)) {
                return false;
            }

            return true;

        } catch (DateTimeParseException e) {
            return false;
        }
    }
    
    //refreshes the table after loading or changing a record
    private void refreshTable() {
        refreshRiderChoices();
        filterRecords();
    }

    //asks the user to enter the start date using yyyy-MM-dd
    private void chooseStartDate() {
        String value = JOptionPane.showInputDialog(null, "Enter start date (MM-dd-yyyy):");

        if (value == null || value.trim().isEmpty()) {
            return;
        }

        try {
            startDate = LocalDate.parse(value.trim(), DateTimeFormatter.ofPattern("MM-dd-yyyy"));
            btnStartDate.setText(startDate.format(DateTimeFormatter.ofPattern("MM-dd-yyyy")));
            filterRecords();
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(null, "Invalid date. Please use MM-dd-yyyy, for example 2026-12-08.");
        }
    }

    //asks the user to enter the end date using yyyy-MM-dd
    private void chooseEndDate() {
        String value = JOptionPane.showInputDialog(null, "Enter end date (MM-dd-yyyy):");

        if (value == null || value.trim().isEmpty()) {
            return;
        }

        try {
            endDate = LocalDate.parse(value.trim(), DateTimeFormatter.ofPattern("MM-dd-yyyy"));

            if (startDate != null && endDate.isBefore(startDate)) {
                JOptionPane.showMessageDialog(null, "End date cannot be earlier than start date.");
                return;
            }

            btnEndDate.setText(endDate.format(DateTimeFormatter.ofPattern("MM-dd-yyyy")));
            filterRecords();
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(null, "Invalid date. Please use MM-dd-yyyy, for example 2026-12-08.");
        }
    }

    //resets the search, dropdowns, and date filters
    private void clearFilters() {
        txtSearch.setText("");
        cbRider.setSelectedIndex(0);
        cbStatusFilter.setSelectedIndex(0);

        startDate = null;
        endDate = null;

        btnStartDate.setText("MM-dd-yyyy");
        btnEndDate.setText("MM-dd-yyyy");

        filterRecords();
    }

    //saves all-time totals for the Dashboard, not the currently filtered totals
    private void saveDashboardSummary() {

        int totalOrders = allOrders.size();
        int preparing = 0;
        int outForDelivery = 0;
        int delivered = 0;
        int cancelled = 0;
        double totalSales = 0.0;

        //count orders based on their delivery status
        for (DeliveryOrder order : allOrders) {

            if (order.status.equalsIgnoreCase("Preparing")) {
                preparing++;

            } else if (order.status.equalsIgnoreCase("Out for Delivery")) {
                outForDelivery++;

            } else if (order.status.equalsIgnoreCase("Delivered")) {
                delivered++;
                totalSales += order.totalAmount;
                
           }else if (order.status.equalsIgnoreCase("Cancelled")) {
               cancelled++;
            }
        }

        //save dashboard information to the text file
        try (BufferedWriter writer = Files.newBufferedWriter(
                summaryFile,
                StandardOpenOption.CREATE,
                StandardOpenOption.TRUNCATE_EXISTING)) {

            writer.write(totalOrders + "|" 
                    + totalSales + "|" 
                    + preparing + "|" 
                    + outForDelivery + "|" 
                    + delivered + "|" 
                    + cancelled);
            
            writer.newLine();

        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                    "Unable to save dashboard summary.\n" + e.getMessage());
        }
    }
    
//    private void saveDashboardSummary() {
//        int totalOrders = allOrders.size();
//        int totalDelivered = 0;
//        double totalSales = 0.0;
//
//        for (DeliveryOrder order : allOrders) {
//            if (order.status.equalsIgnoreCase("Delivered")) {
//                totalDelivered++;
//                totalSales += order.totalAmount;
//            }
//        }
//
//        try (BufferedWriter writer = Files.newBufferedWriter( summaryFile, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
//            //format: TotalOrders|DeliveredOrders|DeliveredSales
//            writer.write(totalOrders + "|" + totalDelivered + "|" + totalSales);
//            writer.newLine();
//
//        } catch (IOException e) {
//            JOptionPane.showMessageDialog(null, "Unable to save dashboard summary.\n" + e.getMessage());
//        }
//    }

    //stores the details read from one line of CustomerOrders.txt
    private static class DeliveryOrder {
        private String orderId;
        private String customerName;
        private String contactNumber;
        private String address;
        private String riderId;
        private String riderName;
        private String dateTime;
        private double subtotal;
        private double deliveryFee;
        private double totalAmount;
        private String itemsText;
        private String status;
    }
    
    //main method runs the Delivery Records frame
    public static void main(String[] args) {

        //open the Delivery Records panel
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {

                //create and display the frame
                new DeliveryRecords().setVisible(true);
            }
        });
    }
}