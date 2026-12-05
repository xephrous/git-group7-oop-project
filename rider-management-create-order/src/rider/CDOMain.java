/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Other/File.java to edit this template
 */
package rider;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class CDOMain {

    //connects from the jframe
    private final JTextField txtCustomerName;
    private final JTextField txtContactNum;
    private final JTextField txtAddress;
    private final JComboBox<String> cmbProduct;
    private final JTextField txtQuantity;
    private final JButton btnAddItem;
    private final JTable tblItems;
    private final JTable tblRiders;
    private final JButton btnSelectRider;
    private final JButton btnCreateOrder;
    private final JButton btnClearForm;
    private final JLabel lblTotalItems;
    private final JLabel lblShippingFee;
    private final JLabel lblTotalAmount;

    //store the order items currently being prepared
    private final ArrayList<CDOGettersSetters.OrderItem> orderItems;

    //store rider information and the number of orders assigned to each rider
    private final HashMap<String, RiderGettersSetters> riderMap;
    private final HashMap<String, Integer> riderOrderCount;

    //store the selected riders id
    private String selectedRiderId;

    //file paths used
    private final Path riderFile;
    private final Path orderFile;

    //shipping fee is statuc so its 50
    private final double staticFee = 50.00;

    // Constructor: receives the components from CDOFrame.
    public CDOMain(JTextField txtCustomerName,
            JTextField txtContactNum,
            JTextField txtAddress,
            JComboBox<String> cmbProduct,
            JTextField txtQuantity,
            JButton btnAddItem,
            JTable tblItems,
            JTable tblRiders,
            JButton btnSelectRider,
            JButton btnCreateOrder,
            JButton btnClearForm,
            JLabel lblTotalItems,
            JLabel lblShippingFee,
            JLabel lblTotalAmount){

        this.txtCustomerName = txtCustomerName;
        this.txtContactNum = txtContactNum;
        this.txtAddress = txtAddress;
        this.cmbProduct = cmbProduct;
        this.txtQuantity = txtQuantity;
        this.btnAddItem = btnAddItem;
        this.tblItems = tblItems;
        this.tblRiders = tblRiders;
        this.btnSelectRider = btnSelectRider;
        this.btnCreateOrder = btnCreateOrder;
        this.btnClearForm = btnClearForm;
        this.lblTotalItems = lblTotalItems;
        this.lblShippingFee = lblShippingFee;
        this.lblTotalAmount = lblTotalAmount;

        orderItems = new ArrayList<CDOGettersSetters.OrderItem>();
        riderMap = new HashMap<String, RiderGettersSetters>();
        riderOrderCount = new HashMap<String, Integer>();

        //calling rider file the RiderMain uses
        riderFile = Paths.get("RidersInformation.txt");

        //stores the created delivery orders
        orderFile = Paths.get("CustomerOrders.txt");

        selectedRiderId = "";

        setItemTbl();
        setRiderTbl();
        loadProdFoodManagement();
        loadRiders();
        connectBtns();
        updateSum();
    }

    //setting the columns for the Order Items table
    private void setItemTbl(){
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{
                    "Product ID", 
                    "Product Name", 
                    "Price",
                    "Quantity", 
                    "Subtotal", 
                    "Action"}, 0) {
                        
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }
        };

        tblItems.setModel(model);
        tblItems.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblItems.setRowHeight(25);

        //clicking the Action column removes that item from the order
        tblItems.addMouseListener(new java.awt.event.MouseAdapter(){
            
            @Override
            public void mouseClicked(java.awt.event.MouseEvent evt){
                int row = tblItems.rowAtPoint(evt.getPoint());
                int column = tblItems.columnAtPoint(evt.getPoint());

                if (row >= 0 && column == 5) {
                    removeItem(row);
                }
            }
        });
    }

    //setting the columns for the Assign Delivery Rider table
    private void setRiderTbl(){
        DefaultTableModel model = new DefaultTableModel(
                new Object[]{
                    "Rider ID", 
                    "Rider Name", 
                    "Contact Number",
                    "Status", 
                    "Current Orders", 
                    "Capacity"}, 0) {
                        
            @Override
            public boolean isCellEditable(int row, int column){
                return false;
            }
        };

        tblRiders.setModel(model);
        tblRiders.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblRiders.setRowHeight(25);
    }

    //product choices for testing only
    //later, replace these entries with the products from Food Management
