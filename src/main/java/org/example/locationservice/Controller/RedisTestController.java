package org.example.locationservice.Controller;


import org.example.locationservice.DTOs.LocationDto;
import org.example.locationservice.Services.RedisTestService;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/v1/location")
public class RedisTestController {

    private final RedisTestService redisTestService;
    public RedisTestController(RedisTestService redisTestService) {
        this.redisTestService = redisTestService;
    }

    @GetMapping("/test")
    public String test() {
        return redisTestService.testConnection();
    }

    @PostMapping("/addDriver")
    public ResponseEntity<?> addDriver(@RequestBody LocationDto locationDto) {
        redisTestService.removeDriverLocation(locationDto.getId());
        redisTestService.addDriverLocation(locationDto);
        return ResponseEntity.ok("Driver add : " + locationDto.getId());
    }

    @PostMapping("/nearBy")
    public ResponseEntity<List<String>> nearBy(@RequestBody LocationDto locationDto) {
        List<String> list = new ArrayList<>();
        list=redisTestService.getDriverLocations(locationDto,5);
        return ResponseEntity.ok(list);
    }
    @GetMapping("/removeDriver/{driverId}")
    public ResponseEntity<?> removeDriver(@PathVariable String driverId) {
        redisTestService.removeDriverLocation(driverId);
        return ResponseEntity.ok("Driver remove : " + driverId);
    }
}
