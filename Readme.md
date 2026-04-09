# 🏏 IPL Database Management System

[![Java Version](https://img.shields.io/badge/Java-17%2B-blue.svg)](https://java.com)
[![SQL Server](https://img.shields.io/badge/SQL%20Server-2016%2B-red.svg)](https://www.microsoft.com/en-us/sql-server)

## 📋 Overview

> A comprehensive, production-grade database management system for analyzing Indian Premier League (IPL) cricket data. 
> This system handles **26 normalized tables**, processes **1,169+ JSON match files** (2008-2024), 
> and provides **50+ analytical queries** for batting, bowling, team performance, venue statistics, and player comparisons.

---

Here's the complete **"How to Run"** section you can copy directly into your README:

---

### Prerequisites
- SSH access to `aviary.cs.umanitoba.ca`
- Java 17+ installed on Aviary
- VPN connection to university network (if off-campus)

---

### Step 1: Navigate to Project Directory

```bash
cd ~/IPL_Project/IPL_codebase (IMPORTANT YOU HAVE TO IN IPL_Codebase to run make)

---

### Step 3: View Available Commands

```bash
make help
```

**Output:**
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Cricket Database Management System - Available Commands
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

  make build     - Compile all Java source files
  make run       - Build and run the application
  make clean     - Remove all compiled .class files
  make deps      - Download required JAR dependencies
  make help      - Show this help message
```

---

### Step 4: Download Dependencies (First Time Only)

```bash
make deps
```

**Output:**
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Downloading Dependencies
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━

➤ Downloading Microsoft SQL Server JDBC Driver...
✓ JDBC driver downloaded (1.5M)

➤ Downloading JSON-java library...
✓ JSON library downloaded (76K)

✓ Dependencies ready
```

---

### Step 5: Configure Database Credentials

Create the `auth.cfg` file:

```bash
nano auth.cfg
```

Add the following lines:

```properties

username=tyagia
password=7956406

```

Save and exit (`Ctrl+X`, then `Y`, then `Enter`).


---

### Step 6: Build the Project

```bash
make build
```

**Expected Output:**
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Building Cricket Database System
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
➤ Checking dependencies...
✓ JDBC driver found
✓ JSON library found
➤ Compiling source files...
✓ Compilation successful!
```

---

### Step 7: Run the Application

```bash
make run
```

**Expected Output:**
```
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
Starting Cricket Database System
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
➤ Checking configuration...
✓ Configuration file found

➤ Launching application...

  ██████╗██████╗ ██╗ ██████╗██╗  ██╗███████╗████████╗
 ██╔════╝██╔══██╗██║██╔════╝██║ ██╔╝██╔════╝╚══██╔══╝
 ██║     ██████╔╝██║██║     █████╔╝ █████╗     ██║   
 ██║     ██╔══██╗██║██║     ██╔═██╗ ██╔══╝     ██║   
 ╚██████╗██║  ██║██║╚██████╗██║  ██╗███████╗   ██║   
  ╚═════╝╚═╝  ╚═╝╚═╝ ╚═════╝╚═╝  ╚═╝╚══════╝   ╚═╝   

            Cricket Database Management System
            ═════════════════════════════════

✓ Connected to database: cs3380

╔══════════════════════════════════════════════════════════════╗
║                     M A I N   M E N U                        ║
╚══════════════════════════════════════════════════════════════╝

  [1] 📊 QUERIES - Run interesting queries and analysis
  [2] 📥 DATA LOADER - Load and populate database
  [3] 🔒 ADMIN CONTROL - Login required
  [4] 🚪 EXIT - Close application

Enter your choice:
```

---

### Step 8: Admin Authentication (For Schema Management)

To access admin functions:

1. Type `3` and press Enter
2. Enter credentials when prompted:

```
Enter username: tyagia
Enter password: 7956406
```

**Output:**
```
✓ Authentication successful!
✓ Welcome, Administrator tyagia
```

---

### Step 9: Load Data (First Time Setup)

1. From Main Menu, select `[2] DATA LOADER`
2. Select `[1] Load from JSON Files`
3. Choose option `1` (Load from configured path)
4. Confirm loading when prompted

**For quick testing:** Select `[2] Load Sample Data` to load only the first 10 JSON files.

---

### Step 10: Run Queries

1. From Main Menu, select `[1] QUERIES`
2. Choose a category:
   - `1` - Batting Leaderboards
   - `2` - Bowling Leaderboards
   - `3` - Team Statistics
   - `4` - Venue & Match Statistics
   - `5` - Season Summary
   - `6` - Player Awards & Records
   - `7` - Advanced Queries
   - `8` - Show Query Examples
3. Select a specific query and view results

---

### Useful Commands Summary

| Command | Action |
|---------|--------|
| `make help` | Show all available commands |
| `make build` | Compile the project |
| `make run` | Build and run the application |
| `make clean` | Remove compiled .class files |
| `make deps` | Download dependencies |
| `make info` | Show project information |
| `make test` | Test JDBC and JSON libraries |

---

### Troubleshooting

| Issue | Solution |
|-------|----------|
| `make: command not found` | Install make or compile manually: `javac -cp .:lib/* Database_*/*.java UI_manager/*.java Utility_Manger_Database/*.java Main.java` |
| `Connection refused` | Ensure VPN is connected (if off-campus) |
| `Class not found` | Run `make deps` to download JAR files |
| `auth.cfg not found` | Create auth.cfg with credentials (Step 5) |
| `Permission denied` | Run `chmod +x makefile` |

---

### Stopping the Application

- Press `Ctrl+C` to terminate
- Or select `[4] EXIT` from the Main Menu

__________________________________________________________________________________________________________________________________________________________________________________________________________________________
                                                                                    GITHUB DOCUMENTATION 
## 🚀 Features

### Database Architecture
- **26 Tables** - Fully normalized schema with proper foreign key constraints
- **5 Summary Tables** - Materialized views for fast analytical queries
- **Indexed Optimization** - 20+ strategic indexes on frequently queried columns
- **Partitioning** - Range partitioning on season_year for large tables
- **SQL Injection Protection** - All queries use PreparedStatements

### Data Pipeline
- **JSON Loader** - Processes 1,169+ IPL match files (ball-by-ball data)
- **Batch Processing** - Commits every 25 files to prevent transaction log overflow
- **Connection Keep-Alive** - Auto-reconnect with heartbeat queries
- **Duplicate Detection** - Prevents re-processing of existing matches
- **Team Name Mapping** - Historical name resolution (Deccan Chargers → Sunrisers Hyderabad)

### Query System
- **50+ Pre-defined Queries** - Batting/Bowling leaderboards, team stats, venue analysis
- **Custom SQL Interface** - Secure SELECT-only query execution with row limits
- **Paginated Results** - 10 rows per page with navigation (Next/Previous/Jump)
- **Parameterized Queries** - Dynamic filtering with user input (SQL injection safe)

### Security
- **Admin Authentication** - Password-protected administrative functions
- **Multi-factor Confirmation** - "CONFIRM" required for destructive operations
- **Role-Based Access** - Regular users vs Admin privileges
- **Credential Isolation** - auth.cfg stored outside version control

---

## 🗄️ Database Schema (26 Tables)

### Lookup Tables
| Table | Description |
|-------|-------------|
| `season` | IPL seasons (2008-2024) |
| `team` | Team information (name, type) |
| `venue` | Stadium details (name, city) |
| `person` | Player/official registry (person_id, full_name) |
| `wicket_type` | Dismissal types (caught, bowled, lbw, run out, etc.) |
| `extra_type` | Extra run types (wides, noballs, byes, legbyes, penalty) |

### Main Event Tables
| Table | Description |
|-------|-------------|
| `match` | Match metadata (date, venue, season, result) |
| `innings` | Innings per match (batting team, innings number) |
| `[over]` | Over-level data (escaped keyword) |
| `delivery` | Ball-by-ball data (batter, bowler, runs, extras) |
| `wicket` | Wicket events (type, player out) |

### Support Tables
| Table | Description |
|-------|-------------|
| `match_team` | Team participation per match |
| `match_player` | Player participation per match |
| `match_official` | Umpires and referees per match |
| `player_of_match` | POTM awards per match |
| `toss` | Toss decision and winner |
| `outcome` | Match result (winner, margin) |
| `delivery_extra` | Extra runs per delivery |
| `wicket_fielder` | Fielders involved in dismissals |
| `powerplay` | Powerplay overs (1-6) |
| `innings_target` | Chase targets for second innings |

### Summary Tables (Materialized Views)
| Table | Description |
|-------|-------------|
| `player_season_batting` | Aggregated batting stats per player per season |
| `player_season_bowling` | Aggregated bowling stats per player per season |
| `player_season_awards` | POTM counts per player per season |
| `team_season_record` | W/L records per team per season |
| `season_champion` | Champion team per season |

---

## 🛠️ Technical Architecture

### Technology Stack
```
┌─────────────────────────────────────────────────────────────┐
│                     Presentation Layer                      │
│         Console Interface (Color-coded CLI)                 │
├─────────────────────────────────────────────────────────────┤
│                     Application Layer                       │
│   QueryExecutor  │  JsonDataLoader  │  SchemaGenerator      │
├─────────────────────────────────────────────────────────────┤
│                       Data Layer                            │
│      DatabaseManager (Connection Pooling)                   │
├─────────────────────────────────────────────────────────────┤
│                     Database Layer                          │
│           SQL Server 2016+ on uranium.cs.umanitoba.ca       │
└─────────────────────────────────────────────────────────────┘
```

### Package Structure
```
IPL_codebase/
├── Database_Connection_Manager/    # Connection pooling & management
├── Database_Config/                 # Configuration loading (auth.cfg)
├── Database_Schema_Manager/         # Schema generation & data loading
├── Database_Queries/                # Query execution & pagination
├── UI_manager/                      # Console interface & menus
├── Utility_Manger_Database/         # Color codes & utilities
├── lib/                             # Dependencies (JDBC, JSON)
├── Makefile                         # Build automation
└── auth.cfg.example                 # Credentials template
```

---

## 📊 Query Examples

### Batting Leaderboard
```sql
SELECT TOP 10 p.full_name, SUM(b.runs) AS Total_Runs,
       CAST(SUM(b.runs) * 100.0 / NULLIF(SUM(b.balls_faced), 0) AS DECIMAL(10,2)) AS Strike_Rate
FROM player_season_batting b
JOIN person p ON b.person_id = p.person_id
GROUP BY p.full_name
ORDER BY Total_Runs DESC;
```
**Output:** V Kohli (8,520 runs), RG Sharma (7,000 runs), S Dhawan (6,725 runs)

### Player Season Comparison (Parameterized)
```sql
SELECT season_year, SUM(runs) AS runs, SUM(wickets) AS wickets
FROM player_season_batting b
LEFT JOIN player_season_bowling bw USING (season_year, person_id)
WHERE person_id = ?
GROUP BY season_year
HAVING season_year IN (?, ?);
```

### Head-to-Head Analysis
```sql
SELECT d.batter_id, d.bowler_id, COUNT(*) AS balls,
       SUM(d.runs_batter) AS runs, COUNT(w.wicket_id) AS dismissals
FROM delivery d
LEFT JOIN wicket w ON d.delivery_id = w.delivery_id
WHERE d.batter_id = ? AND d.bowler_id = ?
GROUP BY d.batter_id, d.bowler_id;
```

---

## 🔧 Installation & Setup

### Prerequisites
- Java 17+ (JDK)
- SQL Server 2016+ (or access to uranium.cs.umanitoba.ca)
- University VPN connection (for remote access)

### Step 1: Clone Repository
```bash
git clone https://github.com/yourusername/IPL_Project.git
cd IPL_Project/IPL_codebase
```

### Step 2: Configure Database Credentials
```bash
cp auth.cfg.example auth.cfg
# Edit auth.cfg with your database credentials
```

### Step 3: Download Dependencies
```bash
make deps
# Downloads:
# - mssql-jdbc-11.2.0.jre11.jar (SQL Server JDBC Driver)
# - json-20240303.jar (JSON parsing library)
```

### Step 4: Build & Run
```bash
make build    # Compiles all Java files
make run      # Starts the application
```

### Step 5: Load Data
1. Select `Data Loader → Load from JSON Files`
2. Choose path: `/path/to/ipl_json/`
3. After loading, update summary tables when prompted

---

## 📈 Performance Metrics

| Metric | Value |
|--------|-------|
| Total Matches Loaded | 1,169 |
| Total Deliveries | ~500,000 |
| Total Wickets | ~15,000 |
| Unique Players | ~800 |
| Batch Commit Size | 25 files |
| Query Timeout | 30 seconds |
| Max Results per Query | 500 rows (paginated) |

---

## 🔐 Security Features

| Threat | Mitigation |
|--------|------------|
| SQL Injection | PreparedStatements, input validation |
| Unauthorized Access | Admin authentication, role-based access |
| Data Loss | Multi-step confirmation ("CONFIRM") |
| Credential Exposure | auth.cfg excluded from version control |
| Query Abuse | SELECT-only restriction, row limits, timeouts |

---

## 🎯 Advanced Analytics Queries

| # | Query | User Input |
|---|-------|------------|
| 1 | Venue trends | Trend type (home wins/200+ scores/batting first) |
| 2 | Toss decision impact | None (pre-computed) |
| 3 | Matches won chasing | Venue (optional), Season (optional) |
| 4 | Compare two seasons for a player | Player name, Season 1, Season 2 |
| 5 | Team win % over seasons | Time period (All/2/5/Custom) |
| 6 | Batter vs bowler head-to-head | Batter name, Bowler name |
| 7 | Death overs analysis (16-20) | Season (optional), Team (optional) |
| 8 | Underperforming players | Min matches, Runs/Wickets thresholds |
| 9 | Most impactful POTM players | Analysis type (Correlation/Consistency) |

---

## 🧪 Testing

### Sample Data Load (Fast Testing)
```bash
# Load first 10 JSON files for quick testing
make run → Data Loader → Load Sample Data
```

### Verify Data Integrity
```sql
-- Check record counts
SELECT 'match' AS table_name, COUNT(*) FROM match
UNION ALL SELECT 'delivery', COUNT(*) FROM delivery
UNION ALL SELECT 'wicket', COUNT(*) FROM wicket;
```

---

## 🙏 Acknowledgments

- **Cricsheet** - IPL match data in JSON format
- **COMP 3380 - Database Concepts** - University of Manitoba
- **Microsoft** - SQL Server JDBC Driver
- **JSON.org** - JSON-java library

---

## 📄 License

This project is for educational purposes as part of COMP 3380 at the University of Manitoba.

---

## 🔗 Repository Structure

```
IPL_Project/
├── IPL_codebase/           # Main application code
│   ├── Database_*/         # Database modules
│   ├── UI_manager/         # Console interface
│   ├── lib/                # Dependencies
│   ├── Makefile            # Build automation
│   └── auth.cfg.           # Credentials template
├── ipl_json/               # IPL match data (1169+ JSON files)
└── Project Summary/        # Documentation
```

---

**⭐ If you find this project useful, consider giving it a star on GitHub!**
```




## 👨‍💻 Author

**Arya Tyagi (The GOAT)** 🐐

> 🔥 **SEEKING INTERNSHIP OPPORTUNITIES!** 🔥
> 
> **Technical Skills:**
> - Java, SQL, Python(skitlearn, tenserflow), 
> - Machine Learning 
> - Database Design & Optimization
> - Full-Stack Development
> - Data analysis
> 
> 
> 🔗 [GitHub](https://github.com/aryatyagi)
> 🔗 [LinkedIn](https://linkedin.com/in/arya-tyagi)
```
