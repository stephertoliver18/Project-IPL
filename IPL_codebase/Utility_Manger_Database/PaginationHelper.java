package Utility_Manger_Database;

import java.sql.*;
import java.util.*;

public class PaginationHelper {
    
    private static final int DEFAULT_PAGE_SIZE = 20;
    
    /**
     * Execute a query with pagination support
     * @param rs The ResultSet to paginate
     * @param columnCount Number of columns
     * @param scanner Scanner for user input
     * @return false if user wants to exit, true if should continue to next page
     */
    public static boolean paginateResults(ResultSet rs, int columnCount, Scanner scanner) throws SQLException {
        return paginateResults(rs, columnCount, scanner, DEFAULT_PAGE_SIZE);
    }
    
    /**
     * Execute a query with pagination support (custom page size)
     * @param rs The ResultSet to paginate
     * @param columnCount Number of columns
     * @param scanner Scanner for user input
     * @param pageSize Number of rows per page
     * @return false if user wants to exit, true if should continue to next page
     */
    public static boolean paginateResults(ResultSet rs, int columnCount, Scanner scanner, int pageSize) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        int currentRow = 0;
        int pageNumber = 1;
        int totalRows = 0;
        boolean hasMore = true;
        
        // First, count total rows (optional - for display)
        // This requires a separate count query, but we'll keep it simple for now
        
        while (hasMore) {
            // Print page header
            printPageHeader(pageNumber, pageSize);
            printTableHeader(metaData, columnCount);
            
            int rowsOnThisPage = 0;
            boolean pageFull = false;
            
            // Display rows for current page
            while (!pageFull && rs.next()) {
                printTableRow(rs, columnCount);
                currentRow++;
                rowsOnThisPage++;
                totalRows++;
                
                if (rowsOnThisPage >= pageSize) {
                    pageFull = true;
                }
            }
            
            // If no rows on this page, we're done
            if (rowsOnThisPage == 0 && pageNumber == 1) {
                System.out.println(ConsoleColors.YELLOW + "\n  No results found." + ConsoleColors.RESET);
                return false;
            }
            
            printTableFooter(rowsOnThisPage, totalRows);
            
            // Check if there are more rows
            hasMore = !rs.isLast() && !pageFull;
            
            if (hasMore || pageNumber > 1) {
                System.out.println("\n" + ConsoleColors.CYAN_BOLD + "┌─────────────────────────────────────────────────────────┐" + ConsoleColors.RESET);
                System.out.println(ConsoleColors.CYAN_BOLD + "│  PAGINATION OPTIONS                                       │" + ConsoleColors.RESET);
                System.out.println(ConsoleColors.CYAN_BOLD + "├─────────────────────────────────────────────────────────┤" + ConsoleColors.RESET);
                System.out.println(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET + "  [N] Next page    [P] Previous page    [G] Go to page    " + ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
                System.out.println(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET + "  [S] Change size  [R] Refresh         [Q] Quit         " + ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
                System.out.println(ConsoleColors.CYAN_BOLD + "└─────────────────────────────────────────────────────────┘" + ConsoleColors.RESET);
                System.out.print("\n" + ConsoleColors.CYAN + "Enter choice: " + ConsoleColors.RESET);
                
                String choice = scanner.nextLine().toLowerCase();
                
                switch (choice) {
                    case "n":
                        pageNumber++;
                        continue;
                    case "p":
                        if (pageNumber > 1) {
                            // Need to go back - requires scrolling ResultSet
                            // This is tricky with forward-only ResultSet
                            ConsoleColors.printWarning("Going back requires re-running the query");
                            return true; // Signal to re-run query
                        } else {
                            ConsoleColors.printWarning("Already on first page!");
                            pageNumber--;
                        }
                        break;
                    case "g":
                        System.out.print(ConsoleColors.CYAN + "Enter page number: " + ConsoleColors.RESET);
                        try {
                            int targetPage = Integer.parseInt(scanner.nextLine());
                            if (targetPage >= 1 && targetPage <= pageNumber) {
                                // Would need to re-run query and skip to target page
                                ConsoleColors.printInfo("Re-run query and select page " + targetPage);
                                return true;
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
                            int newSize = Integer.parseInt(scanner.nextLine());
                            if (newSize > 0 && newSize <= 500) {
                                pageSize = newSize;
                                // Need to re-run query to apply new page size
                                ConsoleColors.printInfo("Page size changed to " + pageSize);
                                return true;
                            } else {
                                ConsoleColors.printError("Invalid page size!");
                            }
                        } catch (NumberFormatException e) {
                            ConsoleColors.printError("Invalid input!");
                        }
                        break;
                    case "r":
                        return true; // Refresh current view
                    case "q":
                        return false; // Exit pagination
                    default:
                        ConsoleColors.printError("Invalid option!");
                }
            } else {
                hasMore = false;
            }
        }
        
        return false;
    }
    
    private static void printPageHeader(int pageNumber, int pageSize) {
        System.out.println("\n" + ConsoleColors.PURPLE_BOLD + "╔══════════════════════════════════════════════════════════════╗" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.PURPLE_BOLD + "║" + ConsoleColors.RESET + "                    PAGE " + pageNumber + " (Showing " + pageSize + " rows per page)                      " + ConsoleColors.PURPLE_BOLD + "║" + ConsoleColors.RESET);
        System.out.println(ConsoleColors.PURPLE_BOLD + "╚══════════════════════════════════════════════════════════════╝" + ConsoleColors.RESET);
    }
    
    private static void printTableHeader(ResultSetMetaData metaData, int columnCount) throws SQLException {
        // Calculate total width
        int totalWidth = 0;
        int[] columnWidths = new int[columnCount + 1];
        
        for (int i = 1; i <= columnCount; i++) {
            String columnName = metaData.getColumnName(i);
            columnWidths[i] = Math.min(25, Math.max(10, columnName.length() + 2));
            totalWidth += columnWidths[i] + 3;
        }
        
        System.out.println("\n" + ConsoleColors.CYAN_BOLD + "┌" + "─".repeat(totalWidth - 2) + "┐" + ConsoleColors.RESET);
        System.out.print(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
        
        for (int i = 1; i <= columnCount; i++) {
            String columnName = metaData.getColumnName(i);
            System.out.printf(ConsoleColors.GREEN_BOLD + "%-" + columnWidths[i] + "s" + ConsoleColors.RESET + " │", columnName);
        }
        System.out.println();
        System.out.println(ConsoleColors.CYAN_BOLD + "├" + "─".repeat(totalWidth - 2) + "┤" + ConsoleColors.RESET);
    }
    
    private static void printTableRow(ResultSet rs, int columnCount) throws SQLException {
        System.out.print(ConsoleColors.CYAN_BOLD + "│" + ConsoleColors.RESET);
        
        for (int i = 1; i <= columnCount; i++) {
            String value = rs.getString(i);
            if (value == null) value = "NULL";
            if (value.length() > 22) value = value.substring(0, 19) + "...";
            System.out.printf("%-22s│", value);
        }
        System.out.println();
    }
    
    private static void printTableFooter(int rowsOnPage, int totalRows) {
        System.out.println(ConsoleColors.CYAN_BOLD + "└" + "─".repeat(22 * rowsOnPage + 2) + "┘" + ConsoleColors.RESET);
        ConsoleColors.printInfo("Showing " + rowsOnPage + " rows (Total so far: " + totalRows + ")");
    }
}