//    private void loadTemporaryProducts() {
//        cmbProduct.removeAllItems();
//
//        cmbProduct.addItem("PRD-001|Sample Burger|120.00");
//        cmbProduct.addItem("PRD-002|Sample Fries|75.00");
//        cmbProduct.addItem("PRD-003|Sample Drink|50.00");
//    }
    
    //display the products that are registered in Food Management
    private void loadProdFoodManagement(){

        //clear the old choices before loading the latest products
        cmbProduct.removeAllItems();

        //get the shared product list from Food Management
        for (Product product : ProductData.getProducts()){

            //display Product ID, Product Name, and Price in the ComboBox
            String productDetails = product.getProductId() + "|"
                    + product.getProductName() + "|"
                    + product.getPrice();

            cmbProduct.addItem(productDetails);
        }

        //show a message if there are no available products
        if (cmbProduct.getItemCount() == 0){
            JOptionPane.showMessageDialog(null, "No products found. Please check Food Management.");
        }
    }

    //connect each button to its function
    private void connectBtns(){
        btnAddItem.addActionListener(e -> addItem());
        btnSelectRider.addActionListener(e -> selectRider());
        btnCreateOrder.addActionListener(e -> createOrder());
        btnClearForm.addActionListener(e -> clearForm());
    }

    //eead saved riders from the same file used by Rider Management
    private void loadRiders(){
        riderMap.clear();
        riderOrderCount.clear();

        //count the orders already assigned to each rider
        loadRiderOrderCounts();

        if (!Files.exists(riderFile)){
            refreshRiderTable();
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(riderFile)){
            String line;

            while ((line = reader.readLine()) != null){
                String[] data = line.split("\\|", -1);

                //rider file format
                //RiderID|Name|ContactNumber|MaxOrders|Status
                if (data.length == 5){
                    
                    try{
                        String riderId = data[0].trim();
                        int maxOrders = Integer.parseInt(data[3].trim());

                        RiderGettersSetters rider = new RiderGettersSetters(
                                riderId, 
                                data[1], 
                                data[2], 
                                maxOrders, 
                                data[4]);

                        riderMap.put(riderId, rider);
                    }catch (NumberFormatException e){
                        System.out.println("Skipped invalid rider record: " + line);
                    }
                }
            }

            refreshRiderTable();

        }catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Unable to read rider information.\n" + e.getMessage());
        }
    }

    //count saved orders assigned to each rider
    private void loadRiderOrderCounts(){
        if (!Files.exists(orderFile)){
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(orderFile)){
            String line;

            while ((line = reader.readLine()) != null){
                String[] data = line.split("\\|", -1);

                //rider ID is stored in the fifth field (index 4)
                if (data.length >= 5){
                    String riderId = data[4].trim();
                    int count = riderOrderCount.containsKey(riderId) ? riderOrderCount.get(riderId) : 0;

                    riderOrderCount.put(riderId, count + 1);
                }
            }

        }catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Unable to read existing delivery orders.\n" + e.getMessage());
        }
    }

    //display all riders and their current assigned order count
    private void refreshRiderTable(){
        DefaultTableModel model = (DefaultTableModel) tblRiders.getModel();
        model.setRowCount(0);

        for (RiderGettersSetters rider : riderMap.values()){
            int currentOrders = riderOrderCount.containsKey(rider.getRiderId()) ? riderOrderCount.get(rider.getRiderId()) : 0;

            model.addRow(new Object[]{
                rider.getRiderId(),
                rider.getRiderName(),
                rider.getContactNum(),
                rider.getStatus(),
                currentOrders,
                rider.getMaxOrders()
            });
        }
    }

    //add the selected product and quantity to the Order Items table
    private void addItem(){
        if (cmbProduct.getSelectedItem() == null){
            JOptionPane.showMessageDialog(null, "Please select a product.");
            return;
        }

        int quantity;

        try{
            quantity = Integer.parseInt(txtQuantity.getText().trim());

            if (quantity < 1){
                JOptionPane.showMessageDialog(null, "Quantity must be at least 1.");
                return;
            }

        }catch (NumberFormatException e){
            JOptionPane.showMessageDialog(null, "Quantity must be a whole number.");
            return;
        }

        //product format: ProductID|ProductName|Price
        String productText = cmbProduct.getSelectedItem().toString();
        String[] productData = productText.split("\\|", -1);

        if (productData.length != 3){
            JOptionPane.showMessageDialog(null, "The selected product information is invalid.");
            return;
        }

        try{
            String productId = productData[0].trim();
            String productName = productData[1].trim();
            double price = Double.parseDouble(productData[2].trim());

            CDOGettersSetters.OrderItem item = new CDOGettersSetters.OrderItem(
                    productId, 
                    productName, 
                    price, 
                    quantity);

            orderItems.add(item);

            DefaultTableModel model = (DefaultTableModel) tblItems.getModel();
            model.addRow(new Object[]{
                productId,
                productName,
                String.format("₱%.2f", price),
                quantity,
                String.format("₱%.2f", item.getItemSubtotal()),
                "Remove"
            });

            txtQuantity.setText("1");
            updateSum();

        }catch (NumberFormatException e){
            JOptionPane.showMessageDialog(null, "The product price is not a valid number.");
        }
    }

    //remove one selected item from the order
    private void removeItem(int row){
        if (row >= 0 && row < orderItems.size()){
            orderItems.remove(row);

            DefaultTableModel model = (DefaultTableModel) tblItems.getModel();
            model.removeRow(row);

            updateSum();
        }
    }

    //update the Total Items, Shipping Fee, and Total Amount labels
    private void updateSum(){
        int totalItems = 0;
        double subtotal = 0.0;

        for (CDOGettersSetters.OrderItem item : orderItems){
            totalItems += item.getQuantity();
            subtotal += item.getItemSubtotal();
        }

        double totalAmount = subtotal + staticFee;

        lblTotalItems.setText(String.valueOf(totalItems));
        lblShippingFee.setText(String.format("₱%.2f", staticFee));
        lblTotalAmount.setText(String.format("₱%.2f", totalAmount));
    }

    //select one rider from the rider table
    private void selectRider(){
        int selectedRow = tblRiders.getSelectedRow();

        if (selectedRow < 0){
            JOptionPane.showMessageDialog(null, "Please select a rider from the table first.");
            return;
        }

        int modelRow = tblRiders.convertRowIndexToModel(selectedRow);

        String riderId = tblRiders.getModel().getValueAt(modelRow, 0).toString();

        RiderGettersSetters rider = riderMap.get(riderId);

        if (rider == null){
            JOptionPane.showMessageDialog(null, "The selected rider could not be found.");
            return;
        }

        int currentOrders = riderOrderCount.containsKey(riderId) ? riderOrderCount.get(riderId) : 0;

        if (!rider.getStatus().equalsIgnoreCase("Active")){
            JOptionPane.showMessageDialog(null, "This rider is not currently active.");
            return;
        }

        if (currentOrders >= rider.getMaxOrders()){
            JOptionPane.showMessageDialog(null, "This rider has already reached their order capacity.");
            return;
        }

        selectedRiderId = riderId;

        JOptionPane.showMessageDialog(null, "Rider " + riderId + " selected successfully.");
    }

    //if statements for empty, contains and find information and save the delivery order
    private void createOrder(){
        String customerName = txtCustomerName.getText().trim();
        String contact = txtContactNum.getText().trim();
        String address = txtAddress.getText().trim();

        if (customerName.isEmpty() || contact.isEmpty() || address.isEmpty()){
            JOptionPane.showMessageDialog(null, "Please complete all customer information.");
            return;
        }

        if (customerName.contains("|") || contact.contains("|") || address.contains("|")){
            JOptionPane.showMessageDialog(null, "The character | is not allowed in customer information.");
            return;
        }

        if (!contact.matches("[0-9]{11}")){
            JOptionPane.showMessageDialog(null, "Contact number must contain exactly 11 digits.");
            return;
        }

        if (orderItems.isEmpty()){
            JOptionPane.showMessageDialog(null, "Please add at least one product to the order.");
            return;
        }

        if (selectedRiderId.isEmpty()){
            JOptionPane.showMessageDialog(null, "Please select a delivery rider first.");
            return;
        }

        RiderGettersSetters rider = riderMap.get(selectedRiderId);

        if (rider == null){
            JOptionPane.showMessageDialog(null, "The selected rider is no longer available.");
            return;
        }

        int currentOrders = riderOrderCount.containsKey(selectedRiderId) ? riderOrderCount.get(selectedRiderId) : 0;

        if (!rider.getStatus().equalsIgnoreCase("Active")
                || currentOrders >= rider.getMaxOrders()){
            JOptionPane.showMessageDialog(null, "The selected rider is no longer available for another order.");
            loadRiders();
            selectedRiderId = "";
            return;
        }

        double subtotal = 0.0;

        for (CDOGettersSetters.OrderItem item : orderItems){
            subtotal += item.getItemSubtotal();
        }

        double totalAmount = subtotal + staticFee;

        //generate the next order ID by checking the saved order records
        String orderId = generateOrderId();

        //record the date and time when the order is created
        String orderDateTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));

        CDOGettersSetters order = new CDOGettersSetters(
                orderId,
                customerName,
                contact,
                address,
                selectedRiderId,
                orderDateTime,
                subtotal,
                staticFee,
                totalAmount,
                orderItems
        );

        if (saveOrder(order)){
            int newCount = currentOrders + 1;
            riderOrderCount.put(selectedRiderId, newCount);

            JOptionPane.showMessageDialog(null, "Delivery order " + orderId + " created successfully.");

            clearForm();
            refreshRiderTable();
        }
    }

    //find the next available order ID
    private String generateOrderId(){
        int nextNumber = 1;

        if (Files.exists(orderFile)){
            try (BufferedReader reader = Files.newBufferedReader(orderFile)){
                String line;

                while ((line = reader.readLine()) != null){
                    String[] data = line.split("\\|", -1);

                    if (data.length > 0 && data[0].startsWith("ORD-")){
                        try {
                            int savedNumber = Integer.parseInt(data[0].substring(4));

                            if (savedNumber >= nextNumber){
                                nextNumber = savedNumber + 1;
                            }
                        }catch (NumberFormatException e){
                            System.out.println("Skipped invalid order ID: " + data[0]);
                        }
                    }
                }

            }catch (IOException e){
                JOptionPane.showMessageDialog(null, "Unable to check existing order IDs.\n" + e.getMessage());
            }
        }

        return String.format("ORD-%03d", nextNumber);
    }

    //save one order record to the order text file
    private boolean saveOrder(CDOGettersSetters order){
        //each order is saved on one line
        //the item details are separated using ; and ~
        StringBuilder itemDetails = new StringBuilder();

        for (CDOGettersSetters.OrderItem item : order.getItems()){
            if (itemDetails.length() > 0){
                itemDetails.append(";");
            }

            itemDetails.append(item.getProductId()).append("~")
                    .append(item.getProductName()).append("~")
                    .append(item.getUnitPrice()).append("~")
                    .append(item.getQuantity());
        }

        try(BufferedWriter writer = Files.newBufferedWriter( orderFile, java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND)) {

            writer.write(order.getOrderId() + "|"
                    + cleanValue(order.getCustomerName()) + "|"
                    + cleanValue(order.getContactNumber()) + "|"
                    + cleanValue(order.getDeliveryAddress()) + "|"
                    + order.getRiderId() + "|"
                    + order.getOrderDateTime() + "|"
                    + order.getSubtotal() + "|"
                    + order.getShippingFee() + "|"
                    + order.getTotalAmount() + "|"
                    + itemDetails.toString());

            writer.newLine();
            return true;

        }catch (IOException e){
            JOptionPane.showMessageDialog(null, "Unable to save the delivery order.\n" + e.getMessage());
            return false;
        }
    }

    //remove characters that could break the text file format
    private String cleanValue(String value){
        return value.replace("|", " ").replace("\n", " ").replace("\r", " ");
    }

    //clear the current order form and selected rider
    private void clearForm(){
        txtCustomerName.setText("");
        txtContactNum.setText("");
        txtAddress.setText("");
        txtQuantity.setText("1");

        orderItems.clear();

        DefaultTableModel model = (DefaultTableModel) tblItems.getModel();
        model.setRowCount(0);

        tblRiders.clearSelection();
        selectedRiderId = "";

        updateSum();
    }
    
    //main method opens the Create Delivery Order page for testing
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {

            //initialize the Food Management product list
            new UpdateUIFoodManagement();

            //open the Create Delivery Order window
            new CDOFrame().setVisible(true);
        });
    }
}