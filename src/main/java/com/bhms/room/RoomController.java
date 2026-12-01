package com.bhms.room;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService roomService;

    public RoomController(RoomService roomService) {
        this.roomService = roomService;
    }

    @GetMapping
    public List<RoomResponse> findAllRooms() {
        return roomService.findAllRooms();
    }

    @GetMapping("/{roomId}")
    public RoomResponse findRoom(@PathVariable Long roomId) {
        return roomService.findRoom(roomId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomResponse createRoom(@Valid @RequestBody SaveRoomRequest request) {
        return roomService.createRoom(request);
    }

    @PutMapping("/{roomId}")
    public RoomResponse updateRoom(
            @PathVariable Long roomId,
            @Valid @RequestBody SaveRoomRequest request
    ) {
        return roomService.updateRoom(roomId, request);
    }

    @PatchMapping("/{roomId}/active-status")
    public RoomResponse changeRoomActiveStatus(
            @PathVariable Long roomId,
            @RequestBody ChangeRoomActiveStatusRequest request
    ) {
        return roomService.changeRoomActiveStatus(roomId, request.active());
    }

    @PostMapping("/{roomId}/beds")
    @ResponseStatus(HttpStatus.CREATED)
    public BedResponse addBed(
            @PathVariable Long roomId,
            @Valid @RequestBody CreateBedRequest request
    ) {
        return roomService.addBed(roomId, request);
    }

    @PatchMapping("/beds/{bedId}/status")
    public BedResponse changeBedStatus(
            @PathVariable Long bedId,
            @Valid @RequestBody ChangeBedStatusRequest request
    ) {
        return roomService.changeBedStatus(bedId, request.status());
    }
}
