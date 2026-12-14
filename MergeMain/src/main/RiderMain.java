//CHRISTIAN AMBROCIO PART

/*
!!! CHANGE THIS INTO UR PROJECT PACKAGE BEFORE MAKING UR PARTS!!!
*/
package main;
/*
!!! CHANGE THIS INTO UR PROJECT PACKAGE BEFORE MAKING UR PARTS!!!
*/

//import java.io.BufferedReader;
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
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

public class RiderMain{

    //connect the fields on Frame to function
    private final JTextField txtRiderName;
    private final JTextField txtContactNum;
    private final JTextField txtMaxOrders;
    private final JTable tblRiders;
    private final JButton btnAdd;
    private final JButton btnEdit;
    private final JButton btnDelete;
    private final JButton btnClear;
    private final JLabel lblDateTime;

    //keeps all rider records while the program is running
    private final ArrayList<RiderGettersSetters> riderList;

    //using hashmap to find rider id easier
    private final HashMap<String, RiderGettersSetters> riderHashMap;

    //save file using file handling
    private final Path riderFile;

    //generate a next rider ID
    private int nextRiderId;
    
    //checks whether the manager is currently editing a rider
    private boolean isEditing = false;

    private java.awt.Color originalEditColor;     //stores the original color of the Edit button
    private java.awt.Color originalEditTextColor;     //stores the original text color of the Edit button

    //stores the rider ID currently being edited
    private String editingRiderId;

    //applying the variable names in the jframe
    public RiderMain(JTextField txtRiderName, 
            JTextField txtContactNum,
            JTextField txtMaxOrders, 
            JTable tblRiders,
            JButton btnAdd, 
            JButton btnEdit, 
            JButton btnDelete, 
            JButton btnClear,
            JLabel lblDateTime) {

        //connect the text fields and buttons
        this.txtRiderName = txtRiderName;
        this.txtContactNum = txtContactNum;
        this.txtMaxOrders = txtMaxOrders;
        this.tblRiders = tblRiders;
        this.btnAdd = btnAdd;
        this.btnEdit = btnEdit;
        this.originalEditColor = btnEdit.getBackground();     //remember the original Edit button color
        this.originalEditTextColor = btnEdit.getForeground();
        this.btnDelete = btnDelete;
        this.btnClear = btnClear;
        this.lblDateTime = lblDateTime;

        //list and map that will hold rider information
        riderList = new ArrayList<RiderGettersSetters>();
        riderHashMap = new HashMap<String, RiderGettersSetters>();

        //can edit the custom text files later for testing
        riderFile = Paths.get("RidersInformation.txt");     //will edit the txt name later

        //start rider ID at 1 before checking the saved records
        nextRiderId = 1;
        setUpTable();
        connectButtons();
        startDateTime();

        //load saved riders when the Rider Management page opens
        loadRiders();
    }
    
    //display the current date and time
    private void startDateTime(){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMMM dd, yyyy | hh:mm:ss a");

        Timer timer = new Timer(1000, e -> {
            LocalDateTime now = LocalDateTime.now();
            lblDateTime.setText(now.format(formatter));
        });

        lblDateTime.setText(LocalDateTime.now().format(formatter));
        timer.start();
    }
    
    //main method opens the Rider Management window for testing
    public static void main(String[] args){
        java.awt.EventQueue.invokeLater(() -> new RiderFrame().setVisible(true));
    }

    //method sets the table columns and prevents direct cell editing
    private void setUpTable(){
        DefaultTableModel model = new DefaultTableModel( new Object[]
            {"Rider ID", 
            "Rider Name", 
            "Contact Number",
            "Maximum Orders", 
            "Status"}, 0) 
        {
            
        //return false so the manager must use form buttons to edit data
        @Override
        public boolean isCellEditable(int row, int column){
                return false;
            }
        };

        //apply the model to the existing Rider JTable
        tblRiders.setModel(model);
        //allow the manager to select only one rider at a time
        tblRiders.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblRiders.setRowHeight(30);
    }

