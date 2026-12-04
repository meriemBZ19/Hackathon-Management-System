package hackathon.view;

import hackathon.model.Team;
import hackathon.model.TeamModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SpinnerNumberModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Locale;

/**
 * View: table of teams with sorting and filtering controls.
 * It only shows what it is given and reports what the user chose;
 * the controller decides what to do with it.
 */
public class TeamTablePanel extends JPanel {

    private static final String[] COLUMNS =
            {"ID", "Team", "Type", "Category", "Institution", "State", "Leader", "Scores", "Overall"};
    public static final String[] SORT_OPTIONS = {"Team ID", "Team name (A-Z)", "Overall score (high to low)",
            "Category", "Institution", "Type"};

    private final DefaultTableModel tableModel = new DefaultTableModel(COLUMNS, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;   // editing happens on the Details tab, not inside the table
        }
    };
    private final JTable table = new JTable(tableModel);
    private final JComboBox<String> sortBox = new JComboBox<>(SORT_OPTIONS);
    private final JComboBox<String> typeBox = new JComboBox<>(new String[]{"All types", "University", "College"});
    private final JComboBox<String> categoryBox = new JComboBox<>();
    private final JSpinner minScoreSpinner = new JSpinner(new SpinnerNumberModel(0.0, 0.0, 5.0, 0.5));
    private final JButton applyButton = new JButton("Apply");
    private final JButton resetButton = new JButton("Reset");
    private final JButton removeButton = new JButton("Remove selected team");
    private final JLabel statusLabel = new JLabel(" ");

    public TeamTablePanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        categoryBox.addItem("All categories");
        for (String c : TeamModel.CATEGORIES) {
            categoryBox.addItem(c);
        }

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        controls.add(new JLabel("Sort by:"));
        controls.add(sortBox);
        controls.add(new JLabel("Type:"));
        controls.add(typeBox);
        controls.add(new JLabel("Category:"));
        controls.add(categoryBox);
        controls.add(new JLabel("Min overall:"));
        controls.add(minScoreSpinner);
        controls.add(applyButton);
        controls.add(resetButton);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(false);   // I sort in the model copy, not in the table

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.add(statusLabel, BorderLayout.CENTER);
        bottom.add(removeButton, BorderLayout.EAST);

        add(controls, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
    }

    /** Replaces the table contents with the given teams, in the given order. */
    public void showTeams(List<Team> teams) {
        tableModel.setRowCount(0);
        for (Team t : teams) {
            tableModel.addRow(new Object[]{
                    t.getTeamId(), t.getTeamName(), t.getTeamType(), t.getCategory(), t.getInstitution(),
                    t.getState(), t.getLeader().getName().getFullName(),
                    java.util.Arrays.toString(t.getScoreArray()),
                    String.format(Locale.US, "%.2f", t.getOverallScore())});
        }
    }

    // ---- what the user picked ----
    public String getSortChoice() { return (String) sortBox.getSelectedItem(); }

    /** null means "no type filter". */
    public String getTypeFilter() {
        return typeBox.getSelectedIndex() == 0 ? null : (String) typeBox.getSelectedItem();
    }

    /** null means "no category filter". */
    public String getCategoryFilter() {
        return categoryBox.getSelectedIndex() == 0 ? null : (String) categoryBox.getSelectedItem();
    }

    public double getMinOverall() { return ((Number) minScoreSpinner.getValue()).doubleValue(); }

    /** ID in the selected row, or -1 if nothing is selected. */
    public int getSelectedTeamId() {
        int row = table.getSelectedRow();
        return row < 0 ? -1 : (Integer) tableModel.getValueAt(row, 0);
    }

    public void resetControls() {
        sortBox.setSelectedIndex(0);
        typeBox.setSelectedIndex(0);
        categoryBox.setSelectedIndex(0);
        minScoreSpinner.setValue(0.0);
    }

    public void setStatus(String text) { statusLabel.setText(text); }

    public JButton getApplyButton() { return applyButton; }
    public JButton getResetButton() { return resetButton; }
    public JButton getRemoveButton() { return removeButton; }
}
