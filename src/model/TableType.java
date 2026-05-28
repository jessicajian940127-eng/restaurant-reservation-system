package model;

public class TableType {
    private int tableTypeId;
    private String tableTypeName;
    private int capacity;

    public TableType() {
    }

    public TableType(int tableTypeId, String tableTypeName, int capacity) {
        this.tableTypeId = tableTypeId;
        this.tableTypeName = tableTypeName;
        this.capacity = capacity;
    }

    public int getTableTypeId() {
        return tableTypeId;
    }

    public void setTableTypeId(int tableTypeId) {
        this.tableTypeId = tableTypeId;
    }

    public String getTableTypeName() {
        return tableTypeName;
    }

    public void setTableTypeName(String tableTypeName) {
        this.tableTypeName = tableTypeName;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }
}