    //connecting buttons to their matching functions
    private void connectButtons(){
        btnAdd.addActionListener(e -> addRider());
        btnEdit.addActionListener(e -> editRider());
        btnDelete.addActionListener(e -> deleteRider());
        btnClear.addActionListener(e -> clearFields());

        //detects when a rider is selected or not
        tblRiders.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()){     //display the selected rider's information
                showSelectedRider();

                //disable Add Rider when a table row is selected
                if (tblRiders.getSelectedRow() >= 0) {
                    btnAdd.setEnabled(false);
                    
                }else{
                    //enable Add Rider when no rider is selected
                    btnAdd.setEnabled(!isEditing);
                }
            }
        });
    }

    //LATER ADD
    //reads all saved rider records from the text file
    private void loadRiders(){
        
        //clear old values before loading the latest file info
        riderList.clear();
        riderHashMap.clear();

        //check if file exists
        if (!Files.exists(riderFile)){
            refreshTable();
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(riderFile)){
            String line;

            //continue until there are no more lines in the file
            while ((line = reader.readLine()) != null){
                
                //separate the rider details using the | character
                String[] data = line.split("\\|", -1);

                if (data.length == 5) {  //valid rider record must contain five values
                    
                    try{
                        //read the rider id as a string like RID-001
                        String riderId = data[0].trim();

                        int maxOrders = Integer.parseInt(data[3].trim());

                        //create the rider object using the saved information
                        RiderGettersSetters rider = new RiderGettersSetters(
                                riderId, 
                                data[1], 
                                data[2], 
                                maxOrders, 
                                data[4]);

                        //add the rider to the list and HashMap
                        riderList.add(rider);
                        riderHashMap.put(riderId, rider);

                        //get the number after RID-... to find the next available ID
                        int riderNumber = Integer.parseInt(riderId.substring(4));

                        //update the next ID if this rider has a higher number
                        if (riderNumber >= nextRiderId){
                            nextRiderId = riderNumber + 1;
                        }
                        
                    }catch (NumberFormatException e){
                        System.out.println("Skipped an invalid rider number: " + line);
                    }
                }
            }
            //display the riders in table
            refreshTable();
            
        }catch (IOException e){
            JOptionPane.showMessageDialog(null, "Unable to read the file: " + e.getMessage());
        }
    }

    //method adds a new rider using the values entered in the form
    private void addRider(){
        //prevent adding another rider while a table row is selected
        if (tblRiders.getSelectedRow() >= 0) {
            JOptionPane.showMessageDialog(null, "Please clear the selected rider before adding a new rider.");
            return;
        }
        
        String name = txtRiderName.getText().trim();
        String contact = txtContactNum.getText().trim();
        String maxText = txtMaxOrders.getText().trim();

        //check if the manager fills the info
        if (name.isEmpty() || contact.isEmpty() || maxText.isEmpty()){
            JOptionPane.showMessageDialog(null, "Please complete all rider information.");
            return;
        }

        //do not allow the separator character because it is used in the file
        if (name.contains("|") || contact.contains("|")){
            JOptionPane.showMessageDialog(null, "The character | is not allowed.");
            return;
        }
        
        //check if the name contains numbers or invalid characters
        if (!name.matches("[a-zA-Z ]+")){
            //error if the name is invalid
            JOptionPane.showMessageDialog(null, "Rider name must contain letters only. Numbers are not allowed.");
            return;
        }

        //check that the contact number contains only 11 char and no words
        if (!contact.matches("[0-9+() -]+")){
            JOptionPane.showMessageDialog(null, "Please enter a valid contact number.");
            return;
        }
        
        if (!contact.matches("[0-9]{11}")){
            JOptionPane.showMessageDialog(null, "Contact number must contain exactly 11 digits.");
            return;
        }
        
        int maxOrders;

        try{
            maxOrders = Integer.parseInt(txtMaxOrders.getText().trim());

            if (maxOrders < 1 || maxOrders > 4) {
                JOptionPane.showMessageDialog(null, "Maximum orders must be between 1 and 4.");
                return;
            }

        }catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Maximum orders must be a whole number.");
            return;
        }
        
        //automatically generate the id of the rider
        String riderId = String.format("RID-%03d", nextRiderId);

        //create a new rider using the generated ID
        RiderGettersSetters rider = new RiderGettersSetters(
                riderId, 
                name, 
                contact, 
                maxOrders, 
                "Active");

        //add the rider to the list and HashMap
        riderList.add(rider);
        riderHashMap.put(riderId, rider);

        //save the updated rider list ro text file
        if (saveRiders()){
            nextRiderId++;     //increase the ID only after the record has been saved successfully

            //refresh the table and clear the form
            refreshTable();
            clearFields();
            JOptionPane.showMessageDialog(null, "Rider added successfully.");
            
        }else{
            //remove the unsaved rider if it fails
            riderList.remove(rider);
            riderHashMap.remove(rider.getRiderId());
        }
        
        //        //generate the next Rider ID
        //int nextID = riders.size() + 1;
        //
        //// Format the Rider ID with three digits.
        //String riderId = String.format("RID-%03d", nextID);
    }
    
    
    //handles both Edit mode and Save mode
    private void editRider(){
        //if the manager is not editing yet, enter Edit mode
        if (!isEditing){
            int selectedRow = tblRiders.getSelectedRow();
            //require a selected rider
            if (selectedRow < 0){
                JOptionPane.showMessageDialog(null, "Please select a rider from the table first.");
                return;
            }

            //get the selected rider ID
            int modelRow = tblRiders.convertRowIndexToModel(selectedRow); 
            editingRiderId = tblRiders.getModel().getValueAt(modelRow, 0).toString();

            //check if the rider exists
            if (!riderHashMap.containsKey(editingRiderId)){
                JOptionPane.showMessageDialog(null, "The selected rider could not be found.");
                return;
            }

            //enter Edit mode
            isEditing = true;

            //disable the Add Rider button
            btnAdd.setEnabled(false);

            //transform the Edit button into Save
            btnEdit.setText("Save");
            btnEdit.setBackground(new java.awt.Color(243, 213, 138));
            btnEdit.setForeground(java.awt.Color.BLACK);
            
        }else{
            //get the updated information from the form
            String name = txtRiderName.getText().trim();
            String contact = txtContactNum.getText().trim();
            String maxText = txtMaxOrders.getText().trim();

            //check if all fields are completed
            if (name.isEmpty() || contact.isEmpty() || maxText.isEmpty()){
                JOptionPane.showMessageDialog(null, "Please complete all rider information.");
                return;
            }

            //validate the rider name
            if (!name.matches("[a-zA-Z ]+")){
                JOptionPane.showMessageDialog(null, "Rider name must contain letters only.");
                return;
            }

            //prevent the file separator character
            if (name.contains("|") || contact.contains("|")){
                JOptionPane.showMessageDialog(null, "The character | is not allowed.");
                return;
            }

            //validate the contact number
            if (!contact.matches("[0-9]{11}")){
                JOptionPane.showMessageDialog(null, "Contact number must contain exactly 11 digits.");
                return;
            }

            //check if another rider is using this contact number
            for (RiderGettersSetters existingRider : riderList){
                //skip the rider currently being edited
                if (existingRider.getRiderId().equals(editingRiderId)){
                    continue;
                }

                if (existingRider.getContactNum().equals(contact)){
                    JOptionPane.showMessageDialog(null, "This contact number is already registered to another rider!");
                    return;
                }
            }

            //validate the maximum orders
            int maxOrders;

            try{
                maxOrders = Integer.parseInt(maxText);

                if (maxOrders < 1 || maxOrders > 4){
                    JOptionPane.showMessageDialog(null, "Maximum orders must be between 1 and 4.");
                    return;
                }

            }catch (NumberFormatException e){
                JOptionPane.showMessageDialog(null, "Maximum orders must be a whole number.");
                return;
            }

            //find the rider currently being edited
            RiderGettersSetters rider = riderHashMap.get(editingRiderId);

            if (rider == null){
                JOptionPane.showMessageDialog(null, "The selected rider could not be found.");
                return;
            }

            //update the rider information
            rider.setRiderName(name);
            rider.setContactNum(contact);
            rider.setMaxOrders(maxOrders);

            //save the updated rider information
            if (saveRiders()){

                //exit Edit mode after successful saving
                isEditing = false;
                editingRiderId = null;

                //enable the Add Rider button again
                btnAdd.setEnabled(true);

                //transform Save back into Edit
                btnEdit.setText("Edit");
                btnEdit.setBackground(originalEditColor);
                btnEdit.setForeground(originalEditTextColor);

                //refresh the table and clear the form
                refreshTable();
                clearFields();

                JOptionPane.showMessageDialog(null, "Rider information updated successfully.");
            }
        }
    }

    //updates the selected rider using the form values
