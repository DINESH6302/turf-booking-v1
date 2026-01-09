package com.turf.service;

import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.model.Event;
import com.turf.DTO.EventDTO;
import com.turf.DTO.EventRequestDTO;
import com.turf.DTO.EventResponseDTO;
import com.turf.repositories.CalenderRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CalendarService {
    CalenderRepository calenderRepository;

    CalendarService(CalenderRepository calenderRepository) {
        this.calenderRepository = calenderRepository;
    }


    public List<EventDTO> getBookedSlotsByDate(LocalDate date) {
        List<Event> events = calenderRepository.getEventsByDate(date);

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

        // Extract time in HH:mm:ss format
        String startTime = startDateTime.toStringRfc3339().substring(11, 19);
        String endTime = endDateTime.toStringRfc3339().substring(11, 19);

        return new EventDTO(event.getSummary(), startTime, endTime);
    }

    public synchronized EventResponseDTO createEvent(EventRequestDTO eventRequestDTO) {
        String name = eventRequestDTO.getName();
        String phoneNumber = eventRequestDTO.getPhoneNumber();
        String startDateTime = eventRequestDTO.getStartDateTime();
        String endDateTime = eventRequestDTO.getEndDateTime();

        EventResponseDTO response = new EventResponseDTO();
        if(!calenderRepository.isSlotFree(startDateTime, endDateTime)) {
            response.setSuccess(Boolean.FALSE);
            response.setMessage("The selected time slot is already booked. Please choose a different slot.");
            return response;
        }

        String eventId = calenderRepository.createEvent(name, phoneNumber, startDateTime, endDateTime);
        response.setEventId(eventId);
        response.setMessage("Event created");
        response.setSuccess(Boolean.TRUE);

        return response;
    }

    public void deleteEvent(String eventId) {
        calenderRepository.deleteEvent(eventId);
    }
}
