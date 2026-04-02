package UI_manager;

import java.util.Scanner;
import Database_Connection_Manager.DatabaseManager;
import Database_Schema_Manager.*;
import Utility_Manger_Database.ConfigLoader;
import Utility_Manger_Database.ConsoleColors;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.Console;
import java.io.File;

public class ConsoleInterface {
    private DatabaseManager dbManager;
    private SchemaGenerator schemaGenerator;
    private Scanner scanner;
    private boolean isAdminAuthenticated = false;
    private String currentUser = null;
    
    public ConsoleInterface(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        this.schemaGenerator = new SchemaGenerator(dbManager);
        this.scanner = new Scanner(System.in);
    }
    
    public void start() {
        boolean running = true;
        
        while (running) {
            ConsoleColors.clearScreen();
            ConsoleColors.printBanner();
            
            // Show connection status
            if (dbManager.isConnected()) {
                ConsoleColors.printSuccess("Connected to database: " + dbManager.getConfig().getDatabaseName());
                if (isAdminAuthenticated) {
                    ConsoleColors.printInfo("Admin Mode: " + currentUser + " [Authenticated]");
                }
            } else {
                ConsoleColors.printError("Database connection failed!");
            }
            
            displayMainMenu();
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    queriesMenu();
                    break;
                case "2":
                    dataLoaderMenu();
                    break;
                case "3":
                    adminMenu();
                    break;
                case "4":
                    if (confirmAction("Are you sure you want to exit?", false)) {
                        running = false;
                        ConsoleColors.printSuccess("Goodbye!");
                    }
                    break;
                default:
                    ConsoleColors.printError("Invalid option. Please try again.");
                    pause();
            }
        }
    }
    
    private void displayMainMenu() {
        System.out.println();
        System.out.println(ConsoleColors.PURPLE_BOLD + "╔══════════════════════════════════════════════════════════════╗" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.PURPLE_BOLD + "║                     M A I N   M E N U                        ║" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.PURPLE_BOLD + "╚══════════════════════════════════════════════════════════════╝" + ConsoleColors.RESET);
        
        ConsoleColors.printMenuItem("1", "📊 QUERIES - Run interesting queries and analysis");
        ConsoleColors.printMenuItem("2", "📥 DATA LOADER - Load and populate database");
        
        if (isAdminAuthenticated) {
            ConsoleColors.printAdminMenuItem("3", "🔧 ADMIN CONTROL - Schema management (Authenticated)");
        } else {
            ConsoleColors.printMenuItem("3", "🔒 ADMIN CONTROL - Login required");
        }
        
        ConsoleColors.printMenuItem("4", "🚪 EXIT - Close application");
        System.out.print("\n" + ConsoleColors.CYAN + "Enter your choice: " + ConsoleColors.RESET);
    }
    
    // ==================== QUERIES MENU ====================
    private void queriesMenu() {
        boolean back = false;
        
        while (!back) {
            ConsoleColors.clearScreen();
            ConsoleColors.printHeader("📊 QUERIES & ANALYSIS");
            
            System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Available Queries:" + ConsoleColors.RESET);
            ConsoleColors.printMenuItem("1", "🏏 Top 10 Run Scorers - All Time");
            ConsoleColors.printMenuItem("2", "🎯 Top 10 Wicket Takers - All Time");
            ConsoleColors.printMenuItem("3", "🏆 Best Batting Strike Rate (Min 500 runs)");
            ConsoleColors.printMenuItem("4", "⚡  Best Bowling Average (Min 50 wickets)");
            ConsoleColors.printMenuItem("5", "📈 Team Performance by Season");
            ConsoleColors.printMenuItem("6", "🏟️ Most Successful Venues");
            ConsoleColors.printMenuItem("7", "🎭 Player of the Match Awards Leaderboard");
            ConsoleColors.printMenuItem("8", "📊 Season Summary Dashboard");
            ConsoleColors.printMenuItem("9", "🔍 Custom Query (Advanced)");
            ConsoleColors.printMenuItem("0", "🔙 Back to Main Menu");
            
            System.out.print("\n" + ConsoleColors.CYAN + "Enter query number: " + ConsoleColors.RESET);
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    executeQuery("Top 10 Run Scorers");
                    break;
                case "2":
                    executeQuery("Top 10 Wicket Takers");
                    break;
                case "3":
                    executeQuery("Best Batting Strike Rate");
                    break;
                case "4":
                    executeQuery("Best Bowling Average");
                    break;
                case "5":
                    executeQuery("Team Performance by Season");
                    break;
                case "6":
                    executeQuery("Most Successful Venues");
                    break;
                case "7":
                    executeQuery("Player of the Match Awards");
                    break;
                case "8":
                    executeQuery("Season Summary Dashboard");
                    break;
                case "9":
                    customQueryMenu();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    ConsoleColors.printError("Invalid option!");
                    pause();
            }
        }
    }
    
    private void executeQuery(String queryName) {
        ConsoleColors.printStep("Running: " + queryName);
        // TODO: Implement actual query execution
        ConsoleColors.printSuccess("Query executed successfully!");
        ConsoleColors.printInfo("This will show results from the database...");
        pause();
    }
    
    private void customQueryMenu() {
        ConsoleColors.printHeader("🔍 CUSTOM SQL QUERY");
        ConsoleColors.printWarning("Enter your SQL query (SELECT statements only for safety)");
        System.out.print("\n" + ConsoleColors.CYAN + "SQL Query: " + ConsoleColors.RESET);
        String customQuery = scanner.nextLine();
        
        // Basic SQL injection prevention
        if (customQuery.toLowerCase().trim().startsWith("select")) {
            ConsoleColors.printStep("Executing custom query...");
            // TODO: Execute custom query
            ConsoleColors.printSuccess("Query executed!");
        } else {
            ConsoleColors.printError("Only SELECT queries are allowed for security!");
        }
        pause();
    }
    
    // ==================== DATA LOADER MENU ====================
    private void dataLoaderMenu() {
        boolean back = false;
        
        while (!back) {
            ConsoleColors.clearScreen();
            ConsoleColors.printHeader("📥 DATA LOADER");
            
            System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Data Loading Options:" + ConsoleColors.RESET);
            ConsoleColors.printMenuItem("1", "📁 Load from JSON Files");
            ConsoleColors.printMenuItem("2", "📊 Load Sample Data (Test Data)");
            ConsoleColors.printMenuItem("3", "📋 Check Data Loading Status");
            ConsoleColors.printMenuItem("4", "📈 View Data Statistics");
            ConsoleColors.printMenuItem("0", "🔙 Back to Main Menu");
            
            System.out.print("\n" + ConsoleColors.CYAN + "Enter choice: " + ConsoleColors.RESET);
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    loadJSONData();
                    break;
                case "2":
                    loadSampleData();
                    break;
                case "3":
                    checkDataStatus();
                    break;
                case "4":
                    viewDataStatistics();
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    ConsoleColors.printError("Invalid option!");
                    pause();
            }
        }
    }
    
    private void loadJSONData() {
        ConsoleColors.printHeader("📥 LOAD JSON DATA");
        
        // Display current configuration
        ConfigLoader.printConfig();
        
        // Options menu
        System.out.println("Options:");
        System.out.println("  1. Load from configured path: " + ConfigLoader.getJsonDataPath());
        System.out.println("  2. Specify a different path");
        System.out.println("  3. Update default path");
        System.out.print("\nChoose option (1-3): ");
        
        String choice = scanner.nextLine();
        String dirPath;
        
        switch (choice) {
            case "1":
                dirPath = ConfigLoader.getJsonDataPath();
                ConsoleColors.printInfo("Using configured path: " + dirPath);
                break;
            case "2":
                System.out.print("Enter directory path: ");
                dirPath = scanner.nextLine();
                break;
            case "3":
                System.out.print("Enter new default path: ");
                dirPath = scanner.nextLine();
                ConfigLoader.saveJsonPath(dirPath);
                ConsoleColors.printSuccess("Default path updated!");
                System.out.print("\nLoad from this path now? (y/n): ");
                if (scanner.nextLine().equalsIgnoreCase("y")) {
                    // Continue with loading
                } else {
                    return;
                }
                break;
            default:
                ConsoleColors.printError("Invalid option");
                return;
        }
        
        // Confirm before loading
        File dir = new File(dirPath);
        if (!dir.exists() || !dir.isDirectory()) {
            ConsoleColors.printError("Directory does not exist: " + dirPath);
            return;
        }
        
        // Count JSON files
        File[] jsonFiles = dir.listFiles((d, name) -> name.endsWith(".json"));
        if (jsonFiles == null || jsonFiles.length == 0) {
            ConsoleColors.printWarning("No JSON files found in directory");
            return;
        }
        
        ConsoleColors.printInfo("Found " + jsonFiles.length + " JSON files");
        System.out.print("Proceed with loading? (y/n): ");
        if (!scanner.nextLine().equalsIgnoreCase("y")) {
            return;
        }
        
        try {
            JsonDataLoader loader = new JsonDataLoader(dbManager);
            loader.loadMultipleFiles(dirPath);
            
            // Show summary
            ConsoleColors.printSuccess("\n✓ Data loading completed!");
            ConsoleColors.printInfo("  Successfully loaded: " + loader.getLoadedCount() + " files");
            if (loader.getErrorCount() > 0) {
                ConsoleColors.printWarning("  Failed: " + loader.getErrorCount() + " files");
            }
            ConsoleColors.printInfo("Data loaded. Summary tables may need to be updated to reflect new data.");
            if (confirmAction("Update summary tables?", false)) {
                updateSummaryTables();  // Call the function
            }
            
        } catch (Exception e) {
            ConsoleColors.printError("Error loading data: " + e.getMessage());
            e.printStackTrace();
        }

        pause();
    }

    private void updateSummaryTables() {
        ConsoleColors.printHeader("📊 UPDATE SUMMARY TABLES");
        ConsoleColors.printInfo("This will calculate and populate all summary tables:");
        ConsoleColors.printMenuItem("", "• Player Season Batting Statistics");
        ConsoleColors.printMenuItem("", "• Player Season Bowling Statistics");
        ConsoleColors.printMenuItem("", "• Player Season Awards");
        ConsoleColors.printMenuItem("", "• Team Season Records");
        ConsoleColors.printMenuItem("", "• Season Champions");
        
        if (confirmAction("Proceed with summary table update?", true)) {
            try {
                SummaryTableUpdater updater = new SummaryTableUpdater(dbManager);
                updater.updateAllSummaryTables();
                updater.displaySummaryStats();
            } catch (SQLException e) {
                ConsoleColors.printError("Error updating summary tables: " + e.getMessage());
            }
        }
        pause();
    }

        
    private void loadSampleData() {
        ConsoleColors.printWarning("This will load sample cricket data for testing");
        if (confirmAction("Proceed with sample data loading?", true)) {
            ConsoleColors.printStep("Loading sample data...");
            // TODO: Implement sample data loading
            ConsoleColors.printSuccess("Sample data loaded successfully!");
        }
        pause();
    }
    
    private void checkDataStatus() {
        ConsoleColors.printHeader("📋 DATA LOADING STATUS");
        // TODO: Show counts per table
        ConsoleColors.printInfo("Table status information will appear here");
        pause();
    }
    
    private void viewDataStatistics() {
        ConsoleColors.printHeader("📈 DATA STATISTICS");
        // TODO: Show data statistics
        ConsoleColors.printInfo("Data statistics will appear here");
        pause();
    }
    
    // ==================== ADMIN MENU (Password Protected) ====================
    private void adminMenu() {
        if (!isAdminAuthenticated) {
            authenticateAdmin();
            if (!isAdminAuthenticated) {
                return;
            }
        }
        
        boolean back = false;
        
        while (!back) {
            ConsoleColors.clearScreen();
            ConsoleColors.printHeader("🔧 ADMIN CONTROL PANEL");
            ConsoleColors.printInfo("Logged in as: " + currentUser);
            
            System.out.println("\n" + ConsoleColors.RED_BOLD + "⚠️  DANGER ZONE - These operations are irreversible! ⚠️" + ConsoleColors.RESET);
            System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Database Operations:" + ConsoleColors.RESET);
            ConsoleColors.printMenuItem("1", "🏗️  Create Full Schema");
            ConsoleColors.printMenuItem("2", "📊 Create Summary Tables");
            ConsoleColors.printMenuItem("3", "🔍 Create Indexes");
            ConsoleColors.printMenuItem("4", "🗂️  Create Partitions");
            
            ConsoleColors.printDangerMenuItem("5", "💀 DROP ENTIRE SCHEMA (Requires verification)");
            ConsoleColors.printDangerMenuItem("6", "🗑️  Delete All Data (Keep Schema)");
            
            System.out.println("\n" + ConsoleColors.CYAN_BOLD + "System Operations:" + ConsoleColors.RESET);
            ConsoleColors.printMenuItem("7", "📋 List All Tables");
            ConsoleColors.printMenuItem("8", "📊 Show Database Statistics");
            ConsoleColors.printMenuItem("9", "🔐 Logout from Admin Mode");
            ConsoleColors.printMenuItem("0", "🔙 Back to Main Menu");
            
            System.out.print("\n" + ConsoleColors.CYAN + "Enter choice: " + ConsoleColors.RESET);
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    createFullSchema();
                    break;
                case "2":
                    createSummaryTables();
                    break;
                case "3":
                    createIndexes();
                    break;
                case "4":
                    createPartitions();
                    break;
                case "5":
                    dropEntireSchema();
                    break;
                case "6":
                    deleteAllData();
                    break;
                case "7":
                    listAllTables();
                    break;
                case "8":
                    showDatabaseStats();
                    break;
                case "9":
                    logoutAdmin();
                    back = true;
                    break;
                case "0":
                    back = true;
                    break;
                default:
                    ConsoleColors.printError("Invalid option!");
                    pause();
            }
        }
    }
    
    private void authenticateAdmin() {
        ConsoleColors.printHeader("🔒 ADMIN AUTHENTICATION REQUIRED");
        Console console = System.console();
        
        String username;
        String password;
        
        if (console != null) {
            System.out.print("Username: ");
            username = console.readLine();
            
            System.out.print("Password: ");
            char[] passwordChars = console.readPassword();
            password = new String(passwordChars);
            java.util.Arrays.fill(passwordChars, ' ');
        } else {
            System.out.print("Username: ");
            username = scanner.nextLine();
            
            System.out.print("Password: ");
            password = scanner.nextLine();
        }
        
        // Verify against database config
        if (username.equals(dbManager.getConfig().getUsername()) && 
            password.equals(dbManager.getConfig().getPassword())) {
            isAdminAuthenticated = true;
            currentUser = username;
            ConsoleColors.printSuccess("Authentication successful!");
            ConsoleColors.printInfo("Welcome, Administrator " + username);
        } else {
            ConsoleColors.printError("Authentication failed! Invalid credentials.");
            ConsoleColors.printWarning("Access denied to admin functions.");
        }
        pause();
    }
    
    private void logoutAdmin() {
        isAdminAuthenticated = false;
        ConsoleColors.printInfo("Logged out from admin mode");
        pause();
    }
    
    // ==================== ADMIN OPERATIONS ====================
    private void createFullSchema() {
        ConsoleColors.printHeader("🏗️ CREATE FULL SCHEMA");
        if (confirmAction("This will create all tables, indexes, and partitions. Proceed?", true)) {
            try {
                schemaGenerator.createFullSchema();
                ConsoleColors.printSuccess("Full schema created successfully!");
            } catch (SQLException e) {
                ConsoleColors.printError("Error creating schema: " + e.getMessage());
            }
        }
        pause();
    }
    
    private void createSummaryTables() {
        ConsoleColors.printStep("Creating summary tables...");
        try {
            // TODO: Implement summary table creation
            ConsoleColors.printSuccess("Summary tables created!");
        } catch (Exception e) {
            ConsoleColors.printError("Error: " + e.getMessage());
        }
        pause();
    }
    
    private void createIndexes() {
        ConsoleColors.printStep("Creating indexes...");
        try {
            // TODO: Implement index creation
            ConsoleColors.printSuccess("Indexes created successfully!");
        } catch (Exception e) {
            ConsoleColors.printError("Error: " + e.getMessage());
        }
        pause();
    }
    
    private void createPartitions() {
        ConsoleColors.printStep("Creating partitions...");
        try {
            // TODO: Implement partition creation
            ConsoleColors.printSuccess("Partitions created successfully!");
        } catch (Exception e) {
            ConsoleColors.printError("Error: " + e.getMessage());
        }
        pause();
    }
    
