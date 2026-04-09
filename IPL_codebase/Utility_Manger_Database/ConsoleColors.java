package Utility_Manger_Database;

/**
 * ANSI Color codes for console output
 * For that A+ on most terminals
 */
public class ConsoleColors {
    // Reset
    public static final String RESET = "\u001B[0m";
    
    // Regular Colors
    public static final String BLACK = "\u001B[30m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String PURPLE = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    
    // Bold Colors
    public static final String BLACK_BOLD = "\u001B[1;30m";
    public static final String RED_BOLD = "\u001B[1;31m";
    public static final String GREEN_BOLD = "\u001B[1;32m";
    public static final String YELLOW_BOLD = "\u001B[1;33m";
    public static final String BLUE_BOLD = "\u001B[1;34m";
    public static final String PURPLE_BOLD = "\u001B[1;35m";
    public static final String CYAN_BOLD = "\u001B[1;36m";
    public static final String WHITE_BOLD = "\u001B[1;37m";
    
    // Background Colors
    public static final String BLACK_BACKGROUND = "\u001B[40m";
    public static final String RED_BACKGROUND = "\u001B[41m";
    public static final String GREEN_BACKGROUND = "\u001B[42m";
    public static final String YELLOW_BACKGROUND = "\u001B[43m";
    public static final String BLUE_BACKGROUND = "\u001B[44m";
    public static final String PURPLE_BACKGROUND = "\u001B[45m";
    public static final String CYAN_BACKGROUND = "\u001B[46m";
    public static final String WHITE_BACKGROUND = "\u001B[47m";

   public static final String INFO = "\u001B[36m";  
    
    // Helper methods
    public static void printSuccess(String message) {
        System.out.println(GREEN + "✓ " + message + RESET);
    }
    
    public static void printError(String message) {
        System.out.println(RED + "✗ " + message + RESET);
    }
    
    public static void printWarning(String message) {
        System.out.println(YELLOW + "⚠️  " + message + RESET);
    }
    
    public static void printInfo(String message) {
        System.out.println(CYAN + "ℹ " + message + RESET);
    }
    
    public static void printHeader(String message) {
        System.out.println("\n" + PURPLE_BOLD + "═".repeat(70) + RESET);
        System.out.println(PURPLE_BOLD + "  " + message + RESET);
        System.out.println(PURPLE_BOLD + "═".repeat(70) + RESET);
    }
    
    public static void printSubHeader(String message) {
        System.out.println("\n" + CYAN_BOLD + "─── " + message + " ───" + RESET);
    }
    
    public static void printStep(String step) {
        System.out.println(BLUE + "  → " + step + RESET);
    }
    
    public static void printMenuItem(String number, String name) {
        System.out.println(GREEN + "  [" + number + "] " + RESET + name);
    }
    
    public static void printAdminMenuItem(String number, String name) {
        System.out.println(YELLOW + "  [" + number + "] " + RESET + RED_BOLD + name + RESET);
    }
    
    public static void printDangerMenuItem(String number, String name) {
        System.out.println(RED + "  [" + number + "] " + RED_BOLD + name + RESET);
    }
    
    public static void clearScreen() {
        System.out.print("\033[H\033[2J");
        System.out.flush();
    }
    
    public static void printBanner() {
        System.out.println(CYAN_BOLD);
        System.out.println("  ██████╗██████╗ ██╗ ██████╗██╗  ██╗███████╗████████╗");
        System.out.println(" ██╔════╝██╔══██╗██║██╔════╝██║ ██╔╝██╔════╝╚══██╔══╝");
        System.out.println(" ██║     ██████╔╝██║██║     █████╔╝ █████╗     ██║   ");
        System.out.println(" ██║     ██╔══██╗██║██║     ██╔═██╗ ██╔══╝     ██║   ");
        System.out.println(" ╚██████╗██║  ██║██║╚██████╗██║  ██╗███████╗   ██║   ");
        System.out.println("  ╚═════╝╚═╝  ╚═╝╚═╝ ╚═════╝╚═╝  ╚═╝╚══════╝   ╚═╝   ");
        System.out.println(RESET);
        System.out.println(YELLOW + "            Cricket Database Management System" + RESET);
        System.out.println(CYAN + "            ═════════════════════════════════" + RESET);
    }
}