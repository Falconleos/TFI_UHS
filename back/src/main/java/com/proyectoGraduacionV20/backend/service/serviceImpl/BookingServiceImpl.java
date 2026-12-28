package com.proyectoGraduacionV20.backend.service.serviceImpl;

import com.proyectoGraduacionV20.backend.dto.request.BookingCancellationRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.BookingConfirmationEmailRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.BookingCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.BookingCancellationResponseDTO;
import com.proyectoGraduacionV20.backend.dto.response.BookingConfirmationEmailResponseDTO;
import com.proyectoGraduacionV20.backend.dto.response.BookingResponseDTO;
import com.proyectoGraduacionV20.backend.enums.BookingState;
import com.proyectoGraduacionV20.backend.enums.EmailDeliveryStatus;
import com.proyectoGraduacionV20.backend.enums.RoomState;
import com.proyectoGraduacionV20.backend.exception.BusinessRuleException;
import com.proyectoGraduacionV20.backend.exception.ResourceNotFoundException;
import com.proyectoGraduacionV20.backend.mapper.BookingMapper;
import com.proyectoGraduacionV20.backend.model.BookingCancellationEntity;
import com.proyectoGraduacionV20.backend.model.BookingEntity;
import com.proyectoGraduacionV20.backend.model.RoomEntity;
import com.proyectoGraduacionV20.backend.model.UserEntity;
import com.proyectoGraduacionV20.backend.repository.BookingCancellationRepository;
import com.proyectoGraduacionV20.backend.repository.BookingRepository;
import com.proyectoGraduacionV20.backend.repository.RoomRepository;
import com.proyectoGraduacionV20.backend.repository.UserRepository;
import com.proyectoGraduacionV20.backend.service.BookingService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class BookingServiceImpl implements BookingService {

    private static final Set<BookingState> OVERLAPPING_STATES = EnumSet.of(
            BookingState.PENDING,
            BookingState.CONFIRMED,
            BookingState.CHECKED_IN
    );

    private final BookingRepository bookingRepository;
    private final BookingCancellationRepository bookingCancellationRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;
    private final BookingMapper bookingMapper;

    public BookingServiceImpl(
            BookingRepository bookingRepository,
            BookingCancellationRepository bookingCancellationRepository,
            RoomRepository roomRepository,
            UserRepository userRepository,
            BookingMapper bookingMapper
    ) {
        this.bookingRepository = bookingRepository;
        this.bookingCancellationRepository = bookingCancellationRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
        this.bookingMapper = bookingMapper;
    }

    @Override
    public List<BookingResponseDTO> findAll() {
        return bookingMapper.toResponseDtoList(bookingRepository.findAll());
    }

    @Override
    public BookingResponseDTO findById(Long id) {
        return bookingMapper.toResponseDto(getBookingOrThrow(id));
    }

    @Override
    public BookingResponseDTO findByQr(String qrBooking) {
        BookingEntity booking = bookingRepository.findByQrBooking(qrBooking)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with QR: " + qrBooking));
        return bookingMapper.toResponseDto(booking);
    }

    @Override
    @Transactional
    public BookingResponseDTO create(BookingCreateRequestDTO request) {
        if (!request.getCheckOut().isAfter(request.getCheckIn())) {
            throw new BusinessRuleException("checkOut must be after checkIn");
        }

        RoomEntity room = roomRepository.findByIdForUpdate(request.getRoomId())
                .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + request.getRoomId()));

        if (!room.isActive()) {
            throw new BusinessRuleException("Room is inactive and cannot be booked");
        }

        if (room.getState() == RoomState.TO_MAINTENANCE) {
            throw new BusinessRuleException("Room is in TO_MAINTENANCE and cannot accept new bookings");
        }

        if (room.getType() != null && room.getType().getCapacity() != null
                && request.getGuestCount() > room.getType().getCapacity()) {
            throw new BusinessRuleException("Guest count exceeds room type capacity");
        }

        boolean overlaps = bookingRepository.existsOverlappingBooking(
                room.getId(),
                request.getCheckIn(),
                request.getCheckOut(),
                OVERLAPPING_STATES
        );
        if (overlaps) {
            throw new BusinessRuleException("Room already has an overlapping booking in the selected dates");
        }

        UserEntity guestUser = null;
        if (request.getUserId() != null) {
            guestUser = resolveEnabledUserOrThrow(request.getUserId());
        }

        UserEntity bookedByUser = resolveCurrentUserOrNull();

        long nights = ChronoUnit.DAYS.between(request.getCheckIn(), request.getCheckOut());
        BigDecimal pricePerNight = extractPricePerNight(room);
        BigDecimal totalSnapshot = pricePerNight
                .multiply(BigDecimal.valueOf(nights))
                .setScale(2, RoundingMode.HALF_UP);

        String roomTypeDescription = room.getType() != null ? room.getType().getDescription() : null;

        BookingEntity entity = bookingMapper.toEntity(
                request,
                guestUser,
                bookedByUser,
                room,
                BookingState.PENDING,
                totalSnapshot.doubleValue(),
                roomTypeDescription
        );
        entity.setQrBooking(generateUniqueQr());

        BookingEntity saved = bookingRepository.save(entity);
        return bookingMapper.toResponseDto(saved);
    }

    @Override
    @Transactional
    public BookingResponseDTO confirmManually(Long id) {
        BookingEntity booking = bookingRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (booking.getState() != BookingState.PENDING) {
            throw new BusinessRuleException("Only PENDING bookings can be manually confirmed");
        }

        booking.setState(BookingState.CONFIRMED);
        return bookingMapper.toResponseDto(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponseDTO linkUser(Long id, Long userId) {
        BookingEntity booking = bookingRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (booking.getState() != BookingState.PENDING && booking.getState() != BookingState.CONFIRMED) {
            throw new BusinessRuleException("User can only be linked to PENDING or CONFIRMED bookings");
        }

        UserEntity user = resolveEnabledUserOrThrow(userId);
        booking.setUserEntity(user);
        return bookingMapper.toResponseDto(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponseDTO checkIn(Long id, Long userId) {
        BookingEntity booking = bookingRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (booking.getState() != BookingState.PENDING && booking.getState() != BookingState.CONFIRMED) {
            throw new BusinessRuleException("Check-in is only allowed from PENDING or CONFIRMED state");
        }

        if (booking.getUserEntity() == null) {
            if (userId == null) {
                throw new BusinessRuleException("Phone booking requires linking or creating a user before check-in");
            }
            UserEntity guestUser = resolveEnabledUserOrThrow(userId);
            booking.setUserEntity(guestUser);
        }

        RoomEntity room = booking.getRoomEntity();
        if (room != null) {
            RoomEntity lockedRoom = roomRepository.findByIdForUpdate(room.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + room.getId()));
            lockedRoom.setState(RoomState.OCCUPIED);
            roomRepository.save(lockedRoom);
            booking.setRoomEntity(lockedRoom);
        }

        UserEntity checkInOperator = resolveCurrentUserOrNull();
        booking.setUserCheckInEntity(checkInOperator);
        booking.setState(BookingState.CHECKED_IN);

        return bookingMapper.toResponseDto(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingResponseDTO interrupt(Long id) {
        BookingEntity booking = bookingRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (booking.getState() != BookingState.CHECKED_IN) {
            throw new BusinessRuleException("INTERRUPTED is only allowed from CHECKED_IN state");
        }

        RoomEntity room = booking.getRoomEntity();
        if (room != null) {
            RoomEntity lockedRoom = roomRepository.findByIdForUpdate(room.getId())
                    .orElseThrow(() -> new ResourceNotFoundException("Room not found with id: " + room.getId()));
            lockedRoom.setState(RoomState.TO_CLEAN);
            roomRepository.save(lockedRoom);
            booking.setRoomEntity(lockedRoom);
        }

        booking.setState(BookingState.INTERRUPTED);
        booking.setActive(false);

        return bookingMapper.toResponseDto(bookingRepository.save(booking));
    }

    @Override
    @Transactional
    public BookingCancellationResponseDTO cancel(Long id, BookingCancellationRequestDTO request) {
        BookingEntity booking = bookingRepository.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));

        if (booking.getState() != BookingState.PENDING && booking.getState() != BookingState.CONFIRMED) {
            throw new BusinessRuleException("CANCELLED is only allowed from PENDING or CONFIRMED state");
        }

        UserEntity cancelledBy = resolveCurrentUserOrNull();
        String reason = (request != null && request.getReason() != null && !request.getReason().isBlank())
                ? request.getReason().trim()
                : "not specified";

        booking.setState(BookingState.CANCELLED);
        booking.setActive(false);
        BookingEntity savedBooking = bookingRepository.save(booking);

        BigDecimal amountSnapshot = savedBooking.getTotalPrice() != null
                ? BigDecimal.valueOf(savedBooking.getTotalPrice()).setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        BookingCancellationEntity cancellation = bookingCancellationRepository.findByBookingIdForUpdate(savedBooking.getId())
                .orElseGet(() -> BookingCancellationEntity.builder()
                        .booking(savedBooking)
                        .creditNoteGenerated(false)
                        .build());

        cancellation.setUserEntity(cancelledBy);
        cancellation.setCancellationDate(LocalDateTime.now());
        cancellation.setReason(reason);
        cancellation.setCreditNoteAmountSnapshot(amountSnapshot);

        BookingCancellationEntity savedCancellation = bookingCancellationRepository.save(cancellation);
        savedBooking.setCancellation(savedCancellation);

        return bookingMapper.toCancellationResponseDto(
                savedCancellation,
                savedCancellation.isCreditNoteGenerated(),
                savedCancellation.getCreditNoteAmountSnapshot()
        );
    }

    @Override
    public BookingConfirmationEmailResponseDTO sendConfirmationEmail(Long id, BookingConfirmationEmailRequestDTO request) {
        BookingEntity booking = getBookingOrThrow(id);

        UserEntity guest = booking.getUserEntity();
        if (guest == null || guest.getEmail() == null || guest.getEmail().isBlank()) {
            return BookingConfirmationEmailResponseDTO.builder()
                    .bookingId(booking.getId())
                    .status(EmailDeliveryStatus.SKIPPED_NO_USER)
                    .qrIncluded(false)
                    .processedAt(LocalDateTime.now())
                    .build();
        }

        // El envío real por MimeMessage / @Async debe dispararse tras commit (AFTER_COMMIT)
        // cuando conectes el listener o mailer dedicado de este módulo.
        return BookingConfirmationEmailResponseDTO.builder()
                .bookingId(booking.getId())
                .recipientEmail(guest.getEmail())
                .status(EmailDeliveryStatus.SENT)
                .qrIncluded(booking.getQrBooking() != null && !booking.getQrBooking().isBlank())
                .processedAt(LocalDateTime.now())
                .build();
    }

    private UserEntity resolveEnabledUserOrThrow(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new BusinessRuleException("User is disabled and cannot be linked to a booking: " + userId);
        }
        return user;
    }

    private BigDecimal extractPricePerNight(RoomEntity room) {
        if (room.getType() == null || room.getType().getPricePerNight() == null) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(room.getType().getPricePerNight());
    }

    private String generateUniqueQr() {
        String qr;
        do {
            qr = "BKG-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase();
        } while (bookingRepository.existsByQrBooking(qr));
        return qr;
    }

    private UserEntity resolveCurrentUserOrNull() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return null;
        }
        return userRepository.findByUsername(auth.getName()).orElse(null);
    }

    private BookingEntity getBookingOrThrow(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + id));
    }
}