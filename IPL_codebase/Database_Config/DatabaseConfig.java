package Database_Config;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class DatabaseConfig {
    private String username;
    private String password;
    private String serverUrl;
    private String databaseName;
    
    public DatabaseConfig() {
        loadCredentials();
        this.serverUrl = "uranium.cs.umanitoba.ca";
        this.databaseName = "cs338018";
    }
    
    private void loadCredentials() {
        Properties prop = new Properties();
        try (FileInputStream input = new FileInputStream("auth.cfg")) {
            prop.load(input);
            this.username = prop.getProperty("username");
            this.password = prop.getProperty("password");
            
            if (username == null || password == null) {
                throw new RuntimeException("Username or password not provided in auth.cfg");
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to load auth.cfg", e);
        }
    }
    
    // Getters
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getServerUrl() { return serverUrl; }
    public String getDatabaseName() { return databaseName; }
    
    public String getConnectionUrl() {
        return "jdbc:sqlserver://" + serverUrl + ":1433;" +
               "databaseName=" + databaseName + ";" +
               "user=" + username + ";" +
               "password=" + password + ";" +
               "encrypt=false;" +
               "trustServerCertificate=false;" +
               "loginTimeout=30;";
    }
}