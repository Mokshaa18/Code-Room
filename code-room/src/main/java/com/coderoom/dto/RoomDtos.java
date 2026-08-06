package com.coderoom.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RoomDtos {

    public record CreateRoomRequest(
            @NotBlank @Size(max = 100) String name,
            @Size(max = 32) String language
    ) {}

    public record JoinRoomRequest(
            @NotBlank @Size(min = 4, max = 12) String passcode
    ) {}

    public record RoomResponse(
            String id,
            String passcode,
            String name,
            String language,
            String content
    ) {}
}