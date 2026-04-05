package Database_Schema_Manager;

import Database_Connection_Manager.DatabaseManager;
import Utility_Manger_Database.ConsoleColors;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.*;
import java.nio.file.*;
import java.sql.*;
import java.util.*;

public class JsonDataLoader {
    private DatabaseManager dbManager;
    private Map<String, Integer> personIdCache = new HashMap<>();
    private Map<String, Integer> teamIdCache = new HashMap<>();
    private Map<String, Integer> venueIdCache = new HashMap<>();
    private Map<String, Integer> wicketTypeIdCache = new HashMap<>();
    private Map<String, Integer> extraTypeIdCache = new HashMap<>();
    private Map<String, String> personNameToIdCache = new HashMap<>();
    private Set<String> processedSourceFiles = new HashSet<>();
    private int matchId = 0;
    private int loadedCount = 0;
    private int errorCount = 0;
    private int skippedCount = 0;

    //
    private static final int COMIT_BATCH_SIZE=25;
    private static final int KEEP_ALIVE_BATCH_SIZE=10;
    private int batchCounter=0;
    private int keepAliveCounter=0;
    
    // Team name mappings - historical to current
    private static final Map<String, String> TEAM_NAME_MAPPINGS = new HashMap<>();
    
    static {
        // Historical team name changes
        TEAM_NAME_MAPPINGS.put("Deccan Chargers", "Sunrisers Hyderabad");
        TEAM_NAME_MAPPINGS.put("Royal Challengers Bangalore", "Royal Challengers Bengaluru");
        TEAM_NAME_MAPPINGS.put("Delhi Daredevils", "Delhi Capitals");
        TEAM_NAME_MAPPINGS.put("Kings XI Punjab", "Punjab Kings");
        
        // Alternative names/abbreviations
        TEAM_NAME_MAPPINGS.put("RCB", "Royal Challengers Bengaluru");
        TEAM_NAME_MAPPINGS.put("KKR", "Kolkata Knight Riders");
        TEAM_NAME_MAPPINGS.put("MI", "Mumbai Indians");
        TEAM_NAME_MAPPINGS.put("CSK", "Chennai Super Kings");
        TEAM_NAME_MAPPINGS.put("RR", "Rajasthan Royals");
        TEAM_NAME_MAPPINGS.put("SRH", "Sunrisers Hyderabad");
        TEAM_NAME_MAPPINGS.put("DC", "Delhi Capitals");
        TEAM_NAME_MAPPINGS.put("PBKS", "Punjab Kings");
        TEAM_NAME_MAPPINGS.put("GT", "Gujarat Titans");
        TEAM_NAME_MAPPINGS.put("LSG", "Lucknow Super Giants");
        TEAM_NAME_MAPPINGS.put("RPS", "Rising Pune Supergiant");
        TEAM_NAME_MAPPINGS.put("GL", "Gujarat Lions");
    }
    
    public JsonDataLoader(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        try {
            loadLookupCache();
            WicketTypes();
            loadPersonNameCache();
            loadExistingSourceFiles();
        } catch (SQLException e) {
            ConsoleColors.printError("Failed to load lookup cache: " + e.getMessage());
        }
    }
    
    private void loadExistingSourceFiles() throws SQLException {
        String query = "SELECT source_file FROM match";
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                processedSourceFiles.add(rs.getString("source_file"));
            }
        }
        if (processedSourceFiles.size() > 0) {
            ConsoleColors.printInfo("Loaded " + processedSourceFiles.size() + " existing matches from database");
        }
    }
    
    private void loadLookupCache() throws SQLException {
        // Load teams with canonical names
        String query = "SELECT team_id, team_name FROM team";
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                teamIdCache.put(rs.getString("team_name"), rs.getInt("team_id"));
            }
        }
        
        // Load venues
        query = "SELECT venue_id, venue_name FROM venue";
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                venueIdCache.put(rs.getString("venue_name"), rs.getInt("venue_id"));
            }
        }
        
        // Load wicket types
        query = "SELECT wicket_type_id, wicket_kind FROM wicket_type";
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                wicketTypeIdCache.put(rs.getString("wicket_kind"), rs.getInt("wicket_type_id"));
            }
        }
        
        // Load extra types
        query = "SELECT extra_type_id, extra_kind FROM extra_type";
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                extraTypeIdCache.put(rs.getString("extra_kind"), rs.getInt("extra_type_id"));
            }
        }
    }
    
    private void loadPersonNameCache() throws SQLException {
        String query = "SELECT person_id, full_name FROM person";
        try (Statement stmt = dbManager.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                String personId = rs.getString("person_id");
                String fullName = rs.getString("full_name");
                personNameToIdCache.put(fullName, personId);
                personIdCache.put(personId, 0);
            }
        }
    }
    
