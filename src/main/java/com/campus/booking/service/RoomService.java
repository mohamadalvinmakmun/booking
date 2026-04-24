package com.campus.booking.service;

import com.campus.booking.entity.Room;
import com.campus.booking.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;

    @Cacheable(value = "rooms")
    public List<Room> getAllRooms() {
        System.out.println("LOG: Cache Miss! Mengambil SEMUA data dari MySQL...");
        return roomRepository.findAll();
    }

    @Cacheable(value = "room", key = "#id")
    public Room getRoomById(Long id) {
        System.out.println("LOG: Cache Miss! Mengambil ruangan dengan ID" + id + " dari MySQL...");
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ruangan tidak ditemukan!"));
    }

    @CacheEvict(value = "rooms", allEntries = true)
    public Room addRoom(Room room) {
        return roomRepository.save(room);
    }

    @CacheEvict(value = "rooms", allEntries = true)
    public Room bookRoom(Long id) {
        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Ruangan tidak ditemukan!"));

        if ("AVAILABLE".equals(room.getStatus())) {
            room.setStatus("BOOKED");
            return roomRepository.save(room);
        }
        throw new RuntimeException("Ruangan sedang tidak tersedia!");
    }

    @CacheEvict(value = "rooms", allEntries = true)
    public void deleteRoom(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new RuntimeException("Ruangan tidak ditemukan!");
        }
        roomRepository.deleteById(id);
    }
}