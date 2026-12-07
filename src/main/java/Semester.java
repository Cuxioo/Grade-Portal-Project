
import java.util.ArrayList;
import java.util.List;

public class Semester 
{
    private int id;
    private String name;
    private List<Course> courses;

    public Semester(String name)
    {
        validateName(name);
        this.name = name;
        this.courses = new ArrayList<>();
    }

    public void validateName(String name)
    {
        if(name == null || name.isBlank())
        {
            throw new IllegalArgumentException("Invalid name");
        }
    }

    public Course addCourse(String courseName, int credits)
    {
        Course course = new Course(courseName, credits);
        validateCourse(course);
        courses.add(course);
        return course;
    }

    public void addCourse(Course course)
    {
        validateCourse(course);
        courses.add(course);
    }

    public void removeCourse(int courseNum)
    {
        Course course = getCourseByID(courseNum);
        courses.remove(course);
    }

    public void validateCourse(Course course)
    {
        if(course == null)
        {
            throw new IllegalArgumentException("This course is empty");
        }
        
        if(courses.contains(course))
        {
            throw new IllegalArgumentException("This semester already contains this course");
        }
    }

    public Course getCourseByID(int id)
    {
        for(int i = 0; i < courses.size(); i++)
        {
            if(courses.get(i).getID() == id)
            {
                return courses.get(i);
            }
        }
        throw new IllegalArgumentException("Invalid ID");
    }

    public double calculateGPA()
    {
        double numerator = 0;
        double denominator = 0;
        for(int i = 0; i < courses.size(); i++)
        {
            Course course = courses.get(i);
            if(!course.contributesToGPA())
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

    public double getTotalGradedCredits()
    {
        double cred = 0;
        for(Course course : courses)
        {
            if(course.contributesToGPA())
            {
                cred += course.getCredit();
            }
        }
        return cred;
    }

    public void setName(String newName)
    {
        validateName(newName);
        this.name = newName;
    }

    public String getName()
    {
        return name;
    }

    public List<Course> getCourses()
    {
        return List.copyOf(courses);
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
