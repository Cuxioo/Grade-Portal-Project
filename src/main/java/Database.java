
import java.io.IOException;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.List;
import java.util.Locale;
import java.util.ArrayList;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;
import java.util.Locale;

public class Database{

    private static final String URL = getDatabaseURL();

    public static Connection getConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(URL);

        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        } catch (SQLException e) {
            connection.close();
            throw e;
        }

        return connection;
    }

    
    public static void initializeDatabase() throws SQLException {

        String semestersSQL = """
            CREATE TABLE IF NOT EXISTS semesters (
                id INTEGER PRIMARY KEY,
                name TEXT NOT NULL
            );
            """;

        String coursesSQL = """
            CREATE TABLE IF NOT EXISTS courses (
                id INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                credits REAL NOT NULL,
                semester_id INTEGER NOT NULL,
                grading_type TEXT NOT NULL DEFAULT 'STANDARD',
                pass_fail_status TEXT NOT NULL DEFAULT 'PENDING',
                FOREIGN KEY (semester_id) REFERENCES semesters(id)
                ON DELETE CASCADE
            );
            """;

        String categoriesSQL = """
            CREATE TABLE IF NOT EXISTS grading_categories (
                id INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                weight REAL NOT NULL,
                course_id INTEGER NOT NULL,
                FOREIGN KEY (course_id) REFERENCES courses(id)
                ON DELETE CASCADE
            );
            """;

        String assignmentsSQL = """
            CREATE TABLE IF NOT EXISTS assignments (
                id INTEGER PRIMARY KEY,
                name TEXT NOT NULL,
                points_earned REAL NOT NULL,
                points_possible REAL NOT NULL,
                category_id INTEGER NOT NULL,
                FOREIGN KEY (category_id) REFERENCES grading_categories(id)
                ON DELETE CASCADE
            );
            """;

        try (Connection connection = getConnection();
        Statement statement = connection.createStatement()) 
        {
            statement.executeUpdate(semestersSQL);
            statement.executeUpdate(coursesSQL);
            statement.executeUpdate(categoriesSQL);
            statement.executeUpdate(assignmentsSQL);
        }

        migrateCoursesTable();

    }

    public static void saveSemester(Semester semester) throws SQLException
    {
        String sql = "INSERT INTO semesters (name) VALUES (?)";
        try (Connection connection = getConnection(); 
            PreparedStatement pstmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
            {
                pstmt.setString(1, semester.getName());
                pstmt.executeUpdate();

                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        semester.setID(keys.getInt(1));
                    }
                }
            }
        
    }

    public static void saveCourse(Course course, int semesterID) throws SQLException
    {
        String sql = "INSERT INTO courses (name, credits, semester_id, grading_type, pass_fail_status) VALUES (?, ?, ?, ?, ?)";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
            {
                pstmt.setString(1, course.getName());
                pstmt.setDouble(2, course.getCredit());
                pstmt.setInt(3, semesterID);
                pstmt.setString(4, course.getGradingType().name());
                pstmt.setString(5, course.getPassFailStatus().name());
                pstmt.executeUpdate();

                try (ResultSet keys = pstmt.getGeneratedKeys()) {
                    if (keys.next()) {
                        course.setID(keys.getInt(1));
                    }
                }
            }
    }

    public static void saveGradingCategory(GradingCategory category, int courseID) throws SQLException
    {
        String sql = "INSERT INTO grading_categories (name, weight, course_id) VALUES (?, ?, ?)";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
            {
                pstmt.setString(1, category.getName());
                pstmt.setDouble(2, category.getWeight());
                pstmt.setInt(3, courseID);
                pstmt.executeUpdate();

                try(ResultSet keys = pstmt.getGeneratedKeys())
                {
                    if(keys.next())
                    {
                        category.setID(keys.getInt(1));
                    }
                }
            }
    }

    public static void saveAssignment(Assignment assignment, int categoryID) throws SQLException
    {
        String sql = "INSERT INTO assignments (name, points_earned, points_possible, category_id) VALUES (?, ?, ?, ?)";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS))
            {
                pstmt.setString(1, assignment.getName());
                pstmt.setDouble(2, assignment.getPointsEarned());
                pstmt.setDouble(3, assignment.getPointsPossible());
                pstmt.setInt(4, categoryID);
                pstmt.executeUpdate();

                try(ResultSet keys = pstmt.getGeneratedKeys())
                {
                    if(keys.next())
                    {
                        assignment.setID(keys.getInt(1));
                    }
                }
            } 
    }

    public static List<Semester> loadSemesters() throws SQLException
    {
        List<Semester> semesters = new ArrayList<>();
        String sql = "SELECT * FROM semesters";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql);
            ResultSet rs = pstmt.executeQuery())
            {
                while(rs.next())
                {
                    Semester semester = new Semester(rs.getString("name"));
                    semester.setID(rs.getInt("id"));
                    semesters.add(semester);
                }
            }
            return semesters;
    }

    public static List<Course> loadCourses(int semesterID) throws SQLException
    {
        List<Course> courses = new ArrayList<>();
        String sql = "SELECT * FROM courses WHERE semester_id = ?";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setInt(1, semesterID);
                try(ResultSet rs = pstmt.executeQuery())
                {
                    while(rs.next())
                    {
                        Course course = new Course(rs.getString("name"), rs.getDouble("credits"));
                        course.setID(rs.getInt("id"));
                        course.setGradingType(GradingType.valueOf(rs.getString("grading_type")));
                        course.setPassFailStatus(PassFailStatus.valueOf(rs.getString("pass_fail_status")));
                        courses.add(course);
                    }
                }
            }
            return courses;
    }

    public static List<GradingCategory> loadCategories(int courseID) throws SQLException
    {
        List<GradingCategory> categories = new ArrayList<>();
        String sql = "SELECT * FROM grading_categories WHERE course_id = ?";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setInt(1, courseID);
                try(ResultSet rs = pstmt.executeQuery())
                {
                    while(rs.next())
                    {
                        GradingCategory category = new GradingCategory(rs.getString("name"), rs.getDouble("weight"));
                        category.setID(rs.getInt("id"));
                        categories.add(category);
                    }
                }
            }
            return categories;
    }

    public static List<Assignment> loadAssignments(int categoryID) throws SQLException
    {
        List<Assignment> assignments = new ArrayList<>();
        String sql = "SELECT * FROM assignments WHERE category_id = ?";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setInt(1, categoryID);
                try(ResultSet rs = pstmt.executeQuery())
                {
                    while(rs.next())
                    {
                        Assignment assignment = new Assignment(rs.getString("name"), rs.getDouble("points_earned"), rs.getDouble("points_possible"));
                        assignment.setID(rs.getInt("id"));
                        assignments.add(assignment);
                    }
                }
            }
            return assignments;
    }

    public static List<Semester> loadAllData() throws SQLException
    {
        List<Semester> semesters = loadSemesters();

        for (Semester semester : semesters)
        {
            for (Course course : loadCourses(semester.getID()))
            {
                semester.addCourse(course);

                for (GradingCategory category : loadCategories(course.getID()))
                {
                    course.addGradingCategory(category);

                    for (Assignment assignment : loadAssignments(category.getID()))
                    {
                        category.addAssignment(assignment);
                    }
                }
            }
        }

        return semesters;
    }

    public static void updateSemester(Semester semester) throws SQLException
    {
        String sql = "UPDATE semesters SET name = ? WHERE id = ?";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setString(1, semester.getName());
                pstmt.setInt(2, semester.getID());
                int rowsAffected = pstmt.executeUpdate();
                if(rowsAffected == 0)
                {
                    throw new SQLException("Semester not found.");
                }
            }
    }

    public static void updateCourse(Course course) throws SQLException
    {
        String sql = "UPDATE courses SET name = ?, credits = ?, grading_type = ?, pass_fail_status = ? WHERE id = ?";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setString(1, course.getName());
                pstmt.setDouble(2, course.getCredit());
                pstmt.setString(3, course.getGradingType().name());
                pstmt.setString(4, course.getPassFailStatus().name());
                pstmt.setInt(5, course.getID());
                int rowsAffected = pstmt.executeUpdate();
                if(rowsAffected == 0)
                {
                    throw new SQLException("Course not found.");
                }
            }
    }

    public static void updateCategory(GradingCategory category) throws SQLException
    {
        String sql = "UPDATE grading_categories SET name = ?, weight = ? WHERE id = ?";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setString(1, category.getName());
                pstmt.setDouble(2, category.getWeight());
                pstmt.setInt(3, category.getID());
                int affectedRows = pstmt.executeUpdate();
                if(affectedRows == 0)
                {
                    throw new SQLException("Category not found.");
                }
            }
    }

    public static void updateAssignment(Assignment assignment) throws SQLException
    {
        String sql = "UPDATE assignments SET name = ?, points_earned = ?, points_possible = ? WHERE id = ?";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setString(1, assignment.getName());
                pstmt.setDouble(2, assignment.getPointsEarned());
                pstmt.setDouble(3, assignment.getPointsPossible());
                pstmt.setInt(4, assignment.getID());
                int AC = pstmt.executeUpdate();
                if(AC == 0)
                {
                    throw new SQLException("Assignment not found.");
                }
            }
    }

    public static void deleteAssignment(int assignmentID) throws SQLException
    {
        String sql = "DELETE FROM assignments WHERE id = ?";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setInt(1, assignmentID);
                int Aubs = pstmt.executeUpdate();
                if(Aubs == 0)
                {
                    throw new SQLException("Assignment not found.");
                }
            }
    }

    public static void deleteCategory(int categoryID) throws SQLException
    {
        String sql = "DELETE FROM grading_categories WHERE id = ?";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setInt(1, categoryID);
                int Leah = pstmt.executeUpdate();
                if(Leah == 0)
                {
                    throw new SQLException("Category does not exist.");
                }
            }
    }

    public static void deleteCourse(int courseID) throws SQLException
    {
        String sql = "DELETE FROM courses WHERE id = ?";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setInt(1, courseID);
                int AB = pstmt.executeUpdate();
                if(AB == 0)
                {
                    throw new SQLException("Course does not exist.");
                }
            }
    }

    public static void deleteSemester(int semesterID) throws SQLException
    {
        String sql = "DELETE FROM semesters WHERE id = ?";
        try(Connection conn = getConnection();
            PreparedStatement pstmt = conn.prepareStatement(sql))
            {
                pstmt.setInt(1, semesterID);
                int rowsAffected = pstmt.executeUpdate();
                if(rowsAffected == 0)
                {
                    throw new SQLException("Semester does not exist.");
                }
            }
    }

    private static void migrateCoursesTable() throws SQLException
    {
        boolean hasGradingType = false;
        boolean hasPassFailStatus = false;

        String sql = "PRAGMA table_info(courses)";

        try (Connection conn = getConnection();
            Statement stmt = conn.createStatement())
        {
            try (ResultSet rs = stmt.executeQuery(sql))
            {
                while (rs.next())
                {
                    String columnName = rs.getString("name");

                    if(columnName.equals("grading_type"))
                    {
                        hasGradingType = true;
                    }
                    if(columnName.equals("pass_fail_status"))
                    {
                        hasPassFailStatus = true;
                    }
                }
            }

            if(!hasGradingType)
            {
                stmt.executeUpdate("ALTER TABLE courses ADD COLUMN grading_type TEXT NOT NULL DEFAULT 'STANDARD'");
            }
            
            if(!hasPassFailStatus)
            {
                stmt.executeUpdate("ALTER TABLE courses ADD COLUMN pass_fail_status TEXT NOT NULL DEFAULT 'PENDING'");
            }
        }
    }

    private static String getDatabaseURL()
    {
        String os = System.getProperty("os.name").toLowerCase(Locale.ROOT);

        String home = System.getProperty("user.home");

        Path directory;

        if (os.contains("win"))
        {
            String localAppData = System.getenv("LOCALAPPDATA");

            directory = localAppData != null
                    ? Path.of(localAppData, "GradePortal")
                    : Path.of(home, "GradePortal");
        }
        else if (os.contains("mac"))
        {
            directory = Path.of(
                    home, "Library", "Application Support", "GradePortal"
            );
        }
        else
        {
            directory = Path.of(home, ".local", "share", "GradePortal");
        }

        try
        {
            Files.createDirectories(directory);
        }
        catch (IOException e)
        {
            throw new IllegalStateException(
                    "Could not create database directory.", e
            );
        }

        return "jdbc:sqlite:" + directory.resolve("portal.db");
    }

}

