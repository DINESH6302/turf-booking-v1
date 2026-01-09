package com.turf.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SlotsResponseDTO {
    private Boolean success;
    private String message;
    private List<EventDTO> bookedSlots;
}
