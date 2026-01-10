package com.turf.service;

import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.model.Event;
import com.turf.DTO.EventDTO;
import com.turf.DTO.EventRequestDTO;
import com.turf.DTO.EventResponseDTO;
import com.turf.repositories.CalendarRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CalendarService {
    private final CalendarRepository calendarRepository;
    private static final ZoneId IST_ZONE = ZoneId.of("Asia/Kolkata");

    @Autowired
    CalendarService(CalendarRepository calendarRepository) {
        this.calendarRepository = calendarRepository;
    }


    public List<EventDTO> getBookedSlotsByDate(LocalDate date) {
        List<Event> events = calendarRepository.getEventsByDate(date);

        return events.stream()
                .map(this::convertToEventDTO)
                .collect(Collectors.toList());
    }



    private EventDTO convertToEventDTO(Event event) {
        DateTime startDateTime = event.getStart().getDateTime();
        DateTime endDateTime = event.getEnd().getDateTime();

        if (startDateTime == null) {
            startDateTime = event.getStart().getDate();
        }
        if (endDateTime == null) {
            endDateTime = event.getEnd().getDate();
        }

        // Convert to IST and format
        String startTime = formatToIstTime(startDateTime);
        String endTime = formatToIstTime(endDateTime);

        return new EventDTO(event.getSummary(), startTime, endTime);
    }

    private String formatToIstTime(DateTime dateTime) {
        long millis = dateTime.getValue();
        ZonedDateTime zdt = Instant.ofEpochMilli(millis).atZone(IST_ZONE);
        return zdt.format(DateTimeFormatter.ofPattern("HH:mm:ss"));
    }

    public synchronized EventResponseDTO createEvent(EventRequestDTO eventRequestDTO) {
        String name = eventRequestDTO.getName();
        String phoneNumber = eventRequestDTO.getPhoneNumber();

        // Ensure inputs are treated as IST
        String startDateTime = normalizeToIst(eventRequestDTO.getStartDateTime());
        String endDateTime = normalizeToIst(eventRequestDTO.getEndDateTime());

        EventResponseDTO response = new EventResponseDTO();
        if(!calendarRepository.isSlotFree(startDateTime, endDateTime)) {
            response.setSuccess(Boolean.FALSE);
            response.setMessage("The selected time slot is already booked. Please choose a different slot.");
            return response;
        }

        String eventId = calendarRepository.createEvent(name, phoneNumber, startDateTime, endDateTime);
        response.setEventId(eventId);
        response.setMessage("Event created");
        response.setSuccess(Boolean.TRUE);

        return response;
    }

    private String normalizeToIst(String dateTimeStr) {
        // Assume input is like "2026-03-05T00:00:00" (Local) or has offset.
        // If it parses as LocalDateTime, attach IST.
        try {
            LocalDateTime ldt = LocalDateTime.parse(dateTimeStr);
            ZonedDateTime zdt = ldt.atZone(IST_ZONE);
            return zdt.format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
        } catch (Exception e) {
            // If it fails, maybe it already has offset or is different format.
            // Try parsing as ZonedDateTime
            try {
                ZonedDateTime zdt = ZonedDateTime.parse(dateTimeStr);
                return zdt.withZoneSameInstant(IST_ZONE).format(DateTimeFormatter.ISO_OFFSET_DATE_TIME);
            } catch (Exception e2) {
                // Fallback: return usage as is, let repository handle or fail
                return dateTimeStr;
            }
        }
    }

    public void deleteEvent(String eventId) {
        calendarRepository.deleteEvent(eventId);
    }
}
