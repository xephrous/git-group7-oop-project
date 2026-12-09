/*
!!! CHANGE THIS INTO UR PROJECT PACKAGE BEFORE MAKING UR PARTS!!!
*/
package main;
/*
!!! CHANGE THIS INTO UR PROJECT PACKAGE BEFORE MAKING UR PARTS!!!
*/

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

//handles the functions of the Customer Receipt frame
public class ReceiptMain {

    //JFrame and receipt components
    private final JFrame receiptFrame;
    private final JPanel pnlReceipt;
    private final JLabel lblID;
    private final JLabel lblCustomerName;
    private final JLabel lblRiderName;
    private final JLabel lblDate;
    private final JLabel lblTime;
    private final JTextArea txtItems;
    private final JLabel lblSubtotal;
    private final JLabel lblDeliveryFee;
    private final JLabel lblTotal;
    private final JLabel lblReceiptStatus;
    private final JButton btnPrintReceipt;
    private final JButton btnClose;

    //receives the components from CustomerReceipt
    public ReceiptMain(
            JFrame receiptFrame,
            JPanel pnlReceipt,
            JLabel lblID,
            JLabel lblCustomerName,
            JLabel lblRiderName,
            JLabel lblDate,
            JLabel lblTime,
            JTextArea txtItems,
            JLabel lblSubtotal,
            JLabel lblDeliveryFee,
            JLabel lblTotal,
            JLabel lblReceiptStatus,
            JButton btnPrintReceipt,
            JButton btnClose) {

        this.receiptFrame = receiptFrame;
        this.pnlReceipt = pnlReceipt;
        this.lblID = lblID;
        this.lblCustomerName = lblCustomerName;
        this.lblRiderName = lblRiderName;
        this.lblDate = lblDate;
        this.lblTime = lblTime;
        this.txtItems = txtItems;
        this.lblSubtotal = lblSubtotal;
        this.lblDeliveryFee = lblDeliveryFee;
        this.lblTotal = lblTotal;
        this.lblReceiptStatus = lblReceiptStatus;
        this.btnPrintReceipt = btnPrintReceipt;
        this.btnClose = btnClose;

        //connect the receipt buttons
        connectButtons();
    }

    //connects the buttons to their functions
    private void connectButtons() {
        btnPrintReceipt.addActionListener(e -> printReceipt());
        btnClose.addActionListener(e -> receiptFrame.dispose());
    }

    //displays the selected order information on the receipt
    public void displayReceipt(
            String orderId,
            String customerName,
            String riderName,
            String dateTime,
            String itemsText,
            double subtotal,
            double deliveryFee,
            double totalAmount,
            String status) {

        //display the order information
        lblID.setText(orderId);
        lblCustomerName.setText(customerName);
        lblRiderName.setText(riderName);

        //separate the date and time
        String[] dateParts = dateTime.split(" ", 2);

        if (dateParts.length == 2) {
            try {
                //convert the date into day-month-year format
                LocalDate date = LocalDate.parse(
                        dateParts[0],
                        DateTimeFormatter.ofPattern("yyyy-MM-dd")
                );

                lblDate.setText(
                        date.format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))
                );

                //display the time in 24-hour format
                lblTime.setText(dateParts[1]);

            } catch (DateTimeParseException e) {
                lblDate.setText(dateParts[0]);
                lblTime.setText(dateParts[1]);
            }
        } else {
            lblDate.setText(dateTime);
            lblTime.setText("");
        }

        //prepare the ordered products
        StringBuilder itemList = new StringBuilder();

        //sparate each product record using a semicolon
        String[] itemRecords = itemsText.split(";", -1);

        for (String itemRecord : itemRecords) {
            //product format: ProductID~ProductName~Price~Quantity.
            String[] itemData = itemRecord.split("~", -1);

            if (itemData.length == 4) {
                try {
                    String productName = itemData[1].trim();
                    double price = Double.parseDouble(itemData[2].trim());
                    int quantity = Integer.parseInt(itemData[3].trim());
                    double itemSubtotal = price * quantity;

                    //add the product name, quantity, and subtotal
                    itemList.append(productName)
                            .append(" x")
                            .append(quantity)
                            .append("    ")
                            .append(String.format("₱%.2f", itemSubtotal))
                            .append("\n");

                } catch (NumberFormatException e) {
                    //skip an item with invalid price or quantity
                    System.out.println("Skipped an invalid receipt item.");
                }
            }
        }

        txtItems.setText(itemList.toString());     //display all ordered products
        txtItems.setCaretPosition(0);     //return the text area to its first line

        //display the order amounts
        lblSubtotal.setText(String.format("₱%.2f", subtotal));
        lblDeliveryFee.setText(String.format("₱%.2f", deliveryFee));
        lblTotal.setText(String.format("₱%.2f", totalAmount));

        //display the current delivery status
        lblReceiptStatus.setText(status);
    }

    //FOR PRINT RECEIPT
    //opens the printer dialog and prints the receipt panel
    private void printReceipt() {
        PrinterJob job = PrinterJob.getPrinterJob();     //create a printer job
        job.setJobName("Customer Receipt");

        //set the receipt panel as the printable content
        job.setPrintable(new Printable() {
            @Override
            public int print(Graphics graphics,
                    PageFormat pageFormat, int pageIndex) {

                //print only one page
                if (pageIndex > 0) {
                    return Printable.NO_SUCH_PAGE;
                }

                Graphics2D graphics2D = (Graphics2D) graphics;

                //set the printable position
                graphics2D.translate(pageFormat.getImageableX(), pageFormat.getImageableY());

                //calculate the scale to fit the receipt on the page
                double scale = Math.min(pageFormat.getImageableWidth() / pnlReceipt.getWidth(), pageFormat.getImageableHeight() / pnlReceipt.getHeight());
                graphics2D.scale(scale, scale);

                //print the receipt pane
                pnlReceipt.printAll(graphics2D);
                return Printable.PAGE_EXISTS;
            }
        });

        //how the printer selection dialog
        if (job.printDialog()) {
            //hide the buttons while printing
            btnPrintReceipt.setVisible(false);
            btnClose.setVisible(false);

            try {
                //start printing
                job.print();

            } catch (PrinterException e) {
                JOptionPane.showMessageDialog(receiptFrame, "Unable to print the receipt.\n" + e.getMessage());

            } finally {
                //show the buttons again after printing
                btnPrintReceipt.setVisible(true);
                btnClose.setVisible(true);
            }
        }
    }
    
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(new Runnable() {
            @Override
            public void run() {
                CustomerReceipt receipt = new CustomerReceipt();
                receipt.setLocationRelativeTo(null);
                receipt.setVisible(true);
            }
        });
    }
}