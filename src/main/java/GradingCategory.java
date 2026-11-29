
import java.util.ArrayList;
import java.util.List;

public class GradingCategory
{
    private int id;
    private String name;
    private double weight;
    private List<Assignment> assignments;

    public GradingCategory(String name, double weight)
    {
        setWeight(weight);
        this.name = name;
        this.assignments = new ArrayList<>();
    }

    public void addAssignment(Assignment a)
    {
        assignments.add(a);
    }

    public void deleteAssignment(int assignmentNum)
    {
        for(int i = 0; i < assignments.size(); i++)
        {
            if(assignments.get(i).getID() == assignmentNum)
            {
                assignments.remove(i);
                break;
            }
        }
    }

    public double calculateAverage()
    {
        if(assignments.size() == 0)
        {
            throw new IllegalArgumentException("Cant Calculate Average, add assignments!");
        }
        double numerator = 0;
        for (int i = 0; i < assignments.size(); i++)
        {
            numerator += assignments.get(i).getGrade();
        }
        double average = (numerator / assignments.size());
        if(!Double.isFinite(average))
        {
            throw new IllegalStateException("Cannot calculate a finite category average.");
        }
        return average;
    }

    public boolean hasAssignments()
    {
        if(assignments.size() == 0)
        {
            return false;
        }
        return true;
    }

    public void setName(String newName)
    {
        this.name = newName;
    }

    public String getName()
    {
        return name;
    }

    public void setWeight(double newWeight)
    {
        if(!Double.isFinite(newWeight) || newWeight < 0 || newWeight > 100)
        {
            throw new IllegalArgumentException("Weight can only be range from 0 - 100");
        }
        this.weight = newWeight;
    }

    public double getWeight()
    {
        return weight;
    }
    
    public int getID()
    {
        return id;
    }

    public void setID(int id)
    {
        this.id = id;
    }
}
