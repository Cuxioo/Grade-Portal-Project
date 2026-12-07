
import java.util.ArrayList;
import java.util.List;

public class Course
{
    private int id;
    private String name;
    private double credits;
    private List<GradingCategory> gradingCategory;
    private GradingType gradingType;
    private PassFailStatus passFailStatus;

    public Course(String name, double credits)
    {
        validateName(name);
        this.name = name;
        this.gradingCategory = new ArrayList<>();
        setCredit(credits);
        this.gradingType = GradingType.STANDARD;
        this.passFailStatus = PassFailStatus.PENDING;
    }

    public void addGradingCategory(GradingCategory a)
    {
        validateCategory(a);
        validateCategoryWeight(a);
        gradingCategory.add(a);
    }

    public void removeGradingCategory(int categoryNum)
    {
        GradingCategory category = getCategoryByID(categoryNum);
        gradingCategory.remove(category);
    }

    public GradingCategory getCategoryByID(int id)
    {
        for(int i = 0; i < gradingCategory.size(); i++)
        {
            if(gradingCategory.get(i).getID() == id)
            {
                return gradingCategory.get(i);
            }
        }
        throw new IllegalArgumentException("Invalid id");
    }

    public double calculateGrade()
    {
        double numerator = 0;
        double denominator = 0;
        for(int i = 0; i < gradingCategory.size(); i++)
        {
            GradingCategory category = gradingCategory.get(i);
            if(!category.hasAssignments() || category.getWeight() == 0)
            {
                continue;
            }
            numerator += category.calculateAverage() * category.getWeight();
            denominator += category.getWeight();
        }
        if(denominator == 0 || !Double.isFinite(denominator))
        {
            throw new IllegalStateException("Cannot calculate a course grade without graded categories with positive weight.");
        }
        double grade = numerator / denominator;
        if(!Double.isFinite(grade))
        {
            throw new IllegalStateException("Cannot calculate a finite course grade.");
        }
        return grade;
    }

    public double hypotheticalGrade(int categoryID, double pointsEarned, double pointsPossible)
    {
        double result = 0;
        double numerator = 0;
        double denominator = 0;
        getCategoryByID(categoryID);
        
        for(GradingCategory category : gradingCategory)
        {
            if((!category.hasAssignments() && category.getID() != categoryID) || category.getWeight() == 0)
            {
                continue;
            }
            if(category.getID() == categoryID)
            {
                numerator += category.getWeight() * category.hypotheticalAverage(pointsEarned, pointsPossible);
            }
            else
            {
                numerator += category.getWeight() * category.calculateAverage();
            }
            denominator += category.getWeight();
        }
        if(denominator == 0 || !Double.isFinite(denominator))
        {
            throw new IllegalStateException("Cannot calculate a course grade without graded categories with positive weight.");
        }
        result = numerator / denominator;
        if(!Double.isFinite(result))
        {
            throw new IllegalStateException("Cannot calculate a finite course grade.");
        }
        return result;
    }

    public double hypotheticalGrade(int categoryID, int assignmentID, double pointsEarned, double pointsPossible)
    {
        double result = 0;
        double numerator = 0;
        double denominator = 0;

        double avg = getCategoryByID(categoryID).hypotheticalAverage(assignmentID, pointsEarned, pointsPossible);
        for(GradingCategory category : gradingCategory)
        {
            if(!category.hasAssignments() || category.getWeight() == 0)
            {
                continue;
            }
            if(category.getID() == categoryID)
            {
                numerator += category.getWeight() * avg;
            }
            else
            {
                numerator += category.getWeight() * category.calculateAverage();
            }
            denominator += category.getWeight();
        }
        if(denominator == 0 || !Double.isFinite(denominator))
        {
            throw new IllegalStateException("Cannot calculate a course grade without graded categories with positive weight.");
        }
        result = numerator/denominator;
        if(!Double.isFinite(result))
        {
            throw new IllegalStateException("Cannot calculate a finite course grade.");
        }
        return result;
    }

    public boolean hasGrade()
    {
        for(int i = 0; i < gradingCategory.size(); i++)
        {
            GradingCategory category = gradingCategory.get(i);
            if(category.hasAssignments() && category.getWeight() > 0)
            {
                return true;
            }
        }
        return false;
    }

