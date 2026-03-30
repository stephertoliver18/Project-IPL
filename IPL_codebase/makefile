JDBC_JAR = mssql-jdbc-11.2.0.jre11.jar

build:
	javac -cp .:$(JDBC_JAR) *.java */*.java

run: build
	java -cp .:$(JDBC_JAR) Main

clean:
	rm -f *.class */*.class

.PHONY: build run clean