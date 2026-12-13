public class Asset {
    private String assetCode;
    private String name;
    private String serialNumber;
    private String category;
    private String condition;
    private String location;
    private String status;

    public Asset(String assetCode, String name, String serialNumber, String category,
                 String condition, String location, String status) {
        this.assetCode = assetCode;
        this.name = name;
        this.serialNumber = serialNumber;
        this.category = category;
        this.condition = condition;
        this.location = location;
        this.status = status;
    }

    public String getAssetCode()    { return assetCode; }
    public String getName()         { return name; }
    public String getSerialNumber() { return serialNumber; }
    public String getCategory()     { return category; }
    public String getCondition()    { return condition; }
    public String getLocation()     { return location; }
    public String getStatus()       { return status; }

    public void setName(String name)                 { this.name = name; }
    public void setSerialNumber(String serialNumber) { this.serialNumber = serialNumber; }
    public void setCategory(String category)         { this.category = category; }
    public void setCondition(String condition)       { this.condition = condition; }
    public void setLocation(String location)         { this.location = location; }
    public void setStatus(String status)             { this.status = status; }
}
