package Database_Queries;

import Database_Connection_Manager.DatabaseManager;
import Utility_Manger_Database.ConsoleColors;
import java.sql.*;

public class CustomQueryExecutor {
    private DatabaseManager dbManager;
    
    // Dangerous keywords to block
    private static final String[] DANGEROUS_KEYWORDS = {
        "DROP", "DELETE", "UPDATE", "INSERT", "ALTER", "CREATE", 
        "TRUNCATE", "MERGE", "GRANT", "REVOKE", "EXEC", "EXECUTE",
        "SP_", "XP_"
    };
    
    // Maximum rows to return
    private static final int MAX_ROWS = 500;
    
    public CustomQueryExecutor(DatabaseManager dbManager) {
        this.dbManager = dbManager;
    }
    
    /**
     * Execute a custom SELECT query with security validation
     */
    public boolean executeCustomQuery(String query) {
        // Validate query
        String validationError = validateQuery(query);
        if (validationError != null) {
            ConsoleColors.printError(validationError);
            return false;
        }
        
        // Add row limit if not present
        String safeQuery = addRowLimit(query);
        
        try (Statement stmt = dbManager.getConnection().createStatement()) {
            stmt.setQueryTimeout(30); // 30 second timeout
            stmt.setMaxRows(MAX_ROWS);
            
            long startTime = System.currentTimeMillis();
            ResultSet rs = stmt.executeQuery(safeQuery);
            long executionTime = System.currentTimeMillis() - startTime;
            
            displayResults(rs);
            
            ConsoleColors.printSuccess("Query executed successfully!");
            ConsoleColors.printInfo("Execution time: " + executionTime + "ms");
            
            rs.close();
            return true;
            
        } catch (SQLException e) {
            ConsoleColors.printError("Query failed: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Validate query for security
     * @return null if valid, error message if invalid
     */
    private String validateQuery(String query) {
        if (query == null || query.trim().isEmpty()) {
            return "Query cannot be empty";
        }
        
        String trimmedQuery = query.trim();
        String upperQuery = trimmedQuery.toUpperCase();
        
        // Must start with SELECT
        if (!upperQuery.startsWith("SELECT")) {
            return "Only SELECT queries are allowed";
        }
        
        // Check for dangerous keywords
        for (String keyword : DANGEROUS_KEYWORDS) {
            if (upperQuery.contains(keyword)) {
                return "Dangerous keyword not allowed: " + keyword;
            }
        }
        
        // Check for multiple statements (semicolon)
        if (trimmedQuery.contains(";")) {
            // Allow semicolon only at the very end
            String withoutSemicolon = trimmedQuery.replaceAll(";$", "");
            if (withoutSemicolon.contains(";")) {
                return "Multiple SQL statements are not allowed";
            }
        }
        
        // Check for suspicious patterns
        if (upperQuery.contains("'='") || upperQuery.contains("1=1")) {
            return "Suspicious pattern detected";
        }
        
        return null;
    }
    
    /**
     * Add row limit if not present
     */
    private String addRowLimit(String query) {
        String upperQuery = query.toUpperCase();
        
        // Check if TOP already exists
        if (upperQuery.contains("TOP")) {
            return query;
        }
        
        // Add TOP clause for SQL Server
        return query.replaceFirst("(?i)SELECT", "SELECT TOP " + MAX_ROWS);
    }
    
    /**
     * Display results in a formatted table
     */
    private void displayResults(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        int columnCount = metaData.getColumnCount();
        
        // Get column names
        String[] columnNames = new String[columnCount];
        int[] columnWidths = new int[columnCount];
        
        for (int i = 1; i <= columnCount; i++) {
            columnNames[i-1] = metaData.getColumnName(i);
            columnWidths[i-1] = Math.min(columnNames[i-1].length() + 2, 30);
        }
        
        // Print header
        printSeparator(columnWidths, "top");
        printHeaders(columnNames, columnWidths);
        printSeparator(columnWidths, "middle");
        
        // Print data
        int rowCount = 0;
        while (rs.next() && rowCount < MAX_ROWS) {
            printRow(rs, columnCount, columnWidths);
            rowCount++;
        }
        
        printSeparator(columnWidths, "bottom");
        
        // Print summary
        ConsoleColors.printInfo("Rows displayed: " + rowCount);
        if (rowCount >= MAX_ROWS) {
            ConsoleColors.printWarning("Results limited to " + MAX_ROWS + " rows");
        }
    }
    
    private void printSeparator(int[] widths, String type) {
        String start, middle, end, line;
        
        if (type.equals("top")) {
            start = "┌";
            middle = "┬";
            end = "┐";
            line = "─";
        } else if (type.equals("middle")) {
            start = "├";
            middle = "┼";
            end = "┤";
            line = "─";
        } else {
            start = "└";
            middle = "┴";
            end = "┘";
            line = "─";
        }
        
        System.out.print(ConsoleColors.CYAN_BOLD + start);
        for (int i = 0; i < widths.length; i++) {
            System.out.print(line.repeat(widths[i] + 2));
            if (i < widths.length - 1) System.out.print(middle);
        }
        System.out.println(end + ConsoleColors.RESET);
    }
    
    private void printHeaders(String[] columnNames, int[] widths) {
        System.out.print(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
        for (int i = 0; i < columnNames.length; i++) {
            System.out.printf(" %-" + widths[i] + "s │", columnNames[i]);
        }
        System.out.println();
    }
    
    private void printRow(ResultSet rs, int columnCount, int[] widths) throws SQLException {
        System.out.print(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
        for (int i = 1; i <= columnCount; i++) {
            String value = rs.getString(i);
            if (value == null) value = "NULL";
            if (value.length() > widths[i-1]) {
                value = value.substring(0, widths[i-1] - 3) + "...";
            }
            System.out.printf(" %-" + widths[i-1] + "s │", value);
        }
        System.out.println();
    }
}