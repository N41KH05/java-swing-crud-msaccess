package crud;

public class Employee {
    private int    employeeId;
    private String name;
    private String job;
    private int    departmentId;

    public Employee() {}

    public Employee(int employeeId, String name, String job, int departmentId) {
        this.employeeId   = employeeId;
        this.name         = name;
        this.job          = job;
        this.departmentId = departmentId;
    }

    public Employee(String name, String job, int departmentId) {
        this.name         = name;
        this.job          = job;
        this.departmentId = departmentId;
    }

    public int    getEmployeeId()   { return employeeId; }
    public String getName()         { return name; }
    public String getJob()          { return job; }
    public int    getDepartmentId() { return departmentId; }

    public void setEmployeeId(int id)     { this.employeeId   = id; }
    public void setName(String name)      { this.name         = name; }
    public void setJob(String job)        { this.job          = job; }
    public void setDepartmentId(int dId)  { this.departmentId = dId; }
}