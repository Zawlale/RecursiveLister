import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.concurrent.ExecutionException;

public class RecursiveListerFrame extends JFrame {
    private static final Color BLUSH = new Color(250, 233, 238);
    private static final Color IVORY = new Color(255, 252, 249);
    private static final Color PLUM = new Color(65, 39, 53);
    private static final Color ROSE_BORDER = new Color(187, 146, 161);
    private static final Color ROSE_BUTTON = new Color(236, 198, 213);

    private final JButton startButton = new JButton("Start");
    private final JTextArea fileList = new JTextArea(17, 58);

    public RecursiveListerFrame() {
        super("Recursive File Lister");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel titleLabel = new JLabel("Recursive File Lister", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Times New Roman", Font.BOLD, 30));
        titleLabel.setForeground(PLUM);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(2, 0, 6, 0));

        fileList.setEditable(false);
        fileList.setFont(new Font("Times New Roman", Font.PLAIN, 16));
        fileList.setForeground(PLUM);
        fileList.setBackground(IVORY);
        fileList.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        fileList.setText("Click Start to choose a folder.");

        JScrollPane scrollPane = new JScrollPane(fileList);
        scrollPane.setBorder(BorderFactory.createLineBorder(ROSE_BORDER));

        JButton quitButton = new JButton("Quit");
        styleButton(startButton, ROSE_BUTTON);
        styleButton(quitButton, IVORY);

        startButton.addActionListener(event -> chooseDirectory());
        quitButton.addActionListener(event -> System.exit(0));
        getRootPane().setDefaultButton(startButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(startButton);
        buttonPanel.add(quitButton);

        JPanel mainPanel = new JPanel(new BorderLayout(0, 14));
        mainPanel.setBackground(BLUSH);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
        pack();
        setLocationRelativeTo(null);
    }

    private void styleButton(JButton button, Color background) {
        button.setFont(new Font("Times New Roman", Font.BOLD, 16));
        button.setForeground(PLUM);
        button.setBackground(background);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ROSE_BORDER),
                BorderFactory.createEmptyBorder(7, 20, 7, 20)
        ));
    }

    private void chooseDirectory() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a folder");
        chooser.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFolder = chooser.getSelectedFile();
        startButton.setEnabled(false);
        fileList.setText("Listing files in " + selectedFolder.getAbsolutePath() + "...");

        SwingWorker<String, Void> worker = new SwingWorker<String, Void>() {
            @Override
            protected String doInBackground() {
                StringBuilder results = new StringBuilder();
                listFiles(selectedFolder, results);

                if (results.length() == 0) {
                    return "No files found.";
                }

                return results.toString();
            }

            @Override
            protected void done() {
                try {
                    fileList.setText(get());
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    fileList.setText("The file listing was interrupted.");
                } catch (ExecutionException exception) {
                    fileList.setText("Could not finish listing files.");
                }

                fileList.setCaretPosition(0);
            }
        };

        worker.execute();
    }

    private void listFiles(File entry, StringBuilder results) {
        // Base case: display the full path and stop this call.
        // Treat links as entries so a link to a parent folder cannot cause a loop.
        if (Files.isSymbolicLink(entry.toPath()) || !entry.isDirectory()) {
            results.append(entry.getAbsolutePath()).append('\n');
            return;
        }

        File[] children = entry.listFiles();

        if (children == null) {
            results.append("Could not read folder: ")
                    .append(entry.getAbsolutePath())
                    .append('\n');
            return;
        }

        Arrays.sort(children);

        // Recursive case: visit each entry inside the current folder.
        for (File child : children) {
            listFiles(child, results);
        }
    }
}