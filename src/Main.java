import java.util.Arrays;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        boolean demostracion = Arrays.asList(args).contains("--demo");
        if (Arrays.asList(args).contains("--consola")) {
            ConsolaInventarios.ejecutar(demostracion);
            return;
        }
        SwingUtilities.invokeLater(() -> new VentanaInventarios(demostracion).setVisible(true));
    }
}
