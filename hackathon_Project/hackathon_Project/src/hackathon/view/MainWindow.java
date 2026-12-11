package hackathon.view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.FlowLayout;

/**
 * View: the one window that holds the three panels as tabs, plus the Close button.
 * Built by hand (no GUI designer) so every line is mine to explain.
 */
public class MainWindow extends JFrame {

    private final TeamTablePanel tablePanel = new TeamTablePanel();
    private final ScorePanel scorePanel = new ScorePanel();
    private final DetailsPanel detailsPanel = new DetailsPanel();
    private final JButton closeButton = new JButton("Close (save report and exit)");

    public MainWindow() {
        super("Malaysia National-Level Hackathon Management System");
        // The controller handles closing so the report gets written first.
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Teams", tablePanel);
        tabs.addTab("Scores", scorePanel);
        tabs.addTab("Details and edit", detailsPanel);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottom.setBorder(BorderFactory.createEmptyBorder(0, 8, 8, 8));
        bottom.add(closeButton);

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        setSize(1150, 560);
        setLocationRelativeTo(null);
    }

    public TeamTablePanel getTablePanel() { return tablePanel; }
    public ScorePanel getScorePanel() { return scorePanel; }
    public DetailsPanel getDetailsPanel() { return detailsPanel; }
    public JButton getCloseButton() { return closeButton; }

    public void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Problem", JOptionPane.ERROR_MESSAGE);
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(this, message, "Information", JOptionPane.INFORMATION_MESSAGE);
    }

    /** Asks a yes/no question, returns true for yes. */
    public boolean confirm(String question) {
        return JOptionPane.showConfirmDialog(this, question, "Please confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
