package hackathon.view;

import hackathon.model.Team;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.ChangeListener;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Locale;

/**
 * View: look up one team, change its four scores with spinners, and watch the
 * overall score update straight away.
 */
public class ScorePanel extends JPanel {

    private final JTextField idField = new JTextField(6);
    private final JButton loadButton = new JButton("Load team");
    private final JLabel teamInfoLabel = new JLabel("No team loaded");
    private final JSpinner[] spinners = new JSpinner[Team.CRITERIA.length];
    private final JLabel overallLabel = new JLabel("Overall score: -");
    private final JButton saveButton = new JButton("Save scores");
    private final JLabel messageLabel = new JLabel(" ");

    public ScorePanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        top.add(new JLabel("Team ID:"));
        top.add(idField);
        top.add(loadButton);

        JPanel centre = new JPanel(new GridLayout(0, 2, 10, 10));
        for (int i = 0; i < spinners.length; i++) {
            spinners[i] = new JSpinner(new SpinnerNumberModel(0, Team.MIN_SCORE, Team.MAX_SCORE, 1));
            centre.add(new JLabel(Team.CRITERIA[i] + " (0-5):"));
            centre.add(spinners[i]);
        }
        overallLabel.setFont(overallLabel.getFont().deriveFont(Font.BOLD, 18f));
        centre.add(overallLabel);
        centre.add(saveButton);

        JPanel north = new JPanel(new BorderLayout());
        north.add(top, BorderLayout.NORTH);
        north.add(teamInfoLabel, BorderLayout.SOUTH);

        add(north, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);
        setEditingEnabled(false);
    }

    public String getEnteredId() { return idField.getText().trim(); }

    public void setTeamInfo(String text) { teamInfoLabel.setText(text); }

    public void setSpinnerValues(int[] scores) {
        for (int i = 0; i < spinners.length; i++) {
            spinners[i].setValue(scores[i]);
        }
    }

    public int[] getSpinnerValues() {
        int[] values = new int[spinners.length];
        for (int i = 0; i < spinners.length; i++) {
            values[i] = (Integer) spinners[i].getValue();
        }
        return values;
    }

    public void setOverall(double overall) {
        overallLabel.setText(String.format(Locale.US, "Overall score: %.2f", overall));
    }

    public void clearOverall() { overallLabel.setText("Overall score: -"); }

    public void setEditingEnabled(boolean enabled) {
        for (JSpinner s : spinners) {
            s.setEnabled(enabled);
        }
        saveButton.setEnabled(enabled);
    }

    public void setMessage(String text) { messageLabel.setText(text); }

    public void addScoreChangeListener(ChangeListener listener) {
        for (JSpinner s : spinners) {
            s.addChangeListener(listener);
        }
    }

    public JButton getLoadButton() { return loadButton; }
    public JButton getSaveButton() { return saveButton; }
    public JTextField getIdField() { return idField; }
}
