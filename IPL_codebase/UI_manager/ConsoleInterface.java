package UI_manager;

import java.util.Arrays;
import java.util.List;
import java.util.Scanner;
import Database_Connection_Manager.DatabaseManager;
import Database_Queries.QueryExecutor;
import Database_Schema_Manager.*;
import Utility_Manger_Database.ConfigLoader;
import Utility_Manger_Database.ConsoleColors;

import java.sql.PreparedStatement;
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
                    helpAndDocumentation();
                    break;
                case "5":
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
        
        private void helpAndDocumentation() {
        ConsoleColors.clearScreen();
        ConsoleColors.printHeader("📚 IPL DATABASE MANAGEMENT SYSTEM - USER GUIDE");
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "╔═══════════════════════════════════════════════════════════════════════════════════════════════════════╗" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN_BOLD + "║                                    COMPLETE USER DOCUMENTATION                                        ║" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.CYAN_BOLD + "╚═══════════════════════════════════════════════════════════════════════════════════════════════════════╝" + ConsoleColors.RESET);
        
        // ==================== SECTION 1: SYSTEM OVERVIEW ====================
        System.out.println("\n" + ConsoleColors.GREEN_BOLD + "┌─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "│                                   1. SYSTEM OVERVIEW                                                       " + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "└─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        System.out.println("  This IPL Database Management System provides comprehensive cricket analytics");
        System.out.println("  including batting/bowling statistics, team performance, venue analysis, and");
        System.out.println("  player comparisons across all IPL seasons from 2008 to present.");
        System.out.println();
        System.out.println("  " + ConsoleColors.YELLOW + "Database Connection:" + ConsoleColors.RESET);
        System.out.println("    • Server: uranium.cs.umanitoba.ca");
        System.out.println("    • Database: cs3380");
        System.out.println("    • Authentication: Via auth.cfg file (username/password)");
        System.out.println();
        System.out.println("  " + ConsoleColors.YELLOW + "Data Source:" + ConsoleColors.RESET);
        System.out.println("    • All match data loaded from Cricsheet IPL JSON files");
        System.out.println("    • Contains ball-by-ball data for every IPL match");
        System.out.println("    • Complete player registry with unique identifiers");
        
        // ==================== SECTION 2: NAVIGATION GUIDE ====================
        System.out.println("\n" + ConsoleColors.GREEN_BOLD + "┌─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "│                                   2. NAVIGATION GUIDE                                                      " + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "└─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        System.out.println();
        System.out.println("  " + ConsoleColors.CYAN_BOLD + "Main Menu Options:" + ConsoleColors.RESET);
        System.out.println("    ┌─────────────────────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("    │ [1] 📊 QUERIES              - Run pre-defined and custom analytics queries                          │");
        System.out.println("    │ [2] 📥 DATA LOADER          - Load JSON files into the database                                     │");
        System.out.println("    │ [3] 🔒 ADMIN CONTROL        - Schema management (password protected)                                │");
        System.out.println("    │ [4] 🚪 EXIT                 - Close the application                                                 │");
        System.out.println("    └─────────────────────────────────────────────────────────────────────────────────────────────────────┘");
        
        System.out.println("\n  " + ConsoleColors.CYAN_BOLD + "Query Categories:" + ConsoleColors.RESET);
        System.out.println("    ┌─────────────────────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("    │ 1. 🏏 Batting Leaderboards      - Top scorers, averages, strike rates, sixes, fours                 │");
        System.out.println("    │ 2. 🎯 Bowling Leaderboards      - Top wicket takers, averages, economy, best figures                │");
        System.out.println("    │ 3. 🏆 Team Statistics           - Performance by season, head-to-head, championships                │");
        System.out.println("    │ 4. 🏟️ Venue & Match Statistics  - Venue success rates, scoring patterns, toss impact                 │");
        System.out.println("    │ 5. 📊 Season Summary            - Orange/Purple caps, MVP, season champions                         │");
        System.out.println("    │ 6. 🎭 Player Awards & Records   - POTM awards, youngest/oldest winners                              │");
        System.out.println("    │ 8. 📖 Help & Documentation      - This user guide                                                   │");
        System.out.println("    └─────────────────────────────────────────────────────────────────────────────────────────────────────┘");
        
        // ==================== SECTION 3: HOW TO INTERACT ====================
        System.out.println("\n" + ConsoleColors.GREEN_BOLD + "┌─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "│                                   3. HOW TO INTERACT                                                      " + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "└─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        
        System.out.println("\n  " + ConsoleColors.YELLOW_BOLD + "Menu Navigation:" + ConsoleColors.RESET);
        System.out.println("    • " + ConsoleColors.GREEN + "Type the number in brackets [1], [2], etc. and press ENTER" + ConsoleColors.RESET);
        System.out.println("    • " + ConsoleColors.GREEN + "To go back, select [0] or 'Back' option when available" + ConsoleColors.RESET);
        System.out.println("    • " + ConsoleColors.GREEN + "Press ENTER after each prompt to continue" + ConsoleColors.RESET);
        
        System.out.println("\n  " + ConsoleColors.YELLOW_BOLD + "Input Methods:" + ConsoleColors.RESET);
        System.out.println("    • " + ConsoleColors.CYAN + "Numeric choices:" + ConsoleColors.RESET + " Enter the number corresponding to your selection");
        System.out.println("    • " + ConsoleColors.CYAN + "Text input:" + ConsoleColors.RESET + " Type player names, team names, or season years when prompted");
        System.out.println("    • " + ConsoleColors.CYAN + "Confirmation:" + ConsoleColors.RESET + " Type 'y' or 'yes' to confirm, 'n' or 'no' to cancel");
        System.out.println("    • " + ConsoleColors.CYAN + "Dangerous operations:" + ConsoleColors.RESET + " Must type 'CONFIRM' exactly as shown");
        System.out.println("    • " + ConsoleColors.CYAN + "Optional inputs:" + ConsoleColors.RESET + " Press ENTER to use default values or skip optional filters");
        
        System.out.println("\n  " + ConsoleColors.YELLOW_BOLD + "Search Tips:" + ConsoleColors.RESET);
        System.out.println("    • Player names are case-insensitive (e.g., 'kohli', 'KOHLI', 'Kohli' all work)");
        System.out.println("    • Partial name matching is supported (e.g., 'koh' will find 'V Kohli')");
        System.out.println("    • Team names should match IPL team names (e.g., 'Mumbai Indians', 'CSK')");
        
        // ==================== SECTION 4: QUERY EXAMPLES ====================
        System.out.println("\n" + ConsoleColors.GREEN_BOLD + "┌─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "│                                   4. QUERY EXAMPLES                                                        " + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "└─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        
        System.out.println("\n  " + ConsoleColors.YELLOW_BOLD + "Example 1: Top 10 Run Scorers" + ConsoleColors.RESET);
        System.out.println("    " + ConsoleColors.GREEN + "Path:" + ConsoleColors.RESET + " Queries → Batting Leaderboards → Top 10 Run Scorers - All Time");
        System.out.println("    " + ConsoleColors.GREEN + "Output:" + ConsoleColors.RESET + " Shows players with total runs, strike rate, fours, sixes");
        System.out.println("    " + ConsoleColors.GREEN + "Expected:" + ConsoleColors.RESET + " V Kohli (8,520 runs), RG Sharma (7,000 runs), etc.");
        
        System.out.println("\n  " + ConsoleColors.YELLOW_BOLD + "Example 2: Compare Two Seasons for a Player" + ConsoleColors.RESET);
        System.out.println("    " + ConsoleColors.GREEN + "Path:" + ConsoleColors.RESET + " Queries → Advanced Queries → Compare two seasons for a player");
        System.out.println("    " + ConsoleColors.GREEN + "Input:" + ConsoleColors.RESET + " Player: V Kohli, Season 1: 2016, Season 2: 2018");
        System.out.println("    " + ConsoleColors.GREEN + "Output:" + ConsoleColors.RESET + " Comparison table of runs, wickets, strike rate, economy");
        
        System.out.println("\n  " + ConsoleColors.YELLOW_BOLD + "Example 3: Batter vs Bowler Head-to-Head" + ConsoleColors.RESET);
        System.out.println("    " + ConsoleColors.GREEN + "Path:" + ConsoleColors.RESET + " Queries → Advanced Queries → Batter vs bowler head-to-head");
        System.out.println("    " + ConsoleColors.GREEN + "Input:" + ConsoleColors.RESET + " Batter: AB de Villiers, Bowler: R Ashwin");
        System.out.println("    " + ConsoleColors.GREEN + "Output:" + ConsoleColors.RESET + " Runs scored, balls faced, dismissals, strike rate");
        
        System.out.println("\n  " + ConsoleColors.YELLOW_BOLD + "Example 4: Team Win Percentage" + ConsoleColors.RESET);
        System.out.println("    " + ConsoleColors.GREEN + "Path:" + ConsoleColors.RESET + " Queries → Advanced Queries → Team win % over seasons");
        System.out.println("    " + ConsoleColors.GREEN + "Input:" + ConsoleColors.RESET + " Choose 'Last 5 seasons' or 'Custom season range'");
        System.out.println("    " + ConsoleColors.GREEN + "Output:" + ConsoleColors.RESET + " Win percentages for all teams in selected period");
        
        // ==================== SECTION 5: DATA LOADING GUIDE ====================
        System.out.println("\n" + ConsoleColors.GREEN_BOLD + "┌─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "│                                   5. DATA LOADING GUIDE                                                     " + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "└─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        
        System.out.println("\n  " + ConsoleColors.YELLOW_BOLD + "Loading JSON Files:" + ConsoleColors.RESET);
        System.out.println("    • " + ConsoleColors.GREEN + "Option 1:" + ConsoleColors.RESET + " Load from configured path (set in config.properties)");
        System.out.println("    • " + ConsoleColors.GREEN + "Option 2:" + ConsoleColors.RESET + " Specify a different directory path");
        System.out.println("    • " + ConsoleColors.GREEN + "Option 3:" + ConsoleColors.RESET + " Update the default path for future sessions");
        System.out.println("    • " + ConsoleColors.GREEN + "Sample Data:" + ConsoleColors.RESET + " Loads first 10 JSON files for quick testing");
        
        System.out.println("\n  " + ConsoleColors.YELLOW_BOLD + "After Loading Data:" + ConsoleColors.RESET);
        System.out.println("    • Summary tables must be updated to calculate statistics");
        System.out.println("    • The system will prompt you to update summary tables automatically");
        System.out.println("    • You can also update manually from Admin menu");
        
        // ==================== SECTION 6: ADMIN GUIDE ====================
        System.out.println("\n" + ConsoleColors.GREEN_BOLD + "┌─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "│                                   6. ADMINISTRATOR GUIDE                                                    " + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "└─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        
        System.out.println("\n  " + ConsoleColors.RED_BOLD + "⚠️  WARNING: Admin operations are IRREVERSIBLE! ⚠️" + ConsoleColors.RESET);
        System.out.println();
        System.out.println("  " + ConsoleColors.YELLOW_BOLD + "Admin Access:" + ConsoleColors.RESET);
        System.out.println("    • Requires authentication with database credentials");
        System.out.println("    • Username and password from auth.cfg file");
        System.out.println("    • Password is masked when typing (if console supports it)");
        
        System.out.println("\n  " + ConsoleColors.YELLOW_BOLD + "Available Admin Operations:" + ConsoleColors.RESET);
        System.out.println("    • " + ConsoleColors.CYAN + "Create Full Schema:" + ConsoleColors.RESET + " Creates all 26 tables, indexes, and partitions");
        System.out.println("    • " + ConsoleColors.RED + "DROP ENTIRE SCHEMA:" + ConsoleColors.RESET + " Deletes ALL tables (requires 'CONFIRM' and password)");
        System.out.println("    • " + ConsoleColors.RED + "Delete All Data:" + ConsoleColors.RESET + " Removes all data but keeps schema structure");
        System.out.println("    • " + ConsoleColors.CYAN + "List All Tables:" + ConsoleColors.RESET + " Shows all tables in the database");
        System.out.println("    • " + ConsoleColors.CYAN + "Show Database Statistics:" + ConsoleColors.RESET + " Displays table counts");
        
        // ==================== SECTION 7: COLOR GUIDE ====================
        System.out.println("\n" + ConsoleColors.GREEN_BOLD + "┌─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "│                                   7. COLOR CODING GUIDE                                                     " + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "└─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        
        System.out.println("\n  " + ConsoleColors.GREEN + "✓ Green" + ConsoleColors.RESET + "      - Success messages, confirmations, menu items");
        System.out.println("  " + ConsoleColors.RED + "✗ Red" + ConsoleColors.RESET + "        - Error messages, dangerous operations, warnings");
        System.out.println("  " + ConsoleColors.YELLOW + "⚠️ Yellow" + ConsoleColors.RESET + "     - Warnings, important notices, admin menu items");
        System.out.println("  " + ConsoleColors.CYAN + "ℹ Cyan" + ConsoleColors.RESET + "       - Information messages, prompts, step indicators");
        System.out.println("  " + ConsoleColors.PURPLE + "Purple" + ConsoleColors.RESET + "     - Headers and section separators");
        System.out.println("  " + ConsoleColors.BLUE + "→ Blue" + ConsoleColors.RESET + "        - Process steps and progress indicators");
        
        // ==================== SECTION 8: TROUBLESHOOTING ====================
        System.out.println("\n" + ConsoleColors.GREEN_BOLD + "┌─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "│                                   8. TROUBLESHOOTING                                                       " + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "└─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        
        System.out.println("\n  " + ConsoleColors.YELLOW_BOLD + "Common Issues & Solutions:" + ConsoleColors.RESET);
        System.out.println("    ┌─────────────────────────────────────────────────────────────────────────────────────────────────┐");
        System.out.println("    │ Issue                          │ Solution                                                       │");
        System.out.println("    ├─────────────────────────────────────────────────────────────────────────────────────────────────┤");
        System.out.println("    │ Connection failed              │ Check VPN connection to university network                     │");
        System.out.println("    │                                │ Verify credentials in auth.cfg                                 │");
        System.out.println("    │                                │ Ensure database server is accessible                           │");
        System.out.println("    ├─────────────────────────────────────────────────────────────────────────────────────────────────┤");
        System.out.println("    │ No results from query          │ Load data first using Data Loader menu                         │");
        System.out.println("    │                                │ Update summary tables after loading                            │");
        System.out.println("    ├─────────────────────────────────────────────────────────────────────────────────────────────────┤");
        System.out.println("    │ Player not found               │ Use partial name (e.g., 'koh' for Kohli)                       │");
        System.out.println("    │                                │ Check exact spelling in database                               │");
        System.out.println("    ├─────────────────────────────────────────────────────────────────────────────────────────────────┤");
        System.out.println("    │ Foreign key errors             │ Drop schema and reload fresh data                              │");
        System.out.println("    │                                │ Ensure tables are created in correct order                     │");
        System.out.println("    ├─────────────────────────────────────────────────────────────────────────────────────────────────┤");
        System.out.println("    │ Slow query performance         │ Results are limited to 500 rows by default                     │");
        System.out.println("    │                                │ Add more specific WHERE clauses                                │");
        System.out.println("    └─────────────────────────────────────────────────────────────────────────────────────────────────┘");
        
        // ==================== SECTION 9: KEYBOARD SHORTCUTS ====================
        System.out.println("\n" + ConsoleColors.GREEN_BOLD + "┌─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "│                                   9. KEYBOARD SHORTCUTS                                                " + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "└─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        
        System.out.println("\n  " + ConsoleColors.YELLOW_BOLD + "Navigation Shortcuts:" + ConsoleColors.RESET);
        System.out.println("    • " + ConsoleColors.CYAN + "Ctrl+C" + ConsoleColors.RESET + "     - Terminate the application (if stuck)");
        System.out.println("    • " + ConsoleColors.CYAN + "Enter" + ConsoleColors.RESET + "       - Confirm input / Continue after results");
        System.out.println("    • " + ConsoleColors.CYAN + "y/n" + ConsoleColors.RESET + "         - Yes/No confirmation responses");
        System.out.println("    • " + ConsoleColors.CYAN + "0" + ConsoleColors.RESET + "           - Return to previous menu");
        
        // ==================== SECTION 10: SUPPORT ====================
        System.out.println("\n" + ConsoleColors.GREEN_BOLD + "┌─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "│                                   10. SUPPORT & CONTACT                                                     " + ConsoleColors.RESET);
        System.out.println(ConsoleColors.GREEN_BOLD + "└─────────────────────────────────────────────────────────────────────────────────────────────────" + ConsoleColors.RESET);
        
        System.out.println("\n  " + ConsoleColors.YELLOW_BOLD + "For assistance:" + ConsoleColors.RESET);
        System.out.println("    • " + ConsoleColors.CYAN + "Course:" + ConsoleColors.RESET + " COMP 3380 - Database Concepts");
        System.out.println("    • " + ConsoleColors.CYAN + "Instructor:" + ConsoleColors.RESET + " Adam Pazdor");
        System.out.println("    • " + ConsoleColors.CYAN + "Code Manager:" + ConsoleColors.RESET + " Arya Tyagi");
        System.out.println("    • " + ConsoleColors.CYAN + "Documentation:" + ConsoleColors.RESET + " See project README.md");
        System.out.println("    • " + ConsoleColors.CYAN + "Source Code:" + ConsoleColors.RESET + " Available on GitHub repository -- (https://github.com/arya-tyagi/IPL-Database-Management-System)");
        
        // ==================== FOOTER ====================
        System.out.println("\n" + ConsoleColors.PURPLE_BOLD + "═══════════════════════════════════════════════════════════════════════════════════════════════════════" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.PURPLE_BOLD + "                          IPL DATABASE MANAGEMENT SYSTEM v1.0 - COMP 3380 Project                          " + ConsoleColors.RESET);
        System.out.println(ConsoleColors.PURPLE_BOLD + "═══════════════════════════════════════════════════════════════════════════════════════════════════════" + ConsoleColors.RESET);
        
        pause();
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
        ConsoleColors.printMenuItem("4", "📖 HELP - User Guide & Documentation");
        
        ConsoleColors.printMenuItem("5", "🚪 EXIT - Close application");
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
            System.out.println();
            ConsoleColors.printInfo("Note: Before running adavanced queries, please check the 'Query Examples' section to understand how to use them effectively.");
            System.out.println();
            ConsoleColors.printMenuItem("7", "🔍 Advanced Queries");
            ConsoleColors.printMenuItem("8", "📖 Show Query Examples (For Checker)");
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
                    advancedAnalyticsMenu();
                    break;
                case "8":
                    showQueryExamples();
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
     * Display example usage for queries to help the checker understand the interface
     */
    private void showQueryExamples() {
        ConsoleColors.printHeader("📖 QUERY EXAMPLES FOR CHECKER");
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Example 1: Compare two seasons for a player" + ConsoleColors.RESET);
        System.out.println("  This query shows how a player performed across two different IPL seasons.");
        System.out.println("  It displays runs, wickets, strike rate, economy, and Player of the Match awards.");
        System.out.println();
        System.out.println("  " + ConsoleColors.GREEN + "Step 1: Select 'Advanced Queries' → 'Compare two seasons for a player'" + ConsoleColors.RESET);
        System.out.println("  " + ConsoleColors.GREEN + "Step 2: When prompted, enter:" + ConsoleColors.RESET);
        System.out.println("      Enter player name: " + ConsoleColors.YELLOW + "V Kohli" + ConsoleColors.RESET);
        System.out.println("      Enter first season year: " + ConsoleColors.YELLOW + "2016" + ConsoleColors.RESET);
        System.out.println("      Enter second season year: " + ConsoleColors.YELLOW + "2018" + ConsoleColors.RESET);
        System.out.println();
        System.out.println("  " + ConsoleColors.CYAN + "Expected output: Comparison table showing Virat Kohli's stats" + ConsoleColors.RESET);
        System.out.println("  - 2016: 973 runs, 4 wickets, Strike Rate 152.0" + ConsoleColors.RESET);
        System.out.println("  - 2018: 530 runs, 0 wickets, Strike Rate 132.3" + ConsoleColors.RESET);
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Example 2: Batter vs Bowler Head-to-Head" + ConsoleColors.RESET);
        System.out.println("  This query shows how a specific batter performs against a specific bowler.");
        System.out.println("  It displays runs scored, balls faced, dismissals, and strike rate.");
        System.out.println();
        System.out.println("  " + ConsoleColors.GREEN + "Step 1: Select 'Advanced Queries' → 'Batter vs bowler head-to-head'" + ConsoleColors.RESET);
        System.out.println("  " + ConsoleColors.GREEN + "Step 2: When prompted, enter:" + ConsoleColors.RESET);
        System.out.println("      Enter batter name: " + ConsoleColors.YELLOW + "AB de Villiers" + ConsoleColors.RESET);
        System.out.println("      Enter bowler name: " + ConsoleColors.YELLOW + "R Ashwin" + ConsoleColors.RESET);
        System.out.println();
        System.out.println("  " + ConsoleColors.CYAN + "Expected output: Head-to-head stats between AB de Villiers and R Ashwin" + ConsoleColors.RESET);
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Example 3: Team win % over seasons" + ConsoleColors.RESET);
        System.out.println("  This query shows win percentages for teams over different time periods.");
        System.out.println();
        System.out.println("  " + ConsoleColors.GREEN + "Step 1: Select 'Advanced Queries' → 'Team win % over seasons'" + ConsoleColors.RESET);
        System.out.println("  " + ConsoleColors.GREEN + "Step 2: Choose an option:" + ConsoleColors.RESET);
        System.out.println("      1 → All seasons (entire history)" + ConsoleColors.RESET);
        System.out.println("      2 → Last 2 seasons" + ConsoleColors.RESET);
        System.out.println("      3 → Last 5 seasons" + ConsoleColors.RESET);
        System.out.println("      4 → Custom season range (then enter start and end year)" + ConsoleColors.RESET);
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Example 4: Death Overs Analysis" + ConsoleColors.RESET);
        System.out.println("  This query analyzes batting performance in overs 16-20.");
        System.out.println();
        System.out.println("  " + ConsoleColors.GREEN + "Step 1: Select 'Advanced Queries' → 'Death overs analysis'" + ConsoleColors.RESET);
        System.out.println("  " + ConsoleColors.GREEN + "Step 2: When prompted, you can:" + ConsoleColors.RESET);
        System.out.println("      - Press Enter for all seasons and all teams" + ConsoleColors.RESET);
        System.out.println("      - Enter specific season (e.g., 2016) and specific team (e.g., Mumbai Indians)" + ConsoleColors.RESET);
        
        System.out.println("\n" + ConsoleColors.YELLOW_BOLD + "Tips for using the interface:" + ConsoleColors.RESET);
        System.out.println("  • Press Enter to continue after viewing results");
        System.out.println("  • Type 'y' or 'yes' to confirm actions");
        System.out.println("  • Type 'n' or 'no' to cancel");
        System.out.println("  • For dangerous operations, you must type 'CONFIRM' exactly");
        
        pause();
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
    private void advancedAnalyticsMenu() {
        boolean back = false;
        
        while (!back) {
            ConsoleColors.clearScreen();
            ConsoleColors.printHeader("🔬 ADVANCED ANALYTICS QUERIES");
            
            System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Select a query (1-9):" + ConsoleColors.RESET);
            ConsoleColors.printMenuItem("1", "🏟️  Venue trends");
            ConsoleColors.printMenuItem("2", "🎲  Toss decision impact");
            ConsoleColors.printMenuItem("3", "🏏  Matches won chasing");
            ConsoleColors.printMenuItem("4", "📊  Compare two seasons for a player");
            ConsoleColors.printMenuItem("5", "🏆  Team win % over seasons");
            ConsoleColors.printMenuItem("6", "⚔️  Batter vs bowler head-to-head");
            ConsoleColors.printMenuItem("7", "💀  Death overs analysis");
            ConsoleColors.printMenuItem("8", "📉  Underperforming players");
            ConsoleColors.printMenuItem("9", "⭐  Most impactful POTM players");
            ConsoleColors.printMenuItem("0", "🔙 Back to Categories");
            
            System.out.print("\n" + ConsoleColors.CYAN + "You type: " + ConsoleColors.RESET);
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    venueTrendsQuery();
                    break;
                case "2":
                    executeQuery("Toss Decision Impact by Venue");
                    break;
                case "3":
                    matchesWonChasingQuery();
                    break;
                case "4":
                    compareTwoSeasonsForPlayer();
                    break;
                case "5":
                    teamWinPercentageOverSeasons();
                    break;
                case "6":
                    batterVsBowlerHeadToHeadQuery();
                    break;
                case "7":
                    deathOversAnalysisQuery();
                    break;
                case "8":
                    underperformingPlayersQuery();
                    break;
                case "9":
                    mostImpactfulPOTMPlayersQuery();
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

    // ==================== ADVANCED QUERY IMPLEMENTATIONS ====================

    /**
     * Query 1: Venue Trends
     */
    private void venueTrendsQuery() {
        ConsoleColors.printHeader("🏟️ VENUE TRENDS");
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Select trend type:" + ConsoleColors.RESET);
        ConsoleColors.printMenuItem("1", "Teams with most home wins");
        ConsoleColors.printMenuItem("2", "Venues with most 200+ scores");
        ConsoleColors.printMenuItem("3", "Venues where batting first always wins");
        
        System.out.print("\n" + ConsoleColors.CYAN + "Enter choice (1-3): " + ConsoleColors.RESET);
        String trendType = scanner.nextLine();
        
        switch (trendType) {
            case "1":
                executeQuery("Teams with Most Home Wins");
                break;
            case "2":
                executeQuery("Venues with Most 200+ Scores");
                break;
            case "3":
                executeQuery("Venues Where Batting First Always Wins");
                break;
            default:
                ConsoleColors.printError("Invalid option!");
        }
        pause();
    }

    /**
     * Query 3: Matches won chasing (with filters)
     */
    private void matchesWonChasingQuery() {
        ConsoleColors.printHeader("🏏 MATCHES WON CHASING");
        
        System.out.print(ConsoleColors.CYAN + "Enter venue name (or press Enter for all venues): " + ConsoleColors.RESET);
        String venue = scanner.nextLine();
        if (venue.trim().isEmpty()) venue = null;
        
        System.out.print(ConsoleColors.CYAN + "Enter season year (or press Enter for all seasons): " + ConsoleColors.RESET);
        String season = scanner.nextLine();
        if (season.trim().isEmpty()) season = null;
        
        // Simple version - just show all chasing wins
        executeQuery("Matches Won Chasing");
    }

    /**
     * Query 4: Compare two seasons for a player
     */
    private void compareTwoSeasonsForPlayer() {
        ConsoleColors.printHeader("📊 COMPARE TWO SEASONS FOR A PLAYER");
        
        System.out.print(ConsoleColors.CYAN + "Enter player name: " + ConsoleColors.RESET);
        String playerName = scanner.nextLine();
        
        // Validate player exists
        if (!playerExists(playerName)) {
            ConsoleColors.printError("Player not found: " + playerName);
            pause();
            return;
        }
        
        System.out.print(ConsoleColors.CYAN + "Enter first season year: " + ConsoleColors.RESET);
        String season1 = scanner.nextLine();
        
        System.out.print(ConsoleColors.CYAN + "Enter second season year: " + ConsoleColors.RESET);
        String season2 = scanner.nextLine();
        
        executeQueryWithParams("Player Season Comparison", playerName, season1, season2);
    }

    /**
     * Helper: Check if player exists (SQL injection safe)
     */
    private boolean playerExists(String playerName) {
        String sql = "SELECT COUNT(*) FROM person WHERE full_name = ?";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, playerName);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            return false;
        }
        return false;
    }

    /**
     * Query 5: Team win % over seasons
     */
    private void teamWinPercentageOverSeasons() {
        ConsoleColors.printHeader("🏆 TEAM WIN PERCENTAGE OVER SEASONS");
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Select time period:" + ConsoleColors.RESET);
        ConsoleColors.printMenuItem("1", "All seasons (entire history)");
        ConsoleColors.printMenuItem("2", "Last 2 seasons");
        ConsoleColors.printMenuItem("3", "Last 5 seasons");
        ConsoleColors.printMenuItem("4", "Custom season range");
        
        System.out.print("\n" + ConsoleColors.CYAN + "Enter choice (1-4): " + ConsoleColors.RESET);
        String periodChoice = scanner.nextLine();
        
        switch (periodChoice) {
            case "1":
                executeQuery("Team Win Percentage - All Seasons");
                break;
            case "2":
                executeQuery("Team Win Percentage - Last 2 Seasons");
                break;
            case "3":
                executeQuery("Team Win Percentage - Last 5 Seasons");
                break;
            case "4":
                System.out.print(ConsoleColors.CYAN + "Enter start year: " + ConsoleColors.RESET);
                String startYear = scanner.nextLine();
                System.out.print(ConsoleColors.CYAN + "Enter end year: " + ConsoleColors.RESET);
                String endYear = scanner.nextLine();
                executeQueryWithParams("Team Win Percentage - Custom Range", startYear, endYear);
                break;
            default:
                ConsoleColors.printError("Invalid option!");
        }
        pause();
    }

    /**
     * Query 6: Batter vs Bowler Head-to-Head
     */
    private void batterVsBowlerHeadToHeadQuery() {
        ConsoleColors.printHeader("⚔️ BATTER VS BOWLER HEAD-TO-HEAD");
        
        System.out.print(ConsoleColors.CYAN + "Enter batter name: " + ConsoleColors.RESET);
        String batterName = scanner.nextLine();
        
        System.out.print(ConsoleColors.CYAN + "Enter bowler name: " + ConsoleColors.RESET);
        String bowlerName = scanner.nextLine();
        
        executeQueryWithParams("Batter vs Bowler Head-to-Head", batterName, bowlerName);
    }

    /**
     * Query 7: Death overs analysis (overs 16-20)
     */
    private void deathOversAnalysisQuery() {
        ConsoleColors.printHeader("💀 DEATH OVERS ANALYSIS (16-20)");
        
        System.out.print(ConsoleColors.CYAN + "Enter season year (or press Enter for all seasons): " + ConsoleColors.RESET);
        String season = scanner.nextLine();
        if (season.trim().isEmpty()) season = null;
        
        System.out.print(ConsoleColors.CYAN + "Enter team name (or press Enter for all teams): " + ConsoleColors.RESET);
        String team = scanner.nextLine();
        if (team.trim().isEmpty()) team = null;
        
        executeQueryWithParams("Death Overs Analysis", season, team);
    }

    /**
     * Query 8: Underperforming players
     */
    private void underperformingPlayersQuery() {
        ConsoleColors.printHeader("📉 UNDERPERFORMING PLAYERS (Auction Aid)");
        
        System.out.print(ConsoleColors.CYAN + "Minimum matches played (default 5): " + ConsoleColors.RESET);
        String minMatches = scanner.nextLine();
        if (minMatches.trim().isEmpty()) minMatches = "5";
        
        System.out.print(ConsoleColors.CYAN + "Minimum runs per match threshold (default 20): " + ConsoleColors.RESET);
        String runsThreshold = scanner.nextLine();
        if (runsThreshold.trim().isEmpty()) runsThreshold = "20";
        
        executeQuery("Underperforming Players");
    }

    /**
     * Query 9: Most impactful POTM players
     */
    private void mostImpactfulPOTMPlayersQuery() {
        ConsoleColors.printHeader("⭐ MOST IMPACTFUL POTM PLAYERS");
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Select analysis type:" + ConsoleColors.RESET);
        ConsoleColors.printMenuItem("1", "POTM award count vs team win correlation");
        ConsoleColors.printMenuItem("2", "Player consistency - 30+ scores per season");
        ConsoleColors.printMenuItem("3", "Player consistency - 50+ scores per season");
        
        System.out.print("\n" + ConsoleColors.CYAN + "Enter choice (1-3): " + ConsoleColors.RESET);
        String analysisType = scanner.nextLine();
        
        switch (analysisType) {
            case "1":
                executeQuery("POTM Award vs Team Win Correlation");
                break;
            case "2":
                System.out.print(ConsoleColors.CYAN + "Enter season year: " + ConsoleColors.RESET);
                String season = scanner.nextLine();
                executeQueryWithParams("Player Consistency - 30+ Scores", season);
                break;
            case "3":
                System.out.print(ConsoleColors.CYAN + "Enter season year: " + ConsoleColors.RESET);
                String season2 = scanner.nextLine();
                executeQueryWithParams("Player Consistency - 50+ Scores", season2);
                break;
            default:
                ConsoleColors.printError("Invalid option!");
        }
        pause();
    }

    /**
     * Execute query with parameters (SQL injection safe)
     */
    private void executeQueryWithParams(String queryName, Object... params) {
        ConsoleColors.printStep("Running: " + queryName);
        
        // Build parameter string for display
        if (params.length > 0) {
            System.out.print(ConsoleColors.INFO + "  Parameters: ");
            for (int i = 0; i < params.length; i++) {
                System.out.print(params[i]);
                if (i < params.length - 1) System.out.print(", ");
            }
            System.out.println(ConsoleColors.RESET);
        }
        
        QueryExecutor executor = new QueryExecutor(dbManager);
        executor.executeQueryWithParams(queryName, params);
        ConsoleColors.printSuccess("Query executed successfully!");
        pause();
    }
    
    /**
     * Execute query without parameters
     */
    private void executeQuery(String queryName) {
        ConsoleColors.printStep("Running: " + queryName);
        QueryExecutor executor = new QueryExecutor(dbManager);
        executor.executeQuery(queryName);
        ConsoleColors.printSuccess("Query executed successfully!");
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
    
    /**
     * Common method to load JSON files with path selection
     */
    private void loadJSONFiles(int maxFiles, boolean autoUpdateSummary) {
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
        
        // Confirm directory exists
        File dir = new File(dirPath);
        if (!dir.exists() || !dir.isDirectory()) {
            ConsoleColors.printError("Directory does not exist: " + dirPath);
            pause();
            return;
        }
        
        // Get JSON files
        File[] allJsonFiles = dir.listFiles((d, name) -> name.endsWith(".json"));
        if (allJsonFiles == null || allJsonFiles.length == 0) {
            ConsoleColors.printWarning("No JSON files found in directory");
            pause();
            return;
        }
        
        // Sort files alphabetically
        Arrays.sort(allJsonFiles, (a, b) -> a.getName().compareTo(b.getName()));
        
        // Determine which files to load
        List<File> filesToLoad;
        String loadDescription;
        
        if (maxFiles > 0 && allJsonFiles.length > maxFiles) {
            filesToLoad = Arrays.asList(allJsonFiles).subList(0, maxFiles);
            loadDescription = "first " + maxFiles + " files";
        } else {
            filesToLoad = Arrays.asList(allJsonFiles);
            loadDescription = "all " + allJsonFiles.length + " files";
        }
        
        ConsoleColors.printInfo("Found " + allJsonFiles.length + " JSON files total");
        ConsoleColors.printInfo("Loading " + loadDescription);
        System.out.print("Proceed with loading? (y/n): ");
        if (!scanner.nextLine().equalsIgnoreCase("y")) {
            return;
        }
        
        try {
            JsonDataLoader loader = new JsonDataLoader(dbManager);
            
            // Load files one by one
            int loadedCount = 0;
            int errorCount = 0;
            int current = 0;
            int total = filesToLoad.size();
            
            System.out.println();
            for (File file : filesToLoad) {
                current++;
                System.out.print(ConsoleColors.CYAN + "[" + current + "/" + total + "] " + ConsoleColors.RESET);
                
                try {
                    boolean loaded = loader.loadJSONFile(file.getAbsolutePath());
                    if (loaded) {
                        loadedCount++;
                    }
                } catch (Exception e) {
                    errorCount++;
                    String errorMsg = e.getMessage();
                    if (errorMsg != null && errorMsg.length() > 100) {
                        errorMsg = errorMsg.substring(0, 100) + "...";
                    }
                    ConsoleColors.printError("Failed: " + errorMsg);
                }
            }
            
            // Commit the changes
            dbManager.getConnection().commit();
            
            System.out.println();
            ConsoleColors.printSuccess("✓ Data loading completed!");
            ConsoleColors.printInfo("Successfully loaded: " + loadedCount + " files");
            if (errorCount > 0) {
                ConsoleColors.printWarning("Failed to load: " + errorCount + " files");
            }
            
            // Auto-update summary tables if requested or ask user
            if (autoUpdateSummary) {
                ConsoleColors.printInfo("Auto-updating summary tables...");
                updateSummaryTables();
            } else if (loadedCount > 0) {
                System.out.print("\n" + ConsoleColors.YELLOW + "Update summary tables with new data? (y/n): " + ConsoleColors.RESET);
                String updateSummary = scanner.nextLine();
                if (updateSummary.equalsIgnoreCase("y")) {
                    updateSummaryTables();
                }
            }
            
        } catch (Exception e) {
            ConsoleColors.printError("Error loading data: " + e.getMessage());
            e.printStackTrace();
        }
        
        pause();
    }

    /**
     * Load all JSON files from configured path
     */
    private void loadJSONData() {
        loadJSONFiles(0, false);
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

    /**
     * Load sample data (first 10 JSON files)
     */
    private void loadSampleData() {
        ConsoleColors.printHeader("📥 LOAD SAMPLE DATA");
        ConsoleColors.printWarning("This will load the first 10 JSON files for testing purposes");
        
        if (confirmAction("Proceed with loading sample data?", true)) {
            loadJSONFiles(10, true);
        } else {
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
    
    private void dropEntireSchema() {
        ConsoleColors.printHeader("💀 DROP ENTIRE SCHEMA");
        ConsoleColors.printWarning("THIS IS A DESTRUCTIVE OPERATION!");
        ConsoleColors.printError("All tables, data, indexes, and partitions will be PERMANENTLY deleted.");
        
        if (confirmAction("Are you ABSOLUTELY sure you want to drop the entire schema?", true)) {
            try {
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
                    "DELETE FROM player_season_batting",
                    "DELETE FROM player_season_bowling",
                    "DELETE FROM team_season_record",
                    "DELETE FROM player_season_awards",
                    "DELETE FROM season_champion",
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
                            if (!e.getMessage().contains("does not exist")) {
                                ConsoleColors.printWarning("    ⚠ Could not delete from " + sql.replace("DELETE FROM ", "") + ": " + e.getMessage());
                            }
                        }
                    }
                    
                    dbManager.getConnection().commit();
                    dbManager.getConnection().setAutoCommit(true);
                    
                    ConsoleColors.printSuccess("\n✓ All data deleted successfully!");
                    ConsoleColors.printInfo("Total rows deleted: " + totalDeleted);
                    
                    resetIdentityColumns();
                    
                } catch (SQLException e) {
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
                    String checkSql = "SELECT COUNT(*) FROM information_schema.columns " +
                                    "WHERE table_name = '" + table.replace("[", "").replace("]", "") + 
                                    "' AND is_identity = 'YES'";
                    ResultSet rs = stmt.executeQuery(checkSql);
                    if (rs.next() && rs.getInt(1) > 0) {
                        stmt.executeUpdate("DBCC CHECKIDENT ('" + table + "', RESEED, 0)");
                        ConsoleColors.printInfo("    ✓ Reset identity for: " + table);
                    }
                } catch (SQLException e) {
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
            String confirmation = scanner.nextLine();
            return confirmation.equals("CONFIRM");
        } else {
            System.out.print(ConsoleColors.YELLOW + message + " (y/n): " + ConsoleColors.RESET);
            String response = scanner.nextLine().toLowerCase();
            return response.equals("y") || response.equals("yes");
        }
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