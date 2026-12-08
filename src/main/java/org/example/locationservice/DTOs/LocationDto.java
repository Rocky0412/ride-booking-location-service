package org.example.locationservice.DTOs;


import lombok.*;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LocationDto {

    private String id;

    private Double latitude;

    private Double longitude;


}