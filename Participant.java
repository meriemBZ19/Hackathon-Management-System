package hackathon.model;

/**
 * A student taking part in the hackathon. Participants never log in to the
 * system (the team leader registers everybody), so this is deliberately not
 * a User subclass. This matches the class diagram from the assignment.
 */
public class Participant {

    private Name name;
    private String studentId;

    public Participant(Name name, String studentId) {
        this.name = name;
        this.studentId = studentId == null ? "" : studentId.trim();
    }

    public Name getName() { return name; }
    public String getStudentId() { return studentId; }

    public void setName(Name name) { this.name = name; }
    public void setStudentId(String studentId) { this.studentId = studentId == null ? "" : studentId.trim(); }

    @Override
    public String toString() {
        return name.getFullName() + " (" + studentId + ")";
    }
}
