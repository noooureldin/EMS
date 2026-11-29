package ems.model;

/** TODO P1: shared abstract employee model. */
public abstract class Employee {
    private int id;
    private String fullName;
    private int age;
    private Department department;
    private String position;
    private final EmployeeType type;

    protected Employee(int id, String fullName, int age, Department department, String position, EmployeeType type) {
        this.id = id; this.fullName = fullName; this.age = age; this.department = department;
        this.position = position; this.type = type;
    }
    public abstract double calculateSalary();
    public  String toCsvLine(){
            return getType().getLabel() + "," + getId() + "," + getFullName() + "," + getAge() + "," + getDepartment().getId() + "," + getPosition();
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department department) { this.department = department; }
    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }
    public EmployeeType getType() { return type; }
    @Override public String toString() { return id + " - " + fullName; }
}
