import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.UIManager;
import javax.swing.plaf.metal.DefaultMetalTheme;
import javax.swing.plaf.metal.MetalLookAndFeel;

public class Theme {
    public static final Color DARK_BLUE  = new Color(30, 58, 138);
    public static final Color BLUE       = new Color(37, 99, 235);
    public static final Color LIGHT_BLUE = new Color(219, 234, 254);
    public static final Color BACKGROUND = new Color(239, 246, 255);
    public static final Color TEXT       = new Color(30, 41, 59);

    private static final Font NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font BOLD   = new Font("Segoe UI", Font.BOLD, 13);

    public static void apply() {
        try {
            MetalLookAndFeel.setCurrentTheme(new DefaultMetalTheme());
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
        }

        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", BACKGROUND);
        UIManager.put("CheckBox.background", BACKGROUND);
        UIManager.put("ScrollPane.background", BACKGROUND);
        UIManager.put("Viewport.background", Color.WHITE);
        UIManager.put("ComboBox.background", Color.WHITE);

        UIManager.put("Button.background", BLUE);
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Button.select", DARK_BLUE);
        UIManager.put("Button.focus", BLUE);
        UIManager.put("Button.font", BOLD);
        UIManager.put("Button.border", BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(DARK_BLUE),
                BorderFactory.createEmptyBorder(4, 12, 4, 12)));

        UIManager.put("TableHeader.background", DARK_BLUE);
        UIManager.put("TableHeader.foreground", Color.WHITE);
        UIManager.put("TableHeader.font", BOLD);
        UIManager.put("Table.selectionBackground", LIGHT_BLUE);
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("Table.gridColor", LIGHT_BLUE);
        UIManager.put("Table.font", NORMAL);

        UIManager.put("ComboBox.selectionBackground", LIGHT_BLUE);
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("ComboBox.font", NORMAL);

        UIManager.put("Label.foreground", TEXT);
        UIManager.put("Label.font", BOLD);
        UIManager.put("TextField.font", NORMAL);
        UIManager.put("TextArea.font", NORMAL);
        UIManager.put("CheckBox.font", NORMAL);
        UIManager.put("CheckBox.foreground", TEXT);
        UIManager.put("TitledBorder.titleColor", DARK_BLUE);
        UIManager.put("TitledBorder.font", BOLD);
        UIManager.put("OptionPane.messageFont", NORMAL);
        UIManager.put("OptionPane.messageForeground", TEXT);
    }

    public static JLabel makeHeader(String title) {
        JLabel header = new JLabel(title);
        header.setOpaque(true);
        header.setBackground(DARK_BLUE);
        header.setForeground(Color.WHITE);
        header.setFont(new Font("Segoe UI", Font.BOLD, 20));
        header.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));
        return header;
    }
}
