package Database_Queries;

import Database_Connection_Manager.DatabaseManager;
import Utility_Manger_Database.ConsoleColors;
import java.sql.*;
import java.util.*;

public class QueryExecutor {
    private DatabaseManager dbManager;
    
    public QueryExecutor(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }
    
    /**
     * Execute a query by name and display results
     */
    public void executeQuery(String queryName) {
        String sql = getQuerySQL(queryName);
        if (sql == null) {
            ConsoleColors.printError("Query not implemented yet: " + queryName);
            return;
        }
        
        ConsoleColors.printHeader(queryName);
        
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            // Print header
            printTableHeader(metaData, columnCount);
            
            // Print data
            int rowCount = 0;
            while (rs.next()) {
                printTableRow(rs, columnCount);
                rowCount++;
                if (rowCount >= 100) {
                    System.out.println(ConsoleColors.YELLOW + "\n... showing first 100 rows only" + ConsoleColors.RESET);
                    break;
                }
            }
            
            printTableFooter(rowCount);
            
        } catch (SQLException e) {
            ConsoleColors.printError("Query failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private String getQuerySQL(String queryName) {
        Map<String, String> queries = new HashMap<>();
        
        // ==================== BATTING LEADERBOARDS ====================
        queries.put("Top 10 Run Scorers - All Time",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  SUM(b.runs) AS Total_Runs, " +
            "  SUM(b.balls_faced) AS Balls_Faced, " +
            "  CAST(ROUND(CAST(SUM(b.runs) AS FLOAT) / NULLIF(SUM(b.balls_faced), 0) * 100, 2) AS DECIMAL(10,2)) AS Strike_Rate, " +
            "  SUM(b.fours) AS Fours, " +
            "  SUM(b.sixes) AS Sixes, " +
            "  SUM(b.hundreds) AS Centuries, " +
            "  SUM(b.fifties) AS Fifties " +
            "FROM player_season_batting b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "ORDER BY Total_Runs DESC");
        
        queries.put("Best Batting Average (Min 1000 runs)",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  SUM(b.runs) AS Total_Runs, " +
            "  COUNT(DISTINCT b.season_year) AS Seasons, " +
            "  CAST(ROUND(CAST(SUM(b.runs) AS FLOAT) / NULLIF(SUM(b.outs), 0), 2) AS DECIMAL(10,2)) AS Batting_Average, " +
            "  SUM(b.runs) / NULLIF(COUNT(DISTINCT b.season_year), 0) AS Runs_Per_Season " +
            "FROM player_season_batting b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "HAVING SUM(b.runs) >= 1000 " +
            "ORDER BY Batting_Average DESC");
        
        queries.put("Best Batting Strike Rate (Min 500 runs)",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  SUM(b.runs) AS Total_Runs, " +
            "  SUM(b.balls_faced) AS Balls_Faced, " +
            "  CAST(ROUND(CAST(SUM(b.runs) AS FLOAT) / NULLIF(SUM(b.balls_faced), 0) * 100, 2) AS DECIMAL(10,2)) AS Strike_Rate, " +
            "  SUM(b.sixes) AS Sixes " +
            "FROM player_season_batting b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "HAVING SUM(b.runs) >= 500 " +
            "ORDER BY Strike_Rate DESC");
        
        queries.put("Most Sixes in IPL History",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  SUM(b.sixes) AS Total_Sixes, " +
            "  SUM(b.runs) AS Total_Runs, " +
            "  SUM(b.balls_faced) AS Balls_Faced " +
            "FROM player_season_batting b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "ORDER BY Total_Sixes DESC");
        
        queries.put("Most Fours in IPL History",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  SUM(b.fours) AS Total_Fours, " +
            "  SUM(b.runs) AS Total_Runs, " +
            "  SUM(b.balls_faced) AS Balls_Faced " +
            "FROM player_season_batting b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "ORDER BY Total_Fours DESC");
        
        queries.put("Highest Individual Score in a Match",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  SUM(d.runs_batter) AS Score, " +
            "  COUNT(*) AS Balls, " +
            "  CAST(m.match_date AS VARCHAR) AS Match_Date, " +
            "  m.event_name AS Event " +
            "FROM delivery d " +
            "JOIN [over] o ON d.over_id = o.over_id " +
            "JOIN innings i ON o.innings_id = i.innings_id " +
            "JOIN match m ON i.match_id = m.match_id " +
            "JOIN person p ON d.batter_id = p.person_id " +
            "GROUP BY p.full_name, m.match_date, m.event_name, m.match_id " +
            "ORDER BY Score DESC");
        
        queries.put("Most Centuries in IPL History",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  SUM(b.hundreds) AS Centuries, " +
            "  SUM(b.runs) AS Total_Runs " +
            "FROM player_season_batting b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "ORDER BY Centuries DESC");
        
        queries.put("Most Fifties in IPL History",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  SUM(b.fifties) AS Fifties, " +
            "  SUM(b.hundreds) AS Centuries, " +
            "  SUM(b.runs) AS Total_Runs " +
            "FROM player_season_batting b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "ORDER BY Fifties DESC");
        
        // ==================== BOWLING LEADERBOARDS ====================
        queries.put("Top 10 Wicket Takers - All Time",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  SUM(b.wickets) AS Total_Wickets, " +
            "  SUM(b.balls_bowled) AS Balls_Bowled, " +
            "  SUM(b.runs_conceded) AS Runs_Conceded, " +
            "  CAST(ROUND(CAST(SUM(b.runs_conceded) AS FLOAT) / NULLIF(SUM(b.wickets), 0), 2) AS DECIMAL(10,2)) AS Bowling_Average, " +
            "  CAST(ROUND(CAST(SUM(b.runs_conceded) AS FLOAT) / NULLIF(SUM(b.balls_bowled), 0) * 6, 2) AS DECIMAL(10,2)) AS Economy_Rate " +
            "FROM player_season_bowling b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "ORDER BY Total_Wickets DESC");
        
        queries.put("Best Bowling Average (Min 50 wickets)",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  SUM(b.wickets) AS Total_Wickets, " +
            "  SUM(b.runs_conceded) AS Runs_Conceded, " +
            "  CAST(ROUND(CAST(SUM(b.runs_conceded) AS FLOAT) / NULLIF(SUM(b.wickets), 0), 2) AS DECIMAL(10,2)) AS Bowling_Average, " +
            "  CAST(ROUND(CAST(SUM(b.runs_conceded) AS FLOAT) / NULLIF(SUM(b.balls_bowled), 0) * 6, 2) AS DECIMAL(10,2)) AS Economy_Rate " +
            "FROM player_season_bowling b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "HAVING SUM(b.wickets) >= 50 " +
            "ORDER BY Bowling_Average ASC");
        
        queries.put("Best Bowling Economy Rate (Min 500 balls)",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  SUM(b.wickets) AS Total_Wickets, " +
            "  SUM(b.balls_bowled) AS Balls_Bowled, " +
            "  SUM(b.runs_conceded) AS Runs_Conceded, " +
            "  CAST(ROUND(CAST(SUM(b.runs_conceded) AS FLOAT) / NULLIF(SUM(b.balls_bowled), 0) * 6, 2) AS DECIMAL(10,2)) AS Economy_Rate " +
            "FROM player_season_bowling b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "HAVING SUM(b.balls_bowled) >= 500 " +
            "ORDER BY Economy_Rate ASC");
        
        queries.put("Best Bowling Figures in a Match",
            "SELECT TOP 10 " +
            "  p.full_name AS Bowler, " +
            "  COUNT(w.wicket_id) AS Wickets, " +
            "  SUM(d.runs_total) AS Runs_Given, " +
            "  CAST(m.match_date AS VARCHAR) AS Match_Date, " +
            "  m.event_name AS Event " +
            "FROM wicket w " +
            "JOIN delivery d ON w.delivery_id = d.delivery_id " +
            "JOIN [over] o ON d.over_id = o.over_id " +
            "JOIN innings i ON o.innings_id = i.innings_id " +
            "JOIN match m ON i.match_id = m.match_id " +
            "JOIN person p ON d.bowler_id = p.person_id " +
            "GROUP BY p.full_name, m.match_date, m.event_name, m.match_id " +
            "ORDER BY Wickets DESC, Runs_Given ASC");
        
        queries.put("Most Wickets in a Single Season",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  b.season_year AS Season, " +
            "  b.wickets AS Wickets, " +
            "  b.runs_conceded AS Runs_Conceded, " +
            "  CAST(ROUND(CAST(b.runs_conceded AS FLOAT) / NULLIF(b.wickets, 0), 2) AS DECIMAL(10,2)) AS Bowling_Average " +
            "FROM player_season_bowling b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "ORDER BY b.wickets DESC");
        
        queries.put("Most Dot Balls Bowled",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  COUNT(*) AS Dot_Balls " +
            "FROM delivery d " +
            "JOIN person p ON d.bowler_id = p.person_id " +
            "WHERE d.runs_total = 0 " +
            "GROUP BY p.full_name " +
            "ORDER BY Dot_Balls DESC");
        
        queries.put("Most Maidens Bowled",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  COUNT(*) AS Maidens " +
            "FROM delivery d " +
            "JOIN [over] o ON d.over_id = o.over_id " +
            "JOIN person p ON d.bowler_id = p.person_id " +
            "GROUP BY o.over_id, p.full_name, o.innings_id " +
            "HAVING SUM(d.runs_total) = 0 AND COUNT(*) = 6 " +
            "ORDER BY Maidens DESC");
        
        queries.put("Best Bowling Strike Rate (Min 50 wickets)",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  SUM(b.wickets) AS Total_Wickets, " +
            "  SUM(b.balls_bowled) AS Balls_Bowled, " +
            "  CAST(ROUND(CAST(SUM(b.balls_bowled) AS FLOAT) / NULLIF(SUM(b.wickets), 0), 2) AS DECIMAL(10,2)) AS Strike_Rate " +
            "FROM player_season_bowling b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "HAVING SUM(b.wickets) >= 50 " +
            "ORDER BY Strike_Rate ASC");
        
        // ==================== TEAM STATISTICS ====================
        queries.put("Team Performance by Season",
            "SELECT " +
            "  t.team_name AS Team, " +
            "  tsr.season_year AS Season, " +
            "  tsr.matches AS Matches, " +
            "  tsr.wins AS Wins, " +
            "  tsr.losses AS Losses, " +
            "  tsr.no_result AS No_Result, " +
            "  CAST(ROUND(CAST(tsr.wins AS FLOAT) / NULLIF(tsr.matches, 0) * 100, 2) AS DECIMAL(10,2)) AS Win_Percentage " +
            "FROM team_season_record tsr " +
            "JOIN team t ON tsr.team_id = t.team_id " +
            "ORDER BY tsr.season_year DESC, Win_Percentage DESC");
        
        queries.put("Head-to-Head Records between Teams",
            "SELECT " +
            "  t1.team_name AS Team1, " +
            "  t2.team_name AS Team2, " +
            "  COUNT(*) AS Matches_Played, " +
            "  SUM(CASE WHEN o.winner_team_id = t1.team_id THEN 1 ELSE 0 END) AS Team1_Wins, " +
            "  SUM(CASE WHEN o.winner_team_id = t2.team_id THEN 1 ELSE 0 END) AS Team2_Wins " +
            "FROM match_team mt1 " +
            "JOIN match_team mt2 ON mt1.match_id = mt2.match_id AND mt1.team_id < mt2.team_id " +
            "JOIN team t1 ON mt1.team_id = t1.team_id " +
            "JOIN team t2 ON mt2.team_id = t2.team_id " +
            "JOIN match m ON mt1.match_id = m.match_id " +
            "LEFT JOIN outcome o ON m.match_id = o.match_id " +
            "GROUP BY t1.team_name, t2.team_name " +
            "ORDER BY Matches_Played DESC");
        
        queries.put("Most IPL Championships",
            "SELECT TOP 10 " +
            "  t.team_name AS Team, " +
            "  COUNT(*) AS Championships " +
            "FROM season_champion sc " +
            "JOIN team t ON sc.champion_team_id = t.team_id " +
            "GROUP BY t.team_name " +
            "ORDER BY Championships DESC");
        
        queries.put("Team with Most Playoffs Appearances",
            "SELECT " +
            "  t.team_name AS Team, " +
            "  COUNT(DISTINCT sc.season_year) AS Playoff_Appearances " +
            "FROM season_champion sc " +
            "JOIN team t ON sc.champion_team_id = t.team_id " +
            "GROUP BY t.team_name " +
            "ORDER BY Playoff_Appearances DESC");
        
        queries.put("Best Home Record",
            "SELECT TOP 10 " +
            "  t.team_name AS Team, " +
            "  COUNT(*) AS Home_Matches, " +
            "  SUM(CASE WHEN o.winner_team_id = mt.team_id THEN 1 ELSE 0 END) AS Home_Wins, " +
            "  CAST(ROUND(CAST(SUM(CASE WHEN o.winner_team_id = mt.team_id THEN 1 ELSE 0 END) AS FLOAT) / COUNT(*) * 100, 2) AS DECIMAL(10,2)) AS Home_Win_Pct " +
            "FROM match_team mt " +
            "JOIN match m ON mt.match_id = m.match_id " +
            "JOIN team t ON mt.team_id = t.team_id " +
            "LEFT JOIN outcome o ON m.match_id = o.match_id " +
            "GROUP BY t.team_name, mt.team_id " +
            "ORDER BY Home_Win_Pct DESC");
        
        queries.put("Best Away Record",
            "SELECT TOP 10 " +
            "  t.team_name AS Team, " +
            "  COUNT(*) AS Away_Matches, " +
            "  SUM(CASE WHEN o.winner_team_id = mt.team_id THEN 1 ELSE 0 END) AS Away_Wins, " +
            "  CAST(ROUND(CAST(SUM(CASE WHEN o.winner_team_id = mt.team_id THEN 1 ELSE 0 END) AS FLOAT) / COUNT(*) * 100, 2) AS DECIMAL(10,2)) AS Away_Win_Pct " +
            "FROM match_team mt " +
            "JOIN match m ON mt.match_id = m.match_id " +
            "JOIN team t ON mt.team_id = t.team_id " +
            "LEFT JOIN outcome o ON m.match_id = o.match_id " +
            "GROUP BY t.team_name, mt.team_id " +
            "ORDER BY Away_Win_Pct DESC");
        
        queries.put("Team Winning Percentage All Time",
            "SELECT " +
            "  t.team_name AS Team, " +
            "  SUM(tsr.matches) AS Total_Matches, " +
            "  SUM(tsr.wins) AS Total_Wins, " +
            "  SUM(tsr.losses) AS Total_Losses, " +
            "  CAST(ROUND(CAST(SUM(tsr.wins) AS FLOAT) / NULLIF(SUM(tsr.matches), 0) * 100, 2) AS DECIMAL(10,2)) AS Overall_Win_Pct " +
            "FROM team_season_record tsr " +
            "JOIN team t ON tsr.team_id = t.team_id " +
            "GROUP BY t.team_name " +
            "ORDER BY Overall_Win_Pct DESC");
        
        // ==================== VENUE & MATCH STATISTICS ====================
        queries.put("Most Successful Venues by Win Percentage",
            "SELECT TOP 10 " +
            "  v.venue_name AS Venue, " +
            "  COUNT(*) AS Matches, " +
            "  COUNT(DISTINCT m.season_year) AS Seasons, " +
            "  v.city AS City " +
            "FROM venue v " +
            "JOIN match m ON v.venue_id = m.venue_id " +
            "GROUP BY v.venue_name, v.city " +
            "ORDER BY Matches DESC");
        
        queries.put("Highest Scoring Venues",
            "SELECT TOP 10 " +
            "  v.venue_name AS Venue, " +
            "  AVG(CAST(d.runs_total AS FLOAT)) AS Avg_Runs_Per_Delivery, " +
            "  COUNT(*) AS Total_Deliveries " +
            "FROM delivery d " +
            "JOIN [over] o ON d.over_id = o.over_id " +
            "JOIN innings i ON o.innings_id = i.innings_id " +
            "JOIN match m ON i.match_id = m.match_id " +
            "JOIN venue v ON m.venue_id = v.venue_id " +
            "GROUP BY v.venue_name " +
            "ORDER BY Avg_Runs_Per_Delivery DESC");
        
        queries.put("Toss Impact Analysis",
            "SELECT " +
            "  COUNT(*) AS Total_Matches, " +
            "  SUM(CASE WHEN toss.winner_team_id = outcome.winner_team_id THEN 1 ELSE 0 END) AS Toss_Winner_Also_Match_Winner, " +
            "  CAST(ROUND(CAST(SUM(CASE WHEN toss.winner_team_id = outcome.winner_team_id THEN 1 ELSE 0 END) AS FLOAT) / COUNT(*) * 100, 2) AS DECIMAL(10,2)) AS Percentage " +
            "FROM match m " +
            "JOIN toss ON m.match_id = toss.match_id " +
            "JOIN outcome ON m.match_id = outcome.match_id");
        
        queries.put("Close Finishes",
            "SELECT TOP 20 " +
            "  CAST(m.match_date AS VARCHAR) AS Match_Date, " +
            "  t1.team_name AS Winner, " +
            "  t2.team_name AS Loser, " +
            "  CASE WHEN o.win_by_runs > 0 THEN 'Won by ' + CAST(o.win_by_runs AS VARCHAR) + ' runs' " +
            "       WHEN o.win_by_wickets > 0 THEN 'Won by ' + CAST(o.win_by_wickets AS VARCHAR) + ' wickets' " +
            "       ELSE 'Unknown' END AS Margin " +
            "FROM outcome o " +
            "JOIN match m ON o.match_id = m.match_id " +
            "JOIN team t1 ON o.winner_team_id = t1.team_id " +
            "JOIN match_team mt ON m.match_id = mt.match_id AND mt.team_id != o.winner_team_id " +
            "JOIN team t2 ON mt.team_id = t2.team_id " +
            "WHERE (o.win_by_runs BETWEEN 1 AND 10) OR (o.win_by_wickets BETWEEN 1 AND 2) " +
            "ORDER BY m.match_date DESC");
        
        queries.put("Season-wise Match Statistics",
            "SELECT " +
            "  m.season_year AS Season, " +
            "  COUNT(*) AS Total_Matches, " +
            "  AVG(CAST(d.runs_total AS FLOAT)) AS Avg_Runs_Per_Delivery " +
            "FROM match m " +
            "JOIN innings i ON m.match_id = i.match_id " +
            "JOIN [over] o ON i.innings_id = o.innings_id " +
            "JOIN delivery d ON o.over_id = d.over_id " +
            "GROUP BY m.season_year " +
            "ORDER BY m.season_year DESC");
        
        queries.put("Most Player of the Match Awards by Venue",
            "SELECT TOP 10 " +
            "  v.venue_name AS Venue, " +
            "  p.full_name AS Player, " +
            "  COUNT(*) AS Awards " +
            "FROM player_of_match pom " +
            "JOIN match m ON pom.match_id = m.match_id " +
            "JOIN venue v ON m.venue_id = v.venue_id " +
            "JOIN person p ON pom.person_id = p.person_id " +
            "GROUP BY v.venue_name, p.full_name " +
            "ORDER BY Awards DESC");
        
        // ==================== SEASON SUMMARY ====================
        queries.put("Complete Season Summary Dashboard",
            "SELECT " +
            "  m.season_year AS Season, " +
            "  COUNT(DISTINCT m.match_id) AS Matches, " +
            "  COUNT(DISTINCT d.batter_id) AS Batters, " +
            "  COUNT(DISTINCT d.bowler_id) AS Bowlers, " +
            "  SUM(d.runs_total) AS Total_Runs, " +
            "  COUNT(w.wicket_id) AS Total_Wickets " +
            "FROM match m " +
            "JOIN innings i ON m.match_id = i.match_id " +
            "JOIN [over] o ON i.innings_id = o.innings_id " +
            "JOIN delivery d ON o.over_id = d.over_id " +
            "LEFT JOIN wicket w ON d.delivery_id = w.delivery_id " +
            "GROUP BY m.season_year " +
            "ORDER BY m.season_year DESC");
        
        queries.put("Orange Cap Winners by Season",
            "WITH Season_Runs AS ( " +
            "  SELECT " +
            "    m.season_year, " +
            "    d.batter_id, " +
            "    SUM(d.runs_batter) AS runs " +
            "  FROM delivery d " +
            "  JOIN [over] o ON d.over_id = o.over_id " +
            "  JOIN innings i ON o.innings_id = i.innings_id " +
            "  JOIN match m ON i.match_id = m.match_id " +
            "  GROUP BY m.season_year, d.batter_id " +
            ") " +
            "SELECT " +
            "  sr.season_year AS Season, " +
            "  p.full_name AS Player, " +
            "  sr.runs AS Runs " +
            "FROM Season_Runs sr " +
            "JOIN person p ON sr.batter_id = p.person_id " +
            "WHERE sr.runs = (SELECT MAX(runs) FROM Season_Runs sr2 WHERE sr2.season_year = sr.season_year) " +
            "ORDER BY sr.season_year DESC");
        
        queries.put("Purple Cap Winners by Season",
            "WITH Season_Wickets AS ( " +
            "  SELECT " +
            "    m.season_year, " +
            "    d.bowler_id, " +
            "    COUNT(w.wicket_id) AS wickets " +
            "  FROM delivery d " +
            "  JOIN [over] o ON d.over_id = o.over_id " +
            "  JOIN innings i ON o.innings_id = i.innings_id " +
            "  JOIN match m ON i.match_id = m.match_id " +
            "  LEFT JOIN wicket w ON d.delivery_id = w.delivery_id " +
            "  GROUP BY m.season_year, d.bowler_id " +
            ") " +
            "SELECT " +
            "  sw.season_year AS Season, " +
            "  p.full_name AS Player, " +
            "  sw.wickets AS Wickets " +
            "FROM Season_Wickets sw " +
            "JOIN person p ON sw.bowler_id = p.person_id " +
            "WHERE sw.wickets = (SELECT MAX(wickets) FROM Season_Wickets sw2 WHERE sw2.season_year = sw.season_year) " +
            "ORDER BY sw.season_year DESC");
        
        queries.put("Most Valuable Player by Season",
            "WITH Player_Stats AS ( " +
            "  SELECT " +
            "    b.season_year, " +
            "    b.person_id, " +
            "    (COALESCE(b.runs, 0) + (COALESCE(bw.wickets, 0) * 20)) AS impact_score " +
            "  FROM player_season_batting b " +
            "  LEFT JOIN player_season_bowling bw ON b.season_year = bw.season_year AND b.person_id = bw.person_id " +
            ") " +
            "SELECT TOP 5 " +
            "  ps.season_year AS Season, " +
            "  p.full_name AS Player, " +
            "  ps.impact_score AS Impact_Score " +
            "FROM Player_Stats ps " +
            "JOIN person p ON ps.person_id = p.person_id " +
            "ORDER BY ps.season_year DESC, ps.impact_score DESC");
        
        queries.put("Season Comparison Statistics",
            "SELECT " +
            "  m.season_year AS Season, " +
            "  COUNT(DISTINCT m.match_id) AS Matches, " +
            "  SUM(d.runs_total) AS Total_Runs, " +
            "  AVG(CAST(d.runs_total AS FLOAT)) AS Avg_Runs_Per_Ball, " +
            "  COUNT(w.wicket_id) AS Total_Wickets, " +
            "  CAST(ROUND(CAST(COUNT(w.wicket_id) AS FLOAT) / COUNT(DISTINCT m.match_id), 2) AS DECIMAL(10,2)) AS Wickets_Per_Match " +
            "FROM match m " +
            "JOIN innings i ON m.match_id = i.match_id " +
            "JOIN [over] o ON i.innings_id = o.innings_id " +
            "JOIN delivery d ON o.over_id = d.over_id " +
            "LEFT JOIN wicket w ON d.delivery_id = w.delivery_id " +
            "GROUP BY m.season_year " +
            "ORDER BY m.season_year DESC");
        
        queries.put("Season Champions History",
            "SELECT " +
            "  sc.season_year AS Season, " +
            "  t.team_name AS Champion " +
            "FROM season_champion sc " +
            "JOIN team t ON sc.champion_team_id = t.team_id " +
            "ORDER BY sc.season_year DESC");
        
        // ==================== PLAYER AWARDS ====================
        queries.put("Most Player of the Match Awards - All Time",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  COUNT(*) AS Awards " +
            "FROM player_of_match pom " +
            "JOIN person p ON pom.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "ORDER BY Awards DESC");
        
        queries.put("Most Player of the Match Awards by Season",
            "SELECT " +
            "  m.season_year AS Season, " +
            "  p.full_name AS Player, " +
            "  COUNT(*) AS Awards " +
            "FROM player_of_match pom " +
            "JOIN match m ON pom.match_id = m.match_id " +
            "JOIN person p ON pom.person_id = p.person_id " +
            "GROUP BY m.season_year, p.full_name " +
            "ORDER BY m.season_year DESC, Awards DESC");
        
        queries.put("Most Player of the Series Awards",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  COUNT(DISTINCT m.season_year) AS Series_Awards " +
            "FROM player_of_match pom " +
            "JOIN match m ON pom.match_id = m.match_id " +
            "JOIN person p ON pom.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "ORDER BY Series_Awards DESC");
        
        queries.put("Players with Most Awards Combined",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  COUNT(*) AS Total_Awards " +
            "FROM player_of_match pom " +
            "JOIN person p ON pom.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "ORDER BY Total_Awards DESC");
        
        queries.put("Youngest Player of the Match Winner",
            "SELECT TOP 5 " +
            "  p.full_name AS Player, " +
            "  CAST(MIN(m.match_date) AS VARCHAR) AS First_Award_Date, " +
            "  COUNT(*) AS Awards " +
            "FROM player_of_match pom " +
            "JOIN person p ON pom.person_id = p.person_id " +
            "JOIN match m ON pom.match_id = m.match_id " +
            "GROUP BY p.full_name " +
            "ORDER BY First_Award_Date ASC");
        
        queries.put("Oldest Player of the Match Winner",
            "SELECT TOP 5 " +
            "  p.full_name AS Player, " +
            "  CAST(MAX(m.match_date) AS VARCHAR) AS Last_Award_Date, " +
            "  COUNT(*) AS Awards " +
            "FROM player_of_match pom " +
            "JOIN person p ON pom.person_id = p.person_id " +
            "JOIN match m ON pom.match_id = m.match_id " +
            "GROUP BY p.full_name " +
            "ORDER BY Last_Award_Date DESC");
        
        return queries.get(queryName);
    }
    
    private void printTableHeader(ResultSetMetaData metaData, int columnCount) throws SQLException {
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "┌" + "─".repeat(columnCount * 22) + "┐" + ConsoleColors.RESET);
        System.out.print(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
        for (int i = 1; i <= columnCount; i++) {
            String columnName = metaData.getColumnName(i);
            System.out.printf(ConsoleColors.GREEN_BOLD + "%-20s" + ConsoleColors.RESET + "│", columnName);
        }
        System.out.println();
        System.out.println(ConsoleColors.CYAN_BOLD + "├" + "─".repeat(columnCount * 22) + "┤" + ConsoleColors.RESET);
    }
    
    private void printTableRow(ResultSet rs, int columnCount) throws SQLException {
        System.out.print(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
        for (int i = 1; i <= columnCount; i++) {
            String value = rs.getString(i);
            if (value == null) value = "NULL";
            if (value.length() > 18) value = value.substring(0, 15) + "...";
            System.out.printf("%-20s│", value);
        }
        System.out.println();
    }
    
    private void printTableFooter(int rowCount) {
        System.out.println(ConsoleColors.CYAN_BOLD + "└" + "─".repeat(22) + "┘" + ConsoleColors.RESET);
        ConsoleColors.printInfo("Total rows: " + rowCount);
    }
}