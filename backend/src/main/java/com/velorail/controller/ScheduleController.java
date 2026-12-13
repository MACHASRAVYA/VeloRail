
package com.velorail.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.velorail.model.Schedule;
import com.velorail.service.ScheduleService;

@RestController
@RequestMapping("/api/schedules")
@CrossOrigin(origins = "*")
public class ScheduleController {

    private final ScheduleService scheduleService;

    public ScheduleController(ScheduleService scheduleService) {
        this.scheduleService = scheduleService;
    }

    // Convert Schedule entity into frontend-friendly JSON
    private Map<String, Object> convertToResponse(Schedule schedule) {

        return Map.of(
            "scheduleId", schedule.getScheduleId(),
            "trainId", schedule.getTrain().getTrainId(),
            "trainNumber", schedule.getTrain().getTrainNumber(),
            "trainName", schedule.getTrain().getTrainName(),
            "journeyDate", schedule.getJourneyDate(),
            "source", schedule.getSource(),
            "destination", schedule.getDestination(),
            "departure", schedule.getDeparture(),
            "arrival", schedule.getArrival()
        );
    }

    // Add schedule
    @PostMapping
    public ResponseEntity<Map<String, Object>> createSchedule(
            @RequestBody Map<String, String> request) {

        Schedule schedule = scheduleService.createSchedule(
            Long.parseLong(request.get("trainId")),
            LocalDate.parse(request.get("journeyDate")),
            request.get("source"),
            request.get("destination"),
            request.get("departure"),
            request.get("arrival")
        );

        return ResponseEntity.ok(convertToResponse(schedule));
    }

    // Get all schedules
    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> getAllSchedules() {

        List<Map<String, Object>> schedules =
            scheduleService.getAllSchedules()
                .stream()
                .map(this::convertToResponse)
                .toList();

        return ResponseEntity.ok(schedules);
    }

    // Get schedule by ID
    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getScheduleById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
            convertToResponse(scheduleService.getScheduleById(id))
        );
    }

    // Get schedules by journey date
    @GetMapping("/date/{date}")
    public ResponseEntity<List<Map<String, Object>>> getSchedulesByDate(
            @PathVariable String date) {

        List<Map<String, Object>> schedules =
            scheduleService.getSchedulesByDate(LocalDate.parse(date))
                .stream()
                .map(this::convertToResponse)
                .toList();

        return ResponseEntity.ok(schedules);
    }

    // Update schedule
    @PutMapping("/{id}")
    public ResponseEntity<Map<String, Object>> updateSchedule(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {

        Schedule schedule = scheduleService.updateSchedule(
            id,
            Long.parseLong(request.get("trainId")),
            LocalDate.parse(request.get("journeyDate")),
            request.get("source"),
            request.get("destination"),
            request.get("departure"),
            request.get("arrival")
        );

        return ResponseEntity.ok(convertToResponse(schedule));
    }

    // Delete schedule
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> deleteSchedule(
            @PathVariable Long id) {

        scheduleService.deleteSchedule(id);

        return ResponseEntity.ok(
            Map.of("message", "Schedule deleted successfully.")
        );
    }
}

