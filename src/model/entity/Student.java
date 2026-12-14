package model.entity;

/** student account */
public class Student extends Person {

    private String facultyId;

    public Student(int id, String name, String email, String password, String facultyId) {
        super(id, name, email, password, Role.STUDENT);
        this.facultyId = facultyId;
    }

    public String getFacultyId() {
        return facultyId;
    }

    public void setFacultyId(String facultyId) {
        this.facultyId = facultyId;
    }
}
