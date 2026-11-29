package ems.model;

/** TODO P1: basic department model. */
public class Department {
    private final int id;
    private String name;
    public Department(int id, String name) { this.id = id; this.name = name; }
    public int getId() { return id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String toCsvLine() { return id + "," + name; }
    @Override public String toString() { return name; }
}
