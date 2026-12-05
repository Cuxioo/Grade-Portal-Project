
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
        validateName(name);
        setWeight(weight);
        this.name = name;
        this.assignments = new ArrayList<>();
    }

    public void addAssignment(Assignment a)
    {
        validateAssignment(a);
        assignments.add(a);
    }

    public void deleteAssignment(int assignmentNum)
    {
        Assignment assignment = getAssignmentByID(assignmentNum);
        assignments.remove(assignment);
    }

    public void validateName(String name)
    {
        if(name == null || name.isBlank())
        {
            throw new IllegalArgumentException("Invalid name.");
        }
    }

    public void validateWeight(double weight)
    {
        if(!Double.isFinite(weight) || weight < 0 || weight > 100)
        {
            throw new IllegalArgumentException("Weight can only be range from 0 - 100");
        }
    }

    public void validateAssignment(Assignment assignment)
    {
        if(assignment == null)
        {
            throw new IllegalArgumentException("This assignment is empty");
        }

        if(assignments.contains(assignment))
        {
            throw new IllegalArgumentException("This category already contains this assignment");
        }
    }

    public Assignment getAssignmentByID(int id)
    {
        for(int i = 0; i < assignments.size(); i++)
        {
            if(assignments.get(i).getID() == id)
            {
                return assignments.get(i);
            }
        }
        throw new IllegalArgumentException("Invalid ID");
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

    public double hypotheticalAverage(double pointsEarned, double pointsPossible)
    {
        Assignment temp = new Assignment("test", pointsEarned, pointsPossible);
        double result = 0;
        for(Assignment assignment : assignments)
        {
            result += assignment.getGrade();
        }
        result += temp.getGrade();
        result /= assignments.size() + 1;
        if(!Double.isFinite(result))
        {
            throw new IllegalArgumentException("Invalid assignment");
        }
        return result;
    }

    public double hypotheticalAverage(int assignmentID, double pointsEarned, double pointsPossible)
    {
        getAssignmentByID(assignmentID);
        Assignment temp = new Assignment("Temp", pointsEarned, pointsPossible);
        double result = 0;
        for(Assignment assignment : assignments)
        {
            if(assignment.getID() == assignmentID) 
            {
                result += temp.getGrade();
            }
            else
            {
                result += assignment.getGrade();
            }
        }
        result /= assignments.size();
        if(!Double.isFinite(result))
        {
            throw new IllegalArgumentException("Invalid assignment");
        }
        return result;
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
        validateName(newName);
        this.name = newName;
    }

    public String getName()
    {
        return name;
    }

    public List<Assignment> getAssignments()
    {
        return List.copyOf(assignments);
    }

    public void setWeight(double newWeight)
    {
        validateWeight(newWeight);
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
