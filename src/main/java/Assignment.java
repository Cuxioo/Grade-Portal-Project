
public class Assignment 
{
    private int id;
    private String name;
    private double pointsEarned;
    private double pointsPossible;
    private double grade;

    public Assignment(String name, double pointsEarned, double pointsPossible)
    {
        this.grade = getGrade(pointsEarned, pointsPossible);
        this.name = name;
        this.pointsEarned = pointsEarned;
        this.pointsPossible = pointsPossible;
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
        if(!Double.isFinite(points) || !Double.isFinite(total) || points < 0 || total <= 0)
        {
            throw new IllegalArgumentException("Your grade isnt valid.");
        }
        double score = (points / total) * 100;
        if(!Double.isFinite(score))
        {
            throw new IllegalArgumentException("Your grade isnt valid.");
        }
        return score;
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
