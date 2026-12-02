
public class Assignment 
{
    private int id;
    private String name;
    private double pointsEarned;
    private double pointsPossible;
    private double grade;

    public Assignment(String name, double pointsEarned, double pointsPossible)
    {
        validateName(name);
        setGrade(pointsEarned, pointsPossible);
        this.name = name;
    }

    public void validateName(String name)
    {
        if(name == null || name.isBlank())
        {
            throw new IllegalArgumentException("Invalid name");
        }
    }

    public void validatePoints(double pointsEarned, double pointsPossible)
    {
        if(!Double.isFinite(pointsEarned) || !Double.isFinite(pointsPossible) || pointsEarned < 0 || pointsPossible <= 0)
        {
            throw new IllegalArgumentException("Your grade isnt valid.");
        }
        double score = (pointsEarned / pointsPossible) * 100;
        if(!Double.isFinite(score))
        {
            throw new IllegalArgumentException("Your grade isnt valid.");
        }
    }

    public void setPointsEarned(double newPoints)
    {
        setGrade(newPoints, pointsPossible);
    }

    public double getPointsEarned()
    {
        return pointsEarned;
    }

    public void setPointsPossible(double newPoints)
    {
        setGrade(pointsEarned, newPoints);
    }

    public double getPointsPossible()
    {
        return pointsPossible;
    }

    public String getName()
    {
        return name;
    }

    public void setName(String newName)
    {
        validateName(newName);
        this.name = newName;
    }

    public void setGrade(double points, double total)
    {
        double newGrade = getGrade(points, total);
        pointsEarned = points;
        pointsPossible = total;
        this.grade = newGrade;
    }

    public double getGrade()
    {
        return grade;
    }

    public double getGrade(double points, double total)
    {
        validatePoints(points, total);
        return (points / total) * 100;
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
