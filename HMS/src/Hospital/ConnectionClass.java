package Hospital;
import java.sql.*;
public class ConnectionClass
{
    Connection con;
    Statement stm;
    ConnectionClass()
    {
        
        try
        {
            Class.forName("org.postgresql.Driver");
            con = DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/hms",
                "postgres",
                "Sarvesh*18"
            );
            stm = con.createStatement();
            System.out.println("Connected to PostgreSQL successfully!");
        }
        catch(Exception e)
        {
            e.printStackTrace();
        }
    }
    public static void main(String [] args)
    {
        new ConnectionClass();
    }
}