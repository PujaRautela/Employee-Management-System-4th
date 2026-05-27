package model;

public class Attendance {

    int attendanceId;
    int empId;
    String attendanceDate;
    String status;

    public Attendance() {

    }

    public Attendance(
            int attendanceId,
            int empId,
            String attendanceDate,
            String status
    ) {

        this.attendanceId = attendanceId;
        this.empId = empId;
        this.attendanceDate = attendanceDate;
        this.status = status;
    }
}