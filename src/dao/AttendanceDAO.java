package dao;

import database.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class AttendanceDAO {

    private final Connection con;

    public AttendanceDAO() {

        con = DBConnection.getConnection();
    }

    public static class AttendanceSummary {

        public final int empId;
        public final String employeeName;
        public final String status;
        public final String checkIn;
        public final String checkOut;

        public AttendanceSummary(int empId, String employeeName, String status, String checkIn, String checkOut) {

            this.empId = empId;
            this.employeeName = employeeName;
            this.status = status;
            this.checkIn = checkIn;
            this.checkOut = checkOut;
        }
    }

    public void markAttendance(int empId) {

        String selectQuery = "SELECT attendance_id, check_in FROM attendance WHERE emp_id=? AND attendance_date=CURDATE()";
        String insertQuery = "INSERT INTO attendance(emp_id, attendance_date, check_in, check_out, total_hours, status) VALUES (?, CURDATE(), CURTIME(), NULL, 0, 'Present')";
        String updateQuery = "UPDATE attendance SET check_out=CURTIME(), total_hours=ROUND(TIME_TO_SEC(TIMEDIFF(CURTIME(), check_in))/3600, 2), status='Present' WHERE attendance_id=?";

        try (PreparedStatement select = con.prepareStatement(selectQuery)) {

            select.setInt(1, empId);

            try (ResultSet rs = select.executeQuery()) {
                if (rs.next()) {
                    int attendanceId = rs.getInt("attendance_id");
                    try (PreparedStatement update = con.prepareStatement(updateQuery)) {
                        update.setInt(1, attendanceId);
                        update.executeUpdate();
                    }
                    return;
                }
            }

            try (PreparedStatement insert = con.prepareStatement(insertQuery)) {
                insert.setInt(1, empId);
                insert.executeUpdate();
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to mark attendance.", e);
        }
    }

    public List<AttendanceSummary> getAttendanceSummaryForToday() {

        String query = "SELECT e.emp_id, e.name, "
                + "CASE "
                + " WHEN EXISTS (SELECT 1 FROM leaves l WHERE l.emp_id = e.emp_id AND CURDATE() BETWEEN l.from_date AND l.to_date AND l.status = 'Approved') THEN 'Leave' "
                + " WHEN a.status IS NOT NULL THEN a.status "
                + " ELSE 'Absent' END AS status, "
                + " a.check_in, a.check_out "
                + " FROM employees e "
                + " LEFT JOIN attendance a ON a.emp_id = e.emp_id AND a.attendance_date = CURDATE() "
                + " ORDER BY e.emp_id";

        List<AttendanceSummary> summaries = new ArrayList<>();

        try (PreparedStatement pst = con.prepareStatement(query);
                ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                summaries.add(new AttendanceSummary(
                        rs.getInt("emp_id"),
                        rs.getString("name"),
                        rs.getString("status"),
                        rs.getString("check_in"),
                        rs.getString("check_out")));
            }

        } catch (SQLException e) {
            throw new IllegalStateException("Unable to load attendance status.", e);
        }

        return summaries;
    }
}