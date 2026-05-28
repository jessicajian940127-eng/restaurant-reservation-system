package model;

public class RestaurantTable {
    private int tableId;
    private int tableTypeId;
    private String status;

    public RestaurantTable() {
    }

    public RestaurantTable(int tableId, int tableTypeId, String status) {
        this.tableId = tableId;
        this.tableTypeId = tableTypeId;
        this.status = status;
    }

    public int getTableId() {
        return tableId;
    }

    public void setTableId(int tableId) {
        this.tableId = tableId;
    }

    public int getTableTypeId() {
        return tableTypeId;
    }

    public void setTableTypeId(int tableTypeId) {
        this.tableTypeId = tableTypeId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
