package Database_Queries;

import Database_Connection_Manager.DatabaseManager;
import Utility_Manger_Database.ConsoleColors;
import java.sql.*;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class QueryExecutor {
    private DatabaseManager dbManager;
    private Scanner paginationScanner;
    private int[] cachedColumnWidths;
    
    public QueryExecutor(DatabaseManager dbManager) {
        this.dbManager = dbManager;
        this.paginationScanner = new Scanner(System.in);
    }
    
    /**
     * Execute a query by name and display results with pagination
     */
    public void executeQuery(String queryName) {
        // Ask user for page size preference
        System.out.print(ConsoleColors.CYAN + "Rows per page (default 20, or 0 for all rows): " + ConsoleColors.RESET);
        String pageSizeInput = paginationScanner.nextLine();
        
        int pageSize = 20;
        boolean showAll = false;
        
        if (pageSizeInput.trim().isEmpty()) {
            pageSize = 20;
        } else {
            try {
                pageSize = Integer.parseInt(pageSizeInput);
                if (pageSize == 0) {
                    showAll = true;
                } else if (pageSize < 0) {
                    pageSize = 20;
                }
            } catch (NumberFormatException e) {
                pageSize = 20;
            }
        }
        
        if (showAll) {
            executeQueryWithoutPagination(queryName);
        } else {
            executeQueryWithPagination(queryName, 1, pageSize);
        }
    }
    
   private void executeQueryWithoutPagination(String queryName) {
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
        
        // Use the new method that calculates proper column widths
        printTableWithCalculatedWidths(rs, columnCount, metaData);
        
    } catch (SQLException e) {
        ConsoleColors.printError("Query failed: " + e.getMessage());
        e.printStackTrace();
    }
}
    
    /**
     * Remove ORDER BY from a query for count subquery
     */
    private String removeOrderBy(String sql) {
        // Find the last ORDER BY (case insensitive)
        Pattern orderByPattern = Pattern.compile("(?i)\\sORDER\\s+BY\\s+[^;]+(?:$|(?=\\s*(?:OFFSET|FOR\\s+XML)))");
        Matcher matcher = orderByPattern.matcher(sql);
        return matcher.replaceFirst("");
    }
    
    /**
     * Execute query with pagination using OFFSET FETCH (SQL Server)
     */
        private void executeQueryWithPagination(String queryName, int pageNumber, int pageSize) {
            String originalSql = getQuerySQL(queryName);
            if (originalSql == null) {
                ConsoleColors.printError("Query not implemented yet: " + queryName);
                return;
            }
            
            // Check if query already has TOP - if yes, we need to handle differently
            boolean hasTop = originalSql.trim().toUpperCase().matches("(?s)^SELECT\\s+TOP\\s+\\d+.*");
            
            if (hasTop) {
                // For queries with TOP, we can't easily paginate, so just run without pagination
                ConsoleColors.printWarning("This query has TOP clause. Showing all results without pagination.");
                executeQueryWithoutPagination(queryName);
                return;
            }
            
            // Check if query uses CTE (starts with WITH)
            boolean hasCTE = originalSql.trim().toUpperCase().matches("(?s)^\\s*WITH\\s+.*");
            
            String sqlForCount;
            String sqlForPagination;
            
            if (hasCTE) {
                // For CTE queries, wrap them in a SELECT * FROM (...) AS wrapped_query
                String wrappedSql = "SELECT * FROM (" + originalSql + ") AS wrapped_query";
                
                // Remove ORDER BY for the count query
                String sqlWithoutOrderBy = removeOrderBy(wrappedSql);
                sqlForCount = "SELECT COUNT(*) FROM (" + sqlWithoutOrderBy + ") AS count_query";
                
                // Add OFFSET FETCH to the wrapped query (keep ORDER BY inside)
                int offset = (pageNumber - 1) * pageSize;
                sqlForPagination = wrappedSql + " OFFSET " + offset + " ROWS FETCH NEXT " + pageSize + " ROWS ONLY";
            } else {
                // Remove ORDER BY for the count query (but keep it for the main query)
                String sqlWithoutOrderBy = removeOrderBy(originalSql);
                sqlForCount = "SELECT COUNT(*) FROM (" + sqlWithoutOrderBy + ") AS count_query";
                
                // Add OFFSET FETCH for pagination (keep ORDER BY in main query)
                int offset = (pageNumber - 1) * pageSize;
                sqlForPagination = originalSql + " OFFSET " + offset + " ROWS FETCH NEXT " + pageSize + " ROWS ONLY";
            }
            
            ConsoleColors.printHeader(queryName + " - Page " + pageNumber);
            
            try (Statement stmt = dbManager.getConnection().createStatement()) {
                // Get total count
                int totalRows = 0;
                try (ResultSet countRs = stmt.executeQuery(sqlForCount)) {
                    if (countRs.next()) {
                        totalRows = countRs.getInt(1);
                    }
                } catch (SQLException e) {
                    // If count query fails, try without COUNT (just show what we have)
                    ConsoleColors.printWarning("Could not get total count: " + e.getMessage());
                    totalRows = pageSize * 2; // Assume there are more pages
                }
                
                // Execute paginated query
                // Inside executeQueryWithPagination, replace the ResultSet processing:
                try (ResultSet rs = stmt.executeQuery(sqlForPagination)) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();
                    
                    // Use the new method that calculates proper column widths
                    printTableWithCalculatedWidths(rs, columnCount, metaData);
                    
                    // Show pagination info
                    int totalPages = (int) Math.ceil((double) totalRows / pageSize);
                    System.out.println(ConsoleColors.INFO + "Page " + pageNumber + " of " + totalPages + 
                                    " (Total rows: " + totalRows + ")" + ConsoleColors.RESET);
                    
                    if (totalPages > 1) {
                        showPaginationMenu(queryName, pageNumber, totalPages, pageSize);
                    }
                }
                
            } catch (SQLException e) {
                ConsoleColors.printError("Query failed: " + e.getMessage());
                e.printStackTrace();
            }
        }
    
    /**
     * Show pagination menu for navigation
     */
    private void showPaginationMenu(String queryName, int currentPage, int totalPages, int pageSize) {
        while (true) {
     System.out.println("\n" + ConsoleColors.CYAN_BOLD + "┌─────────────────────────────────────────────────────────┐" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN_BOLD + "│  PAGINATION OPTIONS                                     │" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN_BOLD + "├─────────────────────────────────────────────────────────┤" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET + "  [N] Next page    [P] Previous page    [G] Go to page    " + ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET + "  [S] Change size  [Q] Quit                           " + ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN_BOLD + "└─────────────────────────────────────────────────────────┘" + ConsoleColors.RESET);
            System.out.print("\n" + ConsoleColors.CYAN + "Enter choice: " + ConsoleColors.RESET);
            
            String choice = paginationScanner.nextLine().toLowerCase();
            
            switch (choice) {
                case "n":
                    if (currentPage < totalPages) {
                        executeQueryWithPagination(queryName, currentPage + 1, pageSize);
                        return;
                    } else {
                        ConsoleColors.printWarning("Already on last page!");
                    }
                    break;
                case "p":
                    if (currentPage > 1) {
                        executeQueryWithPagination(queryName, currentPage - 1, pageSize);
                        return;
                    } else {
                        ConsoleColors.printWarning("Already on first page!");
                    }
                    break;
                case "g":
                    System.out.print(ConsoleColors.CYAN + "Enter page number (1-" + totalPages + "): " + ConsoleColors.RESET);
                    try {
                        int targetPage = Integer.parseInt(paginationScanner.nextLine());
                        if (targetPage >= 1 && targetPage <= totalPages) {
                            executeQueryWithPagination(queryName, targetPage, pageSize);
                            return;
                        } else {
                            ConsoleColors.printError("Invalid page number!");
                        }
                    } catch (NumberFormatException e) {
                        ConsoleColors.printError("Invalid input!");
                    }
                    break;
                case "s":
                    System.out.print(ConsoleColors.CYAN + "Enter page size (10, 20, 50, 100): " + ConsoleColors.RESET);
                    try {
                        int newSize = Integer.parseInt(paginationScanner.nextLine());
                        if (newSize >= 10 && newSize <= 500) {
                            executeQueryWithPagination(queryName, 1, newSize);
                            return;
                        } else {
                            ConsoleColors.printError("Page size must be between 10 and 500!");
                        }
                    } catch (NumberFormatException e) {
                        ConsoleColors.printError("Invalid input!");
                    }
                    break;
                case "q":
                    return;
                default:
                    ConsoleColors.printError("Invalid option!");
            }
        }
    }
    
    /**
     * Execute a parameterized query with multiple parameters and pagination
     * @param queryName The name of the query to execute
     * @param params Variable number of parameters (varargs)
     */
    public void executeQueryWithParams(String queryName, Object... params) {
        // Ask user for page size preference
        System.out.print(ConsoleColors.CYAN + "Rows per page (default 20, or 0 for all rows): " + ConsoleColors.RESET);
        String pageSizeInput = paginationScanner.nextLine();
        
        int pageSize = 20;
        boolean showAll = false;
        
        if (pageSizeInput.trim().isEmpty()) {
            pageSize = 20;
        } else {
            try {
                pageSize = Integer.parseInt(pageSizeInput);
                if (pageSize == 0) {
                    showAll = true;
                } else if (pageSize < 0) {
                    pageSize = 20;
                }
            } catch (NumberFormatException e) {
                pageSize = 20;
            }
        }
        
        if (showAll) {
            executeQueryWithParamsWithoutPagination(queryName, params);
        } else {
            executeQueryWithParamsPagination(queryName, 1, pageSize, params);
        }
    }
    
    /**
     * Execute parameterized query with pagination
     */
    private void executeQueryWithParamsPagination(String queryName, int pageNumber, int pageSize, Object... params) {
        String originalSql = getQuerySQL(queryName);
        if (originalSql == null) {
            ConsoleColors.printError("Query not implemented: " + queryName);
            return;
        }
        
        // Remove ORDER BY for the count query
        String sqlWithoutOrderBy = removeOrderBy(originalSql);
        String countSql = "SELECT COUNT(*) FROM (" + sqlWithoutOrderBy + ") AS count_query";
        
        // Add OFFSET FETCH for pagination
        int offset = (pageNumber - 1) * pageSize;
        String paginatedSql = originalSql + " OFFSET " + offset + " ROWS FETCH NEXT " + pageSize + " ROWS ONLY";
        
        ConsoleColors.printHeader(queryName + " - Page " + pageNumber);
        
        // Display parameters if any
        if (params != null && params.length > 0) {
            System.out.print(ConsoleColors.INFO + "  Parameters: ");
            for (int i = 0; i < params.length; i++) {
                System.out.print((params[i] == null ? "NULL" : params[i]));
                if (i < params.length - 1) System.out.print(", ");
            }
            System.out.println(ConsoleColors.RESET);
        }
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(paginatedSql)) {
            
            // Set parameters for paginated query
            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    if (params[i] == null) {
                        pstmt.setNull(i + 1, Types.VARCHAR);
                    } else if (params[i] instanceof Integer) {
                        pstmt.setInt(i + 1, (Integer) params[i]);
                    } else if (params[i] instanceof Double) {
                        pstmt.setDouble(i + 1, (Double) params[i]);
                    } else {
                        pstmt.setString(i + 1, params[i].toString());
                    }
                }
            }
            
            // Get total count
            int totalRows = 0;
            try (PreparedStatement countStmt = dbManager.getConnection().prepareStatement(countSql)) {
                if (params != null) {
                    for (int i = 0; i < params.length; i++) {
                        if (params[i] == null) {
                            countStmt.setNull(i + 1, Types.VARCHAR);
                        } else if (params[i] instanceof Integer) {
                            countStmt.setInt(i + 1, (Integer) params[i]);
                        } else if (params[i] instanceof Double) {
                            countStmt.setDouble(i + 1, (Double) params[i]);
                        } else {
                            countStmt.setString(i + 1, params[i].toString());
                        }
                    }
                }
                ResultSet countRs = countStmt.executeQuery();
                if (countRs.next()) {
                    totalRows = countRs.getInt(1);
                }
            }
            
            try (ResultSet rs = pstmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                
                int rowCount = printTableWithCalculatedWidths(rs, columnCount, metaData);
                
                int totalPages = (int) Math.ceil((double) totalRows / pageSize);
                System.out.println(ConsoleColors.INFO + "Page " + pageNumber + " of " + totalPages + 
                                " (Total rows: " + totalRows + ", Showing: " + rowCount + ")" + ConsoleColors.RESET);
                
                if (totalPages > 1) {
                    showPaginationMenuForParams(queryName, pageNumber, totalPages, pageSize, params);
                }
            }
            
        } catch (SQLException e) {
            ConsoleColors.printError("Query failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    /**
     * Show pagination menu for parameterized queries
     */
    private void showPaginationMenuForParams(String queryName, int currentPage, int totalPages, int pageSize, Object... params) {
        while (true) {
            System.out.println("\n" + ConsoleColors.CYAN_BOLD + "┌─────────────────────────────────────────────────────────┐" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN_BOLD + "│  PAGINATION OPTIONS                                       │" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN_BOLD + "├─────────────────────────────────────────────────────────┤" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET + "  [N] Next page    [P] Previous page    [G] Go to page    " + ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET + "  [S] Change size  [Q] Quit                           " + ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
            System.out.println(ConsoleColors.CYAN_BOLD + "└─────────────────────────────────────────────────────────┘" + ConsoleColors.RESET);
            System.out.print("\n" + ConsoleColors.CYAN + "Enter choice: " + ConsoleColors.RESET);
            
            String choice = paginationScanner.nextLine().toLowerCase();
            
            switch (choice) {
                case "n":
                    if (currentPage < totalPages) {
                        executeQueryWithParamsPagination(queryName, currentPage + 1, pageSize, params);
                        return;
                    } else {
                        ConsoleColors.printWarning("Already on last page!");
                    }
                    break;
                case "p":
                    if (currentPage > 1) {
                        executeQueryWithParamsPagination(queryName, currentPage - 1, pageSize, params);
                        return;
                    } else {
                        ConsoleColors.printWarning("Already on first page!");
                    }
                    break;
                case "g":
                    System.out.print(ConsoleColors.CYAN + "Enter page number (1-" + totalPages + "): " + ConsoleColors.RESET);
                    try {
                        int targetPage = Integer.parseInt(paginationScanner.nextLine());
                        if (targetPage >= 1 && targetPage <= totalPages) {
                            executeQueryWithParamsPagination(queryName, targetPage, pageSize, params);
                            return;
                        } else {
                            ConsoleColors.printError("Invalid page number!");
                        }
                    } catch (NumberFormatException e) {
                        ConsoleColors.printError("Invalid input!");
                    }
                    break;
                case "s":
                    System.out.print(ConsoleColors.CYAN + "Enter page size (10, 20, 50, 100): " + ConsoleColors.RESET);
                    try {
                        int newSize = Integer.parseInt(paginationScanner.nextLine());
                        if (newSize >= 10 && newSize <= 500) {
                            executeQueryWithParamsPagination(queryName, 1, newSize, params);
                            return;
                        } else {
                            ConsoleColors.printError("Page size must be between 10 and 500!");
                        }
                    } catch (NumberFormatException e) {
                        ConsoleColors.printError("Invalid input!");
                    }
                    break;
                case "q":
                    return;
                default:
                    ConsoleColors.printError("Invalid option!");
            }
        }
    }
    
    /**
     * Execute parameterized query without pagination (original behavior)
     */
    private void executeQueryWithParamsWithoutPagination(String queryName, Object... params) {
        String sqlTemplate = getQuerySQL(queryName);
        if (sqlTemplate == null) {
            ConsoleColors.printError("Query not implemented: " + queryName);
            return;
        }
        
        ConsoleColors.printHeader(queryName);
        
        // Display parameters if any
        if (params != null && params.length > 0) {
            System.out.print(ConsoleColors.INFO + "  Parameters: ");
            for (int i = 0; i < params.length; i++) {
                System.out.print((params[i] == null ? "NULL" : params[i]));
                if (i < params.length - 1) System.out.print(", ");
            }
            System.out.println(ConsoleColors.RESET);
        }
        
        try (PreparedStatement pstmt = dbManager.getConnection().prepareStatement(sqlTemplate)) {
            
            // Set parameters
            if (params != null) {
                for (int i = 0; i < params.length; i++) {
                    if (params[i] == null) {
                        pstmt.setNull(i + 1, Types.VARCHAR);
                    } else if (params[i] instanceof Integer) {
                        pstmt.setInt(i + 1, (Integer) params[i]);
                    } else if (params[i] instanceof Double) {
                        pstmt.setDouble(i + 1, (Double) params[i]);
                    } else {
                        pstmt.setString(i + 1, params[i].toString());
                    }
                }
            }
            
            try (ResultSet rs = pstmt.executeQuery()) {
                ResultSetMetaData metaData = rs.getMetaData();
                int columnCount = metaData.getColumnCount();
                
                printTableHeader(metaData, columnCount);
                
                int rowCount = 0;
                while (rs.next()) {
                    printTableRow(rs, columnCount);
                    rowCount++;
                }
                
                printTableFooter(rowCount);
            }
            
        } catch (SQLException e) {
            ConsoleColors.printError("Query failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Add this import at the top of the file (after other imports)
    // import java.util.regex.Pattern;
    // import java.util.regex.Matcher;
    
    // ... rest of your getQuerySQL, printTableHeader, printTableRow, printTableFooter methods remain the same ...
    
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

        // ==================== QUERY 1: VENUE TRENDS ====================
        queries.put("Teams with Most Home Wins",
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
            "ORDER BY Home_Wins DESC");

        queries.put("Venues with Most 200+ Scores",
            "SELECT TOP 10 " +
            "  v.venue_name AS Venue, " +
            "  v.city AS City, " +
            "  COUNT(*) AS Matches_With_200_Plus " +
            "FROM innings i " +
            "JOIN match m ON i.match_id = m.match_id " +
            "JOIN venue v ON m.venue_id = v.venue_id " +
            "WHERE i.total_runs >= 200 " +
            "GROUP BY v.venue_name, v.city " +
            "ORDER BY Matches_With_200_Plus DESC");

        queries.put("Venues Where Batting First Always Wins",
            "WITH VenueStats AS ( " +
            "  SELECT " +
            "    v.venue_name, " +
            "    COUNT(*) AS Total_Matches, " +
            "    SUM(CASE WHEN o.win_by_runs > 0 THEN 1 ELSE 0 END) AS Batting_First_Wins " +
            "  FROM match m " +
            "  JOIN venue v ON m.venue_id = v.venue_id " +
            "  LEFT JOIN outcome o ON m.match_id = o.match_id " +
            "  WHERE o.winner_team_id IS NOT NULL " +
            "  GROUP BY v.venue_name " +
            ") " +
            "SELECT " +
            "  venue_name AS Venue, " +
            "  Total_Matches AS Matches, " +
            "  Batting_First_Wins AS Batting_First_Wins " +
            "FROM VenueStats " +
            "WHERE Total_Matches >= 5 AND Batting_First_Wins = Total_Matches " +
            "ORDER BY Total_Matches DESC");

        // ==================== QUERY 2: TOSS DECISION IMPACT ====================
        queries.put("Toss Decision Impact by Venue",
            "SELECT " +
            "  v.venue_name AS Venue, " +
            "  t.decision AS Decision, " +
            "  COUNT(*) AS Matches, " +
            "  SUM(CASE WHEN t.winner_team_id = o.winner_team_id THEN 1 ELSE 0 END) AS Wins_After_Winning_Toss, " +
            "  CAST(ROUND(CAST(SUM(CASE WHEN t.winner_team_id = o.winner_team_id THEN 1 ELSE 0 END) AS FLOAT) / COUNT(*) * 100, 2) AS DECIMAL(10,2)) AS Win_Pct " +
            "FROM toss t " +
            "JOIN match m ON t.match_id = m.match_id " +
            "JOIN venue v ON m.venue_id = v.venue_id " +
            "JOIN outcome o ON m.match_id = o.match_id " +
            "WHERE t.decision IN ('bat', 'field') " +
            "GROUP BY v.venue_name, t.decision " +
            "ORDER BY v.venue_name, Win_Pct DESC");

        // ==================== QUERY 3: MATCHES WON CHASING ====================
        queries.put("Matches Won Chasing",
            "SELECT " +
            "  m.match_id AS Match_ID, " +
            "  CAST(m.match_date AS VARCHAR) AS Match_Date, " +
            "  m.season_year AS Season, " +
            "  t1.team_name AS Winner, " +
            "  t2.team_name AS Loser, " +
            "  o.win_by_wickets AS Wickets_Remaining, " +
            "  v.venue_name AS Venue " +
            "FROM outcome o " +
            "JOIN match m ON o.match_id = m.match_id " +
            "JOIN team t1 ON o.winner_team_id = t1.team_id " +
            "JOIN match_team mt ON m.match_id = mt.match_id AND mt.team_id != o.winner_team_id " +
            "JOIN team t2 ON mt.team_id = t2.team_id " +
            "LEFT JOIN venue v ON m.venue_id = v.venue_id " +
            "WHERE o.win_by_wickets > 0 " +
            "ORDER BY m.match_date DESC");

        // ==================== QUERY 4: PLAYER SEASON COMPARISON ====================
        queries.put("Player Season Comparison",
            "SELECT " +
            "  p.full_name AS Player, " +
            "  b.season_year AS Season, " +
            "  SUM(b.runs) AS Runs, " +
            "  SUM(b.balls_faced) AS Balls_Faced, " +
            "  CAST(ROUND(CAST(SUM(b.runs) AS FLOAT) / NULLIF(SUM(b.balls_faced), 0) * 100, 2) AS DECIMAL(10,2)) AS Strike_Rate, " +
            "  SUM(b.fours) AS Fours, " +
            "  SUM(b.sixes) AS Sixes, " +
            "  SUM(b.hundreds) AS Centuries, " +
            "  SUM(b.fifties) AS Fifties, " +
            "  COALESCE(SUM(bw.wickets), 0) AS Wickets, " +
            "  COALESCE(SUM(bw.runs_conceded), 0) AS Runs_Conceded, " +
            "  CAST(ROUND(COALESCE(CAST(SUM(bw.runs_conceded) AS FLOAT) / NULLIF(SUM(bw.balls_bowled), 0) * 6, 0), 2) AS DECIMAL(10,2)) AS Economy " +
            "FROM player_season_batting b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "LEFT JOIN player_season_bowling bw ON b.person_id = bw.person_id AND b.season_year = bw.season_year " +
            "WHERE p.full_name LIKE ? AND b.season_year IN (?, ?) " +
            "GROUP BY p.full_name, b.season_year " +
            "ORDER BY b.season_year");  

        // ==================== QUERY 5: TEAM WIN PERCENTAGE ====================
        queries.put("Team Win Percentage - All Seasons",
            "SELECT " +
            "  t.team_name AS Team, " +
            "  SUM(tsr.matches) AS Matches, " +
            "  SUM(tsr.wins) AS Wins, " +
            "  SUM(tsr.losses) AS Losses, " +
            "  CAST(ROUND(CAST(SUM(tsr.wins) AS FLOAT) / NULLIF(SUM(tsr.matches), 0) * 100, 2) AS DECIMAL(10,2)) AS Win_Pct " +
            "FROM team_season_record tsr " +
            "JOIN team t ON tsr.team_id = t.team_id " +
            "GROUP BY t.team_name " +
            "ORDER BY Win_Pct DESC");

        queries.put("Team Win Percentage - Last 2 Seasons",
            "WITH LatestSeasons AS ( " +
            "  SELECT DISTINCT TOP 2 season_year FROM team_season_record ORDER BY season_year DESC " +
            ") " +
            "SELECT " +
            "  t.team_name AS Team, " +
            "  SUM(tsr.matches) AS Matches, " +
            "  SUM(tsr.wins) AS Wins, " +
            "  CAST(ROUND(CAST(SUM(tsr.wins) AS FLOAT) / NULLIF(SUM(tsr.matches), 0) * 100, 2) AS DECIMAL(10,2)) AS Win_Pct " +
            "FROM team_season_record tsr " +
            "JOIN team t ON tsr.team_id = t.team_id " +
            "WHERE tsr.season_year IN (SELECT season_year FROM LatestSeasons) " +
            "GROUP BY t.team_name " +
            "ORDER BY Win_Pct DESC");

        queries.put("Team Win Percentage - Last 5 Seasons",
            "WITH LatestSeasons AS ( " +
            "  SELECT DISTINCT TOP 5 season_year FROM team_season_record ORDER BY season_year DESC " +
            ") " +
            "SELECT " +
            "  t.team_name AS Team, " +
            "  SUM(tsr.matches) AS Matches, " +
            "  SUM(tsr.wins) AS Wins, " +
            "  CAST(ROUND(CAST(SUM(tsr.wins) AS FLOAT) / NULLIF(SUM(tsr.matches), 0) * 100, 2) AS DECIMAL(10,2)) AS Win_Pct " +
            "FROM team_season_record tsr " +
            "JOIN team t ON tsr.team_id = t.team_id " +
            "WHERE tsr.season_year IN (SELECT season_year FROM LatestSeasons) " +
            "GROUP BY t.team_name " +
            "ORDER BY Win_Pct DESC");

        queries.put("Team Win Percentage - Custom Range",
            "SELECT " +
            "  t.team_name AS Team, " +
            "  SUM(tsr.matches) AS Matches, " +
            "  SUM(tsr.wins) AS Wins, " +
            "  CAST(ROUND(CAST(SUM(tsr.wins) AS FLOAT) / NULLIF(SUM(tsr.matches), 0) * 100, 2) AS DECIMAL(10,2)) AS Win_Pct " +
            "FROM team_season_record tsr " +
            "JOIN team t ON tsr.team_id = t.team_id " +
            "WHERE tsr.season_year BETWEEN ? AND ? " +
            "GROUP BY t.team_name " +
            "ORDER BY Win_Pct DESC");

                    // ==================== QUERY 6: BATTER VS BOWLER HEAD-TO-HEAD ====================
            queries.put("Batter vs Bowler Head-to-Head",
                "SELECT " +
                "  p_batter.full_name AS Batter, " +
                "  p_bowler.full_name AS Bowler, " +
                "  COUNT(*) AS Balls_Faced, " +
                "  SUM(d.runs_batter) AS Runs_Scored, " +
                "  COUNT(w.wicket_id) AS Times_Dismissed, " +
                "  CAST(SUM(d.runs_batter) AS FLOAT) / NULLIF(COUNT(w.wicket_id), 0) AS Average_When_Dismissed, " +
                "  CAST(ROUND(CAST(SUM(d.runs_batter) AS FLOAT) / COUNT(*) * 100, 2) AS DECIMAL(10,2)) AS Strike_Rate " +
                "FROM delivery d " +
                "JOIN person p_batter ON d.batter_id = p_batter.person_id " +
                "JOIN person p_bowler ON d.bowler_id = p_bowler.person_id " +
                "LEFT JOIN wicket w ON d.delivery_id = w.delivery_id " +
                "WHERE p_batter.full_name = ? AND p_bowler.full_name = ? " +
                "GROUP BY p_batter.full_name, p_bowler.full_name " +
                "ORDER BY Balls_Faced DESC"); 

        // ==================== QUERY 7: DEATH OVERS ANALYSIS ====================
        queries.put("Death Overs Analysis",
            "SELECT " +
            "  CASE WHEN ? IS NULL THEN 'All Seasons' ELSE CAST(? AS VARCHAR) END AS Season, " +
            "  COUNT(*) AS Balls_Bowled, " +
            "  SUM(d.runs_total) AS Total_Runs, " +
            "  CAST(ROUND(CAST(SUM(d.runs_total) AS FLOAT) / COUNT(*) * 6, 2) AS DECIMAL(10,2)) AS Run_Rate, " +
            "  COUNT(w.wicket_id) AS Wickets, " +
            "  CAST(ROUND(CAST(COUNT(w.wicket_id) AS FLOAT) / COUNT(*) * 100, 2) AS DECIMAL(10,2)) AS Wicket_Pct " +
            "FROM delivery d " +
            "JOIN [over] o ON d.over_id = o.over_id " +
            "JOIN innings i ON o.innings_id = i.innings_id " +
            "JOIN match m ON i.match_id = m.match_id " +
            "LEFT JOIN wicket w ON d.delivery_id = w.delivery_id " +
            "WHERE o.over_number BETWEEN 16 AND 20 " +
            "  AND (? IS NULL OR m.season_year = ?) " +
            "GROUP BY ? IS NULL, ? IS NULL");

        // ==================== QUERY 8: UNDERPERFORMING PLAYERS ====================
        queries.put("Underperforming Players",
            "SELECT TOP 20 " +
            "  p.full_name AS Player, " +
            "  COUNT(DISTINCT b.season_year) AS Seasons_Played, " +
            "  SUM(b.runs) AS Total_Runs, " +
            "  CAST(ROUND(CAST(SUM(b.runs) AS FLOAT) / NULLIF(COUNT(DISTINCT b.season_year), 0), 2) AS DECIMAL(10,2)) AS Avg_Runs_Per_Season, " +
            "  COALESCE(SUM(bw.wickets), 0) AS Total_Wickets, " +
            "  (SELECT COUNT(*) FROM player_of_match pom WHERE pom.person_id = p.person_id) AS POTM_Awards " +
            "FROM player_season_batting b " +
            "JOIN person p ON b.person_id = p.person_id " +
            "LEFT JOIN player_season_bowling bw ON b.person_id = bw.person_id AND b.season_year = bw.season_year " +
            "GROUP BY p.full_name, p.person_id " +
            "HAVING COUNT(DISTINCT b.season_year) >= 5 " +
            "   AND SUM(b.runs) / NULLIF(COUNT(DISTINCT b.season_year), 0) < 20 " +
            "ORDER BY Total_Runs DESC");

        // ==================== QUERY 9: PLAYER CONSISTENCY ====================
        queries.put("Player Consistency - 30+ Scores",
            "WITH Match_Scores AS ( " +
            "  SELECT " +
            "    p.full_name, " +
            "    m.match_id, " +
            "    SUM(d.runs_batter) AS score " +
            "  FROM delivery d " +
            "  JOIN [over] o ON d.over_id = o.over_id " +
            "  JOIN innings i ON o.innings_id = i.innings_id " +
            "  JOIN match m ON i.match_id = m.match_id " +
            "  JOIN person p ON d.batter_id = p.person_id " +
            "  WHERE m.season_year = ? " +
            "  GROUP BY p.full_name, m.match_id " +
            ") " +
            "SELECT " +
            "  full_name AS Player, " +
            "  COUNT(*) AS Matches_Played, " +
            "  SUM(CASE WHEN score >= 30 THEN 1 ELSE 0 END) AS Scores_30_Plus, " +
            "  CAST(ROUND(CAST(SUM(CASE WHEN score >= 30 THEN 1 ELSE 0 END) AS FLOAT) / COUNT(*) * 100, 2) AS DECIMAL(10,2)) AS Consistency_Pct " +
            "FROM Match_Scores " +
            "GROUP BY full_name " +
            "HAVING COUNT(*) >= 5 " +
            "ORDER BY Consistency_Pct DESC");

        queries.put("Player Consistency - 50+ Scores",
            "WITH Match_Scores AS ( " +
            "  SELECT " +
            "    p.full_name, " +
            "    m.match_id, " +
            "    SUM(d.runs_batter) AS score " +
            "  FROM delivery d " +
            "  JOIN [over] o ON d.over_id = o.over_id " +
            "  JOIN innings i ON o.innings_id = i.innings_id " +
            "  JOIN match m ON i.match_id = m.match_id " +
            "  JOIN person p ON d.batter_id = p.person_id " +
            "  WHERE m.season_year = ? " +
            "  GROUP BY p.full_name, m.match_id " +
            ") " +
            "SELECT " +
            "  full_name AS Player, " +
            "  COUNT(*) AS Matches_Played, " +
            "  SUM(CASE WHEN score >= 50 THEN 1 ELSE 0 END) AS Scores_50_Plus, " +
            "  CAST(ROUND(CAST(SUM(CASE WHEN score >= 50 THEN 1 ELSE 0 END) AS FLOAT) / COUNT(*) * 100, 2) AS DECIMAL(10,2)) AS Fifty_Pct " +
            "FROM Match_Scores " +
            "GROUP BY full_name " +
            "HAVING COUNT(*) >= 5 " +
            "ORDER BY Scores_50_Plus DESC");

        queries.put("POTM Award vs Team Win Correlation",
            "SELECT TOP 10 " +
            "  p.full_name AS Player, " +
            "  COUNT(pom.match_id) AS POTM_Awards, " +
            "  CAST(ROUND(CAST(COUNT(pom.match_id) AS FLOAT) / (SELECT COUNT(*) FROM player_of_match) * 100, 2) AS DECIMAL(10,2)) AS POTM_Percentage " +
            "FROM player_of_match pom " +
            "JOIN person p ON pom.person_id = p.person_id " +
            "GROUP BY p.full_name " +
            "HAVING COUNT(pom.match_id) >= 3 " +
            "ORDER BY POTM_Awards DESC");
        
        return queries.get(queryName);
    }
    
    /**
     * Print table with proper column width calculation (2-pass approach)
     * This method buffers the results to calculate optimal column widths
     */
    private int printTableWithCalculatedWidths(ResultSet rs, int columnCount, ResultSetMetaData metaData) throws SQLException {
        // Store all rows in a list to calculate max widths
        List<String[]> rows = new ArrayList<>();
        int[] maxWidths = new int[columnCount + 1];
        String[] columnNames = new String[columnCount + 1];
        
        // Get column names and set initial widths
        for (int i = 1; i <= columnCount; i++) {
            columnNames[i] = metaData.getColumnName(i);
            maxWidths[i] = columnNames[i].length(); // Start with header width
        }
        
        // First pass: read all rows and calculate max widths
        while (rs.next()) {
            String[] row = new String[columnCount + 1];
            for (int i = 1; i <= columnCount; i++) {
                String value = rs.getString(i);
                if (value == null) value = "NULL";
                row[i] = value;
                // Update max width for this column (cap at 40 characters to keep tables readable)
                int displayWidth = Math.min(40, value.length());
                if (displayWidth > maxWidths[i]) {
                    maxWidths[i] = displayWidth;
                }
            }
            rows.add(row);
        }
        
        // Cap widths at reasonable limits (min 10, max 40)
        for (int i = 1; i <= columnCount; i++) {
            maxWidths[i] = Math.min(40, Math.max(10, maxWidths[i]));
        }
        
        // Calculate total table width
        int totalWidth = 1; // left border
        for (int i = 1; i <= columnCount; i++) {
            totalWidth += maxWidths[i] + 3; // column width + " │ "
        }
        totalWidth -= 1; // adjust last column
        
        // Print top border
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "┌" + "─".repeat(totalWidth - 2) + "┐" + ConsoleColors.RESET);
        
        // Print header
        System.out.print(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
        for (int i = 1; i <= columnCount; i++) {
            String header = columnNames[i];
            if (header.length() > maxWidths[i]) {
                header = header.substring(0, maxWidths[i] - 3) + "...";
            }
            System.out.printf(" " + ConsoleColors.GREEN_BOLD + "%-" + maxWidths[i] + "s" + ConsoleColors.RESET + " │", header);
        }
        System.out.println();
        
        // Print separator
        System.out.println(ConsoleColors.CYAN_BOLD + "├" + "─".repeat(totalWidth - 2) + "┤" + ConsoleColors.RESET);
        
        // Print rows
        for (String[] row : rows) {
            System.out.print(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
            for (int i = 1; i <= columnCount; i++) {
                String value = row[i];
                if (value.length() > maxWidths[i]) {
                    value = value.substring(0, maxWidths[i] - 3) + "...";
                }
                System.out.printf(" %-" + maxWidths[i] + "s │", value);
            }
            System.out.println();
        }
        
        // Print footer
        System.out.println(ConsoleColors.CYAN_BOLD + "└" + "─".repeat(totalWidth - 2) + "┘" + ConsoleColors.RESET);
        ConsoleColors.printInfo("Total rows: " + rows.size());
        
        // Store widths for pagination menu alignment
        cachedColumnWidths = maxWidths;
        return rows.size();
    }

    private void printTableHeader(ResultSetMetaData metaData, int columnCount) throws SQLException {
        // This method is now just a wrapper - the real work is done in printTableWithCalculatedWidths
        // For backward compatibility, calculate simple widths
        int columnWidth = 22;
        int totalWidth = columnCount * (columnWidth + 3) + 1;
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "┌" + "─".repeat(totalWidth - 2) + "┐" + ConsoleColors.RESET);
        
        System.out.print(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
        for (int i = 1; i <= columnCount; i++) {
            String columnName = metaData.getColumnName(i);
            if (columnName.length() > columnWidth) {
                columnName = columnName.substring(0, columnWidth - 3) + "...";
            }
            System.out.printf(" " + ConsoleColors.GREEN_BOLD + "%-" + columnWidth + "s" + ConsoleColors.RESET + " │", columnName);
        }
        System.out.println();
        
        System.out.println(ConsoleColors.CYAN_BOLD + "├" + "─".repeat(totalWidth - 2) + "┤" + ConsoleColors.RESET);
    }

    private void printTableRow(ResultSet rs, int columnCount) throws SQLException {
        // Simplified version using fixed width (fallback)
        int columnWidth = 22;
        
        System.out.print(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
        for (int i = 1; i <= columnCount; i++) {
            String value = rs.getString(i);
            if (value == null) value = "NULL";
            if (value.length() > columnWidth) {
                value = value.substring(0, columnWidth - 3) + "...";
            }
            System.out.printf(" %-" + columnWidth + "s │", value);
        }
        System.out.println();
    }

    private void printTableFooter(int rowCount) {
        // Calculate width based on cached column widths
        int totalWidth = 1;
        if (cachedColumnWidths != null && cachedColumnWidths.length > 1) {
            for (int i = 1; i < cachedColumnWidths.length; i++) {
                totalWidth += cachedColumnWidths[i] + 3;
            }
            totalWidth -= 1;
        } else {
            totalWidth = 80; // default
        }
        
        System.out.println(ConsoleColors.CYAN_BOLD + "└" + "─".repeat(Math.max(20, totalWidth - 2)) + "┘" + ConsoleColors.RESET);
        ConsoleColors.printInfo("Total rows: " + rowCount);
    }
}