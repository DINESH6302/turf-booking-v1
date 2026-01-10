package com.turf.controller;

import com.turf.DTO.EventDTO;
import com.turf.DTO.EventRequestDTO;
import com.turf.DTO.EventResponseDTO;
import com.turf.DTO.SlotsRequestDTO;
import com.turf.DTO.SlotsResponseDTO;
import com.turf.service.CalendarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@CrossOrigin(origins = {"https://www.turfcorner.in", "http://localhost:3000"})
@RequestMapping("/v1/turf")
public class BookingController {
    CalendarService calenderService;

    @Autowired
    public BookingController(CalendarService calenderService) {
        this.calenderService = calenderService;
    }

    @GetMapping("/slots")
    public ResponseEntity<SlotsResponseDTO> getSlots(@ModelAttribute SlotsRequestDTO slotsRequestDTO) {
        String dateString = slotsRequestDTO.getDate();
        LocalDate date = LocalDate.parse(dateString);
        List<EventDTO> bookedSlots = calenderService.getBookedSlotsByDate(date);

        SlotsResponseDTO response = new SlotsResponseDTO();
        response.setBookedSlots(bookedSlots);
        response.setSuccess(true);
        response.setMessage("Success");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/events")
    public ResponseEntity<EventResponseDTO> createEvent(@RequestBody EventRequestDTO eventRequestDTO) {
       EventResponseDTO response = calenderService.createEvent(eventRequestDTO);

       if(!response.getSuccess()) {
           return ResponseEntity.status(409).body(response);
       }
       return ResponseEntity.ok(response);
    }

    @DeleteMapping("/events")
    public ResponseEntity<Void> deleteEvent(@RequestParam String eventId) {
        calenderService.deleteEvent(eventId);
        return ResponseEntity.noContent().build();
    }
}
