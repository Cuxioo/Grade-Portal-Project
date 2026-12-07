import java.util.List;
import java.sql.SQLException;

public class Service 
{
    private List<Semester> semesterList;

    public Service() throws SQLException
    {
        Database.initializeDatabase();
        loadData();
    }

    public void loadData() throws SQLException
    {
        semesterList = Database.loadAllData();
    }

    public List<Semester> getSemesters()
    {
        return List.copyOf(semesterList);
    }

    public Semester createSemester(String name) throws SQLException
    {
        Semester semester = new Semester(name);
        Database.saveSemester(semester);
        semesterList.add(semester);
        return semester;
    }

    public void deleteSemester(int semesterID) throws SQLException
    {
        Semester semester  = getSemesterByID(semesterID);
        Database.deleteSemester(semesterID);
        semesterList.remove(semester);
    }

    public Semester getSemesterByID(int id)
    {
        for(int i = 0; i < semesterList.size(); i++)
        {
            if(semesterList.get(i).getID() == id)
            {
                return semesterList.get(i);
            }
        }
        throw new IllegalArgumentException("Invalid ID");
    }

    public void updateSemester(int semesterID, String newName) throws SQLException
    {
        Semester original = getSemesterByID(semesterID);
        Semester temp = new Semester(newName);
        temp.setID(semesterID);
        Database.updateSemester(temp);
        original.setName(newName);
    }

    public Course createCourse(int semesterId, String name, double cred, GradingType gradingType) throws SQLException
    {
        Course course = new Course(name, cred);
        course.setGradingType(gradingType);
        Semester semester = getSemesterByID(semesterId);
        semester.validateCourse(course);
        Database.saveCourse(course, semesterId);
        semester.addCourse(course);
        return course;
    }

    public Course createCourse(int semesterId, String name, double cred) throws SQLException
    {
        return createCourse(semesterId, name, cred, GradingType.STANDARD);
    }

    public void updateCourse(int semesterId, int courseId, String name, double cred, GradingType gradingType, PassFailStatus passFailStatus) throws SQLException
    {
        Semester originalSem = getSemesterByID(semesterId);
        Course originalCourse = originalSem.getCourseByID(courseId);
        Course temp = new Course(name, cred);
        temp.setGradingType(gradingType);
        temp.setPassFailStatus(passFailStatus);
        temp.setID(courseId);
        Database.updateCourse(temp);
        originalCourse.setName(name);
        originalCourse.setCredit(cred);
        originalCourse.setGradingType(gradingType);
        originalCourse.setPassFailStatus(passFailStatus);
    }

    public void updateCourse(int semesterId, int courseId, String name, double cred) throws SQLException
    {
        Semester originalSem = getSemesterByID(semesterId);
        Course originalCourse = originalSem.getCourseByID(courseId);
        updateCourse(semesterId, courseId, name, cred, originalCourse.getGradingType(), originalCourse.getPassFailStatus());
    }

    public void deleteCourse(int semesterID, int courseID) throws SQLException
    {
        Semester originalSem = getSemesterByID(semesterID);
        originalSem.getCourseByID(courseID);
        Database.deleteCourse(courseID);
        originalSem.removeCourse(courseID);
    }

    public GradingCategory createCategory(int semesterID, int courseID, String name, double weight) throws SQLException
    {
        GradingCategory category = new GradingCategory(name, weight);
        Semester semester = getSemesterByID(semesterID);
        Course course = semester.getCourseByID(courseID);
        course.validateCategory(category);
        course.validateCategoryWeight(category);
        Database.saveGradingCategory(category, courseID);
        course.addGradingCategory(category);
        return category;
    }

    public void updateCategory(int semesterID, int courseID, int categoryID, String name, double weight) throws SQLException
    {
        Semester originalSem = getSemesterByID(semesterID);
        Course originalCourse = originalSem.getCourseByID(courseID);
        GradingCategory originalCategory = originalCourse.getCategoryByID(categoryID);
        GradingCategory temp = new GradingCategory(name, weight);
        temp.setID(categoryID);
        originalCourse.validateCategoryUpdate(originalCategory, weight);
        Database.updateCategory(temp);
        originalCategory.setName(name);
        originalCategory.setWeight(weight);
    }

    public void deleteCategory(int semesterID, int courseID, int categoryID) throws SQLException
    {
        Semester originalSem = getSemesterByID(semesterID);
        Course originalCourse = originalSem.getCourseByID(courseID);
        originalCourse.getCategoryByID(categoryID);
        Database.deleteCategory(categoryID);
        originalCourse.removeGradingCategory(categoryID);
    }

    public Assignment createAssignment(int semesterID, int courseID, int categoryID, String name, double pointsEarned, double pointsPossible) throws SQLException
    {
        Assignment assignment = new Assignment(name, pointsEarned, pointsPossible);
        Semester semester = getSemesterByID(semesterID);
        Course course = semester.getCourseByID(courseID);
        GradingCategory category = course.getCategoryByID(categoryID);
        category.validateAssignment(assignment);
        Database.saveAssignment(assignment, categoryID);
        category.addAssignment(assignment);
        return assignment;
    }

    public void updateAssignment(int semesterID, int courseID, int categoryID, int assignmentID, String name, double pointsEarned, double pointsPossible) throws SQLException
    {
        Semester originalSem = getSemesterByID(semesterID);
        Course originalCourse = originalSem.getCourseByID(courseID);
        GradingCategory originalCategory = originalCourse.getCategoryByID(categoryID);
        Assignment originalAssignment = originalCategory.getAssignmentByID(assignmentID);
        Assignment temp = new Assignment(name, pointsEarned, pointsPossible);
        temp.setID(assignmentID);
        Database.updateAssignment(temp);
        originalAssignment.setName(name);
        originalAssignment.setGrade(pointsEarned, pointsPossible);
    }

    public void deleteAssignment(int semesterID, int courseID, int categoryID, int assignmentID) throws SQLException
    {
        Semester originalSem = getSemesterByID(semesterID);
        Course originalCourse = originalSem.getCourseByID(courseID);
        GradingCategory originalCategory = originalCourse.getCategoryByID(categoryID);
        originalCategory.getAssignmentByID(assignmentID);
        Database.deleteAssignment(assignmentID);
        originalCategory.deleteAssignment(assignmentID);
    }

    public double hypotheticalGrade(int semesterID, int courseID, int categoryID, double pointsEarned, double pointsPossible)
    {
        Semester semester = getSemesterByID(semesterID);
        Course course = semester.getCourseByID(courseID);
        return course.hypotheticalGrade(categoryID, pointsEarned, pointsPossible);
    }

    public double hypotheticalGrade(int semesterID, int courseID, int categoryID, int assignmentID, double pointsEarned, double pointsPossible)
    {
        Semester semester = getSemesterByID(semesterID);
        Course course = semester.getCourseByID(courseID);
        return course.hypotheticalGrade(categoryID, assignmentID, pointsEarned, pointsPossible);
    }

    public double calcCumulativeGPA()
    {
        double result;
        double numerator = 0;
        double denominator = 0;

        for(Semester semester : semesterList)
        {
            double cred = semester.getTotalGradedCredits();
            if(cred == 0)
            {
                continue;
            }
            numerator += semester.calculateGPA() * cred;
            denominator += cred;
        }
        if(denominator == 0 || !Double.isFinite(denominator))
        {
            throw new IllegalStateException("Cannot calculate cumulative GPA without graded courses.");
        }
        result = numerator / denominator;
        if(!Double.isFinite(result))
        {
            throw new IllegalStateException("Cannot calculate a finite cumulative GPA.");
        }
        return result;
    }
}