// In ConsoleInterface.java
private void dropEntireSchema() {
    ConsoleColors.printHeader("💀 DROP ENTIRE SCHEMA");
    ConsoleColors.printWarning("THIS IS A DESTRUCTIVE OPERATION!");
    ConsoleColors.printError("All tables, data, indexes, and partitions will be PERMANENTLY deleted.");
    
    if (confirmAction("Are you ABSOLUTELY sure you want to drop the entire schema?", true)) {
        try {
            // Pass the scanner to the schema generator
            schemaGenerator.dropEntireSchemaWithVerification(scanner);
            ConsoleColors.printSuccess("Schema dropped successfully!");
        } catch (SQLException e) {
            ConsoleColors.printError("Error dropping schema: " + e.getMessage());
        }
    }
    pause();
}

    private void deleteAllData() {
        ConsoleColors.printHeader("🗑️ DELETE ALL DATA");
        ConsoleColors.printWarning("This will delete ALL data but keep the schema structure.");
        ConsoleColors.printError("This action cannot be undone!");
        
        if (confirmAction("Delete all data from all tables?", true)) {
            ConsoleColors.printStep("Deleting all data...");
            
            try {
                // Disable auto-commit for transaction
                dbManager.getConnection().setAutoCommit(false);
                
                // Delete in reverse order of dependencies
                String[] deleteStatements = {
                    "DELETE FROM wicket_fielder",
                    "DELETE FROM delivery_extra",
                    "DELETE FROM wicket",
                    "DELETE FROM delivery",
                    "DELETE FROM [over]",
                    "DELETE FROM powerplay",
                    "DELETE FROM innings_target",
                    "DELETE FROM innings",
                    "DELETE FROM match_team",
                    "DELETE FROM match_player",
                    "DELETE FROM match_official",
                    "DELETE FROM player_of_match",
                    "DELETE FROM toss",
                    "DELETE FROM outcome",
                    "DELETE FROM match",
                    // summary tables
                    "DELETE FROM player_season_batting",
                    "DELETE FROM player_season_bowling",
                    "DELETE FROM team_season_record",
                    "DELETE FROM player_season_awards",
                    "DELETE FROM season_champion",
                    // lookup tables 
                    "DELETE FROM team",
                    "DELETE FROM venue",
                    "DELETE FROM person",
                    "DELETE FROM wicket_type",
                    "DELETE FROM extra_type",
                    "DELETE FROM season"
                };
                
                int totalDeleted = 0;
                
                try (Statement stmt = dbManager.getConnection().createStatement()) {
                    for (String sql : deleteStatements) {
                        try {
                            int rowsAffected = stmt.executeUpdate(sql);
                            if (rowsAffected > 0) {
                                String tableName = sql.replace("DELETE FROM ", "");
                                ConsoleColors.printSuccess("    ✓ Deleted " + rowsAffected + " rows from " + tableName);
                                totalDeleted += rowsAffected;
                            }
                        } catch (SQLException e) {
                            // Table might not exist or is already empty
                            if (!e.getMessage().contains("does not exist")) {
                                ConsoleColors.printWarning("    ⚠ Could not delete from " + sql.replace("DELETE FROM ", "") + ": " + e.getMessage());
                            }
                        }
                    }
                    
                    // Commit the transaction
                    dbManager.getConnection().commit();
                    dbManager.getConnection().setAutoCommit(true);
                    
                    ConsoleColors.printSuccess("\n✓ All data deleted successfully!");
                    ConsoleColors.printInfo("Total rows deleted: " + totalDeleted);
                    
                    // Reset sequences/identity if needed (SQL Server)
                    resetIdentityColumns();
                    
                } catch (SQLException e) {
                    // Rollback on error
                    dbManager.getConnection().rollback();
                    dbManager.getConnection().setAutoCommit(true);
                    ConsoleColors.printError("Error deleting data: " + e.getMessage());
                    throw e;
                }
                
            } catch (SQLException e) {
                ConsoleColors.printError("Failed to delete data: " + e.getMessage());
                e.printStackTrace();
            }
            
            pause();
        }
    }

    /**
     * Reset identity columns to start from 1 again 
     */
    private void resetIdentityColumns() {
        ConsoleColors.printStep("Resetting identity columns...");
        
        String[] identityTables = {
            "match", "innings", "[over]", "delivery", "wicket", 
            "powerplay", "team", "venue", "wicket_type", "extra_type"
        };
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            for (String table : identityTables) {
                try {
                    // Check if table exists and has identity column
                    String checkSql = "SELECT COUNT(*) FROM information_schema.columns " +
                                    "WHERE table_name = '" + table.replace("[", "").replace("]", "") + 
                                    "' AND is_identity = 'YES'";
                    ResultSet rs = stmt.executeQuery(checkSql);
                    if (rs.next() && rs.getInt(1) > 0) {
                        // Reset identity column
                        stmt.executeUpdate("DBCC CHECKIDENT ('" + table + "', RESEED, 0)");
                        ConsoleColors.printInfo("    ✓ Reset identity for: " + table);
                    }
                } catch (SQLException e) {
                    // Table might not exist or doesn't have identity
                    // Ignore
                }
            }
        } catch (SQLException e) {
            ConsoleColors.printWarning("Could not reset all identity columns: " + e.getMessage());
        }
    }
    private void listAllTables() {
        try {
            schemaGenerator.listAllTables();
        } catch (SQLException e) {
            ConsoleColors.printError("Error listing tables: " + e.getMessage());
        }
        pause();
    }
    
    private void showDatabaseStats() {
        ConsoleColors.printHeader("📊 DATABASE STATISTICS");
        try {
            int tableCount = schemaGenerator.getTableCount();
            ConsoleColors.printInfo("Total Tables: " + tableCount);
            // TODO: Add more statistics
        } catch (SQLException e) {
            ConsoleColors.printError("Error getting stats: " + e.getMessage());
        }
        pause();
    }
    
    // ==================== UTILITY METHODS ====================
    private boolean confirmAction(String message, boolean isDangerous) {
        if (isDangerous) {
            ConsoleColors.printWarning(message);
            System.out.print(ConsoleColors.RED + "Type 'CONFIRM' to proceed: " + ConsoleColors.RESET);
        } else {
            System.out.print(ConsoleColors.YELLOW + message + " (y/n): " + ConsoleColors.RESET);
            String response = scanner.nextLine().toLowerCase();
            return response.equals("y") || response.equals("yes");
        }
        
        String confirmation = scanner.nextLine();
        return confirmation.equals("CONFIRM");
    }
    
    private void pause() {
        System.out.print("\n" + ConsoleColors.CYAN + "Press Enter to continue..." + ConsoleColors.RESET);
        scanner.nextLine();
    }
    
    public void shutdown() {
        dbManager.closeConnection();
        scanner.close();
    }
}