import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

public class AssignScreen extends BaseScreen {
    private final JComboBox<String> cmbAsset = new JComboBox<>();
    private final JTextField txtAssignedTo = new JTextField(16);

    private final DefaultTableModel model = makeTableModel(
            "Asset Code", "Asset Name", "Assigned To", "Date Assigned", "Date Returned");

    public AssignScreen(Dashboard dashboard, DataStore store) {
        super("Assign / Return Assets", dashboard, store);

        JButton btnAssign = new JButton("Assign");
        JButton btnReturn = new JButton("Return");

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setBorder(BorderFactory.createTitledBorder("Assign or Return"));
        top.add(new JLabel("Asset:"));
        top.add(cmbAsset);
        top.add(new JLabel("   Employee / Unit:"));
        top.add(txtAssignedTo);
        top.add(btnAssign);
        top.add(btnReturn);

        JTable table = new JTable(model);
        table.setAutoCreateRowSorter(true);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Assignment History"));

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        content.add(top, BorderLayout.NORTH);
        content.add(scroll, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        btnAssign.addActionListener(e -> assignAsset());
        btnReturn.addActionListener(e -> returnAsset());

        refresh();
    }

    private void assignAsset() {
        String code = getSelectedCode(cmbAsset);
        if (code == null) {
            showWarning("There are no assets to assign. Add an asset first.");
            return;
        }
        try {
            String assignedTo = txtAssignedTo.getText().trim();
            store.assignAsset(code, assignedTo);
            showSuccess("Asset " + code + " was assigned to " + assignedTo + ".");
            txtAssignedTo.setText("");
            refresh();
        } catch (AssetException ex) {
            showError(ex.getMessage());
        }
    }

    private void returnAsset() {
        String code = getSelectedCode(cmbAsset);
        if (code == null) {
            showWarning("Select an asset first.");
            return;
        }
        try {
            store.returnAsset(code);
            showSuccess("Asset " + code + " was returned and is now Available.");
            refresh();
        } catch (AssetException ex) {
            showError(ex.getMessage());
        }
    }

    private void refresh() {
        fillAssetCombo(cmbAsset);

        model.setRowCount(0);
        for (Assignment as : store.getAssignments()) {
            String returned = as.isReturned() ? as.getDateReturned() : "(not yet returned)";
            model.addRow(new Object[] { as.getAssetCode(), assetName(as.getAssetCode()),
                    as.getAssignedTo(), as.getDateAssigned(), returned });
        }
    }
}
