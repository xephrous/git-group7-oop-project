//JOHN RAFIL

/*
!!! CHANGE THIS INTO UR PROJECT PACKAGE BEFORE MAKING UR PARTS!!!
*/
package main;
/*
!!! CHANGE THIS INTO UR PROJECT PACKAGE BEFORE MAKING UR PARTS!!!
*/

public class Product {

    private String productId;
    private String productName;
    private String category;
    private double price;

    public Product(String productId, String productName, String category, double price) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.price = price;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getCategory() {
        return category;
    }

    public double getPrice() {
        return price;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public void setPrice(double price) {
        this.price = price;
    }
}
