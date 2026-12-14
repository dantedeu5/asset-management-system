import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

public class Dashboard extends JFrame {
    private final DataStore store;
    private final JLabel lblSummary = new JLabel("", SwingConstants.CENTER);

    public Dashboard(DataStore store) {
        this.store = store;

        setTitle("Equipment and Asset Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(480, 480);
        setLocationRelativeTo(null);

        JLabel lblTitle = Theme.makeHeader("Equipment and Asset Management");
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);

        JButton btnAssets = new JButton("Manage Assets");
        JButton btnAssign = new JButton("Assign / Return Assets");
        JButton btnMaintenance = new JButton("Maintenance");
        JButton btnReports = new JButton("Reports");
        JButton btnExit = new JButton("Exit");

        btnAssets.addActionListener(e -> open(new AssetScreen(this, store)));
        btnAssign.addActionListener(e -> open(new AssignScreen(this, store)));
        btnMaintenance.addActionListener(e -> open(new MaintenanceScreen(this, store)));
        btnReports.addActionListener(e -> open(new ReportScreen(this, store)));
        btnExit.addActionListener(e -> System.exit(0));

        JPanel buttons = new JPanel(new GridLayout(5, 1, 10, 10));
        buttons.add(btnAssets);
        buttons.add(btnAssign);
        buttons.add(btnMaintenance);
        buttons.add(btnReports);
        buttons.add(btnExit);

        lblSummary.setBorder(BorderFactory.createTitledBorder("Summary"));

        JPanel content = new JPanel(new BorderLayout(10, 15));
        content.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        content.add(lblSummary, BorderLayout.CENTER);
        content.add(buttons, BorderLayout.SOUTH);
        add(lblTitle, BorderLayout.NORTH);
        add(content, BorderLayout.CENTER);

        refreshSummary();
    }

    private void open(JFrame screen) {
        screen.setVisible(true);
        setVisible(false);
    }

    public void showAgain() {
        refreshSummary();
        setVisible(true);
    }

    private void refreshSummary() {
        lblSummary.setText("<html><center>"
                + "Total Assets: " + store.getAssets().size() + "<br>"
                + "Available: " + store.countByStatus("Available")
                + " &nbsp; | &nbsp; In Use: " + store.countByStatus("In Use") + "<br>"
                + "Under Repair: " + store.countByStatus("Under Repair")
                + " &nbsp; | &nbsp; Disposed: " + store.countByStatus("Disposed")
                + "</center></html>");
    }
}
