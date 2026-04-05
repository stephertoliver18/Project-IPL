package Database_Schema_Manager;

import Database_Connection_Manager.DatabaseManager;
import Utility_Manger_Database.ConsoleColors;
import java.sql.*;

public class SummaryTableUpdater {
    private DatabaseManager dbManager;
    private int updatedCount = 0;
    private int errorCount = 0;
    
    public SummaryTableUpdater(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }
    
    /**
     * Update all summary tables
     */
    public void updateAllSummaryTables() throws SQLException {
        ConsoleColors.printHeader("📊 Updating Summary Tables");
        
        try {
            // Start transaction
            dbManager.getConnection().setAutoCommit(false);
            
            // Clear existing summary data
            clearSummaryTables();
            
            // Update each summary table
            updatePlayerSeasonBatting();
            updatePlayerSeasonBowling();
            updatePlayerSeasonAwards();
            updateTeamSeasonRecord();
            updateSeasonChampion();
            
            // Commit all changes
            dbManager.getConnection().commit();
            
            ConsoleColors.printSuccess("\n✓ All summary tables updated successfully!");
            ConsoleColors.printInfo("Total records updated: " + updatedCount);
            if (errorCount > 0) {
                ConsoleColors.printWarning("⚠ Errors encountered: " + errorCount);
            }
            
        } catch (SQLException e) {
            dbManager.getConnection().rollback();
            ConsoleColors.printError("Failed to update summary tables: " + e.getMessage());
            throw e;
        } finally {
            dbManager.getConnection().setAutoCommit(true);
        }
    }
    
