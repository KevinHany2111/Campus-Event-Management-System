package model.entity;

/** staff account */
public class StaffMember extends Person {

    private String title;

    public StaffMember(int id, String name, String email, String password, String title) {
        super(id, name, email, password, Role.STAFFMEMBER);
        this.title = title;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
