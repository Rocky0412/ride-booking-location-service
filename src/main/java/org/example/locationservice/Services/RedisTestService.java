package org.example.locationservice.Services;


import org.example.locationservice.DTOs.LocationDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.geo.*;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.connection.RedisGeoCommands;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.awt.*;
import java.awt.geom.Point2D;
import java.util.List;

@Service
public class RedisTestService {

    /*
     * StringRedisTemplate is a Spring class used to communicate
     * with Redis.
     *
     * It provides methods to perform Redis operations such as:
     * - Store data
     * - Retrieve data
     * - Delete data
     * - Work with Redis Lists, Sets, Hashes, GEO, etc.
     *
     * We use StringRedisTemplate because our test uses String keys
     * and String values.
     */
    private StringRedisTemplate stringRedisTemplate;

    /*
     * Constructor Injection:
     *
     * Spring automatically provides the StringRedisTemplate Bean
     * when it creates RedisTestService.
     *
     * This avoids manually creating Redis connection objects.
     */

    private static final String GEO_KEY = "drivers:locations";
    public RedisTestService(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    /*
     * This method verifies that our Spring Boot application
     * can communicate with Redis.
     */
    public String testConnection() {

        /*
         * opsForValue() gives access to Redis String operations.
         *
         * set(key, value) stores a key-value pair in Redis.
         *
         * Redis command equivalent:
         * SET "Location Service" "Redis connected"
         */
        stringRedisTemplate.opsForValue()
                .set("Location Service", "Redis connected");

        /*
         * get(key) retrieves the value associated with the key.
         *
         * Redis command equivalent:
         * GET "Location Service"
         *
         * The retrieved value is returned to the caller.
         */
        return stringRedisTemplate.opsForValue()
                .get("Location Service");
    }

    public void addDriverLocation(LocationDto locationDto) {
        // Create a point
        stringRedisTemplate.opsForGeo().add(
                GEO_KEY,
                new Point(
                        locationDto.getLongitude(),
                        locationDto.getLatitude()
                ),
                locationDto.getId()
        );
    }

    public List<String> getDriverLocations(LocationDto locationDto,double radius) {

        Circle circle=new Circle(new Point(locationDto.getLongitude(),
                locationDto.getLatitude()),
                new Distance(radius, Metrics.KILOMETERS));

        GeoResults<RedisGeoCommands.GeoLocation<String>> results =
                stringRedisTemplate.opsForGeo().radius(GEO_KEY, circle);

        if(results==null) {
            return null;
        }


        return results
                .getContent()
                .stream()
                .map(result-> result.getContent().getName())
                .toList();

    }

   public  void removeDriverLocation(String driverId) {
        stringRedisTemplate.opsForGeo().remove(GEO_KEY,driverId);
    }
}
