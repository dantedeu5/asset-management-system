import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.table.DefaultTableModel;

public class BaseScreen extends JFrame {
    protected final Dashboard dashboard;
    protected final DataStore store;

    public BaseScreen(String title, Dashboard dashboard, DataStore store) {
        this.dashboard = dashboard;
        this.store = store;

        setTitle(title + " - Equipment and Asset Management System");
        setSize(980, 660);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        addWindowListener(new WindowAdapter() {
            public void windowClosed(WindowEvent e) {
                dashboard.showAgain();
            }
        });

        add(Theme.makeHeader(title), BorderLayout.NORTH);

        JButton btnBack = new JButton("Back to Dashboard");
        btnBack.addActionListener(e -> dispose());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.add(btnBack);
        add(bottom, BorderLayout.SOUTH);
    }

    protected void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Warning", JOptionPane.WARNING_MESSAGE);
    }

    protected void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    protected boolean confirm(String message) {
        return JOptionPane.showConfirmDialog(this, message, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    protected DefaultTableModel makeTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    protected void fillAssetCombo(JComboBox<String> combo) {
        String previous = getSelectedCode(combo);
        combo.removeAllItems();
        for (Asset a : store.getAssets()) {
            if (!a.getStatus().equals("Disposed")) {
                combo.addItem(a.getAssetCode() + " - " + a.getName() + " [" + a.getStatus() + "]");
            }
        }
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).startsWith(previous + " - ")) {
                combo.setSelectedIndex(i);
            }
        }
    }

    protected String getSelectedCode(JComboBox<String> combo) {
        String item = (String) combo.getSelectedItem();
        if (item == null) {
            return null;
        }
        return item.split(" - ")[0];
    }

    protected String assetName(String code) {
        Asset a = store.findAsset(code);
        return (a == null) ? "(deleted)" : a.getName();
    }
}
