
package com.CsvToMySQLInsert;

import java.io.BufferedReader;
import java.io.FileReader;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class CsvToMySQLInsert {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/ey?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC&rewriteBatchedStatements=true";
    private static final String USER = "root";
    private static final String PASS = "Cfg@12345678";

    private static final String INSERT_SQL =
        "INSERT INTO ey.book_detl (book_no, title, sub_code, author, publisher, status, yop, price) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?, ?) " +
        "ON DUPLICATE KEY UPDATE " +
        "title=VALUES(title), sub_code=VALUES(sub_code), author=VALUES(author), " +
        "publisher=VALUES(publisher), status=VALUES(status), yop=VALUES(yop), price=VALUES(price)";

    public static void main(String[] args) {
        String csvPath = (args.length > 0) ? args[0] : "C:\\SeleniumCompleteProgram\\CsvToMySQLInsert\\Excel\\Data.csv";
        int batchSize = 500;

        try (
            Connection conn = DriverManager.getConnection(DB_URL, USER, PASS);
            BufferedReader br = new BufferedReader(new FileReader(csvPath));
            PreparedStatement ps = conn.prepareStatement(INSERT_SQL)
        ) {
            conn.setAutoCommit(false);

            String line;
            int rowCount = 0;
            int batchCount = 0;

            // Skip header
            line = br.readLine();
            if (line == null) {
                System.out.println("CSV file is empty: " + csvPath);
                return;
            }

            while ((line = br.readLine()) != null) {
                String[] cols = line.split(",", -1);
                if (cols.length < 8) {
                    System.err.println("Skipping malformed line: " + line);
                    continue;
                }

                ps.setString(1, cols[0].trim());
                ps.setString(2, cols[1].trim());
                ps.setString(3, cols[2].trim());
                ps.setString(4, cols[3].trim());
                ps.setString(5, cols[4].trim());
                ps.setString(6, cols[5].trim());
                ps.setInt(7, Integer.parseInt(cols[6].trim()));
                ps.setDouble(8, Double.parseDouble(cols[7].trim()));

                ps.addBatch();
                batchCount++;
                rowCount++;

                if (batchCount >= batchSize) {
                    ps.executeBatch();
                    conn.commit();
                    batchCount = 0;
                    System.out.println("Committed " + rowCount + " rows so far...");
                }
            }

            if (batchCount > 0) {
                ps.executeBatch();
                conn.commit();
            }

            System.out.println("✅ Finished inserting " + rowCount + " rows from: " + csvPath);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
