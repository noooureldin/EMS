package ems.model;

/** TODO P1: part-time employee model. */
public class PartTimeEmployee extends Employee {
    private double hourlyRate;
    private double hoursWorked;
    public PartTimeEmployee(int id, String fullName, int age, Department department, String position,
                            double hourlyRate, double hoursWorked) {
        super(id, fullName, age, department, position, EmployeeType.PART_TIME);
        this.hourlyRate = hourlyRate; this.hoursWorked = hoursWorked;
    }
    @Override public double calculateSalary() { return hourlyRate * hoursWorked; }
    public String toCsvLinePartTime() { return getType().name() + "," + getId() + "," + getFullName() + "," + getAge() + "," + getDepartment().getId() + "," + getPosition() + "," + hourlyRate + "," + hoursWorked; }
    public double getHourlyRate() { return hourlyRate; }
    public void setHourlyRate(double hourlyRate) { this.hourlyRate = hourlyRate; }
    public double getHoursWorked() { return hoursWorked; }
    public void setHoursWorked(double hoursWorked) { this.hoursWorked = hoursWorked; }
}
