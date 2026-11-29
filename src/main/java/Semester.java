
import java.util.ArrayList;
import java.util.List;

public class Semester 
{
    private int id;
    private String name;
    private List<Course> courses;

    public Semester(String name)
    {
        this.name = name;
        this.courses = new ArrayList<>();
    }

    public Course addCourse(String courseName, int credits)
    {
        Course course = new Course(courseName, credits);
        courses.add(course);
        return course;
    }

    public void addCourse(Course course)
    {
        courses.add(course);
    }

    public void removeCourse(int courseNum)
    {
        for(int i = 0; i < courses.size(); i++)
        {
            if(courses.get(i).getID() == courseNum)
            {
                courses.remove(i);
                break;
            }
        }
    }

    public double calculateGPA()
    {
        double numerator = 0;
        double denominator = 0;
        for(int i = 0; i < courses.size(); i++)
        {
            Course course = courses.get(i);
            if(!course.hasGrade())
            {
                continue;
            }
            numerator += course.getGPA() * course.getCredit();
            denominator += course.getCredit();
        }
        if(denominator == 0 || !Double.isFinite(denominator))
        {
            throw new IllegalStateException("Cannot calculate semester GPA without graded courses.");
        }
        double gpa = numerator / denominator;
        if(!Double.isFinite(gpa))
        {
            throw new IllegalStateException("Cannot calculate a finite semester GPA.");
        }
        return gpa;
    }

    public void setName(String newName)
    {
        this.name = newName;
    }

    public String getName()
    {
        return name;
    }

    public void setID(int id)
    {
        this.id = id;
    }

    public int getID()
    {
        return id;
    }
}
