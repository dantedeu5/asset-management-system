import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class ReportScreen extends BaseScreen {
    private final JComboBox<String> cmbReport = new JComboBox<>(new String[] {
            "Asset Summary Report", "Assets In Use", "Assets Under Repair", "Full Asset List" });
    private final JTextArea txtReport = new JTextArea();

    public ReportScreen(Dashboard dashboard, DataStore store) {
        super("Reports", dashboard, store);

        JButton btnGenerate = new JButton("Generate");
        JButton btnSave = new JButton("Save to File");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.add(new JLabel("Report:"));
        top.add(cmbReport);
        top.add(btnGenerate);
        top.add(btnSave);

        txtReport.setEditable(false);
        txtReport.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        content.add(top, BorderLayout.NORTH);
        content.add(new JScrollPane(txtReport), BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        btnGenerate.addActionListener(e -> generate());
        cmbReport.addActionListener(e -> generate());
        btnSave.addActionListener(e -> saveToFile());

        generate();
    }

    private void generate() {
        StringBuilder sb = new StringBuilder();
        String title = (String) cmbReport.getSelectedItem();
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

        sb.append("EQUIPMENT AND ASSET MANAGEMENT SYSTEM\n");
        sb.append(title.toUpperCase()).append("\n");
        sb.append("Generated: ").append(now).append("\n");
        sb.append(line()).append("\n\n");

        switch (cmbReport.getSelectedIndex()) {
            case 0: summary(sb); break;
            case 1: inUse(sb); break;
            case 2: underRepair(sb); break;
            default: fullList(sb); break;
        }

        txtReport.setText(sb.toString());
        txtReport.setCaretPosition(0);
    }

    private void summary(StringBuilder sb) {
        sb.append(String.format("%-20s %5d%n", "Total Assets:", store.getAssets().size()));
        for (String status : new String[] { "Available", "In Use", "Under Repair", "Disposed" }) {
            sb.append(String.format("%-20s %5d%n", status + ":", store.countByStatus(status)));
        }
        sb.append("\n");

        int active = 0;
        for (Assignment as : store.getAssignments()) {
            if (!as.isReturned()) {
                active++;
            }
        }
        sb.append(String.format("%-28s %5d%n", "Total assignments recorded:", store.getAssignments().size()));
        sb.append(String.format("%-28s %5d%n", "Currently assigned:", active));
        sb.append(String.format("%-28s %5d%n", "Repairs recorded:", store.getMaintenanceRecords().size()));
        sb.append(String.format("%-28s PHP %,.2f%n", "Ongoing repair cost:", store.getOngoingRepairCost()));
    }

    private void inUse(StringBuilder sb) {
        sb.append(String.format("%-10s %-26s %-26s %-12s%n", "Code", "Name", "Assigned To", "Since"));
        int count = 0;
        for (Assignment as : store.getAssignments()) {
            if (!as.isReturned()) {
                sb.append(String.format("%-10s %-26s %-26s %-12s%n", as.getAssetCode(),
                        cut(assetName(as.getAssetCode()), 26), cut(as.getAssignedTo(), 26), as.getDateAssigned()));
                count++;
            }
        }
        sb.append("\nTotal in use: ").append(count).append("\n");
    }

    private void underRepair(StringBuilder sb) {
        sb.append(String.format("%-10s %-26s %-28s %12s%n", "Code", "Name", "Problem", "Cost (PHP)"));
        int count = 0;
        for (MaintenanceRecord r : store.getMaintenanceRecords()) {
            if (!r.isFinished()) {
                sb.append(String.format("%-10s %-26s %-28s %,12.2f%n", r.getAssetCode(),
                        cut(assetName(r.getAssetCode()), 26), cut(r.getDescription(), 28), r.getCost()));
                count++;
            }
        }
        sb.append("\nTotal under repair: ").append(count).append("\n");
        sb.append(String.format("Total estimated cost: PHP %,.2f%n", store.getOngoingRepairCost()));
    }

    private void fullList(StringBuilder sb) {
        ArrayList<Asset> sorted = new ArrayList<>(store.getAssets());
        sorted.sort(Comparator.comparing(Asset::getCategory).thenComparing(Asset::getAssetCode));

        sb.append(String.format("%-10s %-26s %-15s %-10s %-15s %-12s%n",
                "Code", "Name", "Category", "Condition", "Location", "Status"));
        for (Asset a : sorted) {
            sb.append(String.format("%-10s %-26s %-15s %-10s %-15s %-12s%n", a.getAssetCode(),
                    cut(a.getName(), 26), a.getCategory(), a.getCondition(),
                    cut(a.getLocation(), 15), a.getStatus()));
        }
        sb.append("\nTotal assets: ").append(sorted.size()).append("\n");
    }

    private void saveToFile() {
        String fileName = "report_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
        try (PrintWriter out = new PrintWriter(new FileWriter(fileName))) {
            out.print(txtReport.getText());
            showSuccess("Report saved as " + fileName);
        } catch (IOException ex) {
            showError("Could not save the report: " + ex.getMessage());
        }
    }

    private String line() {
        return "------------------------------------------------------------------------------------------";
    }

    private String cut(String text, int max) {
        return text.length() <= max ? text : text.substring(0, max - 3) + "...";
    }
}