//    private void editRider(){
//        int selectedRow = tblRiders.getSelectedRow();    //get the selected row from the JTable
//
//        //require a selected rider before editing
//        if (selectedRow < 0){
//            JOptionPane.showMessageDialog(null, "Please select a rider from the table first.");
//            return;
//        }
//
//        String name = txtRiderName.getText().trim();
//        String contact = txtContactNum.getText().trim();
//        String maxText = txtMaxOrders.getText().trim();
//        
//        //check if the contact number contains exactly 11 digits
//        if (!contact.matches("[0-9]{11}")){
//            //then errors
//            JOptionPane.showMessageDialog(null, "Contact number must contain exactly 11 digits.");
//            return;
//        }
//        
//        //check if the contact number is already registered
//        for (RiderGettersSetters existingRider : riderList){
//            if (existingRider.getContactNum().equals(contact)){
//                JOptionPane.showMessageDialog(null, "This contact number is already registered to another rider!");
//                return;
//            }
//        }
//
//        //check that all fields contain values
//        if (name.isEmpty() || contact.isEmpty() || maxText.isEmpty()){
//            JOptionPane.showMessageDialog(null, "Please complete all rider information.");
//            return;
//        }
//
//        //check that the file separator is not included in the text
//        if (name.contains("|") || contact.contains("|")){
//            JOptionPane.showMessageDialog(null, "The character | is not allowed.");
//            return;
//        }
//
//        if (!contact.matches("[0-9]{11}")){
//                JOptionPane.showMessageDialog(null, "Contact number must contain exactly 11 digits.");
//            return;
//        }
//
//        //get the maximum orders entered by the manager
//        int maxOrders = Integer.parseInt(txtMaxOrders.getText().trim());
//
//        //check if the maximum orders is 1 to 4 only
//        if (maxOrders < 1 || maxOrders > 4){
//            
//            //error if its above 4 or below 1
//            JOptionPane.showMessageDialog(null, "Maximum orders must be between 1 and 4.");
//            return;
//        }
//
//        //get the Rider ID from the selected table row
//        int modelRow = tblRiders.convertRowIndexToModel(selectedRow);
//        String riderId = tblRiders.getModel().getValueAt(modelRow, 0).toString();     //read the selected Rider ID as a String
//
//        //find the rider using the HashMap
//        RiderGettersSetters rider = riderHashMap.get(riderId);
//
//        //if rider cannot be found
//        if (rider == null){
//            JOptionPane.showMessageDialog(null, "The selected rider could not be found.");
//            return;
//        }
//        
//        //check if another rider is already using this contact number
//        for (RiderGettersSetters existingRider : riderList){
//            //skip the rider currently being edited
//            if (existingRider.getRiderId().equals(riderId)){
//                continue;
//            }
//
//            if (existingRider.getContactNum().equals(contact)){
//                JOptionPane.showMessageDialog(null, "This contact number is already registered to another rider!");
//                return;
//            }
//        }
//
//        //update the rider details without changing the Rider ID or status
//        rider.setRiderName(name);
//        rider.setContactNum(contact);
//        rider.setMaxOrders(maxOrders);
//
//        //save the updated list
//        if (saveRiders()){
//            
//            //after saving, it will clear the form
//            refreshTable();
//            clearFields();
//
//            //msg for it successfully updates
//            JOptionPane.showMessageDialog(null, "Rider information updated successfully.");
//        }
//    }

    //method deletes the selected rider from the list and file
    private void deleteRider(){
        int selectedRow = tblRiders.getSelectedRow();     //get the selected table row

        //require to select a rider before deleting
        if (selectedRow < 0){
            JOptionPane.showMessageDialog(null, "Please select a rider to delete.");
            return;
        }

        //convert the selected row to the table model row
        int modelRow = tblRiders.convertRowIndexToModel(selectedRow);
        String riderId = tblRiders.getModel().getValueAt(modelRow, 0).toString();     //read the selected Rider ID as a String
        
        //ask if u want to delete
        int answer = JOptionPane.showConfirmDialog(null, "Are you sure you want to delete this rider?", "Confirm Delete", JOptionPane.YES_NO_OPTION);

        //continue when the manager chooses yes
        if (answer == JOptionPane.YES_OPTION){
            RiderGettersSetters rider = riderHashMap.get(riderId);     //find the rider using HashMap to delete

            //remove the rider from the list
            if (rider != null){
                riderList.remove(rider);
                riderHashMap.remove(riderId);

                //save the remaining riders
                if (saveRiders()){
                    refreshTable();
                    clearFields();
                    JOptionPane.showMessageDialog(null, "Rider deleted successfully.");
                    
                }else{
                    //if delete failed, then saved the rider info back
                    riderList.add(rider);
                    riderHashMap.put(riderId, rider);
                    refreshTable();
                }
            }
        }
    }

    //method copies the selected rider's details into the text fields
    private void showSelectedRider(){
        int selectedRow = tblRiders.getSelectedRow();    //if manager select the selected row

        //end if select didnt match
        if (selectedRow < 0){
            return;
        }

        //convert the row number in case the table is sorted
        int modelRow = tblRiders.convertRowIndexToModel(selectedRow);

        //copy the rider details from the table into the form
        try{
            txtRiderName.setText(tblRiders.getModel().getValueAt(modelRow, 1).toString());
            txtContactNum.setText(tblRiders.getModel().getValueAt(modelRow, 2).toString());
            txtMaxOrders.setText(tblRiders.getModel().getValueAt(modelRow, 3).toString());
            
        }catch (IndexOutOfBoundsException e){
            //if the selected row is no longer available
            System.out.println("The selected rider row is no longer available.");
        }
    }

    //method displays every rider from the list in the JTable
    private void refreshTable(){
        //table model
        DefaultTableModel model = (DefaultTableModel) tblRiders.getModel();
        model.setRowCount(0);     //remove the table rows

        //add each riders details as a new table row
        for (RiderGettersSetters rider : riderList){
            model.addRow(new Object[]{
                rider.getRiderId(),
                rider.getRiderName(),
                rider.getContactNum(),
                rider.getMaxOrders(),
                rider.getStatus()
            });
        }
    }

    //method saves all riders to the file txt
    private boolean saveRiders(){
        //opens file for writing and replace its old info
        try (BufferedWriter writer = Files.newBufferedWriter(riderFile)){

            //write each rider as one line
            for (RiderGettersSetters rider : riderList){
                writer.write(rider.getRiderId() + "|"
                        + cleanValue(rider.getRiderName()) + "|"
                        + cleanValue(rider.getContactNum()) + "|"
                        + rider.getMaxOrders() + "|"
                        + rider.getStatus());

                writer.newLine();
            }

            //when all records have been saved
            return true;

        }catch (IOException e){
            //error if the file cannot be saved
            JOptionPane.showMessageDialog(null, "Unable to save rider information.\n" + e.getMessage());
            return false;
        }
    }


    //removes characters that could break the text file format
    private String cleanValue(String value) {
        return value.replace("|", " ")
                    .replace("\n", " ")
                    .replace("\r", " ");
    }

    //clears the form like clear button and resets the editing mode
    private void clearFields(){
        isEditing = false;     //exit Edit mode
        editingRiderId = null;
        btnAdd.setEnabled(true);     //enable the Add Rider button again

        //restore the Edit button appearance
        btnEdit.setText("Edit");
        btnEdit.setBackground(originalEditColor);
        btnEdit.setForeground(originalEditTextColor);

        //clear all text fields
        txtRiderName.setText("");
        txtContactNum.setText("");
        txtMaxOrders.setText("");

        //remove the selected table row
        tblRiders.clearSelection();
    }
}