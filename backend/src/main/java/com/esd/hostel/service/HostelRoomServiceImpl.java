package com.esd.hostel.service;

import com.esd.hostel.dto.*;
import com.esd.hostel.entity.HostelRoom;
import com.esd.hostel.entity.Student;
import com.esd.hostel.exception.*;
import com.esd.hostel.repository.HostelRoomRepository;
import com.esd.hostel.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class HostelRoomServiceImpl implements HostelRoomService {

    private static final int DEFAULT_PAGE_SIZE = 10;
    private static final int MAX_PAGE_SIZE = 100;
    private static final int STUDENT_DROPDOWN_LIMIT = 50;

    private final HostelRoomRepository roomRepository;
    private final StudentRepository studentRepository;

    // ------------------------------------------------------------------ list
    @Override
    @Transactional(readOnly = true)
    public PagedResponse<RoomResponse> listRooms(RoomFilterRequest f) {
        AvailabilityStatus availability = f.availability() == null ? AvailabilityStatus.ALL : f.availability();
        int page = f.page() == null ? 0 : f.page();
        int size = f.size() == null ? DEFAULT_PAGE_SIZE : f.size();

        if (page < 0) throw new InvalidRequestException("Page must be 0 or greater.");
        if (size < 1 || size > MAX_PAGE_SIZE)
            throw new InvalidRequestException("Page size must be between 1 and " + MAX_PAGE_SIZE + ".");
        if (f.floor() != null && f.floor() < 0) throw new InvalidRequestException("Floor cannot be negative.");

        String hostel = blankToNull(f.hostelName());
        String search = blankToNull(f.search());

        Pageable pageable = PageRequest.of(page, size, Sort.by("name", "floor", "roomNumber"));
        Page<HostelRoom> result = roomRepository.search(
                availability.name(),
                f.floor(),
                hostel == null ? "%" : like(hostel),
                search != null,
                search == null ? "%" : like(search),
                pageable);

        return PagedResponse.from(result.map(this::toResponse));
    }

    // -------------------------------------------------------------- allocate
    @Override
    @Transactional
    public RoomResponse allocate(AllocateRoomRequest req) {
        HostelRoom room = loadRoom(req.roomId());
        if (!room.isAvailable()) {
            throw new RoomAlreadyOccupiedException(room.getName(), room.getRoomNumber());
        }
        Student student = loadStudent(req.studentId());
        ensureStudentHasNoRoom(student);

        room.assignTo(student);
        return toResponse(roomRepository.saveAndFlush(room));
    }

    // ---------------------------------------------------------------- modify
    @Override
    @Transactional
    public RoomResponse modify(ModifyAllocationRequest req) {
        boolean replace = req.newStudentId() != null;
        boolean move = req.targetRoomId() != null;
        if (replace == move) {
            throw new InvalidRequestException(
                    "Provide exactly one of newStudentId (replace occupant) or targetRoomId (move student).");
        }

        HostelRoom room = loadRoom(req.roomId());
        if (room.isAvailable()) {
            throw new RoomNotOccupiedException(room.getId());
        }

        if (replace) {
            if (room.getStudent().getId().equals(req.newStudentId())) {
                throw new InvalidRequestException("That student already occupies this room.");
            }
            Student newStudent = loadStudent(req.newStudentId());
            ensureStudentHasNoRoom(newStudent);
            room.assignTo(newStudent);                       // previous occupant becomes unallocated
            return toResponse(roomRepository.saveAndFlush(room));
        }

        // move
        if (req.targetRoomId().equals(req.roomId())) {
            throw new InvalidRequestException("Target room is the same as the current room.");
        }
        HostelRoom target = loadRoom(req.targetRoomId());
        if (!target.isAvailable()) {
            throw new RoomAlreadyOccupiedException(target.getName(), target.getRoomNumber());
        }
        Student student = room.getStudent();
        room.clear();
        roomRepository.saveAndFlush(room);                   // free old room FIRST (unique student_id)
        target.assignTo(student);
        return toResponse(roomRepository.saveAndFlush(target));
    }

    // ------------------------------------------------------------ deallocate
    @Override
    @Transactional
    public RoomResponse deallocate(Long roomId) {
        HostelRoom room = loadRoom(roomId);
        if (room.isAvailable()) {
            throw new RoomNotOccupiedException(roomId);
        }
        room.clear();
        return toResponse(roomRepository.saveAndFlush(room));
    }

    // --------------------------------------------------------------- lookups
    @Override
    @Transactional(readOnly = true)
    public List<StudentOptionResponse> getUnallocatedStudents(String search) {
        String term = blankToNull(search);
        return studentRepository
                .findUnallocated(term != null, term == null ? "%" : like(term), PageRequest.of(0, STUDENT_DROPDOWN_LIMIT))
                .stream()
                .map(s -> new StudentOptionResponse(s.getId(), s.getRollNumber(), s.getFullName()))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RoomResponse getMyRoom(String email) {
        Student student = studentRepository.findByEmailIgnoreCase(email)
                .orElseThrow(() -> new StudentNotFoundException(email));
        HostelRoom room = roomRepository.findWithStudentByStudentId(student.getId())
                .orElseThrow(NoRoomAllocatedException::new);
        return toResponse(room);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getHostelNames() {
        return roomRepository.findHostelNames();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Integer> getFloors() {
        return roomRepository.findFloors();
    }

    // --------------------------------------------------------------- helpers
    private HostelRoom loadRoom(Long id) {
        return roomRepository.findWithStudentById(id).orElseThrow(() -> new RoomNotFoundException(id));
    }

    private Student loadStudent(Long id) {
        return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private void ensureStudentHasNoRoom(Student student) {
        roomRepository.findWithStudentByStudentId(student.getId()).ifPresent(existing -> {
            throw new StudentAlreadyAllocatedException(
                    student.getRollNumber(), existing.getName(), existing.getRoomNumber());
        });
    }

    private RoomResponse toResponse(HostelRoom r) {
        Student s = r.getStudent();
        return new RoomResponse(
                r.getId(), r.getName(), r.getFloor(), r.getRoomNumber(),
                s == null ? AvailabilityStatus.AVAILABLE : AvailabilityStatus.ALLOCATED,
                s == null ? null : new OccupantResponse(s.getId(), s.getRollNumber(), s.getFullName()));
    }

    private static String blankToNull(String v) {
        return v == null || v.isBlank() ? null : v.trim();
    }

    private static String like(String v) {
        return "%" + v.toLowerCase() + "%";
    }
}