    public double getTotalCategoryWeight()
    {
        double weight = 0;
        for (GradingCategory category : gradingCategory)
        {
            weight += category.getWeight();
        }
        return weight;
    }

    public void validateCategoryWeight(GradingCategory category)
    {
        double weight = getTotalCategoryWeight();
        if(weight + category.getWeight() > 100)
        {
            throw new IllegalArgumentException("Weight is not valid, exceeds 100%");
        }
    }

    public void updateCategoryWeight(GradingCategory category, double newWeight)
    {  
        validateCategoryUpdate(category, newWeight);
        category.setWeight(newWeight);
    }

    public void validateCategory(GradingCategory category)
    {
        if(category == null)
        {
            throw new IllegalArgumentException("This category is empty.");
        }

        if(gradingCategory.contains(category))
        {
            throw new IllegalArgumentException("This course already contains this category.");
        }
    }

    public void validateCategoryUpdate(GradingCategory category, double newWeight)
    {
        if(category == null)
        {
            throw new NullPointerException("This category is empty.");
        }

        if(!gradingCategory.contains(category))
        {
            throw new IllegalArgumentException("This category doesnt exist in the course");
        }

        if(!Double.isFinite(newWeight) || newWeight < 0 || newWeight > 100)
        {
            throw new IllegalArgumentException("The weight is invalid");
        }

        double weightTotal = getTotalCategoryWeight() - category.getWeight() + newWeight;
        if(weightTotal > 100)
        {
            throw new IllegalArgumentException("Weight exceeds 100%");
        }

    }

    public void validateName(String name)
    {
        if(name == null || name.isBlank())
        {
            throw new IllegalArgumentException("Invalid name.");
        }
    }

    public boolean contributesToGPA()
    {
        if(this.gradingType == GradingType.STANDARD)
        {
            return hasGrade();
        }
        else
        {
            return this.passFailStatus == PassFailStatus.FAIL;
        }
    }

    public double getGPA()
    {
        if(gradingType == GradingType.PASS_FAIL)
        {
            if(passFailStatus == PassFailStatus.FAIL)
            {
                return 0.0;
            }
            else
            {
                throw new IllegalStateException("Passed or pending pass/fail courses do not contribute to GPA.");
            }
        }
        double tempAVG = calculateGrade();
        if(!Double.isFinite(tempAVG))
        {
            throw new IllegalStateException("Cannot calculate GPA from a non-finite course average.");
        }
        if(tempAVG >= 95)
        {
            return 4.00;
        }
        else if(tempAVG >= 90)
        {
            return 3.70;
        }
        else if(tempAVG >= 87)
        {
            return 3.30;
        }
        else if(tempAVG >= 83)
        {
            return 3.00;
        }
        else if(tempAVG >= 80)
        {
            return 2.70;
        }
        else if(tempAVG >= 77)
        {
            return 2.30;
        }
        else if(tempAVG >= 73)
        {
            return 2.00;
        }
        else if(tempAVG >= 70)
        {
            return 1.70;
        }
        else if(tempAVG >= 67)
        {
            return 1.30;
        }
        else if(tempAVG >= 63)
        {
            return 1.00;
        }
        else if(tempAVG >= 60)
        {
            return 0.70;
        }
        else
        {
            return 0.00;
        }
    }

    public void setName(String newName)
    {
        validateName(newName);
        name = newName;
    }

    public String getName()
    {
        return name;
    }

    public List<GradingCategory> getGradingCategories()
    {
        return List.copyOf(gradingCategory);
    }

    public void setCredit(double cred)
    {
        if(!Double.isFinite(cred) || cred <= 0)
        {
            throw new IllegalArgumentException("Credits must be a positive finite number.");
        }
        credits = cred;
    }

    public double getCredit()
    {
        return credits;
    }

    public void setGradingType(GradingType type)
    {
        if(type == null)
        {
            throw new IllegalArgumentException("Invalid type");
        }
        this.gradingType = type;
    }
    public GradingType getGradingType()
    {
        return this.gradingType;
    }

    public void setPassFailStatus(PassFailStatus status)
    {
        if(status == null)
        {
            throw new IllegalArgumentException("Invalid status");
        }
        this.passFailStatus = status;
    }

    public PassFailStatus getPassFailStatus()
    {
        return this.passFailStatus;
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
