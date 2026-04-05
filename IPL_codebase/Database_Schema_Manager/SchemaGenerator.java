package Database_Schema_Manager;

import Database_Connection_Manager.DatabaseManager;
import Database_Config.DatabaseConfig;
import Utility_Manger_Database.ConsoleColors;
import java.sql.*;
import java.util.Scanner;
import java.io.Console;

public class SchemaGenerator {
    private DatabaseManager dbManager;
    private DatabaseConfig config;
    
    public SchemaGenerator(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        this.config = dbManager.getConfig();
    }
    
    /**
     * Create full schema - drops existing tables and creates new ones
     */
    public void createFullSchema() throws SQLException {
        ConsoleColors.printHeader("🏏 CREATING FRESH DATABASE SCHEMA");
        
        // Step 1: Drop all existing tables
        ConsoleColors.printStep("Step 1: Removing existing schema...");
        dropAllTables();
        
        // Step 2: Create fresh tables
        ConsoleColors.printStep("Step 2: Creating fresh tables...");
        createAllTables();
        
        // Step 3: Create indexes
        ConsoleColors.printStep("Step 3: Creating indexes...");
        createIndexes();
        
        // Step 4: Create partitions
        ConsoleColors.printStep("Step 4: Configuring partitions...");
        createPartitions();
        
        ConsoleColors.printSuccess("\n✓ Schema created successfully!");
        ConsoleColors.printInfo("All 26 tables, indexes, and partitions are ready.");
    }
    
    /**
     * Create all tables (assumes no existing tables)
     */
    private void createAllTables() throws SQLException {
        createLookupTables();
        createMainTables();
        createSupportTables();
        createSummaryTables();
        createAwardTables();
    }
    
