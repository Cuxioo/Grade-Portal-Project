
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class DatabaseTest {

    public static void main(String[] args) {

    try 
    {
       for (Semester semester : Database.loadSemesters())
{
    System.out.println(semester.getName());
}

    } catch (SQLException e) {
        e.printStackTrace();
    }
}   
}
