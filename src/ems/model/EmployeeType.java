package ems.model;

public enum EmployeeType {
    FULL_TIME("Full Time"),
    PART_TIME("Part Time"); 
    private final String label;
    EmployeeType(String label){
        this.label = label;
    }
    public String getLabel(){
        return this.label;
    }
    public static EmployeeType fromLabel(String label){
        for(EmployeeType type : EmployeeType.values()){
            if(type.getLabel().equalsIgnoreCase(label)){
                return type;
            }
        }
        throw new IllegalArgumentException("Not a valid label");
    }
}

