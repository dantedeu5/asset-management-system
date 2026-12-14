import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;

public class DataStore {
    private ArrayList<Asset> assets = new ArrayList<>();
    private ArrayList<Assignment> assignments = new ArrayList<>();
    private ArrayList<MaintenanceRecord> maintenanceRecords = new ArrayList<>();

    private FileManager fileManager = new FileManager();

    public ArrayList<Asset> getAssets()                         { return assets; }
    public ArrayList<Assignment> getAssignments()               { return assignments; }
    public ArrayList<MaintenanceRecord> getMaintenanceRecords() { return maintenanceRecords; }

    public Asset findAsset(String code) {
        for (Asset a : assets) {
            if (a.getAssetCode().equalsIgnoreCase(code)) {
                return a;
            }
        }
        return null;
    }

    public ArrayList<Asset> searchAssets(String keyword) {
        String k = keyword.toLowerCase();
        ArrayList<Asset> result = new ArrayList<>();
        for (Asset a : assets) {
            if (a.getAssetCode().toLowerCase().contains(k)
                    || a.getName().toLowerCase().contains(k)
                    || a.getSerialNumber().toLowerCase().contains(k)
                    || a.getCategory().toLowerCase().contains(k)
                    || a.getLocation().toLowerCase().contains(k)) {
                result.add(a);
            }
        }
        return result;
    }

    public int countByStatus(String status) {
        int count = 0;
        for (Asset a : assets) {
            if (a.getStatus().equals(status)) {
                count++;
            }
        }
        return count;
    }

    public String getCurrentHolder(String code) {
        Assignment as = findOpenAssignment(code);
        return (as == null) ? "" : as.getAssignedTo();
    }

    public void addAsset(Asset a) throws AssetException {
        checkNotEmpty(a.getAssetCode(), "Asset Code");
        checkNotEmpty(a.getName(), "Name");
        checkNotEmpty(a.getSerialNumber(), "Serial Number");
        checkNotEmpty(a.getLocation(), "Location");
        if (!a.getAssetCode().matches("[A-Za-z0-9-]+")) {
            throw new AssetException("Asset Code may only contain letters, numbers and dashes (example: AST-009).");
        }
        if (findAsset(a.getAssetCode()) != null) {
            throw new AssetException("Asset code " + a.getAssetCode() + " already exists.");
        }
        for (Asset other : assets) {
            if (other.getSerialNumber().equalsIgnoreCase(a.getSerialNumber())) {
                throw new AssetException("Serial number " + a.getSerialNumber()
                        + " is already used by asset " + other.getAssetCode() + ".");
            }
        }
        assets.add(a);
        save();
    }

    public void updateAsset(String code, String name, String serial, String category,
                            String condition, String location) throws AssetException {
        Asset a = getExistingAsset(code);
        if (a.getStatus().equals("Disposed")) {
            throw new AssetException("Asset " + code + " is disposed and can no longer be edited.");
        }
        checkNotEmpty(name, "Name");
        checkNotEmpty(serial, "Serial Number");
        checkNotEmpty(location, "Location");
        for (Asset other : assets) {
            if (other != a && other.getSerialNumber().equalsIgnoreCase(serial)) {
                throw new AssetException("Serial number " + serial
                        + " is already used by asset " + other.getAssetCode() + ".");
            }
        }
        a.setName(clean(name));
        a.setSerialNumber(clean(serial));
        a.setCategory(category);
        a.setCondition(condition);
        a.setLocation(clean(location));
        save();
    }

    public void deleteAsset(String code) throws AssetException {
        Asset a = getExistingAsset(code);
        if (a.getStatus().equals("In Use") || a.getStatus().equals("Under Repair")) {
            throw new AssetException("Asset " + code + " is " + a.getStatus()
                    + " and cannot be deleted.");
        }
        if (hasHistory(code)) {
            throw new AssetException("Asset " + code + " has assignment or maintenance history. "
                    + "Deleting it would break those records. Use Dispose instead.");
        }
        assets.remove(a);
        save();
    }

    public void disposeAsset(String code) throws AssetException {
        Asset a = getExistingAsset(code);
        if (a.getStatus().equals("Disposed")) {
            throw new AssetException("Asset " + code + " is already disposed.");
        }
        if (a.getStatus().equals("In Use")) {
            throw new AssetException("Asset " + code + " is still In Use. Return it first.");
        }
        if (a.getStatus().equals("Under Repair")) {
            throw new AssetException("Asset " + code + " is Under Repair. Finish the repair first.");
        }
        a.setStatus("Disposed");
        save();
    }

    public void assignAsset(String code, String assignedTo) throws AssetException {
        checkNotEmpty(assignedTo, "Employee / Unit");
        Asset a = getExistingAsset(code);
        if (!a.getStatus().equals("Available")) {
            throw new AssetException("Asset " + code + " cannot be assigned because it is "
                    + a.getStatus() + ".");
        }
        assignments.add(new Assignment(a.getAssetCode(), clean(assignedTo), today()));
        a.setStatus("In Use");
        save();
    }

