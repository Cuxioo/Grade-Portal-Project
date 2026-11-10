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

    public String getName()
    {
        return name;
    }

    public void setname(String newName)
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
        if(total == 0 || points < 0 || total < 0)
        {
            throw new IllegalArgumentException("Your grade isnt valid.");
        }
        double score = (points / total) * 100;
        return score;
    }

    public int getID()
    {
        return id;
    }

}
