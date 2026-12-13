package com.tarvex.tarvex;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceRepository repository;
    private final ActivityLogService activityLogService;

    public AttendanceController(
            AttendanceRepository repository,
            ActivityLogService activityLogService) {
        this.repository = repository;
        this.activityLogService = activityLogService;
    }

    // Get today's attendance
    @GetMapping
    public List<Attendance> getAttendance() {
        return repository.findByAttendanceDateOrderByIdDesc(
                LocalDate.now());
    }
@GetMapping("/monthly")
public List<Attendance> getMonthlyAttendance(
        @RequestParam int month,
        @RequestParam int year) {

    LocalDate startDate = LocalDate.of(year, month, 1);
    LocalDate endDate = startDate.withDayOfMonth(
        startDate.lengthOfMonth()
    );

    return repository.findByAttendanceDateBetweenOrderByWorkerNameAscAttendanceDateAsc(
        startDate, endDate
    );
}
    // Mark worker present
    @PostMapping("/check-in")
    public Attendance checkIn(@RequestParam String workerName) {

        if (repository.existsByWorkerNameAndAttendanceDate(
                workerName, LocalDate.now())) {
            throw new RuntimeException(
                    "Attendance already marked for today");
        }

        Attendance attendance = new Attendance();
        attendance.setWorkerName(workerName);
        attendance.setAttendanceDate(LocalDate.now());
        attendance.setCheckIn(LocalTime.now());
        attendance.setStatus("PRESENT");

        return repository.save(attendance);
    }

    // Mark worker absent
    @PostMapping("/absent")
    public Attendance markAbsent(@RequestParam String workerName) {

        if (repository.existsByWorkerNameAndAttendanceDate(
                workerName, LocalDate.now())) {
            throw new RuntimeException(
                    "Attendance already marked for today");
        }

        Attendance attendance = new Attendance();
        attendance.setWorkerName(workerName);
        attendance.setAttendanceDate(LocalDate.now());
        attendance.setStatus("ABSENT");

        return repository.save(attendance);
    }

    // Worker check-out
    @PostMapping("/check-out")
    public Attendance checkOut(@RequestParam Long id) {

        Attendance attendance = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Attendance not found"));

        if (!"PRESENT".equals(attendance.getStatus())
                || attendance.getCheckOut() != null) {
            throw new RuntimeException(
                    "Invalid or already completed check-out");
        }

        attendance.setCheckOut(LocalTime.now());

        return repository.save(attendance);
    }
}