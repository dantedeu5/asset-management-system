import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;

public class FileManager {
    private static final String FOLDER = "data";
    private static final String ASSET_FILE = FOLDER + "/assets.txt";
    private static final String ASSIGNMENT_FILE = FOLDER + "/assignments.txt";
    private static final String MAINTENANCE_FILE = FOLDER + "/maintenance.txt";

    public boolean hasSavedData() {
        return new File(ASSET_FILE).exists();
    }

    public void saveAll(ArrayList<Asset> assets, ArrayList<Assignment> assignments,
                        ArrayList<MaintenanceRecord> records) throws IOException {
        new File(FOLDER).mkdirs();

        ArrayList<String> lines = new ArrayList<>();
        for (Asset a : assets) {
            lines.add(a.getAssetCode() + "|" + a.getName() + "|" + a.getSerialNumber() + "|"
                    + a.getCategory() + "|" + a.getCondition() + "|" + a.getLocation() + "|"
                    + a.getStatus());
        }
        writeLines(ASSET_FILE, lines);

        lines = new ArrayList<>();
        for (Assignment as : assignments) {
            lines.add(as.getAssetCode() + "|" + as.getAssignedTo() + "|"
                    + as.getDateAssigned() + "|" + as.getDateReturned());
        }
        writeLines(ASSIGNMENT_FILE, lines);

        lines = new ArrayList<>();
        for (MaintenanceRecord r : records) {
            lines.add(r.getAssetCode() + "|" + r.getDescription() + "|" + r.getCost() + "|"
                    + r.getDateStarted() + "|" + r.getDateFinished());
        }
        writeLines(MAINTENANCE_FILE, lines);
    }

    private void writeLines(String fileName, ArrayList<String> lines) throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
            for (String line : lines) {
                out.println(line);
            }
        }
    }

    public ArrayList<Asset> loadAssets() throws IOException {
        ArrayList<Asset> list = new ArrayList<>();
        for (String[] p : readLines(ASSET_FILE)) {
            list.add(new Asset(p[0], p[1], p[2], p[3], p[4], p[5], p[6]));
        }
        return list;
    }

    public ArrayList<Assignment> loadAssignments() throws IOException {
        ArrayList<Assignment> list = new ArrayList<>();
        for (String[] p : readLines(ASSIGNMENT_FILE)) {
            Assignment as = new Assignment(p[0], p[1], p[2]);
            if (!p[3].isEmpty()) {
                as.markReturned(p[3]);
            }
            list.add(as);
        }
        return list;
    }

    public ArrayList<MaintenanceRecord> loadMaintenance() throws IOException {
        ArrayList<MaintenanceRecord> list = new ArrayList<>();
        for (String[] p : readLines(MAINTENANCE_FILE)) {
            MaintenanceRecord r = new MaintenanceRecord(p[0], p[1], Double.parseDouble(p[2]), p[3]);
            if (!p[4].isEmpty()) {
                r.markFinished(p[4]);
            }
            list.add(r);
        }
        return list;
    }

    private ArrayList<String[]> readLines(String fileName) throws IOException {
        ArrayList<String[]> rows = new ArrayList<>();
        if (!new File(fileName).exists()) {
            return rows;
        }
        try (BufferedReader in = new BufferedReader(new FileReader(fileName))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (!line.trim().isEmpty()) {
                    rows.add(line.split("\\|", -1));
                }
            }
        }
        return rows;
    }
}
