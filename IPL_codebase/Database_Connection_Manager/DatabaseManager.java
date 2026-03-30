package Database_Connection_Manager;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import Database_Config.*;  // Importing DatabaseConfig from the config package

public class DatabaseManager {
    private Connection connection;  // Private connection
    private DatabaseConfig config;
    
    public DatabaseManager() throws SQLException, ClassNotFoundException {
        this.config = new DatabaseConfig();
        establishConnection();
    }
    
    public DatabaseManager(DatabaseConfig config) throws SQLException, ClassNotFoundException {
        this.config = config;
        establishConnection();
    }
    
    private void establishConnection() throws SQLException, ClassNotFoundException {
        // Load JDBC driver
        Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        
        // Establish connection
        this.connection = DriverManager.getConnection(config.getConnectionUrl());
        System.out.println("Database connection established!");
    }
    
    // Controlled access to connection
    public Connection getConnection() {
        return connection;
    }
    
    public boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
    
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
    
    public DatabaseConfig getConfig() {
        return config;
    }
}