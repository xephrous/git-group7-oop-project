//CHRISTIAN AMBROCIO PART

/*
!!! CHANGE THIS INTO UR PROJECT PACKAGE BEFORE MAKING UR PARTS!!!
*/
package main;
/*
!!! CHANGE THIS INTO UR PROJECT PACKAGE BEFORE MAKING UR PARTS!!!
*/

public class RiderGettersSetters {

    private String riderId;   //for the RID-000 ID
    private String riderName;
    private String contactNum;
    private int maxOrders;
    private String status;

    public RiderGettersSetters(String riderId, String name, String contactNum, int maxOrders, String status) {
        this.riderId = riderId;
        this.riderName = name;
        this.contactNum = contactNum;
        this.maxOrders = maxOrders;
        this.status = status;
    }

    public String getRiderId() {
        return riderId;
    }

    public void setRiderId(String riderId) {
        this.riderId = riderId;
    }

    public String getRiderName() {
        return riderName;
    }

    public void setRiderName(String riderName) {
        this.riderName = riderName;
    }

    public String getContactNum() {
        return contactNum;
    }

    public void setContactNum(String contactNum) {
        this.contactNum = contactNum;
    }

    public int getMaxOrders() {
        return maxOrders;
    }

    public void setMaxOrders(int maxOrders) {
        this.maxOrders = maxOrders;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}