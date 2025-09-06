

import java.sql.*;
import java.util.ArrayList;

public class DatabaseHandler {
    private Connection conn;

    public DatabaseHandler(String dbFile) {
        try {
            // Register the SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection("jdbc:sqlite:" + dbFile);
        } catch (ClassNotFoundException | SQLException e) {
            e.printStackTrace();
        }
    }

    public void createTable() {
        String sql = "CREATE TABLE IF NOT EXISTS jobs (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "company TEXT NOT NULL," +
                "role TEXT NOT NULL," +
                "status TEXT NOT NULL," +
                "applied_date TEXT," +
                "interview_date TEXT," +
                "notes TEXT)";
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        // Add new columns to existing table if they don't exist
        addColumnIfNotExists("applied_date", "TEXT");
        addColumnIfNotExists("interview_date", "TEXT");
        addColumnIfNotExists("notes", "TEXT");
    }
    
    private void addColumnIfNotExists(String columnName, String columnType) {
        try {
            String sql = "ALTER TABLE jobs ADD COLUMN " + columnName + " " + columnType;
            Statement stmt = conn.createStatement();
            stmt.execute(sql);
        } catch (SQLException e) {
            // Column already exists, ignore error
        }
    }

    public void addJob(JobApplication job) {
        String sql = "INSERT INTO jobs(company, role, status, applied_date, interview_date, notes) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, job.getCompany());
            pstmt.setString(2, job.getRole());
            pstmt.setString(3, job.getStatus());
            pstmt.setString(4, job.getAppliedDate());
            pstmt.setString(5, job.getInterviewDate());
            pstmt.setString(6, job.getNotes());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void updateJob(JobApplication job) {
        String sql = "UPDATE jobs SET company=?, role=?, status=?, applied_date=?, interview_date=?, notes=? WHERE id=?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, job.getCompany());
            pstmt.setString(2, job.getRole());
            pstmt.setString(3, job.getStatus());
            pstmt.setString(4, job.getAppliedDate());
            pstmt.setString(5, job.getInterviewDate());
            pstmt.setString(6, job.getNotes());
            pstmt.setInt(7, job.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public void deleteJob(int id) {
        String sql = "DELETE FROM jobs WHERE id=?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    public JobApplication getJobById(int id) {
        String sql = "SELECT * FROM jobs WHERE id=?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new JobApplication(
                    rs.getInt("id"),
                    rs.getString("company"),
                    rs.getString("role"),
                    rs.getString("status"),
                    rs.getString("applied_date"),
                    rs.getString("interview_date"),
                    rs.getString("notes")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public ArrayList<JobApplication> searchJobs(String searchTerm) {
        ArrayList<JobApplication> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs WHERE company LIKE ? OR role LIKE ? OR status LIKE ? OR notes LIKE ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            String searchPattern = "%" + searchTerm + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);
            pstmt.setString(4, searchPattern);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                jobs.add(new JobApplication(
                    rs.getInt("id"),
                    rs.getString("company"),
                    rs.getString("role"),
                    rs.getString("status"),
                    rs.getString("applied_date"),
                    rs.getString("interview_date"),
                    rs.getString("notes")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return jobs;
    }
    
    public ArrayList<JobApplication> filterJobsByStatus(String status) {
        ArrayList<JobApplication> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs WHERE status = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                jobs.add(new JobApplication(
                    rs.getInt("id"),
                    rs.getString("company"),
                    rs.getString("role"),
                    rs.getString("status"),
                    rs.getString("applied_date"),
                    rs.getString("interview_date"),
                    rs.getString("notes")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return jobs;
    }

    public ArrayList<JobApplication> getAllJobs() {
        ArrayList<JobApplication> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs ORDER BY applied_date DESC, company ASC";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                jobs.add(new JobApplication(
                        rs.getInt("id"),
                        rs.getString("company"),
                        rs.getString("role"),
                        rs.getString("status"),
                        rs.getString("applied_date"),
                        rs.getString("interview_date"),
                        rs.getString("notes")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return jobs;
    }
}
