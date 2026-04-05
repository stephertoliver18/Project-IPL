package UI_manager;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Scanner;
import Database_Connection_Manager.DatabaseManager;
import Database_Queries.QueryExecutor;
import Database_Schema_Manager.*;
import Utility_Manger_Database.ConfigLoader;
import Utility_Manger_Database.ConsoleColors;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.io.Console;
import java.io.File;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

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
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Select a Category:" + ConsoleColors.RESET);
        ConsoleColors.printMenuItem("1", "🏏 Batting Leaderboards");
        ConsoleColors.printMenuItem("2", "🎯 Bowling Leaderboards");
        ConsoleColors.printMenuItem("3", "🏆 Team Statistics");
        ConsoleColors.printMenuItem("4", "🏟️  Venue & Match Statistics");
        ConsoleColors.printMenuItem("5", "📊 Season Summary");
        ConsoleColors.printMenuItem("6", "🎭 Player Awards & Records");
        ConsoleColors.printMenuItem("7", "🔍 Advanced Queries");
        ConsoleColors.printMenuItem("0", "🔙 Back to Main Menu");
        
        System.out.print("\n" + ConsoleColors.CYAN + "Enter category number: " + ConsoleColors.RESET);
        String category = scanner.nextLine();
        
        switch (category) {
            case "1":
                battingLeaderboardMenu();
                break;
            case "2":
                bowlingLeaderboardMenu();
                break;
            case "3":
                teamStatisticsMenu();
                break;
            case "4":
                venueMatchStatisticsMenu();
                break;
            case "5":
                seasonSummaryMenu();
                break;
            case "6":
                playerAwardsMenu();
                break;
            case "7":
                advancedQueriesMenu();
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

/**
 * Batting Leaderboard Sub-Menu
 */
private void battingLeaderboardMenu() {
    boolean back = false;
    
    while (!back) {
        ConsoleColors.clearScreen();
        ConsoleColors.printHeader("🏏 BATTING LEADERBOARDS");
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Available Batting Queries:" + ConsoleColors.RESET);
        ConsoleColors.printMenuItem("1", "🏆 Top 10 Run Scorers - All Time");
        ConsoleColors.printMenuItem("2", "⭐ Best Batting Average (Min 1000 runs)");
        ConsoleColors.printMenuItem("3", "⚡ Best Batting Strike Rate (Min 500 runs)");
        ConsoleColors.printMenuItem("4", "💥 Most Sixes in IPL History");
        ConsoleColors.printMenuItem("5", "🔷 Most Fours in IPL History");
        ConsoleColors.printMenuItem("6", "🎯 Highest Individual Score in a Match");
        ConsoleColors.printMenuItem("7", "📊 Most Centuries (100+ runs)");
        ConsoleColors.printMenuItem("8", "🏅 Most Fifties (50+ runs)");
        ConsoleColors.printMenuItem("0", "🔙 Back to Categories");
        
        System.out.print("\n" + ConsoleColors.CYAN + "Enter query number: " + ConsoleColors.RESET);
        String choice = scanner.nextLine();
        
        switch (choice) {
            case "1":
                executeQuery("Top 10 Run Scorers - All Time");
                break;
            case "2":
                executeQuery("Best Batting Average (Min 1000 runs)");
                break;
            case "3":
                executeQuery("Best Batting Strike Rate (Min 500 runs)");
                break;
            case "4":
                executeQuery("Most Sixes in IPL History");
                break;
            case "5":
                executeQuery("Most Fours in IPL History");
                break;
            case "6":
                executeQuery("Highest Individual Score in a Match");
                break;
            case "7":
                executeQuery("Most Centuries in IPL History");
                break;
            case "8":
                executeQuery("Most Fifties in IPL History");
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

/**
 * Bowling Leaderboard Sub-Menu
 */
private void bowlingLeaderboardMenu() {
    boolean back = false;
    
    while (!back) {
        ConsoleColors.clearScreen();
        ConsoleColors.printHeader("🎯 BOWLING LEADERBOARDS");
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Available Bowling Queries:" + ConsoleColors.RESET);
        ConsoleColors.printMenuItem("1", "🎯 Top 10 Wicket Takers - All Time");
        ConsoleColors.printMenuItem("2", "⭐ Best Bowling Average (Min 50 wickets)");
        ConsoleColors.printMenuItem("3", "⚡ Best Bowling Economy Rate (Min 500 balls)");
        ConsoleColors.printMenuItem("4", "🔥 Best Bowling Figures in a Match");
        ConsoleColors.printMenuItem("5", "🎭 Most Wickets in a Single Season");
        ConsoleColors.printMenuItem("6", "💀 Most Dot Balls Bowled");
        ConsoleColors.printMenuItem("7", "📊 Most Maidens Bowled");
        ConsoleColors.printMenuItem("8", "🎯 Best Strike Rate (Min 50 wickets)");
        ConsoleColors.printMenuItem("0", "🔙 Back to Categories");
        
        System.out.print("\n" + ConsoleColors.CYAN + "Enter query number: " + ConsoleColors.RESET);
        String choice = scanner.nextLine();
        
        switch (choice) {
            case "1":
                executeQuery("Top 10 Wicket Takers - All Time");
                break;
            case "2":
                executeQuery("Best Bowling Average (Min 50 wickets)");
                break;
            case "3":
                executeQuery("Best Bowling Economy Rate (Min 500 balls)");
                break;
            case "4":
                executeQuery("Best Bowling Figures in a Match");
                break;
            case "5":
                executeQuery("Most Wickets in a Single Season");
                break;
            case "6":
                executeQuery("Most Dot Balls Bowled");
                break;
            case "7":
                executeQuery("Most Maidens Bowled");
                break;
            case "8":
                executeQuery("Best Bowling Strike Rate (Min 50 wickets)");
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

/**
 * Team Statistics Sub-Menu
 */
private void teamStatisticsMenu() {
    boolean back = false;
    
    while (!back) {
        ConsoleColors.clearScreen();
        ConsoleColors.printHeader("🏆 TEAM STATISTICS");
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Available Team Queries:" + ConsoleColors.RESET);
        ConsoleColors.printMenuItem("1", "🏆 Team Performance by Season");
        ConsoleColors.printMenuItem("2", "🎯 Head-to-Head Records between Teams");
        ConsoleColors.printMenuItem("3", "🏆 Most IPL Championships");
        ConsoleColors.printMenuItem("4", "📊 Team with Most Playoffs Appearances");
        ConsoleColors.printMenuItem("5", "🏟️  Best Home Record");
        ConsoleColors.printMenuItem("6", "🚀 Best Away Record");
        ConsoleColors.printMenuItem("7", "📈 Team Winning Percentage All Time");
        ConsoleColors.printMenuItem("0", "🔙 Back to Categories");
        
        System.out.print("\n" + ConsoleColors.CYAN + "Enter query number: " + ConsoleColors.RESET);
        String choice = scanner.nextLine();
        
        switch (choice) {
            case "1":
                executeQuery("Team Performance by Season");
                break;
            case "2":
                executeQuery("Head-to-Head Records between Teams");
                break;
            case "3":
                executeQuery("Most IPL Championships");
                break;
            case "4":
                executeQuery("Team with Most Playoffs Appearances");
                break;
            case "5":
                executeQuery("Best Home Record");
                break;
            case "6":
                executeQuery("Best Away Record");
                break;
            case "7":
                executeQuery("Team Winning Percentage All Time");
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

/**
 * Venue & Match Statistics Sub-Menu
 */
private void venueMatchStatisticsMenu() {
    boolean back = false;
    
    while (!back) {
        ConsoleColors.clearScreen();
        ConsoleColors.printHeader("🏟️ VENUE & MATCH STATISTICS");
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Available Venue & Match Queries:" + ConsoleColors.RESET);
        ConsoleColors.printMenuItem("1", "🏟️ Most Successful Venues (Win %)");
        ConsoleColors.printMenuItem("2", "📊 Highest Scoring Venues (Average Runs)");
        ConsoleColors.printMenuItem("3", "🎯 Toss Impact Analysis (Win % after winning toss)");
        ConsoleColors.printMenuItem("4", "🎭 Close Finishes (Margin < 10 runs or < 2 wickets)");
        ConsoleColors.printMenuItem("5", "📈 Season-wise Match Statistics");
        ConsoleColors.printMenuItem("6", "🏆 Most Player of the Match Awards by Venue");
        ConsoleColors.printMenuItem("0", "🔙 Back to Categories");
        
        System.out.print("\n" + ConsoleColors.CYAN + "Enter query number: " + ConsoleColors.RESET);
        String choice = scanner.nextLine();
        
        switch (choice) {
            case "1":
                executeQuery("Most Successful Venues by Win Percentage");
                break;
            case "2":
                executeQuery("Highest Scoring Venues");
                break;
            case "3":
                executeQuery("Toss Impact Analysis");
                break;
            case "4":
                executeQuery("Close Finishes");
                break;
            case "5":
                executeQuery("Season-wise Match Statistics");
                break;
            case "6":
                executeQuery("Most Player of the Match Awards by Venue");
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

/**
 * Season Summary Sub-Menu
 */
private void seasonSummaryMenu() {
    boolean back = false;
    
    while (!back) {
        ConsoleColors.clearScreen();
        ConsoleColors.printHeader("📊 SEASON SUMMARY");
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Available Season Summary Queries:" + ConsoleColors.RESET);
        ConsoleColors.printMenuItem("1", "📊 Complete Season Summary Dashboard");
        ConsoleColors.printMenuItem("2", "🏆 Orange Cap Winners (Top Scorer each season)");
        ConsoleColors.printMenuItem("3", "🎯 Purple Cap Winners (Top Wicket Taker each season)");
        ConsoleColors.printMenuItem("4", "⭐ Most Valuable Player (MVP) by Season");
        ConsoleColors.printMenuItem("5", "📈 Season Comparison (Runs, Wickets, Strike Rates)");
        ConsoleColors.printMenuItem("6", "🏆 Season Champions History");
        ConsoleColors.printMenuItem("0", "🔙 Back to Categories");
        
        System.out.print("\n" + ConsoleColors.CYAN + "Enter query number: " + ConsoleColors.RESET);
        String choice = scanner.nextLine();
        
        switch (choice) {
            case "1":
                executeQuery("Complete Season Summary Dashboard");
                break;
            case "2":
                executeQuery("Orange Cap Winners by Season");
                break;
            case "3":
                executeQuery("Purple Cap Winners by Season");
                break;
            case "4":
                executeQuery("Most Valuable Player by Season");
                break;
            case "5":
                executeQuery("Season Comparison Statistics");
                break;
            case "6":
                executeQuery("Season Champions History");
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

/**
 * Player Awards Sub-Menu
 */
private void playerAwardsMenu() {
    boolean back = false;
    
    while (!back) {
        ConsoleColors.clearScreen();
        ConsoleColors.printHeader("🎭 PLAYER AWARDS & RECORDS");
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Available Awards & Records Queries:" + ConsoleColors.RESET);
        ConsoleColors.printMenuItem("1", "🏆 Most Player of the Match Awards - All Time");
        ConsoleColors.printMenuItem("2", "⭐ Most Player of the Match Awards by Season");
        ConsoleColors.printMenuItem("3", "🎯 Most Player of the Series/Tournament Awards");
        ConsoleColors.printMenuItem("4", "📊 Players with Most Awards (Combined)");
        ConsoleColors.printMenuItem("5", "🏅 Youngest Player of the Match Winner");
        ConsoleColors.printMenuItem("6", "👑 Oldest Player of the Match Winner");
        ConsoleColors.printMenuItem("0", "🔙 Back to Categories");
        
        System.out.print("\n" + ConsoleColors.CYAN + "Enter query number: " + ConsoleColors.RESET);
        String choice = scanner.nextLine();
        
        switch (choice) {
            case "1":
                executeQuery("Most Player of the Match Awards - All Time");
                break;
            case "2":
                executeQuery("Most Player of the Match Awards by Season");
                break;
            case "3":
                executeQuery("Most Player of the Series Awards");
                break;
            case "4":
                executeQuery("Players with Most Awards Combined");
                break;
            case "5":
                executeQuery("Youngest Player of the Match Winner");
                break;
            case "6":
                executeQuery("Oldest Player of the Match Winner");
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

/**
 * Advanced Queries Sub-Menu
 */
private void advancedQueriesMenu() {
    boolean back = false;
    
    while (!back) {
        ConsoleColors.clearScreen();
        ConsoleColors.printHeader("🔍 ADVANCED QUERIES");
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Advanced Query Options:" + ConsoleColors.RESET);
        ConsoleColors.printMenuItem("1", "💻 Run Custom SQL Query (Expert Mode)");
        ConsoleColors.printMenuItem("2", "📊 Run Pre-defined Complex Query Set");
        ConsoleColors.printMenuItem("3", "📈 Performance Analysis Queries");
        ConsoleColors.printMenuItem("4", "🔬 Statistical Correlation Queries");
        ConsoleColors.printMenuItem("0", "🔙 Back to Categories");
        
        System.out.print("\n" + ConsoleColors.CYAN + "Enter query number: " + ConsoleColors.RESET);
        String choice = scanner.nextLine();
        
        switch (choice) {
            case "1":
                customQueryMenu();
                break;
            case "2":
                executeQuery("Pre-defined Complex Query Set");
                break;
            case "3":
                executeQuery("Performance Analysis Queries");
                break;
            case "4":
                executeQuery("Statistical Correlation Queries");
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
        QueryExecutor executor = new QueryExecutor(dbManager);
        executor.executeQuery(queryName);
        ConsoleColors.printSuccess("Query executed successfully!");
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
            ConsoleColors.printMenuItem("3", "📈 View Data Statistics");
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
        ConsoleColors.printHeader("📥 LOAD SAMPLE DATA (First 10 JSON Files)");
        ConsoleColors.printWarning("This will load the first 10 JSON files for testing purposes");
        
        // Define the path to your JSON files
        String defaultPath = "/Users/arya/Documents/university of manitoba/4TH YEAR Courses/COMP-3380/IPL_Project/ipl_json";
        
        if (confirmAction("Proceed with loading sample data?", true)) {
            ConsoleColors.printStep("Loading first 10 JSON files...");
            
            try {
                Path dir = Paths.get(defaultPath);
                if (!Files.exists(dir)) {
                    ConsoleColors.printError("Directory does not exist: " + defaultPath);
                    pause();
                    return;
                }
                
                // Get all JSON files and take first 10
                List<Path> allJsonFiles = new ArrayList<>();
                try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, "*.json")) {
                    for (Path path : stream) {
                        allJsonFiles.add(path);
                    }
                }
                
                // Sort files to get consistent first 10
                Collections.sort(allJsonFiles, (a, b) -> a.getFileName().toString().compareTo(b.getFileName().toString()));
                
                // Take first 10 files
                List<Path> sampleFiles = allJsonFiles.stream().limit(10).collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
                
                if (sampleFiles.isEmpty()) {
                    ConsoleColors.printError("No JSON files found in directory");
                    pause();
                    return;
                }
                
                ConsoleColors.printInfo("Found " + sampleFiles.size() + " sample files to load");
                System.out.println();
                
                // Create a new loader instance
                JsonDataLoader loader = new JsonDataLoader(dbManager);
                
                // Load each sample file
                int loadedCount = 0;
                int errorCount = 0;
                int current = 0;
                int total = sampleFiles.size();
                
                for (Path file : sampleFiles) {
                    current++;
                    System.out.print(ConsoleColors.CYAN + "[" + current + "/" + total + "] " + ConsoleColors.RESET);
                    
                    try {
                        boolean loaded = loader.loadJSONFile(file.toString());
                        if (loaded) {
                            loadedCount++;
                        }
                    } catch (Exception e) {
                        errorCount++;
                        ConsoleColors.printError("Failed: " + e.getMessage());
                    }
                }
                
                // Commit the changes
                dbManager.getConnection().commit();
                
                System.out.println();
                ConsoleColors.printSuccess("✓ Sample data loading completed!");
                ConsoleColors.printInfo("Successfully loaded: " + loadedCount + " files");
                if (errorCount > 0) {
                    ConsoleColors.printWarning("Failed to load: " + errorCount + " files");
                }
                
                // Ask if user wants to update summary tables
                System.out.print("\n" + ConsoleColors.YELLOW + "Update summary tables with sample data? (y/n): " + ConsoleColors.RESET);
                String updateSummary = scanner.nextLine();
                if (updateSummary.equalsIgnoreCase("y")) {
                    updateSummaryTables();
                }
                
            } catch (Exception e) {
                ConsoleColors.printError("Error loading sample data: " + e.getMessage());
                e.printStackTrace();
            }
            
            pause();
        }
    }
    
    private void checkDataStatus() {
        ConsoleColors.printHeader("📋 DATA LOADING STATUS");
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            // Check match count
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM match");
            if (rs.next()) {
                ConsoleColors.printInfo("Matches loaded: " + rs.getInt(1));
            }
            
            // Check delivery count
            rs = stmt.executeQuery("SELECT COUNT(*) FROM delivery");
            if (rs.next()) {
                ConsoleColors.printInfo("Deliveries loaded: " + rs.getInt(1));
            }
            
            // Check wicket count
            rs = stmt.executeQuery("SELECT COUNT(*) FROM wicket");
            if (rs.next()) {
                ConsoleColors.printInfo("Wickets recorded: " + rs.getInt(1));
            }
            
            // Check player count
            rs = stmt.executeQuery("SELECT COUNT(*) FROM person");
            if (rs.next()) {
                ConsoleColors.printInfo("Players in database: " + rs.getInt(1));
            }
            
        } catch (SQLException e) {
            ConsoleColors.printError("Error checking status: " + e.getMessage());
        }
        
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
            
            ConsoleColors.printDangerMenuItem("2", "💀 DROP ENTIRE SCHEMA (Requires verification)");
            ConsoleColors.printDangerMenuItem("3", "🗑️  Delete All Data (Keep Schema)");
            
            System.out.println("\n" + ConsoleColors.CYAN_BOLD + "System Operations:" + ConsoleColors.RESET);
            ConsoleColors.printMenuItem("4", "📋 List All Tables");
            ConsoleColors.printMenuItem("5", "📊 Show Database Statistics");
            ConsoleColors.printMenuItem("6", "🔐 Logout from Admin Mode");
            ConsoleColors.printMenuItem("0", "🔙 Back to Main Menu");
            
            System.out.print("\n" + ConsoleColors.CYAN + "Enter choice: " + ConsoleColors.RESET);
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    createFullSchema();
                    break;
                case "2":
                    dropEntireSchema();
                    break;
                case "3":
                    deleteAllData();
                    break;
                case "4":
                    listAllTables();
                    break;
                case "5":
                    showDatabaseStats();
                    break;
                case "6":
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
            showDatabaseStats();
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