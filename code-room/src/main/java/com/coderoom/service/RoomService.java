package com.coderoom.service;

import java.security.SecureRandom;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.coderoom.dto.RoomDtos.CreateRoomRequest;
import com.coderoom.dto.RoomDtos.JoinRoomRequest;
import com.coderoom.dto.RoomDtos.RoomResponse;
import com.coderoom.model.Room;
import com.coderoom.repository.RoomRepository;

@Service
public class RoomService {

    private static final String PASSCODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"; // no 0/O/1/I
    private static final int PASSCODE_LENGTH = 6;
    private static final SecureRandom RNG = new SecureRandom();

    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Transactional
    public RoomResponse createRoom(CreateRoomRequest req) {
        String language = (req.language() == null || req.language().isBlank()) ? "javascript" : req.language();
        Room room = Room.builder()
                .id(UUID.randomUUID().toString())
                .passcode(generateUniquePasscode())
                .name(req.name().trim())
                .language(language)
                .content("")
                .build();
        roomRepository.save(room);
        return toResponse(room);
    }

    @Transactional(readOnly = true)
    public RoomResponse joinRoom(JoinRoomRequest req) {
        Room room = roomRepository.findByPasscode(req.passcode().trim().toUpperCase())
                .orElseThrow(() -> new IllegalArgumentException("Invalid passcode"));
        return toResponse(room);
    }

    @Transactional(readOnly = true)
    public RoomResponse getRoom(String roomId) {
        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found"));
        return toResponse(room);
    }

    /**
     * Persist current content. Called periodically from the WebSocket layer rather
     * than on every keystroke to avoid hammering the DB.
     */
    @Transactional
    public void saveContent(String roomId, String content) {
        roomRepository.findById(roomId).ifPresent(room -> {
            room.setContent(content);
            roomRepository.save(room);
        });
    }

    @Transactional
    public void updateLanguage(String roomId, String language) {
        roomRepository.findById(roomId).ifPresent(room -> {
            room.setLanguage(language);
            roomRepository.save(room);
        });
    }

    private String generateUniquePasscode() {
        for (int attempt = 0; attempt < 10; attempt++) {
            String candidate = randomPasscode();
            if (!roomRepository.existsByPasscode(candidate)) return candidate;
        }
        throw new IllegalStateException("Failed to generate a unique passcode");
    }

    private String randomPasscode() {
        StringBuilder sb = new StringBuilder(PASSCODE_LENGTH);
        for (int i = 0; i < PASSCODE_LENGTH; i++) {
            sb.append(PASSCODE_ALPHABET.charAt(RNG.nextInt(PASSCODE_ALPHABET.length())));
        }
        return sb.toString();
    }

    private RoomResponse toResponse(Room r) {
        return new RoomResponse(r.getId(), r.getPasscode(), r.getName(), r.getLanguage(), r.getContent());
    }
}
