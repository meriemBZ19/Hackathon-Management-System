package hackathon.model;

/**
 * A person's name, kept as its own class instead of three loose Strings.
 * The brief for the design stage asked for this: first name, middle name and
 * surname should not sit inside the competitor class.
 */
public class Name {

    private String firstName;
    private String middleName;   // can be empty, many people have no middle name
    private String surname;

    public Name(String firstName, String middleName, String surname) {
        this.firstName = clean(firstName);
        this.middleName = clean(middleName);
        this.surname = clean(surname);
    }

    /**
     * Builds a Name from a full name typed as one string, e.g. "Aisha binti Rahman".
     * First word = first name, last word = surname, anything in between = middle name.
     * A single word is treated as a first name only.
     */
    public static Name parse(String fullName) {
        String[] parts = clean(fullName).split("\\s+");
        if (parts.length == 1) {
            return new Name(parts[0], "", "");
        }
        StringBuilder middle = new StringBuilder();
        for (int i = 1; i < parts.length - 1; i++) {
            if (middle.length() > 0) {
                middle.append(' ');
            }
            middle.append(parts[i]);
        }
        return new Name(parts[0], middle.toString(), parts[parts.length - 1]);
    }

    /** Stops null from sneaking in and trims stray spaces. */
    private static String clean(String text) {
        return text == null ? "" : text.trim();
    }

    public String getFullName() {
        StringBuilder sb = new StringBuilder(firstName);
        if (!middleName.isEmpty()) {
            sb.append(' ').append(middleName);
        }
        if (!surname.isEmpty()) {
            sb.append(' ').append(surname);
        }
        return sb.toString();
    }

    public String getInitials() {
        StringBuilder sb = new StringBuilder();
        for (String part : getFullName().split("\\s+")) {
            if (!part.isEmpty()) {
                sb.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        return sb.toString();
    }

    public String getFirstName() { return firstName; }
    public String getMiddleName() { return middleName; }
    public String getSurname() { return surname; }

    public void setFirstName(String firstName) { this.firstName = clean(firstName); }
    public void setMiddleName(String middleName) { this.middleName = clean(middleName); }
    public void setSurname(String surname) { this.surname = clean(surname); }

    @Override
    public String toString() {
        return getFullName();
    }
}
