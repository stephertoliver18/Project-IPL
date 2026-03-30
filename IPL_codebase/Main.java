import Database_Connection_Manager.DatabaseManager;
import UI_manager.ConsoleInterface;
import Utility_Manger_Database.ConsoleColors;

public class Main {
    public static void main(String[] args) {
        DatabaseManager dbManager = null;
        ConsoleInterface console = null;
        
        try {
            // Initialize database connection
            ConsoleColors.printStep("Connecting to database...");
            dbManager = new DatabaseManager();
            
            // Create console interface
            console = new ConsoleInterface(dbManager);
            
            // Start the application
            console.start();
            
        } catch (ClassNotFoundException e) {
            ConsoleColors.printError("JDBC Driver not found: " + e.getMessage());
            ConsoleColors.printError("Make sure mssql-jdbc.jar is in classpath");
        } catch (Exception e) {
            ConsoleColors.printError("Error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (console != null) {
                console.shutdown();
            }
        }
    }
}