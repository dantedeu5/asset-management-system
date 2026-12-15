import javax.swing.SwingUtilities;

public class App {
    public static void main(String[] args) {
        Theme.apply();

        DataStore store = new DataStore();
        store.load();

        SwingUtilities.invokeLater(() -> new Dashboard(store).setVisible(true));
    }
}
