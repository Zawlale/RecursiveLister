import javax.swing.SwingUtilities;

public class RecursiveLister {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            RecursiveListerFrame frame = new RecursiveListerFrame();
            frame.setVisible(true);
        });
    }
}