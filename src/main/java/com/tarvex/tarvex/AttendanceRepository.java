package com.tarvex.tarvex;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface AttendanceRepository
        extends JpaRepository<Attendance, Long> {

    List<Attendance> findByAttendanceDateOrderByIdDesc(
            LocalDate attendanceDate);

    boolean existsByWorkerNameAndAttendanceDate(
            String workerName, LocalDate attendanceDate);
            List<Attendance> findByAttendanceDateBetweenOrderByWorkerNameAscAttendanceDateAsc(
    LocalDate startDate, LocalDate endDate
);
}