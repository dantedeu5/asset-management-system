public class MaintenanceRecord {
    private String assetCode;
    private String description;
    private double cost;
    private String dateStarted;
    private String dateFinished;

    public MaintenanceRecord(String assetCode, String description, double cost, String dateStarted) {
        this.assetCode = assetCode;
        this.description = description;
        this.cost = cost;
        this.dateStarted = dateStarted;
        this.dateFinished = "";
    }

    public String getAssetCode()    { return assetCode; }
    public String getDescription()  { return description; }
    public double getCost()         { return cost; }
    public String getDateStarted()  { return dateStarted; }
    public String getDateFinished() { return dateFinished; }

    public boolean isFinished() {
        return !dateFinished.isEmpty();
    }

    public void markFinished(String date) {
        this.dateFinished = date;
    }
}
