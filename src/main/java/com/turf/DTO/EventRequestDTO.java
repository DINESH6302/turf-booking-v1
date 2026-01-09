package com.turf.DTO;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EventRequestDTO {
    private String name;
    private String phoneNumber;
    private String startDateTime;
    private String endDateTime;
}
