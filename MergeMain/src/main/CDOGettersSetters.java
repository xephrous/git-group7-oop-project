//CHRISTIAN AMBROCIO PART

/*
!!! CHANGE THIS INTO UR PROJECT PACKAGE BEFORE MAKING UR PARTS!!!
*/
package main;
/*
!!! CHANGE THIS INTO UR PROJECT PACKAGE BEFORE MAKING UR PARTS!!!
*/

import java.util.ArrayList;

//stores the complete delivery order information
public class CDOGettersSetters {

    private String orderId;
    private String customerName;
    private String contactNumber;
    private String deliveryAddress;
    private String riderId;
    private String orderDateTime;
    private double subtotal;
    private double deliveryFee;
    private double totalAmount;
    private ArrayList<OrderItem> items;

    public CDOGettersSetters(String orderId, String customerName,
            String contactNumber, String deliveryAddress, String riderId,
            String orderDateTime, double subtotal, double deliveryFee,
            double totalAmount, ArrayList<OrderItem> items) {

        this.orderId = orderId;
        this.customerName = customerName;
        this.contactNumber = contactNumber;
        this.deliveryAddress = deliveryAddress;
        this.riderId = riderId;
        this.orderDateTime = orderDateTime;
        this.subtotal = subtotal;
        this.deliveryFee = deliveryFee;
        this.totalAmount = totalAmount;
        this.items = new ArrayList<OrderItem>(items);
    }

    public String getOrderId() {
        return orderId;
    }

    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public String getDeliveryAddress() {
        return deliveryAddress;
    }

    public void setDeliveryAddress(String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    //rider IDs use String because their format is RID-001, RID-002, etc...
    public String getRiderId() {
        return riderId;
    }

    public void setRiderId(String riderId) {
        this.riderId = riderId;
    }

    public String getOrderDateTime() {
        return orderDateTime;
    }

    public void setOrderDateTime(String orderDateTime) {
        this.orderDateTime = orderDateTime;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getDeliveryFee() {
        return deliveryFee;
    }

    public void setDeliveryFee(double deliveryFee) {
        this.deliveryFee = deliveryFee;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public ArrayList<OrderItem> getItems() {
        return new ArrayList<OrderItem>(items);
    }

    public void setItems(ArrayList<OrderItem> items) {
        this.items = new ArrayList<OrderItem>(items);
    }

    //stores one product inside the delivery order
    public static class OrderItem {

        private String productId;
        private String productName;
        private double unitPrice;
        private int quantity;
        private double itemSubtotal;

        public OrderItem(String productId, String productName,
                double unitPrice, int quantity) {

            this.productId = productId;
            this.productName = productName;
            this.unitPrice = unitPrice;
            this.quantity = quantity;
            this.itemSubtotal = unitPrice * quantity;
        }

        public String getProductId() {
            return productId;
        }

        public void setProductId(String productId) {
            this.productId = productId;
        }

        public String getProductName() {
            return productName;
        }

        public void setProductName(String productName) {
            this.productName = productName;
        }

        public double getUnitPrice() {
            return unitPrice;
        }

        public void setUnitPrice(double unitPrice) {
            this.unitPrice = unitPrice;
            this.itemSubtotal = unitPrice * quantity;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
            this.itemSubtotal = unitPrice * quantity;
        }

        public double getItemSubtotal() {
            return itemSubtotal;
        }
    }
}