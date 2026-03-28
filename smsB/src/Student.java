public class Student {
    private int id;
    private String name;
    private String rollNumber;
    private String email;
    private String course;
    private int semester;
    private String phone;
    
    public Student(int id, String name, String rollNumber, String email, String course, int semester, String phone) {
        this.id = id;
        this.name = name;
        this.rollNumber = rollNumber;
        this.email = email;
        this.course = course;
        this.semester = semester;
        this.phone = phone;
    }
    
    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public String getRollNumber() { return rollNumber; }
    public String getEmail() { return email; }
    public String getCourse() { return course; }
    public int getSemester() { return semester; }
    public String getPhone() { return phone; }
}