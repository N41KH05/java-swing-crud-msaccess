package crud;

public class Department {
    private int    id;
    private String title;
    private String address;

    public Department() {}

    public Department(int id, String title, String address) {
        this.id      = id;
        this.title   = title;
        this.address = address;
    }

    public Department(String title, String address) {
        this.title   = title;
        this.address = address;
    }

    public int    getId()      { return id; }
    public String getTitle()   { return title; }
    public String getAddress() { return address; }

    public void setId(int id)            { this.id      = id; }
    public void setTitle(String title)   { this.title   = title; }
    public void setAddress(String addr)  { this.address = addr; }

    @Override
    public String toString() { return title; }  // shown in JComboBox
}