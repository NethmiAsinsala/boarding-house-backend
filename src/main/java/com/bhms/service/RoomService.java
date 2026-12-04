package com.bhms.service;

import com.bhms.dto.BedResponse;
import com.bhms.dto.CreateBedRequest;
import com.bhms.dto.RoomResponse;
import com.bhms.dto.SaveRoomRequest;
import com.bhms.entity.Bed;
import com.bhms.entity.Room;
import com.bhms.enums.BedStatus;
import com.bhms.exception.BusinessRuleException;
import com.bhms.exception.DuplicateResourceException;
import com.bhms.exception.ResourceNotFoundException;
import com.bhms.repository.BedRepository;
import com.bhms.repository.RoomRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class RoomService {

    private static final List<BedStatus> IN_USE_STATUSES = List.of(
            BedStatus.RESERVED,
            BedStatus.OCCUPIED
    );

    private final RoomRepository roomRepository;
    private final BedRepository bedRepository;

    public RoomService(RoomRepository roomRepository, BedRepository bedRepository) {
        this.roomRepository = roomRepository;
        this.bedRepository = bedRepository;
    }

    public List<RoomResponse> findAllRooms() {
        return roomRepository.findAllByOrderByRoomNumberAsc().stream()
                .map(this::toResponse)
                .toList();
    }

    public RoomResponse findRoom(Long roomId) {
        return toResponse(findRoomEntity(roomId));
    }

    @Transactional
    public RoomResponse createRoom(SaveRoomRequest request) {
        String roomNumber = normalize(request.roomNumber());

        if (roomRepository.existsByRoomNumberIgnoreCase(roomNumber)) {
            throw new DuplicateResourceException("Room number already exists: " + roomNumber);
        }

        Room room = new Room(
                roomNumber,
                request.floor(),
                request.genderDesignation(),
                request.roomType(),
                request.monthlyRent()
        );

        return toResponse(roomRepository.save(room));
    }

    @Transactional
    public RoomResponse updateRoom(Long roomId, SaveRoomRequest request) {
        Room room = findRoomEntity(roomId);
        String roomNumber = normalize(request.roomNumber());

        if (roomRepository.existsByRoomNumberIgnoreCaseAndIdNot(roomNumber, roomId)) {
            throw new DuplicateResourceException("Room number already exists: " + roomNumber);
        }

        boolean genderIsChanging = room.getGenderDesignation() != request.genderDesignation();
        if (genderIsChanging && hasBedsInUse(roomId)) {
            throw new BusinessRuleException(
                    "The room gender cannot change while a bed is reserved or occupied."
            );
        }

        room.updateDetails(
                roomNumber,
                request.floor(),
                request.genderDesignation(),
                request.roomType(),
                request.monthlyRent()
        );

        return toResponse(room);
    }

    @Transactional
    public RoomResponse changeRoomActiveStatus(Long roomId, boolean active) {
        Room room = findRoomEntity(roomId);

        if (!active && hasBedsInUse(roomId)) {
            throw new BusinessRuleException(
                    "A room with a reserved or occupied bed cannot be deactivated."
            );
        }

        room.changeActiveStatus(active);
        return toResponse(room);
    }

    @Transactional
    public BedResponse addBed(Long roomId, CreateBedRequest request) {
        Room room = findRoomEntity(roomId);
        String bedNumber = normalize(request.bedNumber());

        if (!room.isActive()) {
            throw new BusinessRuleException("A bed cannot be added to an inactive room.");
        }

        if (bedRepository.existsByRoomIdAndBedNumberIgnoreCase(roomId, bedNumber)) {
            throw new DuplicateResourceException(
                    "Bed number already exists in room " + room.getRoomNumber() + ": " + bedNumber
            );
        }

        return BedResponse.from(bedRepository.save(new Bed(room, bedNumber)));
    }

    @Transactional
    public BedResponse changeBedStatus(Long bedId, BedStatus status) {
        Bed bed = bedRepository.findById(bedId)
                .orElseThrow(() -> new ResourceNotFoundException("Bed not found with ID: " + bedId));

        if (!bed.getRoom().isActive() && status == BedStatus.AVAILABLE) {
            throw new BusinessRuleException("A bed in an inactive room cannot be made available.");
        }

        bed.changeStatus(status);
        return BedResponse.from(bed);
    }

    private Room findRoomEntity(Long roomId) {
        return roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with ID: " + roomId));
    }

    private RoomResponse toResponse(Room room) {
        List<Bed> beds = bedRepository.findByRoomIdOrderByBedNumberAsc(room.getId());
        return RoomResponse.from(room, beds);
    }

    private boolean hasBedsInUse(Long roomId) {
        return bedRepository.existsByRoomIdAndStatusIn(roomId, IN_USE_STATUSES);
    }

    private String normalize(String value) {
        return value.trim().toUpperCase();
    }
}
