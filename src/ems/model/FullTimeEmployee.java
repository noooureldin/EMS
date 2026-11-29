package ems.model;

/** TODO P1: full-time employee model. */
public class FullTimeEmployee extends Employee {
    private double basicSalary;
    private double bonus;
    public FullTimeEmployee(int id, String fullName, int age, Department department, String position,
                            double basicSalary, double bonus) {
        super(id, fullName, age, department, position, EmployeeType.FULL_TIME);
        this.basicSalary = basicSalary; this.bonus = bonus;
    }
    @Override public double calculateSalary() { return basicSalary + bonus; }
    public String toCsvLineFullTime() { return getType().name() + "," + getId() + "," + getFullName() + "," + getAge() + "," + getDepartment().getId() + "," + getPosition() + "," + basicSalary + "," + bonus; }
    public double getBasicSalary() { return basicSalary; }
    public void setBasicSalary(double basicSalary) { this.basicSalary = basicSalary; }
    public double getBonus() { return bonus; }
    public void setBonus(double bonus) { this.bonus = bonus; }
}
