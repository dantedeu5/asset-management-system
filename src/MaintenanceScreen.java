import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class MaintenanceScreen extends BaseScreen {
    private final JComboBox<String> cmbAsset = new JComboBox<>();
    private final JTextField txtDescription = new JTextField(25);
    private final JTextField txtCost = new JTextField(8);

    private final DefaultTableModel model = makeTableModel(
            "Asset Code", "Asset Name", "Problem", "Est. Cost (PHP)", "Date Started", "Date Finished");

    public MaintenanceScreen(Dashboard dashboard, DataStore store) {
        super("Maintenance", dashboard, store);

        JButton btnSend = new JButton("Send to Maintenance");
        JButton btnFinish = new JButton("Mark as Repaired");

        JPanel row1 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row1.add(new JLabel("Asset:"));
        row1.add(cmbAsset);

        JPanel row2 = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row2.add(new JLabel("Problem:"));
        row2.add(txtDescription);
        row2.add(new JLabel("   Estimated Cost:"));
        row2.add(txtCost);
        row2.add(btnSend);
        row2.add(btnFinish);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.setBorder(BorderFactory.createTitledBorder("Maintenance"));
        top.add(row1);
        top.add(row2);

        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Maintenance Records"));

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        content.add(top, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        btnSend.addActionListener(e -> sendToMaintenance());
        btnFinish.addActionListener(e -> finishMaintenance());

        refresh();
    }

    private void sendToMaintenance() {
        String code = getSelectedCode(cmbAsset);
        if (code == null) {
            showWarning("There are no assets. Add an asset first.");
            return;
        }

        double cost;
        try {
            cost = Double.parseDouble(txtCost.getText().trim());
        } catch (NumberFormatException ex) {
            showError("Estimated cost must be a number, for example 1500 or 250.50.");
            return;
        }

        try {
            store.sendToMaintenance(code, txtDescription.getText().trim(), cost);
            showSuccess("Asset " + code + " is now Under Repair.");
            txtDescription.setText("");
            txtCost.setText("");
            refresh();
        } catch (AssetException ex) {
            showError(ex.getMessage());
        }
    }

    private void finishMaintenance() {
        String code = getSelectedCode(cmbAsset);
        if (code == null) {
            showWarning("Select an asset first.");
            return;
        }
        try {
            store.finishMaintenance(code);
            showSuccess("Asset " + code + " was repaired and is now Available.");
            refresh();
        } catch (AssetException ex) {
            showError(ex.getMessage());
        }
    }

    private void refresh() {
        fillAssetCombo(cmbAsset);

        model.setRowCount(0);
        for (MaintenanceRecord r : store.getMaintenanceRecords()) {
            String finished = r.isFinished() ? r.getDateFinished() : "(ongoing)";
            model.addRow(new Object[] { r.getAssetCode(), assetName(r.getAssetCode()),
                    r.getDescription(), String.format("%,.2f", r.getCost()),
                    r.getDateStarted(), finished });
        }
    }
}