    /**
     * Clear existing summary data before refresh
     */
    private void clearSummaryTables() throws SQLException {
        ConsoleColors.printStep("Clearing existing summary data...");
        
        String[] tables = {
            "player_season_batting",
            "player_season_bowling", 
            "player_season_awards",
            "team_season_record",
            "season_champion"
        };
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            for (String table : tables) {
                int deleted = stmt.executeUpdate("DELETE FROM " + table);
                ConsoleColors.printInfo("  Cleared " + deleted + " rows from " + table);
            }
        }
    }
    
    /**
     * Update player_season_batting table
     * Aggregates batting statistics per player per season
     */
    private void updatePlayerSeasonBatting() throws SQLException {
        ConsoleColors.printStep("Updating player season batting statistics...");
        
        String sql = 
            "INSERT INTO player_season_batting " +
            "(season_year, person_id, runs, balls_faced, fours, sixes, outs, hundreds, fifties) " +
            "SELECT " +
            "  m.season_year, " +
            "  d.batter_id, " +
            "  SUM(d.runs_batter) AS runs, " +
            "  COUNT(*) AS balls_faced, " +
            "  SUM(CASE WHEN d.runs_batter = 4 THEN 1 ELSE 0 END) AS fours, " +
            "  SUM(CASE WHEN d.runs_batter = 6 THEN 1 ELSE 0 END) AS sixes, " +
            "  COUNT(w.wicket_id) AS outs, " +
            "  SUM(CASE WHEN SUM(d.runs_batter) >= 100 THEN 1 ELSE 0 END) OVER (PARTITION BY m.season_year, d.batter_id) AS hundreds, " +
            "  SUM(CASE WHEN SUM(d.runs_batter) >= 50 AND SUM(d.runs_batter) < 100 THEN 1 ELSE 0 END) OVER (PARTITION BY m.season_year, d.batter_id) AS fifties " +
            "FROM delivery d " +
            "JOIN [over] o ON d.over_id = o.over_id " +
            "JOIN innings i ON o.innings_id = i.innings_id " +
            "JOIN match m ON i.match_id = m.match_id " +
            "LEFT JOIN wicket w ON d.delivery_id = w.delivery_id " +
            "GROUP BY m.season_year, d.batter_id";
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            int rows = pstmt.executeUpdate();
            updatedCount += rows;
            ConsoleColors.printSuccess("  ✓ Inserted " + rows + " batting records");
        }
    }
    
    /**
     * Update player_season_bowling table
     * Aggregates bowling statistics per player per season
     */
    private void updatePlayerSeasonBowling() throws SQLException {
        ConsoleColors.printStep("Updating player season bowling statistics...");
        
        String sql = 
            "INSERT INTO player_season_bowling " +
            "(season_year, person_id, wickets, balls_bowled, runs_conceded, wides, noballs) " +
            "SELECT " +
            "  m.season_year, " +
            "  d.bowler_id, " +
            "  COUNT(w.wicket_id) AS wickets, " +
            "  COUNT(*) AS balls_bowled, " +
            "  SUM(d.runs_total) AS runs_conceded, " +
            "  SUM(CASE WHEN e.extra_kind = 'wides' THEN 1 ELSE 0 END) AS wides, " +
            "  SUM(CASE WHEN e.extra_kind = 'noballs' THEN 1 ELSE 0 END) AS noballs " +
            "FROM delivery d " +
            "JOIN [over] o ON d.over_id = o.over_id " +
            "JOIN innings i ON o.innings_id = i.innings_id " +
            "JOIN match m ON i.match_id = m.match_id " +
            "LEFT JOIN wicket w ON d.delivery_id = w.delivery_id " +
            "LEFT JOIN delivery_extra de ON d.delivery_id = de.delivery_id " +
            "LEFT JOIN extra_type e ON de.extra_type_id = e.extra_type_id " +
            "GROUP BY m.season_year, d.bowler_id";
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            int rows = pstmt.executeUpdate();
            updatedCount += rows;
            ConsoleColors.printSuccess("  ✓ Inserted " + rows + " bowling records");
        }
    }
    
    /**
     * Update player_season_awards table
     * Counts player of the match awards per player per season
     */
    private void updatePlayerSeasonAwards() throws SQLException {
        ConsoleColors.printStep("Updating player season awards...");
        
        String sql = 
            "INSERT INTO player_season_awards " +
            "(season_year, person_id, player_of_match_count) " +
            "SELECT " +
            "  m.season_year, " +
            "  pom.person_id, " +
            "  COUNT(*) AS player_of_match_count " +
            "FROM player_of_match pom " +
            "JOIN match m ON pom.match_id = m.match_id " +
            "GROUP BY m.season_year, pom.person_id";
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            int rows = pstmt.executeUpdate();
            updatedCount += rows;
            ConsoleColors.printSuccess("  ✓ Inserted " + rows + " award records");
        }
    }
    
    /**
     * Update team_season_record table
     * Aggregates team performance per season
     */
    private void updateTeamSeasonRecord() throws SQLException {
        ConsoleColors.printStep("Updating team season records...");
        
        String sql = 
            "INSERT INTO team_season_record " +
            "(season_year, team_id, matches, wins, losses, no_result) " +
            "SELECT " +
            "  m.season_year, " +
            "  t.team_id, " +
            "  COUNT(DISTINCT m.match_id) AS matches, " +
            "  SUM(CASE WHEN o.winner_team_id = t.team_id THEN 1 ELSE 0 END) AS wins, " +
            "  SUM(CASE WHEN o.winner_team_id IS NOT NULL AND o.winner_team_id != t.team_id THEN 1 ELSE 0 END) AS losses, " +
            "  SUM(CASE WHEN o.winner_team_id IS NULL THEN 1 ELSE 0 END) AS no_result " +
            "FROM team t " +
            "JOIN match_team mt ON t.team_id = mt.team_id " +
            "JOIN match m ON mt.match_id = m.match_id " +
            "LEFT JOIN outcome o ON m.match_id = o.match_id " +
            "GROUP BY m.season_year, t.team_id";
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sql)) {
            int rows = pstmt.executeUpdate();
            updatedCount += rows;
            ConsoleColors.printSuccess("  ✓ Inserted " + rows + " team season records");
        }
    }
    
    /*******
     * Update season_champion table
     * Identifies the champion team for each season
     *******/
    private void updateSeasonChampion() throws SQLException {
        ConsoleColors.printStep("Updating season champions...");
        
        // Clear existing data for this table only
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            stmt.executeUpdate("DELETE FROM season_champion");
            ConsoleColors.printInfo("  Cleared existing season champion records");
        }
        
        // Insert ONLY ONE champion per season using ROW_NUMBER
        String findChampionsSql = 
            "WITH RankedFinals AS ( " +
            "  SELECT " +
            "    m.season_year, " +
            "    o.winner_team_id, " +
            "    m.match_id, " +
            "    ROW_NUMBER() OVER (PARTITION BY m.season_year ORDER BY m.match_date DESC, m.match_number DESC) AS rn " +
            "  FROM match m " +
            "  JOIN outcome o ON m.match_id = o.match_id " +
            "  WHERE m.match_stage = 'Final' " +
            ") " +
            "INSERT INTO season_champion (season_year, champion_team_id, final_match_id) " +
            "SELECT season_year, winner_team_id, match_id " +
            "FROM RankedFinals " +
            "WHERE rn = 1";
        
        int rowsInserted = 0;
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(findChampionsSql)) {
            rowsInserted = pstmt.executeUpdate();
            updatedCount += rowsInserted;
            ConsoleColors.printSuccess("  ✓ Inserted " + rowsInserted + " season champion records");
        }
        
        // If no finals found, use the last match of each season as fallback
        if (rowsInserted == 0) {
            ConsoleColors.printInfo("  No Finals found, using last match of each season...");
            
            String findLastMatchSql = 
                "WITH RankedMatches AS ( " +
                "  SELECT " +
                "    m.season_year, " +
                "    o.winner_team_id, " +
                "    m.match_id, " +
                "    ROW_NUMBER() OVER (PARTITION BY m.season_year ORDER BY m.match_date DESC, m.match_number DESC) AS rn " +
                "  FROM match m " +
                "  JOIN outcome o ON m.match_id = o.match_id " +
                ") " +
                "INSERT INTO season_champion (season_year, champion_team_id, final_match_id) " +
                "SELECT season_year, winner_team_id, match_id " +
                "FROM RankedMatches " +
                "WHERE rn = 1";
            
            try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(findLastMatchSql)) {
                rowsInserted = pstmt.executeUpdate();
                updatedCount += rowsInserted;
                ConsoleColors.printSuccess("  ✓ Inserted " + rowsInserted + " season champion records (by last match)");
            }
        }
    }
    
    /**
     * Alternative method using stored procedures for better performance
     * This is a more efficient way to update summary tables
     */
    public void updateSummaryTablesWithProcedures() throws SQLException {
        ConsoleColors.printHeader("📊 Updating Summary Tables (Stored Procedure Method)");
        
        try {
            dbManager.getConnection().setAutoCommit(false);
            
            // Create stored procedures if they don't exist
            createSummaryProcedures();
            
            // Execute the procedures
            try (CallableStatement cstmt = dbManager.getConnection().prepareCall("{CALL sp_update_batting_summary()}")) {
                cstmt.execute();
                ConsoleColors.printSuccess("  ✓ Batting summary updated");
            }
            
            try (CallableStatement cstmt = dbManager.getConnection().prepareCall("{CALL sp_update_bowling_summary()}")) {
                cstmt.execute();
                ConsoleColors.printSuccess("  ✓ Bowling summary updated");
            }
            
            try (CallableStatement cstmt = dbManager.getConnection().prepareCall("{CALL sp_update_team_summary()}")) {
                cstmt.execute();
                ConsoleColors.printSuccess("  ✓ Team summary updated");
            }
            
            dbManager.getConnection().commit();
            ConsoleColors.printSuccess("\n✓ All summary tables updated!");
            
        } catch (SQLException e) {
            dbManager.getConnection().rollback();
            ConsoleColors.printError("Failed: " + e.getMessage());
            throw e;
        } finally {
            dbManager.getConnection().setAutoCommit(true);
        }
    }
    
    /**
     * Create stored procedures for summary updates (SQL Server)
     */
    private void createSummaryProcedures() throws SQLException {
        String[] procedures = {
            "CREATE OR ALTER PROCEDURE sp_update_batting_summary AS " +
            "BEGIN " +
            "  TRUNCATE TABLE player_season_batting; " +
            "  INSERT INTO player_season_batting (season_year, person_id, runs, balls_faced, fours, sixes, outs, hundreds, fifties) " +
            "  SELECT m.season_year, d.batter_id, SUM(d.runs_batter), COUNT(*), " +
            "    SUM(CASE WHEN d.runs_batter = 4 THEN 1 ELSE 0 END), " +
            "    SUM(CASE WHEN d.runs_batter = 6 THEN 1 ELSE 0 END), " +
            "    COUNT(w.wicket_id), " +
            "    CASE WHEN SUM(d.runs_batter) >= 100 THEN 1 ELSE 0 END, " +
            "    CASE WHEN SUM(d.runs_batter) >= 50 THEN 1 ELSE 0 END " +
            "  FROM delivery d JOIN [over] o ON d.over_id = o.over_id " +
            "  JOIN innings i ON o.innings_id = i.innings_id " +
            "  JOIN match m ON i.match_id = m.match_id " +
            "  LEFT JOIN wicket w ON d.delivery_id = w.delivery_id " +
            "  GROUP BY m.season_year, d.batter_id; " +
            "END",
            
            "CREATE OR ALTER PROCEDURE sp_update_bowling_summary AS " +
            "BEGIN " +
            "  TRUNCATE TABLE player_season_bowling; " +
            "  INSERT INTO player_season_bowling (season_year, person_id, wickets, balls_bowled, runs_conceded, wides, noballs) " +
            "  SELECT m.season_year, d.bowler_id, COUNT(w.wicket_id), COUNT(*), " +
            "    SUM(d.runs_total), " +
            "    SUM(CASE WHEN e.extra_kind = 'wides' THEN 1 ELSE 0 END), " +
            "    SUM(CASE WHEN e.extra_kind = 'noballs' THEN 1 ELSE 0 END) " +
            "  FROM delivery d JOIN [over] o ON d.over_id = o.over_id " +
            "  JOIN innings i ON o.innings_id = i.innings_id " +
            "  JOIN match m ON i.match_id = m.match_id " +
            "  LEFT JOIN wicket w ON d.delivery_id = w.delivery_id " +
            "  LEFT JOIN delivery_extra de ON d.delivery_id = de.delivery_id " +
            "  LEFT JOIN extra_type e ON de.extra_type_id = e.extra_type_id " +
            "  GROUP BY m.season_year, d.bowler_id; " +
            "END",
            
            "CREATE OR ALTER PROCEDURE sp_update_team_summary AS " +
            "BEGIN " +
            "  TRUNCATE TABLE team_season_record; " +
            "  INSERT INTO team_season_record (season_year, team_id, matches, wins, losses, no_result) " +
            "  SELECT m.season_year, t.team_id, COUNT(DISTINCT m.match_id), " +
            "    SUM(CASE WHEN o.winner_team_id = t.team_id THEN 1 ELSE 0 END), " +
            "    SUM(CASE WHEN o.winner_team_id IS NOT NULL AND o.winner_team_id != t.team_id THEN 1 ELSE 0 END), " +
            "    SUM(CASE WHEN o.winner_team_id IS NULL THEN 1 ELSE 0 END) " +
            "  FROM team t JOIN match_team mt ON t.team_id = mt.team_id " +
            "  JOIN match m ON mt.match_id = m.match_id " +
            "  LEFT JOIN outcome o ON m.match_id = o.match_id " +
            "  GROUP BY m.season_year, t.team_id; " +
            "END"
        };
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            for (String proc : procedures) {
                stmt.execute(proc);
            }
            ConsoleColors.printInfo("Stored procedures created/updated");
        }
    }
    
    /**
     * Get summary statistics for verification
     */
    public void displaySummaryStats() throws SQLException {
        ConsoleColors.printHeader("📊 Summary Table Statistics");
        
        String[] queries = {
            "SELECT 'Batting Records' AS type, COUNT(*) AS count FROM player_season_batting",
            "SELECT 'Bowling Records' AS type, COUNT(*) AS count FROM player_season_bowling",
            "SELECT 'Award Records' AS type, COUNT(*) AS count FROM player_season_awards",
            "SELECT 'Team Season Records' AS type, COUNT(*) AS count FROM team_season_record",
            "SELECT 'Season Champions' AS type, COUNT(*) AS count FROM season_champion"
        };
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            for (String query : queries) {
                ResultSet rs = stmt.executeQuery(query);
                if (rs.next()) {
                    System.out.printf("  %-25s: %d%n", rs.getString("type"), rs.getInt("count"));
                }
                rs.close();
            }
        }
        
        // Display top performers
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Top Run Scorers All Time:" + ConsoleColors.RESET);
        String topScorers = 
            "SELECT TOP 5 p.full_name, SUM(b.runs) AS total_runs " +
            "FROM player_season_batting b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "ORDER BY total_runs DESC";
        
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(topScorers)) {
            int rank = 1;
            while (rs.next()) {
                System.out.printf("  %d. %-25s %d runs%n", rank++, rs.getString("full_name"), rs.getInt("total_runs"));
            }
        }
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "Top Wicket Takers All Time:" + ConsoleColors.RESET);
        String topWicketTakers = 
            "SELECT TOP 5 p.full_name, SUM(b.wickets) AS total_wickets " +
            "FROM player_season_bowling b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "ORDER BY total_wickets DESC";
        
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(topWicketTakers)) {
            int rank = 1;
            while (rs.next()) {
                System.out.printf("  %d. %-25s %d wickets%n", rank++, rs.getString("full_name"), rs.getInt("total_wickets"));
            }
        }
    }
    
    public int getUpdatedCount() { return updatedCount; }
    public int getErrorCount() { return errorCount; }
    public void resetCounters() { updatedCount = 0; errorCount = 0; }
}