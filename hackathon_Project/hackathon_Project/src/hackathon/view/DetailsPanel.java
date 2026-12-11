package hackathon.view;

import hackathon.model.TeamModel;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;

/**
 * View: look a team up by its number, read its full or short details, edit its
 * details, or remove it.
 */
public class DetailsPanel extends JPanel {

    private final JTextField idField = new JTextField(6);
    private final JButton fullButton = new JButton("Full details");
    private final JButton shortButton = new JButton("Short details");
    private final JButton loadEditButton = new JButton("Load into edit form");
    private final JTextArea outputArea = new JTextArea(6, 50);

    private final JTextField nameField = new JTextField(20);
    private final JComboBox<String> categoryBox = new JComboBox<>(TeamModel.CATEGORIES);
    private final JTextField institutionField = new JTextField(20);
    private final JTextField stateField = new JTextField(20);
    private final JLabel extraLabel = new JLabel("Faculty / programme level:");
    private final JTextField extraField = new JTextField(20);
    private final JButton saveButton = new JButton("Save changes");
    private final JButton removeButton = new JButton("Remove this team");
    private final JLabel messageLabel = new JLabel(" ");

    public DetailsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel lookup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        lookup.add(new JLabel("Team ID:"));
        lookup.add(idField);
        lookup.add(fullButton);
        lookup.add(shortButton);
        lookup.add(loadEditButton);

        outputArea.setEditable(false);
        outputArea.setLineWrap(true);
        outputArea.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.setBorder(BorderFactory.createTitledBorder("Edit team details"));
        form.add(new JLabel("Team name:"));
        form.add(nameField);
        form.add(new JLabel("Category:"));
        form.add(categoryBox);
        form.add(new JLabel("Institution:"));
        form.add(institutionField);
        form.add(new JLabel("State:"));
        form.add(stateField);
        form.add(extraLabel);
        form.add(extraField);
        form.add(saveButton);
        form.add(removeButton);

        JPanel centre = new JPanel(new BorderLayout(8, 8));
        centre.add(new JScrollPane(outputArea), BorderLayout.NORTH);
        centre.add(form, BorderLayout.CENTER);

        add(lookup, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);
        add(messageLabel, BorderLayout.SOUTH);
        setFormEnabled(false);
    }

    public String getEnteredId() { return idField.getText().trim(); }

    public void showOutput(String text) { outputArea.setText(text); }

    public void fillForm(String name, String category, String institution, String state,
                         String extraLabelText, String extra) {
        nameField.setText(name);
        categoryBox.setSelectedItem(category);
        institutionField.setText(institution);
        stateField.setText(state);
        extraLabel.setText(extraLabelText + ":");
        extraField.setText(extra);
    }

    public void clearForm() {
        nameField.setText("");
        institutionField.setText("");
        stateField.setText("");
        extraField.setText("");
    }

    public String getNameInput() { return nameField.getText(); }
    public String getCategoryInput() { return (String) categoryBox.getSelectedItem(); }
    public String getInstitutionInput() { return institutionField.getText(); }
    public String getStateInput() { return stateField.getText(); }
    public String getExtraInput() { return extraField.getText(); }

    public void setFormEnabled(boolean enabled) {
        nameField.setEnabled(enabled);
        categoryBox.setEnabled(enabled);
        institutionField.setEnabled(enabled);
        stateField.setEnabled(enabled);
        extraField.setEnabled(enabled);
        saveButton.setEnabled(enabled);
        removeButton.setEnabled(enabled);
    }

    public void setMessage(String text) { messageLabel.setText(text); }

    public JButton getFullButton() { return fullButton; }
    public JButton getShortButton() { return shortButton; }
    public JButton getLoadEditButton() { return loadEditButton; }
    public JButton getSaveButton() { return saveButton; }
    public JButton getRemoveButton() { return removeButton; }
}
