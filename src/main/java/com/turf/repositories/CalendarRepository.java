package com.turf.repositories;

import com.google.api.client.googleapis.json.GoogleJsonResponseException;
import com.google.api.client.util.DateTime;
import com.google.api.services.calendar.Calendar;
import com.google.api.services.calendar.model.Event;
import com.google.api.services.calendar.model.EventDateTime;
import com.google.api.services.calendar.model.Events;
import com.turf.config.CalendarConfig;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

@Repository
public class CalendarRepository {
    private Calendar service;

    public CalendarRepository() {
        if (service == null) {
            service = CalendarConfig.getCalendarService();
        }
    }

    public List<Event> getEventsByDate(LocalDate date) {
        try {
            // Use Asia/Kolkata to match the timezone used for creating events
            ZoneId zoneId = ZoneId.of("Asia/Kolkata");

            // 1. Set Start Time: The given date at 00:00:00
            LocalDateTime startOfDay = date.atStartOfDay();
            DateTime minTime = new DateTime(Date.from(startOfDay.atZone(zoneId).toInstant()));

            // 2. Set End Time: The given date at 23:59:59
            LocalDateTime endOfDay = date.atTime(LocalTime.MAX);
            DateTime maxTime = new DateTime(Date.from(endOfDay.atZone(zoneId).toInstant()));

            System.out.println("Fetching events for: " + date);

            // 3. Execute Query
            Events events = service.events().list("primary")
                    .setTimeMin(minTime)
                    .setTimeMax(maxTime)
                    .setOrderBy("startTime")
                    .setSingleEvents(true)
                    .execute();

           return events.getItems();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public boolean isSlotFree(String startTime, String endTime) {
        try {
            DateTime startDateTime = new DateTime(startTime);
            DateTime endDateTime = new DateTime(endTime);

            Events events = service.events().list("primary")
                    .setTimeMin(startDateTime)
                    .setTimeMax(endDateTime)
                    .setOrderBy("startTime")
                    .setSingleEvents(true)
                    .execute();

            List<Event> items = events.getItems();
            return items.isEmpty();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String createEvent(String name, String phoneNumber, String startTime, String endTime) {
        try {
            Event event = new Event()
                    .setSummary(name)
                    .setDescription(name + " - " + phoneNumber);

            DateTime startDateTime = new DateTime(startTime);
            DateTime endDateTime = new DateTime(endTime);

            EventDateTime start = new EventDateTime()
                    .setDateTime(startDateTime)
                    .setTimeZone("Asia/Kolkata");

            EventDateTime end = new EventDateTime()
                    .setDateTime(endDateTime)
                    .setTimeZone("Asia/Kolkata");

            event.setStart(start);
            event.setEnd(end);

            // Execute the insert
            Event createdEvent = null;
            createdEvent = service.events().insert("primary", event).execute();
            System.out.printf("Event created: %s\n", createdEvent.getSummary());
            return createdEvent.getId();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void deleteEvent(String eventId) {
        try {
            // Execute the delete operation
            service.events().delete("primary", eventId).execute();
            System.out.println("Event deleted successfully! ID: " + eventId);

        } catch (GoogleJsonResponseException e) {
            // Handle specific API errors
            if (e.getStatusCode() == 404 || e.getStatusCode() == 410) {
                System.out.println("Error: Event not found (it might have already been deleted).");
            } else {
                System.err.println("API Error: " + e.getDetails().getMessage());
            }
        } catch (IOException e) {
            // Handle network errors
            e.printStackTrace();
        }
    }
}