    private void createLookupTables() throws SQLException {
        ConsoleColors.printStep("  Creating lookup tables...");
        
        String[] createStatements = {
            "CREATE TABLE season (" +
            "  season_year INT PRIMARY KEY" +
            ")",
            
            "CREATE TABLE team (" +
            "  team_id INT IDENTITY(1,1) PRIMARY KEY," +
            "  team_name VARCHAR(100) NOT NULL UNIQUE," +
            "  team_type VARCHAR(50)" +
            ")",
            
            "CREATE TABLE venue (" +
            "  venue_id INT IDENTITY(1,1) PRIMARY KEY," +
            "  venue_name VARCHAR(200) NOT NULL UNIQUE," +
            "  city VARCHAR(100)" +
            ")",
            
            "CREATE TABLE person (" +
            "  person_id VARCHAR(50) PRIMARY KEY," +
            "  full_name VARCHAR(200) NOT NULL" +
            ")",
            
            "CREATE TABLE wicket_type (" +
            "  wicket_type_id INT IDENTITY(1,1) PRIMARY KEY," +
            "  wicket_kind VARCHAR(50) NOT NULL UNIQUE" +
            ")",
            
            "CREATE TABLE extra_type (" +
            "  extra_type_id INT IDENTITY(1,1) PRIMARY KEY," +
            "  extra_kind VARCHAR(50) NOT NULL UNIQUE" +
            ")"
        };
        
        String[] tableNames = {"season", "team", "venue", "person", "wicket_type", "extra_type"};
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            for (int i = 0; i < createStatements.length; i++) {
                stmt.executeUpdate(createStatements[i]);
                ConsoleColors.printSuccess("    ✓ Created: " + tableNames[i]);
            }
        }
    }
    
    private void createMainTables() throws SQLException {
        ConsoleColors.printStep("  Creating main event tables...");
        
        String[][] tables = {
            {"match", "CREATE TABLE match (" +
                "  match_id INT IDENTITY(1,1) PRIMARY KEY," +
                "  source_file VARCHAR(500) NOT NULL UNIQUE," +
                "  season_year INT NOT NULL," +
                "  match_date DATE," +
                "  match_number INT," +
                "  event_name VARCHAR(200)," +
                "  match_stage VARCHAR(50)," +
                "  match_type VARCHAR(50)," +
                "  gender VARCHAR(20)," +
                "  balls_per_over INT," +
                "  overs_limit INT," +
                "  venue_id INT," +
                "  FOREIGN KEY (season_year) REFERENCES season(season_year)," +
                "  FOREIGN KEY (venue_id) REFERENCES venue(venue_id)" +
                ")"},
            
            {"innings", "CREATE TABLE innings (" +
                "  innings_id INT IDENTITY(1,1) PRIMARY KEY," +
                "  match_id INT NOT NULL," +
                "  innings_no INT NOT NULL," +
                "  batting_team_id INT NOT NULL," +
                "  CONSTRAINT unique_innings UNIQUE (match_id, innings_no)," +
                "  FOREIGN KEY (match_id) REFERENCES match(match_id) ON DELETE CASCADE," +
                "  FOREIGN KEY (batting_team_id) REFERENCES team(team_id)" +
                ")"},
            
            {"over", "CREATE TABLE [over] (" +
                "  over_id INT IDENTITY(1,1) PRIMARY KEY," +
                "  innings_id INT NOT NULL," +
                "  over_no INT NOT NULL," +
                "  CONSTRAINT unique_over UNIQUE (innings_id, over_no)," +
                "  FOREIGN KEY (innings_id) REFERENCES innings(innings_id) ON DELETE CASCADE" +
                ")"},
            
            {"delivery", "CREATE TABLE delivery (" +
                "  delivery_id INT IDENTITY(1,1) PRIMARY KEY," +
                "  over_id INT NOT NULL," +
                "  ball_in_over INT NOT NULL," +
                "  batter_id VARCHAR(50) NOT NULL," +
                "  bowler_id VARCHAR(50) NOT NULL," +
                "  non_striker_id VARCHAR(50) NOT NULL," +
                "  runs_batter INT NOT NULL DEFAULT 0," +
                "  runs_extras INT NOT NULL DEFAULT 0," +
                "  runs_total INT NOT NULL DEFAULT 0," +
                "  CONSTRAINT unique_delivery UNIQUE (over_id, ball_in_over)," +
                "  FOREIGN KEY (over_id) REFERENCES [over](over_id) ON DELETE CASCADE," +
                "  FOREIGN KEY (batter_id) REFERENCES person(person_id)," +
                "  FOREIGN KEY (bowler_id) REFERENCES person(person_id)," +
                "  FOREIGN KEY (non_striker_id) REFERENCES person(person_id)" +
                ")"},
            
            {"wicket", "CREATE TABLE wicket (" +
                "  wicket_id INT IDENTITY(1,1) PRIMARY KEY," +
                "  delivery_id INT NOT NULL," +
                "  wicket_type_id INT NOT NULL," +
                "  player_out_id VARCHAR(50) NOT NULL," +
                "  FOREIGN KEY (delivery_id) REFERENCES delivery(delivery_id) ON DELETE CASCADE," +
                "  FOREIGN KEY (wicket_type_id) REFERENCES wicket_type(wicket_type_id)," +
                "  FOREIGN KEY (player_out_id) REFERENCES person(person_id)" +
                ")"}
        };
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            for (String[] table : tables) {
                stmt.executeUpdate(table[1]);
                String displayName = table[0].replace("[", "").replace("]", "");
                ConsoleColors.printSuccess("    ✓ Created: " + displayName);
            }
        }
    }
    
    private void createSupportTables() throws SQLException {
        ConsoleColors.printStep("  Creating support tables...");
        
        String[][] tables = {
            {"match_team", "CREATE TABLE match_team (" +
                "  match_id INT NOT NULL," +
                "  team_id INT NOT NULL," +
                "  PRIMARY KEY (match_id, team_id)," +
                "  FOREIGN KEY (match_id) REFERENCES match(match_id) ON DELETE CASCADE," +
                "  FOREIGN KEY (team_id) REFERENCES team(team_id)" +
                ")"},
            
            {"match_player", "CREATE TABLE match_player (" +
                "  match_id INT NOT NULL," +
                "  person_id VARCHAR(50) NOT NULL," +
                "  team_id INT NOT NULL," +
                "  PRIMARY KEY (match_id, person_id)," +
                "  FOREIGN KEY (match_id) REFERENCES match(match_id) ON DELETE CASCADE," +
                "  FOREIGN KEY (person_id) REFERENCES person(person_id)," +
                "  FOREIGN KEY (team_id) REFERENCES team(team_id)" +
                ")"},
            
            {"match_official", "CREATE TABLE match_official (" +
                "  match_id INT NOT NULL," +
                "  person_id VARCHAR(50) NOT NULL," +
                "  role VARCHAR(50) NOT NULL," +
                "  PRIMARY KEY (match_id, person_id, role)," +
                "  FOREIGN KEY (match_id) REFERENCES match(match_id) ON DELETE CASCADE," +
                "  FOREIGN KEY (person_id) REFERENCES person(person_id)" +
                ")"},
            
            {"player_of_match", "CREATE TABLE player_of_match (" +
                "  match_id INT NOT NULL," +
                "  person_id VARCHAR(50) NOT NULL," +
                "  PRIMARY KEY (match_id, person_id)," +
                "  FOREIGN KEY (match_id) REFERENCES match(match_id) ON DELETE CASCADE," +
                "  FOREIGN KEY (person_id) REFERENCES person(person_id)" +
                ")"},
            
            {"toss", "CREATE TABLE toss (" +
                "  match_id INT PRIMARY KEY," +
                "  winner_team_id INT," +
                "  decision VARCHAR(20)," +
                "  FOREIGN KEY (match_id) REFERENCES match(match_id) ON DELETE CASCADE," +
                "  FOREIGN KEY (winner_team_id) REFERENCES team(team_id)" +
                ")"},
            
            {"outcome", "CREATE TABLE outcome (" +
                "  match_id INT PRIMARY KEY," +
                "  winner_team_id INT," +
                "  win_by_runs INT," +
                "  win_by_wickets INT," +
                "  FOREIGN KEY (match_id) REFERENCES match(match_id) ON DELETE CASCADE," +
                "  FOREIGN KEY (winner_team_id) REFERENCES team(team_id)" +
                ")"},
            
            {"delivery_extra", "CREATE TABLE delivery_extra (" +
                "  delivery_id INT NOT NULL," +
                "  extra_type_id INT NOT NULL," +
                "  extra_runs INT NOT NULL," +
                "  PRIMARY KEY (delivery_id, extra_type_id)," +
                "  FOREIGN KEY (delivery_id) REFERENCES delivery(delivery_id) ON DELETE CASCADE," +
                "  FOREIGN KEY (extra_type_id) REFERENCES extra_type(extra_type_id)" +
                ")"},
            
            {"wicket_fielder", "CREATE TABLE wicket_fielder (" +
                "  wicket_id INT NOT NULL," +
                "  fielder_id VARCHAR(50) NOT NULL," +
                "  PRIMARY KEY (wicket_id, fielder_id)," +
                "  FOREIGN KEY (wicket_id) REFERENCES wicket(wicket_id) ON DELETE CASCADE," +
                "  FOREIGN KEY (fielder_id) REFERENCES person(person_id)" +
                ")"},
            
            {"powerplay", "CREATE TABLE powerplay (" +
                "  powerplay_id INT IDENTITY(1,1) PRIMARY KEY," +
                "  innings_id INT NOT NULL," +
                "  from_ball DECIMAL(4,1)," +
                "  to_ball DECIMAL(4,1)," +
                "  type VARCHAR(20)," +
                "  FOREIGN KEY (innings_id) REFERENCES innings(innings_id) ON DELETE CASCADE" +
                ")"},
            
            {"innings_target", "CREATE TABLE innings_target (" +
                "  innings_id INT PRIMARY KEY," +
                "  target_runs INT," +
                "  target_overs DECIMAL(4,1)," +
                "  FOREIGN KEY (innings_id) REFERENCES innings(innings_id) ON DELETE CASCADE" +
                ")"}
        };
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            for (String[] table : tables) {
                stmt.executeUpdate(table[1]);
                ConsoleColors.printSuccess("    ✓ Created: " + table[0]);
            }
        }
    }
    
    private void createSummaryTables() throws SQLException {
        ConsoleColors.printStep("  Creating summary tables...");
        
        String[][] tables = {
            {"player_season_batting", "CREATE TABLE player_season_batting (" +
                "  season_year INT NOT NULL," +
                "  person_id VARCHAR(50) NOT NULL," +
                "  runs INT DEFAULT 0," +
                "  balls_faced INT DEFAULT 0," +
                "  fours INT DEFAULT 0," +
                "  sixes INT DEFAULT 0," +
                "  outs INT DEFAULT 0," +
                "  hundreds INT DEFAULT 0," +
                "  fifties INT DEFAULT 0," +
                "  PRIMARY KEY (season_year, person_id)," +
                "  FOREIGN KEY (season_year) REFERENCES season(season_year) ON DELETE CASCADE," +
                "  FOREIGN KEY (person_id) REFERENCES person(person_id) ON DELETE CASCADE" +
                ")"},
            
            {"player_season_bowling", "CREATE TABLE player_season_bowling (" +
                "  season_year INT NOT NULL," +
                "  person_id VARCHAR(50) NOT NULL," +
                "  wickets INT DEFAULT 0," +
                "  balls_bowled INT DEFAULT 0," +
                "  runs_conceded INT DEFAULT 0," +
                "  wides INT DEFAULT 0," +
                "  noballs INT DEFAULT 0," +
                "  PRIMARY KEY (season_year, person_id)," +
                "  FOREIGN KEY (season_year) REFERENCES season(season_year) ON DELETE CASCADE," +
                "  FOREIGN KEY (person_id) REFERENCES person(person_id) ON DELETE CASCADE" +
                ")"},
            
            {"team_season_record", "CREATE TABLE team_season_record (" +
                "  season_year INT NOT NULL," +
                "  team_id INT NOT NULL," +
                "  matches INT DEFAULT 0," +
                "  wins INT DEFAULT 0," +
                "  losses INT DEFAULT 0," +
                "  no_result INT DEFAULT 0," +
                "  PRIMARY KEY (season_year, team_id)," +
                "  FOREIGN KEY (season_year) REFERENCES season(season_year) ON DELETE CASCADE," +
                "  FOREIGN KEY (team_id) REFERENCES team(team_id) ON DELETE CASCADE" +
                ")"}
        };
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            for (String[] table : tables) {
                stmt.executeUpdate(table[1]);
                ConsoleColors.printSuccess("    ✓ Created: " + table[0]);
            }
        }
    }
    
    private void createAwardTables() throws SQLException {
        ConsoleColors.printStep("  Creating award tables...");
        
        String[][] tables = {
            {"player_season_awards", "CREATE TABLE player_season_awards (" +
                "  season_year INT NOT NULL," +
                "  person_id VARCHAR(50) NOT NULL," +
                "  player_of_match_count INT DEFAULT 0," +
                "  PRIMARY KEY (season_year, person_id)," +
                "  FOREIGN KEY (season_year) REFERENCES season(season_year) ON DELETE CASCADE," +
                "  FOREIGN KEY (person_id) REFERENCES person(person_id) ON DELETE CASCADE" +
                ")"},
            
            {"season_champion", "CREATE TABLE season_champion (" +
                "  season_year INT PRIMARY KEY," +
                "  champion_team_id INT," +
                "  final_match_id INT," +
                "  FOREIGN KEY (season_year) REFERENCES season(season_year) ON DELETE CASCADE," +
                "  FOREIGN KEY (champion_team_id) REFERENCES team(team_id)," +
                "  FOREIGN KEY (final_match_id) REFERENCES match(match_id)" +
                ")"}
        };
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            for (String[] table : tables) {
                stmt.executeUpdate(table[1]);
                ConsoleColors.printSuccess("    ✓ Created: " + table[0]);
            }
        }
    }
    
    private void createIndexes() throws SQLException {
        ConsoleColors.printStep("  Creating indexes...");
        
        String[] indexStatements = {
            "CREATE INDEX idx_match_date ON match(match_date)",
            "CREATE INDEX idx_match_season ON match(season_year, match_date)",
            "CREATE INDEX idx_match_venue ON match(venue_id)",
            "CREATE INDEX idx_innings_match ON innings(match_id)",
            "CREATE INDEX idx_innings_batting ON innings(batting_team_id)",
            "CREATE INDEX idx_over_innings ON [over](innings_id)",
            "CREATE INDEX idx_delivery_over ON delivery(over_id)",
            "CREATE INDEX idx_delivery_batter ON delivery(batter_id)",
            "CREATE INDEX idx_delivery_bowler ON delivery(bowler_id)",
            "CREATE INDEX idx_delivery_runs ON delivery(runs_total)",
            "CREATE INDEX idx_wicket_delivery ON wicket(delivery_id)",
            "CREATE INDEX idx_wicket_player ON wicket(player_out_id)",
            "CREATE INDEX idx_match_player_match ON match_player(match_id)",
            "CREATE INDEX idx_match_player_team ON match_player(team_id)",
            "CREATE INDEX idx_match_official_match ON match_official(match_id)",
            "CREATE INDEX idx_player_of_match_person ON player_of_match(person_id)",
            "CREATE INDEX idx_player_season_batting_runs ON player_season_batting(runs DESC)",
            "CREATE INDEX idx_player_season_bowling_wickets ON player_season_bowling(wickets DESC)",
            "CREATE INDEX idx_team_season_wins ON team_season_record(wins DESC)"
        };
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            for (String index : indexStatements) {
                try {
                    stmt.executeUpdate(index);
                    String indexName = index.split(" ")[2];
                    ConsoleColors.printSuccess("    ✓ Created index: " + indexName);
                } catch (SQLException e) {
                    ConsoleColors.printWarning("    ⚠ Could not create index: " + e.getMessage());
                }
            }
        }
        
        ConsoleColors.printSuccess("  ✓ Indexes created");
    }
    
    private void createPartitions() throws SQLException {
        ConsoleColors.printStep("  Configuring partitions...");
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            // Create partition function
            String partitionFunction = 
                "CREATE PARTITION FUNCTION pf_match_by_season (INT) " +
                "AS RANGE LEFT FOR VALUES (2010, 2011, 2012, 2013, 2014, 2015, 2016, 2017, 2018, 2019, 2020, 2021, 2022, 2023, 2024)";
            
            try {
                stmt.executeUpdate(partitionFunction);
                ConsoleColors.printSuccess("    ✓ Created partition function");
            } catch (SQLException e) {
                ConsoleColors.printWarning("    ⚠ Partition function creation skipped: " + e.getMessage());
            }
            
            // Create partition scheme
            String partitionScheme = 
                "CREATE PARTITION SCHEME ps_match_scheme " +
                "AS PARTITION pf_match_by_season " +
                "ALL TO ([PRIMARY])";
            
            try {
                stmt.executeUpdate(partitionScheme);
                ConsoleColors.printSuccess("    ✓ Created partition scheme");
            } catch (SQLException e) {
                ConsoleColors.printWarning("    ⚠ Partition scheme creation skipped: " + e.getMessage());
            }
            
        } catch (SQLException e) {
            ConsoleColors.printWarning("  Partitioning not supported: " + e.getMessage());
        }
        
        ConsoleColors.printSuccess("  ✓ Partitioning configured");
    }
    
    /**
     * Drop all tables using DROP TABLE IF EXISTS (SQL Server 2016+)
     */
    public void dropAllTables() throws SQLException {
        ConsoleColors.printStep("  Dropping existing tables...");
        
        // Drop in reverse order of dependencies (all 26 tables)
        String[] tables = {
            "season_champion",
            "player_season_awards",
            "player_season_bowling",
            "player_season_batting",
            "team_season_record",
            "innings_target",
            "wicket_fielder",
            "delivery_extra",
            "wicket",
            "delivery",
            "[over]",
            "powerplay",
            "innings",
            "match_team",
            "match_player",
            "match_official",
            "player_of_match",
            "toss",
            "outcome",
            "match",
            "team",
            "venue",
            "person",
            "wicket_type",
            "extra_type",
            "season"
        };
        
        int droppedCount = 0;
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            for (String table : tables) {
                try {
                    stmt.executeUpdate("DROP TABLE IF EXISTS " + table);
                    droppedCount++;
                    String displayName = table.replace("[", "").replace("]", "");
                    ConsoleColors.printSuccess("    ✓ Dropped: " + displayName);
                } catch (SQLException e) {
                    String displayName = table.replace("[", "").replace("]", "");
                    ConsoleColors.printWarning("     Could not drop " + displayName + ": " + e.getMessage());
                }
            }
        }
        
        // Drop partitions if they exist
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            try {
                stmt.executeUpdate("DROP PARTITION SCHEME IF EXISTS ps_match_scheme");
                ConsoleColors.printSuccess("    ✓ Dropped partition scheme");
            } catch (SQLException e) {
                // Partition scheme might not exist
            }
            
            try {
                stmt.executeUpdate("DROP PARTITION FUNCTION IF EXISTS pf_match_by_season");
                ConsoleColors.printSuccess("    ✓ Dropped partition function");
            } catch (SQLException e) {
                // Partition function might not exist
            }
        } catch (SQLException e) {
            ConsoleColors.printWarning("  Note: Could not drop partitions - " + e.getMessage());
        }
        
        ConsoleColors.printSuccess("  ✓ Dropped " + droppedCount + " tables");
    }
    
    /**
     * Secure method to drop entire schema with password verification
     */
    public void dropEntireSchemaWithVerification(Scanner scanner) throws SQLException {
        ConsoleColors.printHeader("💀 DROP ENTIRE SCHEMA OPERATION");
        System.out.println("This operation will PERMANENTLY DELETE:");
        System.out.println("  - All 26 tables");
        System.out.println("  - All data");
        System.out.println("  - All indexes");
        System.out.println("  - All partitions");
        System.out.println("  - All constraints");
        System.out.println("\n⚠️  THIS ACTION CANNOT BE UNDONE! ⚠️");
        System.out.println("=".repeat(60));
        
        // First confirmation
        System.out.print("\nType 'DELETE ALL' to confirm you want to delete everything: ");
        String confirmation = scanner.nextLine();
        
        if (!"DELETE ALL".equals(confirmation)) {
            ConsoleColors.printError("Operation cancelled. Confirmation text did not match.");
            return;
        }
        
        System.out.println("\n" + "=".repeat(60));
        System.out.println("SECURITY VERIFICATION REQUIRED");
        System.out.println("=".repeat(60));
        
        // Get credentials
        Console console = System.console();
        String enteredUsername;
        String enteredPassword;
        
        if (console != null) {
            System.out.print("Enter username: ");
            enteredUsername = console.readLine();
            
            System.out.print("Enter password: ");
            char[] passwordChars = console.readPassword();
            enteredPassword = new String(passwordChars);
            java.util.Arrays.fill(passwordChars, ' ');
        } else {
            System.out.println("Note: Password will be visible (running in IDE)");
            System.out.print("Enter username: ");
            enteredUsername = scanner.nextLine();
            
            System.out.print("Enter password: ");
            enteredPassword = scanner.nextLine();
        }
        
        // Verify credentials
        if (!verifyCredentials(enteredUsername, enteredPassword)) {
            ConsoleColors.printError("Operation cancelled. Invalid credentials.");
            return;
        }
        
        ConsoleColors.printSuccess("Credentials verified successfully!");
        System.out.print("\nFINAL CONFIRMATION: Type the number of tables to be dropped (26) to proceed: ");
        
        try {
            int tableCount = Integer.parseInt(scanner.nextLine());
            if (tableCount != 26) {
                ConsoleColors.printError("Operation cancelled. Incorrect table count.");
                return;
            }
        } catch (NumberFormatException e) {
            ConsoleColors.printError("Operation cancelled. Invalid input.");
            return;
        }
        
        System.out.println("\n⚠️  Proceeding with schema deletion...");
        
        try {
            dropAllTables();
            ConsoleColors.printSuccess("\n✓ Schema dropped successfully!");
        } catch (SQLException e) {
            ConsoleColors.printError("Error during schema deletion: " + e.getMessage());
            throw e;
        }
    }
    
    /**
     * Verify credentials
     */
    private boolean verifyCredentials(String enteredUsername, String enteredPassword) {
        String storedUsername = config.getUsername();
        String storedPassword = config.getPassword();
        return storedUsername.equals(enteredUsername) && storedPassword.equals(enteredPassword);
    }
    
    /**
     * Get count of all tables
     */
    public int getTableCount() throws SQLException {
        String countSql = 
            "SELECT COUNT(*) FROM information_schema.tables " +
            "WHERE table_type = 'BASE TABLE'";
        
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(countSql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }
    
    /**
     * List all tables
     */
    public void listAllTables() throws SQLException {
        String listSql = 
            "SELECT table_name FROM information_schema.tables " +
            "WHERE table_type = 'BASE TABLE' " +
            "ORDER BY table_name";
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "=== Tables in Database ===" + ConsoleColors.RESET);
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(listSql)) {
            int count = 0;
            while (rs.next()) {
                System.out.println(ConsoleColors.GREEN + "  • " + ConsoleColors.RESET + rs.getString("table_name"));
                count++;
            }
            System.out.println(ConsoleColors.CYAN + "\nTotal: " + count + " tables" + ConsoleColors.RESET);
        }
    }
}