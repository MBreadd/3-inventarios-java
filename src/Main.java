import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        boolean demostracion = args.length > 0 && args[0].equals("--demo");
        SwingUtilities.invokeLater(() -> new VentanaInventarios(demostracion).setVisible(true));
    }
}
