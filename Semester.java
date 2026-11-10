import java.util.ArrayList;
import java.util.List;

public class Semester 
{
    private int id;
    private String name;
    private List<Course> courses;
    private int count = 0;

    public Semester(String name)
    {
        this.name = name;
        this.courses = new ArrayList<>();
    }

    public void addCourse(String courseName, int credits)
    {
        courses.add(new Course(courseName, credits));
    }

    public void setID(int id)
    {
        this.id = id;
    }
}
