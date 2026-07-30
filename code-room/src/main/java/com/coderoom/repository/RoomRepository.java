package com.coderoom.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.coderoom.model.Room;

@Repository
public interface RoomRepository extends JpaRepository<Room, String> {
    Optional<Room> findByPasscode(String passcode);
    boolean existsByPasscode(String passcode);
}
