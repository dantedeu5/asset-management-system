import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class AssetScreen extends BaseScreen {
    private final JTextField txtCode = new JTextField();
    private final JTextField txtName = new JTextField();
    private final JTextField txtSerial = new JTextField();
    private final JComboBox<String> cmbCategory = new JComboBox<>(new String[] {
            "Laptop", "Desktop", "Printer", "Projector", "Network Device", "Furniture", "Other" });
    private final JComboBox<String> cmbCondition = new JComboBox<>(new String[] {
            "New", "Good", "Fair", "Poor" });
    private final JTextField txtLocation = new JTextField();

    private final JTextField txtSearch = new JTextField(12);
    private final JComboBox<String> cmbStatusFilter = new JComboBox<>(new String[] {
            "All", "Available", "In Use", "Under Repair" });
    private final JCheckBox chkShowDisposed = new JCheckBox("Show disposed");

    private final DefaultTableModel model = makeTableModel(
            "Asset Code", "Name", "Serial No.", "Category", "Condition", "Location", "Status");
    private final JTable table = new JTable(model);

    public AssetScreen(Dashboard dashboard, DataStore store) {
        super("Manage Assets", dashboard, store);

        JPanel form = new JPanel(new GridLayout(0, 1, 2, 2));
        addField(form, "Asset Code (e.g. AST-001):", txtCode);
        addField(form, "Name:", txtName);
        addField(form, "Serial Number:", txtSerial);
        addField(form, "Category:", cmbCategory);
        addField(form, "Condition:", cmbCondition);
        addField(form, "Location:", txtLocation);

        JButton btnAdd = new JButton("Add");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnDispose = new JButton("Dispose");
        JButton btnClear = new JButton("Clear");

        JPanel buttons = new JPanel(new GridLayout(0, 2, 6, 6));
        buttons.add(btnAdd);
        buttons.add(btnUpdate);
        buttons.add(btnDelete);
        buttons.add(btnDispose);
        buttons.add(btnClear);

        JPanel leftContent = new JPanel(new BorderLayout(0, 12));
        leftContent.add(form, BorderLayout.NORTH);
        leftContent.add(buttons, BorderLayout.CENTER);

        JPanel left = new JPanel(new BorderLayout());
        left.setBorder(BorderFactory.createTitledBorder("Asset Details"));
        left.setPreferredSize(new Dimension(250, 0));
        left.add(leftContent, BorderLayout.NORTH);

        JButton btnSearch = new JButton("Search");
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchBar.add(new JLabel("Search:"));
        searchBar.add(txtSearch);
        searchBar.add(btnSearch);
        searchBar.add(new JLabel("   Status:"));
        searchBar.add(cmbStatusFilter);
        searchBar.add(chkShowDisposed);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        JPanel right = new JPanel(new BorderLayout());
        right.add(searchBar, BorderLayout.NORTH);
        right.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(10, 10));
        content.setBorder(BorderFactory.createEmptyBorder(10, 10, 0, 10));
        content.add(left, BorderLayout.WEST);
        content.add(right, BorderLayout.CENTER);
        add(content, BorderLayout.CENTER);

        btnAdd.addActionListener(e -> addAsset());
        btnUpdate.addActionListener(e -> updateAsset());
        btnDelete.addActionListener(e -> deleteAsset());
        btnDispose.addActionListener(e -> disposeAsset());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> refreshTable());
        txtSearch.addActionListener(e -> refreshTable());
        cmbStatusFilter.addActionListener(e -> refreshTable());
        chkShowDisposed.addActionListener(e -> refreshTable());
        table.getSelectionModel().addListSelectionListener(e -> fillFormFromTable());

        refreshTable();
    }

    private void addField(JPanel panel, String label, JComponent field) {
        panel.add(new JLabel(label));
        panel.add(field);
    }

    private void addAsset() {
        try {
            Asset asset = new Asset(
                    txtCode.getText().trim(),
                    txtName.getText().trim(),
                    txtSerial.getText().trim(),
                    (String) cmbCategory.getSelectedItem(),
                    (String) cmbCondition.getSelectedItem(),
                    txtLocation.getText().trim(),
                    "Available");
            store.addAsset(asset);
            showSuccess("Asset " + asset.getAssetCode() + " was added.");
            clearForm();
            refreshTable();
        } catch (AssetException ex) {
            showError(ex.getMessage());
        }
    }

    private void updateAsset() {
        String code = getSelectedTableCode();
        if (code == null) {
            showWarning("Select an asset in the table first.");
            return;
        }
        try {
            store.updateAsset(code,
                    txtName.getText().trim(),
                    txtSerial.getText().trim(),
                    (String) cmbCategory.getSelectedItem(),
                    (String) cmbCondition.getSelectedItem(),
                    txtLocation.getText().trim());
            showSuccess("Asset " + code + " was updated.");
            clearForm();
            refreshTable();
        } catch (AssetException ex) {
            showError(ex.getMessage());
        }
    }

    private void deleteAsset() {
        String code = getSelectedTableCode();
        if (code == null) {
            showWarning("Select an asset in the table first.");
            return;
        }
        if (!confirm("Delete asset " + code + "? This cannot be undone.")) {
            return;
        }
        try {
            store.deleteAsset(code);
            showSuccess("Asset " + code + " was deleted.");
            clearForm();
            refreshTable();
        } catch (AssetException ex) {
            showError(ex.getMessage());
        }
    }

    private void disposeAsset() {
        String code = getSelectedTableCode();
        if (code == null) {
            showWarning("Select an asset in the table first.");
            return;
        }
        if (!confirm("Mark asset " + code + " as Disposed? It can no longer be assigned.")) {
            return;
        }
        try {
            store.disposeAsset(code);
            showSuccess("Asset " + code + " was marked as Disposed.");
            clearForm();
            refreshTable();
        } catch (AssetException ex) {
            showError(ex.getMessage());
        }
    }

    private void refreshTable() {
        String statusFilter = (String) cmbStatusFilter.getSelectedItem();
        model.setRowCount(0);
        for (Asset a : store.searchAssets(txtSearch.getText().trim())) {
            if (a.getStatus().equals("Disposed") && !chkShowDisposed.isSelected()) {
                continue;
            }
            if (!statusFilter.equals("All") && !a.getStatus().equals(statusFilter)
                    && !a.getStatus().equals("Disposed")) {
                continue;
            }
            model.addRow(new Object[] { a.getAssetCode(), a.getName(), a.getSerialNumber(),
                    a.getCategory(), a.getCondition(), a.getLocation(), a.getStatus() });
        }
    }

    private String getSelectedTableCode() {
        int row = table.getSelectedRow();
        if (row == -1) {
            return null;
        }
        return (String) model.getValueAt(table.convertRowIndexToModel(row), 0);
    }

    private void fillFormFromTable() {
        String code = getSelectedTableCode();
        if (code == null) {
            return;
        }
        Asset a = store.findAsset(code);
        if (a == null) {
            return;
        }
        txtCode.setText(a.getAssetCode());
        txtCode.setEditable(false);
        txtName.setText(a.getName());
        txtSerial.setText(a.getSerialNumber());
        cmbCategory.setSelectedItem(a.getCategory());
        cmbCondition.setSelectedItem(a.getCondition());
        txtLocation.setText(a.getLocation());
    }

    private void clearForm() {
        txtCode.setText("");
        txtCode.setEditable(true);
        txtName.setText("");
        txtSerial.setText("");
        cmbCategory.setSelectedIndex(0);
        cmbCondition.setSelectedIndex(0);
        txtLocation.setText("");
        table.clearSelection();
    }
}