    public void returnAsset(String code) throws AssetException {
        Asset a = getExistingAsset(code);
        Assignment as = findOpenAssignment(a.getAssetCode());
        if (as == null) {
            throw new AssetException("Asset " + code + " is not currently assigned to anyone.");
        }
        as.markReturned(today());
        a.setStatus("Available");
        save();
    }

    public void sendToMaintenance(String code, String description, double cost) throws AssetException {
        checkNotEmpty(description, "Problem");
        if (cost < 0) {
            throw new AssetException("Estimated cost cannot be negative.");
        }
        Asset a = getExistingAsset(code);
        if (!a.getStatus().equals("Available")) {
            throw new AssetException("Only Available assets can be sent to maintenance. Asset "
                    + code + " is " + a.getStatus() + ".");
        }
        maintenanceRecords.add(new MaintenanceRecord(a.getAssetCode(), clean(description), cost, today()));
        a.setStatus("Under Repair");
        save();
    }

    public void finishMaintenance(String code) throws AssetException {
        Asset a = getExistingAsset(code);
        for (MaintenanceRecord r : maintenanceRecords) {
            if (r.getAssetCode().equals(a.getAssetCode()) && !r.isFinished()) {
                r.markFinished(today());
                a.setStatus("Available");
                save();
                return;
            }
        }
        throw new AssetException("Asset " + code + " is not under repair.");
    }

    public double getOngoingRepairCost() {
        double total = 0;
        for (MaintenanceRecord r : maintenanceRecords) {
            if (!r.isFinished()) {
                total += r.getCost();
            }
        }
        return total;
    }

    public void load() {
        try {
            if (fileManager.hasSavedData()) {
                assets = fileManager.loadAssets();
                assignments = fileManager.loadAssignments();
                maintenanceRecords = fileManager.loadMaintenance();
            } else {
                loadSampleData();
                save();
            }
        } catch (IOException | RuntimeException e) {
            System.out.println("Could not read saved data (" + e.getMessage() + "). Using sample data.");
            assets = new ArrayList<>();
            assignments = new ArrayList<>();
            maintenanceRecords = new ArrayList<>();
            loadSampleData();
        }
    }

    private void save() {
        try {
            fileManager.saveAll(assets, assignments, maintenanceRecords);
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    public void loadSampleData() {
        assets.add(new Asset("AST-001", "Dell Latitude 5440", "DL5440-88213", "Laptop", "Good", "IT Office", "Available"));
        assets.add(new Asset("AST-002", "Lenovo ThinkPad E14", "LTE14-20931", "Laptop", "New", "IT Office", "Available"));
        assets.add(new Asset("AST-003", "Epson EB-X51 Projector", "EPX51-10042", "Projector", "Fair", "Room 301", "Available"));
        assets.add(new Asset("AST-004", "HP LaserJet M211", "HPM211-55320", "Printer", "Good", "Registrar", "Available"));
        assets.add(new Asset("AST-005", "Acer Veriton Desktop", "ACV-77310", "Desktop", "Good", "Accounting", "Available"));
        assets.add(new Asset("AST-006", "TP-Link Archer Router", "TPA-40118", "Network Device", "Good", "Server Room", "Available"));
        assets.add(new Asset("AST-007", "Office Swivel Chair", "CHR-00912", "Furniture", "Poor", "Storage Room", "Available"));
        assets.add(new Asset("AST-008", "Canon PIXMA G3010", "CPG-31555", "Printer", "Fair", "HR Office", "Available"));

        try {
            assignAsset("AST-001", "Maria Santos (HR)");
            assignAsset("AST-005", "Accounting Department");
            sendToMaintenance("AST-003", "Lamp does not turn on", 1500);
            disposeAsset("AST-007");
        } catch (AssetException e) {
            System.out.println("Sample data problem: " + e.getMessage());
        }
    }

    private Asset getExistingAsset(String code) throws AssetException {
        Asset a = findAsset(code);
        if (a == null) {
            throw new AssetException("Asset " + code + " was not found.");
        }
        return a;
    }

    private Assignment findOpenAssignment(String code) {
        for (Assignment as : assignments) {
            if (as.getAssetCode().equals(code) && !as.isReturned()) {
                return as;
            }
        }
        return null;
    }

    private boolean hasHistory(String code) {
        for (Assignment as : assignments) {
            if (as.getAssetCode().equals(code)) {
                return true;
            }
        }
        for (MaintenanceRecord r : maintenanceRecords) {
            if (r.getAssetCode().equals(code)) {
                return true;
            }
        }
        return false;
    }

    private void checkNotEmpty(String value, String fieldName) throws AssetException {
        if (value == null || value.trim().isEmpty()) {
            throw new AssetException(fieldName + " is required.");
        }
        if (value.contains("|")) {
            throw new AssetException(fieldName + " cannot contain the \"|\" character.");
        }
    }

    private String clean(String value) {
        return value.trim();
    }

    private String today() {
        return LocalDate.now().toString();
    }
}
