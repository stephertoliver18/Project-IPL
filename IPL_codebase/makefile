###############################################################################
# Cricket Database Management System - Makefile
# COMP 3380 Project - University of Manitoba
###############################################################################

# =============================================================================
# Configuration Variables
# =============================================================================

# JAR files
JDBC_JAR = mssql-jdbc-11.2.0.jre11.jar
JSON_JAR = ../lib/json-20240303.jar

# All JARs
JARS = $(JDBC_JAR):$(JSON_JAR)

# Main class
MAIN_CLASS = Main

# Source files
SOURCES = Database_*/**.java UI_manager/*.java Utility_Manger_Database/*.java Main.java

# =============================================================================
# Build Target
# =============================================================================

build:
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@echo "Building Cricket Database System"
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@echo "➤ Checking dependencies..."
	@if [ ! -f $(JDBC_JAR) ]; then \
		echo "✗ JDBC JAR not found at $(JDBC_JAR)"; \
		echo "  Run 'make deps' to download dependencies"; \
		exit 1; \
	else \
		echo "✓ JDBC driver found"; \
	fi
	@if [ ! -f $(JSON_JAR) ]; then \
		echo "✗ JSON JAR not found at $(JSON_JAR)"; \
		echo "  Run 'make deps' to download dependencies"; \
		exit 1; \
	else \
		echo "✓ JSON library found"; \
	fi
	@echo "➤ Compiling source files..."
	@javac -cp .:$(JARS) $(SOURCES)
	@if [ $$? -eq 0 ]; then \
		echo "✓ Compilation successful!"; \
	else \
		echo "✗ Compilation failed!"; \
		exit 1; \
	fi

# =============================================================================
# Run Target
# =============================================================================

run: build
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@echo "Starting Cricket Database System"
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@echo "➤ Checking configuration..."
	@if [ ! -f auth.cfg ]; then \
		echo "✗ auth.cfg not found!"; \
		echo ""; \
		echo "Please create auth.cfg with your credentials:"; \
		echo "  username=your_username"; \
		echo "  password=your_password"; \
		exit 1; \
	else \
		echo "✓ Configuration file found"; \
	fi
	@echo ""
	@echo "➤ Launching application..."
	@echo ""
	@java -cp .:$(JARS) $(MAIN_CLASS)

# =============================================================================
# Clean Target
# =============================================================================

clean:
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@echo "Cleaning Build Artifacts"
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@echo "➤ Removing compiled .class files..."
	@COUNT=$$(find . -name "*.class" -type f | wc -l | tr -d ' '); \
	if [ $$COUNT -gt 0 ]; then \
		find . -name "*.class" -type f -delete; \
		echo "✓ Removed $$COUNT .class files"; \
	else \
		echo "ℹ No .class files found"; \
	fi

# =============================================================================
# Download Dependencies
# =============================================================================

deps:
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@echo "Downloading Dependencies"
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@mkdir -p lib
	@echo ""
	@if [ ! -f $(JDBC_JAR) ]; then \
		echo "➤ Downloading Microsoft SQL Server JDBC Driver..."; \
		curl -L -o $(JDBC_JAR) https://repo1.maven.org/maven2/com/microsoft/sqlserver/mssql-jdbc/11.2.0/mssql-jdbc-11.2.0.jre11.jar --progress-bar; \
		if [ $$? -eq 0 ]; then \
			SIZE=$$(ls -lh $(JDBC_JAR) | awk '{print $$5}'); \
			echo "✓ JDBC driver downloaded ($$SIZE)"; \
		else \
			echo "✗ Failed to download JDBC driver"; \
		fi \
	else \
		SIZE=$$(ls -lh $(JDBC_JAR) | awk '{print $$5}'); \
		echo "ℹ JDBC driver already exists ($$SIZE)"; \
	fi
	@echo ""
	@if [ ! -f $(JSON_JAR) ]; then \
		echo "➤ Downloading JSON-java library..."; \
		curl -L -o $(JSON_JAR) https://repo1.maven.org/maven2/org/json/json/20240303/json-20240303.jar --progress-bar; \
		if [ $$? -eq 0 ]; then \
			SIZE=$$(ls -lh $(JSON_JAR) | awk '{print $$5}'); \
			echo "✓ JSON library downloaded ($$SIZE)"; \
		else \
			echo "✗ Failed to download JSON library"; \
		fi \
	else \
		SIZE=$$(ls -lh $(JSON_JAR) | awk '{print $$5}'); \
		echo "ℹ JSON library already exists ($$SIZE)"; \
	fi
	@echo ""
	@echo "✓ Dependencies ready"

# =============================================================================
# Help Target
# =============================================================================

help:
	@echo ""
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@echo "Cricket Database Management System - Available Commands"
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@echo ""
	@echo "  make build     - Compile all Java source files"
	@echo "  make run       - Build and run the application"
	@echo "  make clean     - Remove all compiled .class files"
	@echo "  make deps      - Download required JAR dependencies"
	@echo "  make help      - Show this help message"
	@echo ""

# =============================================================================
# Info Target
# =============================================================================

info:
	@echo ""
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@echo "Project Information"
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@echo "Project: Cricket Database Management System"
	@echo "Course: COMP 3380 - Database Concepts"
	@echo "Main Class: $(MAIN_CLASS)"
	@echo ""
	@echo "Dependencies:"
	@if [ -f $(JDBC_JAR) ]; then \
		SIZE=$$(ls -lh $(JDBC_JAR) | awk '{print $$5}'); \
		echo "  ✓ JDBC Driver: $$SIZE"; \
	else \
		echo "  ✗ JDBC Driver: Not found"; \
	fi
	@if [ -f $(JSON_JAR) ]; then \
		SIZE=$$(ls -lh $(JSON_JAR) | awk '{print $$5}'); \
		echo "  ✓ JSON Library: $$SIZE"; \
	else \
		echo "  ✗ JSON Library: Not found"; \
	fi
	@echo ""
	@echo "Configuration:"
	@if [ -f auth.cfg ]; then \
		echo "  ✓ auth.cfg: Found"; \
	else \
		echo "  ⚠ auth.cfg: Not found (run 'make run' to create)"; \
	fi
	@echo ""

# =============================================================================
# Quick Test Target
# =============================================================================

test:
	@echo ""
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@echo "Testing Dependencies"
	@echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
	@echo "➤ Testing JDBC Driver..."
	@echo "public class TestJDBC { public static void main(String[] args) { try { Class.forName(\"com.microsoft.sqlserver.jdbc.SQLServerDriver\"); System.out.println(\"JDBC Driver loaded successfully!\"); } catch (Exception e) { System.out.println(\"Error: \" + e.getMessage()); } } }" > TestJDBC.java
	@javac -cp .:$(JARS) TestJDBC.java 2>/dev/null && java -cp .:$(JARS) TestJDBC || echo "✗ JDBC Driver test failed"
	@rm -f TestJDBC.java TestJDBC.class
	@echo ""
	@echo "➤ Testing JSON Library..."
	@echo "import org.json.JSONObject; public class TestJSON { public static void main(String[] args) { JSONObject obj = new JSONObject(\"{\\\"test\\\":\\\"success\\\"}\"); System.out.println(\"JSON Library loaded: \" + obj.getString(\"test\")); } }" > TestJSON.java
	@javac -cp .:$(JARS) TestJSON.java 2>/dev/null && java -cp .:$(JARS) TestJSON || echo "✗ JSON Library test failed"
	@rm -f TestJSON.java TestJSON.class
	@echo ""
	@echo "✓ Tests completed"

# =============================================================================
# Phony Targets
# =============================================================================

.PHONY: build run clean deps help info test