import java.util.ArrayList;
import java.util.List;

public class Course
{
    private int id;
    private String name;
    private int credits;
    private List<GradingCategory> gradingCategory;

    public Course(String name, int credits)
    {
        this.name = name;
        this.credits = credits;
        this.gradingCategory = new ArrayList<>();
    }

    public void setID(int id)
    {
        this.id = id;
    }
}