public void loadMultipleFiles(String directoryPath) throws IOException, SQLException {
    ConsoleColors.printHeader("📥 Loading JSON Files from: " + directoryPath);
    
    Path dir = Paths.get(directoryPath);
    if (!Files.exists(dir)) {
        throw new IOException("Directory does not exist: " + directoryPath);
    }
    
    // Set auto-commit to false for batch processing
    dbManager.getConnection().setAutoCommit(false);
    
    // Set a longer timeout
    try (Statement stmt = dbManager.getConnection().createStatement()) {
        stmt.execute("SET LOCK_TIMEOUT 1800000"); // 30 minutes
    }
    
    // Find all JSON files
    List<Path> jsonFiles = new ArrayList<>();
    try (DirectoryStream<Path> stream = Files.newDirectoryStream(dir, "*.json")) {
        for (Path path : stream) {
            jsonFiles.add(path);
        }
    }
    
    // Sort files for consistent processing
    Collections.sort(jsonFiles, (a, b) -> a.getFileName().toString().compareTo(b.getFileName().toString()));
    
    if (jsonFiles.isEmpty()) {
        ConsoleColors.printWarning("No JSON files found in directory");
        return;
    }
    
    ConsoleColors.printInfo("Found " + jsonFiles.size() + " JSON files to process");
    System.out.println();
    
    loadedCount = 0;
    errorCount = 0;
    skippedCount = 0;
    batchCounter = 0;
    keepAliveCounter = 0;
    int total = jsonFiles.size();
    int current = 0;
    
    for (Path file : jsonFiles) {
        current++;
        System.out.print(ConsoleColors.CYAN + "[" + current + "/" + total + "] " + ConsoleColors.RESET);
        
        // Check connection before processing
        if (!isConnectionValid()) {
            ConsoleColors.printWarning("Connection lost, attempting to reconnect...");
            reconnect();
        }
        
        try {
            boolean loaded = loadJSONFile(file.toString());
            if (loaded) {
                loadedCount++;
                batchCounter++;
                keepAliveCounter++;
                
                // Commit batch after every COMMIT_BATCH_SIZE files
                if (batchCounter >= COMIT_BATCH_SIZE) {
                    commitBatch();
                }
                
                // Send keep-alive query every KEEP_ALIVE_BATCH files
                if (keepAliveCounter >= KEEP_ALIVE_BATCH_SIZE) {
                    keepAlive();
                    keepAliveCounter = 0;
                }
            } else {
                skippedCount++;
            }
        } catch (SQLException e) {
            errorCount++;
            String errorMsg = e.getMessage();
            if (errorMsg != null && errorMsg.length() > 100) {
                errorMsg = errorMsg.substring(0, 100) + "...";
            }
            ConsoleColors.printError("Failed: " + errorMsg);
            
            // Rollback this file's changes
            try {
                dbManager.getConnection().rollback();
            } catch (SQLException ex) {
                // Ignore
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
    
    // Final commit for any remaining operations
    if (batchCounter > 0) {
        commitBatch();
    }
    
    // Reset auto-commit
    dbManager.getConnection().setAutoCommit(true);
    
    System.out.println();
    ConsoleColors.printSuccess("✓ Loaded " + loadedCount + " files successfully");
    if (skippedCount > 0) {
        ConsoleColors.printInfo("ℹ Skipped " + skippedCount + " duplicate files");
    }
    if (errorCount > 0) {
        ConsoleColors.printWarning("⚠ Failed to load " + errorCount + " files");
    }

    
}



public boolean loadJSONFile(String filePath) throws SQLException, IOException {
    String fileName = Paths.get(filePath).getFileName().toString();
    
    // Read JSON file
    String content = new String(Files.readAllBytes(Paths.get(filePath)));
    JSONObject json = new JSONObject(content);
    
    // Extract meta and info
    JSONObject meta = json.getJSONObject("meta");
    JSONObject info = json.getJSONObject("info");
    
    // Create unique source_file identifier using filename
    String dataVersion = meta.has("data_version") ? meta.getString("data_version") : "1.0.0";
    String sourceFile = "v" + dataVersion + "_" + fileName.replace(".json", "");
    
    // Check for duplicate
    if (processedSourceFiles.contains(sourceFile)) {
        ConsoleColors.printInfo("Skipping duplicate: " + fileName);
        return false;
    }
    
    ConsoleColors.printStep("Processing: " + fileName);
    
    try {
        JSONArray innings = json.getJSONArray("innings");
        
        // Load match data
        loadMatch(info, sourceFile);
        
        // Load players from registry (maps names to IDs)
        if (info.has("registry") && info.getJSONObject("registry").has("people")) {
            JSONObject people = info.getJSONObject("registry").getJSONObject("people");
            loadPeople(people);
        }
        
        // Load match teams
        JSONArray teams = info.getJSONArray("teams");
        loadMatchTeams(teams);
        
        // Load match players
        if (info.has("players")) {
            JSONObject players = info.getJSONObject("players");
            loadMatchPlayers(players);
        }
        
        // Load officials
        if (info.has("officials")) {
            JSONObject officials = info.getJSONObject("officials");
            loadMatchOfficials(officials);
        }
        
        // Load player of match
        if (info.has("player_of_match")) {
            JSONArray playerOfMatch = info.getJSONArray("player_of_match");
            loadPlayerOfMatch(playerOfMatch);
        }
        
        // Load toss
        if (info.has("toss")) {
            JSONObject toss = info.getJSONObject("toss");
            loadToss(toss);
        }
        
        // Load outcome
        if (info.has("outcome")) {
            JSONObject outcome = info.getJSONObject("outcome");
            loadOutcome(outcome);
        }
        
        // Load innings data
        loadInnings(innings);
        
        // Mark as processed
        processedSourceFiles.add(sourceFile);
        
        String eventName = info.has("event") ? info.getJSONObject("event").getString("name") : "Unknown Event";
        int matchNumber = info.has("event") ? info.getJSONObject("event").optInt("match_number", 0) : 0;
        ConsoleColors.printSuccess("  ✓ Loaded: " + eventName + " - Match " + matchNumber);
        
        return true;
        
    } catch (SQLException e) {
        // Rollback this file's changes
        try {
            dbManager.getConnection().rollback();
        } catch (SQLException ex) {
            // Ignore rollback error
        }
        throw e;
    }
}

    
    private void loadMatch(JSONObject info, String sourceFile) throws SQLException {
        int venueId = 0;
        if (info.has("venue")) {
            String venueName = info.getString("venue");
            if (venueIdCache.containsKey(venueName)) {
                venueId = venueIdCache.get(venueName);
            } else {
                String insertVenue = "INSERT INTO venue (venue_name, city) VALUES (?, ?)";
                try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(
                        insertVenue, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, venueName);
                    pstmt.setString(2, info.optString("city", null));
                    pstmt.executeUpdate();
                    ResultSet rs = pstmt.getGeneratedKeys();
                    if (rs.next()) {
                        venueId = rs.getInt(1);
                        venueIdCache.put(venueName, venueId);
                    }
                }
            }
        }
        
        int seasonYear = 0;
        if (info.has("season")) {
            Object seasonObj = info.get("season");
            if (seasonObj instanceof String) {
                String season = (String) seasonObj;
                String[] parts = season.split("/");
                seasonYear = Integer.parseInt(parts[0]);
            } else if (seasonObj instanceof Integer) {
                seasonYear = (Integer) seasonObj;
            } else if (seasonObj instanceof Number) {
                seasonYear = ((Number) seasonObj).intValue();
            }
        }
        
        if (seasonYear == 0 && info.has("dates")) {
            JSONArray dates = info.getJSONArray("dates");
            String dateStr = dates.getString(0);
            seasonYear = Integer.parseInt(dateStr.substring(0, 4));
        }
        
        String insertSeason = "INSERT INTO season (season_year) VALUES (?)";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(insertSeason)) {
            pstmt.setInt(1, seasonYear);
            try {
                pstmt.executeUpdate();
            } catch (SQLException e) {
                // Season already exists
            }
        }
        
        // Get match stage from event object
        String matchStage = null;
        int matchNumber = 0;
        String eventName = null;
        if (info.has("event")) {
            JSONObject event = info.getJSONObject("event");
            matchNumber = event.optInt("match_number", 0);
            eventName = event.optString("name", null);
            matchStage = event.optString("stage", null);  // Get the stage (Final, Semi-Final, etc.)
        }
        
        // Updated INSERT statement with match_stage column
        String insertMatch = "INSERT INTO match (source_file, season_year, match_date, " +
            "match_number, event_name, match_type, gender, balls_per_over, overs_limit, venue_id, match_stage) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(
                insertMatch, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, sourceFile);
            pstmt.setInt(2, seasonYear);
            
            JSONArray dates = info.getJSONArray("dates");
            pstmt.setDate(3, java.sql.Date.valueOf(dates.getString(0)));
            
            pstmt.setInt(4, matchNumber);
            pstmt.setString(5, eventName);
            pstmt.setString(6, info.getString("match_type"));
            pstmt.setString(7, info.getString("gender"));
            pstmt.setInt(8, info.getInt("balls_per_over"));
            pstmt.setInt(9, info.getInt("overs"));
            pstmt.setInt(10, venueId > 0 ? venueId : null);
            pstmt.setString(11, matchStage);  // Set the match stage
            
            pstmt.executeUpdate();
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                matchId = rs.getInt(1);
            }
        }
    }
    
    private void loadPeople(JSONObject people) throws SQLException {
        String insertPerson = "INSERT INTO person (person_id, full_name) VALUES (?, ?)";
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(insertPerson)) {
            for (String name : people.keySet()) {
                String personId = people.getString(name);
                if (!personIdCache.containsKey(personId)) {
                    try {
                        pstmt.setString(1, personId);
                        pstmt.setString(2, name);
                        pstmt.executeUpdate();
                        personIdCache.put(personId, 0);
                        personNameToIdCache.put(name, personId);
                    } catch (SQLException e) {
                        if (!e.getMessage().contains("PRIMARY KEY")) {
                            ConsoleColors.printWarning("  Could not insert person: " + name);
                        }
                    }
                } else {
                    personNameToIdCache.putIfAbsent(name, personId);
                }
            }
        }
    }
    
    private void loadMatchTeams(JSONArray teams) throws SQLException {
        String insertMatchTeam = "INSERT INTO match_team (match_id, team_id) VALUES (?, ?)";
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(insertMatchTeam)) {
            for (int i = 0; i < teams.length(); i++) {
                String teamName = teams.getString(i);
                int teamId = getOrCreateTeamId(teamName);
                pstmt.setInt(1, matchId);
                pstmt.setInt(2, teamId);
                pstmt.executeUpdate();
            }
        }
    }
    
    private void loadMatchPlayers(JSONObject players) throws SQLException {
        String insertMatchPlayer = "INSERT INTO match_player (match_id, person_id, team_id) VALUES (?, ?, ?)";
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(insertMatchPlayer)) {
            for (String teamName : players.keySet()) {
                JSONArray playerList = players.getJSONArray(teamName);
                int teamId = getOrCreateTeamId(teamName);
                
                for (int i = 0; i < playerList.length(); i++) {
                    String playerName = playerList.getString(i);
                    String personId = findPersonIdByName(playerName);
                    if (personId != null && teamId != 0) {
                        try {
                            pstmt.setInt(1, matchId);
                            pstmt.setString(2, personId);
                            pstmt.setInt(3, teamId);
                            pstmt.executeUpdate();
                        } catch (SQLException e) {
                            // Duplicate entry, ignore
                        }
                    }
                }
            }
        }
    }
    
    private void loadMatchOfficials(JSONObject officials) throws SQLException {
        String insertOfficial = "INSERT INTO match_official (match_id, person_id, role) VALUES (?, ?, ?)";
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(insertOfficial)) {
            String[] roles = {"umpires", "tv_umpires", "reserve_umpires", "match_referees"};
            String[] roleNames = {"Umpire", "TV Umpire", "Reserve Umpire", "Match Referee"};
            
            for (int idx = 0; idx < roles.length; idx++) {
                String role = roles[idx];
                if (officials.has(role)) {
                    JSONArray officialsList = officials.getJSONArray(role);
                    for (int i = 0; i < officialsList.length(); i++) {
                        String officialName = officialsList.getString(i);
                        String personId = findPersonIdByName(officialName);
                        if (personId != null) {
                            try {
                                pstmt.setInt(1, matchId);
                                pstmt.setString(2, personId);
                                pstmt.setString(3, roleNames[idx]);
                                pstmt.executeUpdate();
                            } catch (SQLException e) {
                                // Duplicate entry, ignore
                            }
                        }
                    }
                }
            }
        }
    }
    
    private void loadPlayerOfMatch(JSONArray playerOfMatch) throws SQLException {
        String insertPOM = "INSERT INTO player_of_match (match_id, person_id) VALUES (?, ?)";
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(insertPOM)) {
            for (int i = 0; i < playerOfMatch.length(); i++) {
                String playerName = playerOfMatch.getString(i);
                String personId = findPersonIdByName(playerName);
                if (personId != null) {
                    try {
                        pstmt.setInt(1, matchId);
                        pstmt.setString(2, personId);
                        pstmt.executeUpdate();
                    } catch (SQLException e) {
                        // Duplicate entry, ignore
                    }
                }
            }
        }
    }
    
    private void loadToss(JSONObject toss) throws SQLException {
        String insertToss = "INSERT INTO toss (match_id, winner_team_id, decision) VALUES (?, ?, ?)";
        
        String winnerTeam = toss.getString("winner");
        int teamId = getOrCreateTeamId(winnerTeam);
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(insertToss)) {
            pstmt.setInt(1, matchId);
            pstmt.setInt(2, teamId);
            pstmt.setString(3, toss.getString("decision"));
            pstmt.executeUpdate();
        }
    }
    
    private void loadOutcome(JSONObject outcome) throws SQLException {
        String insertOutcome = "INSERT INTO outcome (match_id, winner_team_id, win_by_runs, win_by_wickets) " +
            "VALUES (?, ?, ?, ?)";
        
        String winnerTeam = outcome.getString("winner");
        int teamId = getOrCreateTeamId(winnerTeam);
        
        int winByRuns = 0;
        int winByWickets = 0;
        
        if (outcome.has("by")) {
            JSONObject by = outcome.getJSONObject("by");
            if (by.has("runs")) {
                winByRuns = by.getInt("runs");
            } else if (by.has("wickets")) {
                winByWickets = by.getInt("wickets");
            }
        }
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(insertOutcome)) {
            pstmt.setInt(1, matchId);
            pstmt.setInt(2, teamId);
            pstmt.setInt(3, winByRuns);
            pstmt.setInt(4, winByWickets);
            pstmt.executeUpdate();
        }
    }
    
    private void loadInnings(JSONArray innings) throws SQLException {
        for (int inningsIdx = 0; inningsIdx < innings.length(); inningsIdx++) {
            JSONObject inning = innings.getJSONObject(inningsIdx);
            String teamName = inning.getString("team");
            int teamId = getOrCreateTeamId(teamName);
            int inningsNo = inningsIdx + 1;
            
            String insertInnings = "INSERT INTO innings (match_id, innings_no, batting_team_id) VALUES (?, ?, ?)";
            int inningsId = 0;
            
            try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(
                    insertInnings, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, matchId);
                pstmt.setInt(2, inningsNo);
                pstmt.setInt(3, teamId);
                pstmt.executeUpdate();
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    inningsId = rs.getInt(1);
                }
            }
            
            if (inning.has("target")) {
                JSONObject target = inning.getJSONObject("target");
                String insertTarget = "INSERT INTO innings_target (innings_id, target_runs, target_overs) " +
                    "VALUES (?, ?, ?)";
                try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(insertTarget)) {
                    pstmt.setInt(1, inningsId);
                    pstmt.setInt(2, target.getInt("runs"));
                    pstmt.setBigDecimal(3, new java.math.BigDecimal(target.getDouble("overs")));
                    pstmt.executeUpdate();
                }
            }
            
            if (inning.has("powerplays")) {
                JSONArray powerplays = inning.getJSONArray("powerplays");
                for (int ppIdx = 0; ppIdx < powerplays.length(); ppIdx++) {
                    JSONObject powerplay = powerplays.getJSONObject(ppIdx);
                    String insertPowerplay = "INSERT INTO powerplay (innings_id, from_ball, to_ball, type) " +
                        "VALUES (?, ?, ?, ?)";
                    try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(insertPowerplay)) {
                        pstmt.setInt(1, inningsId);
                        pstmt.setBigDecimal(2, new java.math.BigDecimal(powerplay.getDouble("from")));
                        pstmt.setBigDecimal(3, new java.math.BigDecimal(powerplay.getDouble("to")));
                        pstmt.setString(4, powerplay.getString("type"));
                        pstmt.executeUpdate();
                    }
                }
            }
            
            JSONArray overs = inning.getJSONArray("overs");
            loadOvers(inningsId, overs);
        }
    }
    
    private void loadOvers(int inningsId, JSONArray overs) throws SQLException {
        for (int overIdx = 0; overIdx < overs.length(); overIdx++) {
            JSONObject over = overs.getJSONObject(overIdx);
            int overNo = over.getInt("over");
            
            String insertOver = "INSERT INTO [over] (innings_id, over_no) VALUES (?, ?)";
            int overId = 0;
            
            try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(
                    insertOver, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, inningsId);
                pstmt.setInt(2, overNo);
                pstmt.executeUpdate();
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    overId = rs.getInt(1);
                }
            }
            
            JSONArray deliveries = over.getJSONArray("deliveries");
            loadDeliveries(overId, deliveries);
        }
    }
    
    private void loadDeliveries(int overId, JSONArray deliveries) throws SQLException {
        for (int deliveryIdx = 0; deliveryIdx < deliveries.length(); deliveryIdx++) {
            JSONObject delivery = deliveries.getJSONObject(deliveryIdx);
            int ballInOver = deliveryIdx + 1;
            
            String batter = delivery.getString("batter");
            String bowler = delivery.getString("bowler");
            String nonStriker = delivery.getString("non_striker");
            
            JSONObject runs = delivery.getJSONObject("runs");
            int runsBatter = runs.getInt("batter");
            int runsExtras = runs.getInt("extras");
            int runsTotal = runs.getInt("total");
            
            String insertDelivery = "INSERT INTO delivery (over_id, ball_in_over, batter_id, bowler_id, " +
                "non_striker_id, runs_batter, runs_extras, runs_total) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            
            int deliveryId = 0;
            try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(
                    insertDelivery, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setInt(1, overId);
                pstmt.setInt(2, ballInOver);
                pstmt.setString(3, findPersonIdByName(batter));
                pstmt.setString(4, findPersonIdByName(bowler));
                pstmt.setString(5, findPersonIdByName(nonStriker));
                pstmt.setInt(6, runsBatter);
                pstmt.setInt(7, runsExtras);
                pstmt.setInt(8, runsTotal);
                pstmt.executeUpdate();
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    deliveryId = rs.getInt(1);
                }
            }
            
            if (delivery.has("extras")) {
                JSONObject extras = delivery.getJSONObject("extras");
                loadExtras(deliveryId, extras);
            }
            
            if (delivery.has("wickets")) {
                JSONArray wickets = delivery.getJSONArray("wickets");
                loadWickets(deliveryId, wickets);
            }
        }
    }
    
    private void loadExtras(int deliveryId, JSONObject extras) throws SQLException {
        String insertExtra = "INSERT INTO delivery_extra (delivery_id, extra_type_id, extra_runs) VALUES (?, ?, ?)";
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(insertExtra)) {
            for (String extraType : extras.keySet()) {
                if (extras.get(extraType) instanceof Integer) {
                    int extraRuns = extras.getInt(extraType);
                    if (extraTypeIdCache.containsKey(extraType)) {
                        int extraTypeId = extraTypeIdCache.get(extraType);
                        pstmt.setInt(1, deliveryId);
                        pstmt.setInt(2, extraTypeId);
                        pstmt.setInt(3, extraRuns);
                        pstmt.executeUpdate();
                    }
                }
            }
        }
    }
    
    private void loadWickets(int deliveryId, JSONArray wickets) throws SQLException {
        String insertWicket = "INSERT INTO wicket (delivery_id, wicket_type_id, player_out_id) VALUES (?, ?, ?)";
        String insertFielder = "INSERT INTO wicket_fielder (wicket_id, fielder_id) VALUES (?, ?)";
        
        try (PreparedStatement wicketStmt = dbManager.getConnection().prepareStatement(
                insertWicket, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement fielderStmt = dbManager.getConnection().prepareStatement(insertFielder)) {
            
            for (int i = 0; i < wickets.length(); i++) {
                JSONObject wicket = wickets.getJSONObject(i);
                String wicketKind = wicket.getString("kind");
                String playerOut = wicket.getString("player_out");
                
                if (wicketKind.equals("run out") && wicket.has("player_out")) {
                    Object playerOutObj = wicket.get("player_out");
                    if (playerOutObj instanceof JSONArray) {
                        JSONArray playersOut = (JSONArray) playerOutObj;
                        for (int j = 0; j < playersOut.length(); j++) {
                            String outPlayer = playersOut.getString(j);
                            insertWicketWithFielders(deliveryId, wicketKind, outPlayer, wicket, 
                                wicketStmt, fielderStmt);
                        }
                        continue;
                    }
                }
                
                insertWicketWithFielders(deliveryId, wicketKind, playerOut, wicket, 
                    wicketStmt, fielderStmt);
            }
        }
    }
    
    private void insertWicketWithFielders(int deliveryId, String wicketKind, String playerOut, 
            JSONObject wicket, PreparedStatement wicketStmt, PreparedStatement fielderStmt) 
            throws SQLException {
        
        if (wicketTypeIdCache.containsKey(wicketKind)) {
            int wicketTypeId = wicketTypeIdCache.get(wicketKind);
            String playerOutId = findPersonIdByName(playerOut);
            
            if (playerOutId != null) {
                wicketStmt.setInt(1, deliveryId);
                wicketStmt.setInt(2, wicketTypeId);
                wicketStmt.setString(3, playerOutId);
                wicketStmt.executeUpdate();
                
                ResultSet rs = wicketStmt.getGeneratedKeys();
                int wicketId = 0;
                if (rs.next()) {
                    wicketId = rs.getInt(1);
                }
                
                if (wicket.has("fielders")) {
                    JSONArray fielders = wicket.getJSONArray("fielders");
                    for (int f = 0; f < fielders.length(); f++) {
                        JSONObject fielder = fielders.getJSONObject(f);
                        String fielderName = fielder.getString("name");
                        String fielderId = findPersonIdByName(fielderName);
                        if (fielderId != null) {
                            fielderStmt.setInt(1, wicketId);
                            fielderStmt.setString(2, fielderId);
                            fielderStmt.executeUpdate();
                        }
                    }
                }
            }
        }
    }
    
    private String findPersonIdByName(String name) {
        if (personNameToIdCache.containsKey(name)) {
            return personNameToIdCache.get(name);
        }
        
        for (Map.Entry<String, String> entry : personNameToIdCache.entrySet()) {
            if (entry.getKey().equalsIgnoreCase(name)) {
                return entry.getValue();
            }
        }
        
        for (Map.Entry<String, String> entry : personNameToIdCache.entrySet()) {
            String fullName = entry.getKey();
            String[] nameParts = name.split(" ");
            String lastName = nameParts[nameParts.length - 1];
            if (fullName.contains(lastName)) {
                return entry.getValue();
            }
        }
        
        return null;
    }
    
    public int getLoadedCount() {
        return loadedCount;
    }
    
    public int getErrorCount() {
        return errorCount;
    }
    
    public int getSkippedCount() {
        return skippedCount;
    }
    
    public void resetCounters() {
        loadedCount = 0;
        errorCount = 0;
        skippedCount = 0;
    }

    /**
     * Get team ID from cache, or create new team if not exists
     * Applies team name mapping for historical team names
     */
    private int getOrCreateTeamId(String teamName) throws SQLException {
        // Apply name mapping - convert historical names to current names
        String canonicalName = TEAM_NAME_MAPPINGS.getOrDefault(teamName, teamName);
        
        // Also check for partial matches (for abbreviations)
        if (canonicalName.equals(teamName)) {
            for (Map.Entry<String, String> entry : TEAM_NAME_MAPPINGS.entrySet()) {
                if (teamName.equalsIgnoreCase(entry.getKey()) || teamName.contains(entry.getKey())) {
                    canonicalName = entry.getValue();
                    if (!teamName.equals(canonicalName)) {
                        ConsoleColors.printInfo("  Mapping team: " + teamName + " → " + canonicalName);
                    }
                    break;
                }
            }
        } else if (!teamName.equals(canonicalName)) {
            ConsoleColors.printInfo("  Mapping team: " + teamName + " → " + canonicalName);
        }
        
        // Check cache with canonical name
        if (teamIdCache.containsKey(canonicalName)) {
            return teamIdCache.get(canonicalName);
        }
        
        // Try to insert the team with canonical name
        String insertTeam = "INSERT INTO team (team_name, team_type) VALUES (?, ?)";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(
                insertTeam, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, canonicalName);
            pstmt.setString(2, "club");
            pstmt.executeUpdate();
            
            ResultSet rs = pstmt.getGeneratedKeys();
            if (rs.next()) {
                int teamId = rs.getInt(1);
                teamIdCache.put(canonicalName, teamId);
                if (!canonicalName.equals(teamName)) {
                    ConsoleColors.printInfo("  Added new team: " + canonicalName + " (from " + teamName + ")");
                } else {
                    ConsoleColors.printInfo("  Added new team: " + canonicalName);
                }
                return teamId;
            }
        } catch (SQLException e) {
            // If team already exists, try to select it
            if (e.getMessage().contains("UNIQUE") || e.getMessage().contains("PRIMARY")) {
                String selectTeam = "SELECT team_id FROM team WHERE team_name = ?";
                try (PreparedStatement selectStmt = dbManager.getConnection().prepareStatement(selectTeam)) {
                    selectStmt.setString(1, canonicalName);
                    ResultSet rs = selectStmt.executeQuery();
                    if (rs.next()) {
                        int teamId = rs.getInt(1);
                        teamIdCache.put(canonicalName, teamId);
                        return teamId;
                    }
                }
            }
            throw e;
        }
        return 0;
    }

    /**
     * Check if the database connection is still valid
     */
    private boolean isConnectionValid() {
        try {
            return dbManager.isConnected() && !dbManager.getConnection().isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    /**
     * Reconnect to the database
     */
    private void reconnect() throws SQLException {
        ConsoleColors.printStep("Reconnecting to database...");
        
        try {
            // Close old connection if it exists
            if (dbManager.getConnection() != null && !dbManager.getConnection().isClosed()) {
                dbManager.getConnection().close();
            }
            
            // Re-establish connection
            dbManager.getConnection();
            
            // Set auto-commit to false again
            dbManager.getConnection().setAutoCommit(false);
            
            // Set timeout again
            try (Statement stmt = dbManager.getConnection().createStatement()) {
                stmt.execute("SET LOCK_TIMEOUT 1800000");
            }
            
            ConsoleColors.printSuccess("Reconnection successful!");
        } catch (SQLException e) {
            ConsoleColors.printError("Reconnection failed: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Commit the current batch and reset counter
     */
    private void commitBatch() throws SQLException {
        dbManager.getConnection().commit();
        ConsoleColors.printInfo("Committed batch of " + batchCounter + " files");
        batchCounter = 0;
        
        // Keep connection alive after commit
        keepAlive();
    }

    /**
     * Send keep-alive query to prevent timeout
     */
    private void keepAlive() {
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            stmt.executeQuery("SELECT 1");
        } catch (SQLException e) {
            ConsoleColors.printWarning("Keep-alive failed, will reconnect if needed");
        }
    }

    /**
     * Ensure wicket types exist in the database
     */
    private void WicketTypes() throws SQLException {
        String[] wicketKinds = {"bowled", "caught", "lbw", "stumped", "run out", 
                                "hit wicket", "retired hurt", "obstructing the field"};
        
        String insertWicketType = "INSERT INTO wicket_type (wicket_kind) VALUES (?)";
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(insertWicketType)) {
            for (String kind : wicketKinds) {
                if (!wicketTypeIdCache.containsKey(kind)) {
                    try {
                        pstmt.setString(1, kind);
                        pstmt.executeUpdate();
                        ConsoleColors.printInfo("  Added wicket type: " + kind);
                    } catch (SQLException e) {
                        // Already exists, ignore
                    }
                }
            }
        }
        
        // Reload the cache
        loadLookupCache();
    }
}