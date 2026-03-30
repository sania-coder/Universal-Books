package com.library.database;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;

public class SetupDatabase {

    public static void main(String[] args) {
        // We connect to the MySQL Server directly WITHOUT specifying a database, 
        // and we enable multi-queries to run the entire SQL file at once.
        String serverUrl = "jdbc:mysql://localhost:3306/?allowMultiQueries=true";
        String user = "root";
        String password = "sania@12";

        System.out.println("Connecting to MySQL Server...");
        
        try (Connection conn = DriverManager.getConnection(serverUrl, user, password);
             Statement stmt = conn.createStatement()) {

            System.out.println("Connected successfully!");

            // Read the SQL schema file
            String sqlFilePath = "d:/Code/Universal-Books/database_schema.sql";
            System.out.println("Reading SQL script from: " + sqlFilePath);
            String sqlScript = new String(Files.readAllBytes(Paths.get(sqlFilePath)));

            // Execute the script
            System.out.println("Executing SQL script (this will create library_db and its tables)...");
            stmt.execute(sqlScript);

            System.out.println("🎉 SUCCESS! 'library_db' and all required tables have been created!");
            System.out.println("You can now open 'Main.java' and run your program.");
            
        } catch (Exception e) {
            System.err.println("❌ ERROR setting up database: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
