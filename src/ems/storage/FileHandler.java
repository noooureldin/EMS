package ems.storage;
import ems.model.*;
import java.io.*;
import java.util.*;

public class FileHandler{
    private String employeesFile;
    private String departmentsFile;

    public FileHandler(String employeesFile, String departmentsFile){
        this.employeesFile = employeesFile;
        this.departmentsFile = departmentsFile;
    }

    public void saveDepartments(List <Department> departments){
        try{   
            FileWriter fw = new FileWriter(departmentsFile);
            BufferedWriter bw = new BufferedWriter(fw);
            try(PrintWriter pw = new PrintWriter(bw)){ //this allocates resources and pw closes when the try ends
                pw.printf("ID,Name\n");
                for(int i=0;i<departments.size();i++){
                    pw.printf(departments.get(i).toCsvLine());
                    pw.printf("\n");
                }
                if(pw.checkError())throw new IOException("Failed to write departments");
            }
        }
        catch(IOException e){
            throw new DataStorageException("Failed to save departments", e);
        }
    }

    public List<Department> loadDepartments() throws DataStorageException{
        try{
            ensureFileExists(departmentsFile);
            
            FileReader fr = new FileReader(departmentsFile);
            List<Department> departments = new ArrayList<>();

            try(BufferedReader br = new BufferedReader(fr)){
                br.readLine(); //header
                while(true){
                    String line = br.readLine();
                    if(line==null)break;

                    departments.add(parseDepartment(line));

                }
                return departments;
            }
        }
        catch(IOException e){
            throw new DataStorageException("Failed to open file", e);
        }
        catch(NumberFormatException e){
            throw new DataStorageException("Error in one of the values", e);
        }

    }

    public void saveEmployees(List <Employee> employees) {
        try{
            FileWriter fw = new FileWriter(employeesFile);
            BufferedWriter bw = new BufferedWriter(fw);
            
            try(PrintWriter pw = new PrintWriter(bw)){ //this allocates resources and pw closes when the try ends
                //TODO : change department id to department name (looks nicer)
                pw.printf("Type,ID,Name,Age,Department ID,Position,Basic Salary,Bonus,Hourly Rate,Hours Worked\n");
                for(int i=0;i<employees.size();i++){
                Employee e = employees.get(i);
                pw.printf(e.toCsvLine());
                if(e instanceof FullTimeEmployee){
                    FullTimeEmployee fte = (FullTimeEmployee)e;
                    pw.printf(",%f,%f",fte.getBasicSalary(),fte.getBonus());
                    pw.printf(",-,-");
                }
                else if(e instanceof PartTimeEmployee){
                    PartTimeEmployee pte = (PartTimeEmployee)e;
                    pw.printf(",-,-");
                    pw.printf(",%f,%f",pte.getHourlyRate(),pte.getHoursWorked());
                }
                pw.printf("\n");
                }
                if(pw.checkError())throw new IOException("Failed to write in file");
            }
        }
        catch(IOException e){
            throw new DataStorageException("Failed to open file", e);
        }
    }

    public List<Employee> loadEmployees(List<Department> departments){
        try{
            ensureFileExists(employeesFile);
            
            FileReader fr = new FileReader(employeesFile);
            List<Employee> employees = new ArrayList<>();
            
            try(BufferedReader br = new BufferedReader(fr)){
                br.readLine(); //header
                while(true){
                    String line = br.readLine();
                    if(line==null)break;
                    
                    Employee e = parseEmployee(line, departments);
                    
                    employees.add(e);
                }
                return employees;
            }
        }
        catch(IOException e){
            throw new DataStorageException("Failed to load employees", e);
        }
        catch(NumberFormatException e){
            throw new DataStorageException("Error in one of the values", e);
        }

    }

    private Employee parseEmployee(String line, List<Department> departments){
        String[] splitLine = line.split(",");
        String typeLabel = splitLine[0]; //return # FULL_TIME or PART_TIME
        int id = Integer.parseInt(splitLine[1]);
        String name = splitLine[2];
        int age = Integer.parseInt(splitLine[3]);

        int departmentId = Integer.parseInt(splitLine[4]);

        String position = splitLine[5];

        int departmentIdx = getDepartmentIndex(departmentId, departments);
        if(departmentIdx == -1){
            throw new DataStorageException("Department of one of the employees doesn't exist", null);
        }
        Department department = departments.get(departmentIdx);

        EmployeeType employeeType = EmployeeType.fromLabel(typeLabel);
        
        if(employeeType == EmployeeType.FULL_TIME){
            double basicSalary = Double.parseDouble(splitLine[6]);
            double bonusSalary = Double.parseDouble(splitLine[7]);
            Employee e = new FullTimeEmployee(id, name, age, department, position, basicSalary, bonusSalary);
            return e;
        }

        else if(employeeType == EmployeeType.PART_TIME){
            double hourlyRate = Double.parseDouble(splitLine[8]);
            double hoursWorked = Double.parseDouble(splitLine[9]);
            Employee e = new PartTimeEmployee(id, name, age, department, position, hourlyRate, hoursWorked);        
            return e;
        }

        else{
            throw new DataStorageException("Not a valid employee type",null);
        }

    }

    private Department parseDepartment(String line){
        String[] splitLine = line.split(",");
        int id = Integer.parseInt(splitLine[0]);
        String name = splitLine[1];
        return new Department(id,name);
    }

    private int getDepartmentIndex(int id, List<Department> departments){
        //get the department that it's id = id
        //then return the array idx of that 
        for(int i=0; i<departments.size();i++){
            if(id==departments.get(i).getId())return i; 

        }
        return -1;
    }

    private void ensureFileExists(String path) {
        try{

            File file = new File(path);
            if(!file.exists())file.createNewFile();
        }
        catch(IOException e){
            throw new DataStorageException("Failed to check if file exists", e);
        }
        return;
    }

}


//TODO : adjust the part time employee salary
//TODO : adjust the search/update employee feature
//TODO :  validate the name and position of an employee

