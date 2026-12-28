package com.proyectoGraduacionV20.backend.service.serviceImpl;

import com.proyectoGraduacionV20.backend.enums.AccountState;
import com.proyectoGraduacionV20.backend.enums.BookingState;
import com.proyectoGraduacionV20.backend.enums.PaymentStatus;
import com.proyectoGraduacionV20.backend.enums.PlanDiscountType;
import com.proyectoGraduacionV20.backend.exception.BusinessRuleException;
import com.proyectoGraduacionV20.backend.exception.ResourceNotFoundException;
import com.proyectoGraduacionV20.backend.model.AccountAdjustmentEntity;
import com.proyectoGraduacionV20.backend.model.AccountEntity;
import com.proyectoGraduacionV20.backend.model.BookingEntity;
import com.proyectoGraduacionV20.backend.model.PlanEntity;
import com.proyectoGraduacionV20.backend.model.RoomEntity;
import com.proyectoGraduacionV20.backend.repository.AccountAdjustmentRepository;
import com.proyectoGraduacionV20.backend.repository.AccountRepository;
import com.proyectoGraduacionV20.backend.repository.AccountServiceSnapshotRepository;
import com.proyectoGraduacionV20.backend.repository.BookingRepository;
import com.proyectoGraduacionV20.backend.service.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final AccountAdjustmentRepository adjustmentRepository;
    private final AccountServiceSnapshotRepository serviceSnapshotRepository;
    private final BookingRepository bookingRepository;

    public AccountServiceImpl(
            AccountRepository accountRepository,
            AccountAdjustmentRepository adjustmentRepository,
            AccountServiceSnapshotRepository serviceSnapshotRepository,
            BookingRepository bookingRepository
    ) {
        this.accountRepository = accountRepository;
        this.adjustmentRepository = adjustmentRepository;
        this.serviceSnapshotRepository = serviceSnapshotRepository;
        this.bookingRepository = bookingRepository;
    }

    @Override
    @Transactional
    public AccountEntity createForBooking(Long bookingId) {
        BookingEntity booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found with id: " + bookingId));

        if (booking.getUserEntity() == null) {
            throw new BusinessRuleException("Cannot create account for a booking without a linked user");
        }

        if (accountRepository.existsByBookingEntityId(bookingId)) {
            throw new BusinessRuleException("Account already exists for booking id: " + bookingId);
        }

        long nights = Math.max(1, ChronoUnit.DAYS.between(booking.getCheckIn(), booking.getCheckOut()));
        BigDecimal baseAmount = extractBaseAmount(booking, nights);
        BigDecimal nightlyRate = baseAmount.divide(BigDecimal.valueOf(nights), 2, RoundingMode.HALF_UP);

        // TODO: reemplazar por consulta en PlanRepository cuando exista (active=true, vigencia [checkIn, checkOut], alcance)
        PlanEntity bestPlan = selectBestPlan(List.of(), booking, baseAmount);
        BigDecimal planDiscount = calculatePlanDiscount(bestPlan, baseAmount);
        BigDecimal initialRemaining = baseAmount.subtract(planDiscount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

        AccountEntity account = AccountEntity.builder()
                .bookingEntity(booking)
                .state(AccountState.OPEN)
                .nightlyRate(nightlyRate.doubleValue())
                .baseAmount(baseAmount.doubleValue())
                .servicesTotal(0.0)
                .adjustmentPercentage(0)
                .adjustmentAmount(0.0)
                .appliedPlan(bestPlan)
                .planDiscountSnapshot(planDiscount.doubleValue())
                .paidAmount(0.0)
                .remainingAmount(initialRemaining.doubleValue())
                .isPaid(initialRemaining.compareTo(BigDecimal.ZERO) == 0)
                .build();

        return accountRepository.save(account);
    }

    @Override
    public AccountEntity findById(Long accountId) {
        return accountRepository.findDetailedById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
    }

    @Override
    public AccountEntity findByBookingId(Long bookingId) {
        return accountRepository.findByBookingEntityId(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for booking id: " + bookingId));
    }

    @Override
    public AccountEntity findByQrBooking(String qrBooking) {
        return accountRepository.findByBookingEntityQrBooking(qrBooking)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found for QR: " + qrBooking));
    }

    @Override
    public List<AccountEntity> findByUserId(Long userId) {
        return accountRepository.findByBookingEntityUserEntityIdOrderByCreatedAtDesc(userId);
    }

    @Override
    public List<AccountEntity> findByState(AccountState state) {
        return accountRepository.findByStateOrderByCreatedAtDesc(state);
    }

    @Override
    @Transactional
    public AccountEntity recalculate(Long accountId) {
        AccountEntity account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
        return recalculateInternal(account);
    }

    @Override
    @Transactional
    public AccountEntity applyManualAdjustment(
            Long accountId,
            Long taxOrDiscountId,
            String code,
            String description,
            BigDecimal percentage,
            BigDecimal fixedAmount
    ) {
        AccountEntity account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));

        if (account.getState() == AccountState.CANCELLED || account.getState() == AccountState.REFUNDED) {
            throw new BusinessRuleException("Cannot apply adjustments to a CANCELLED or REFUNDED account");
        }

        BigDecimal baseAmount = toScale2(account.getBaseAmount());
        BigDecimal pct = percentage != null ? percentage : BigDecimal.ZERO;
        BigDecimal fixed = fixedAmount != null ? fixedAmount : BigDecimal.ZERO;

        BigDecimal calculated = baseAmount.multiply(pct)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                .add(fixed)
                .setScale(2, RoundingMode.HALF_UP);

        AccountAdjustmentEntity adjustment = AccountAdjustmentEntity.builder()
                .account(account)
                .codeSnapshot(code != null && !code.isBlank() ? code.trim() : "MANUAL")
                .descriptionSnapshot(description != null && !description.isBlank() ? description.trim() : "Manual adjustment")
                .percentageSnapshot(pct.setScale(2, RoundingMode.HALF_UP))
                .baseAmountSnapshot(baseAmount)
                .calculatedAmount(calculated)
                .build();

        adjustmentRepository.save(adjustment);

        // TODO: si agregás TaxOrDiscountRepository, vincular taxOrDiscountId antes de guardar
        account.setAdjustmentPercentage(pct.intValue());

        return recalculateInternal(account);
    }

    @Override
    @Transactional
    public AccountEntity removeManualAdjustment(Long accountId, Long adjustmentId) {
        AccountEntity account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));

        if (account.getState() == AccountState.CANCELLED || account.getState() == AccountState.REFUNDED) {
            throw new BusinessRuleException("Cannot remove adjustments from a CANCELLED or REFUNDED account");
        }

        long deleted = adjustmentRepository.deleteByIdAndAccountId(adjustmentId, accountId);
        if (deleted == 0) {
            throw new ResourceNotFoundException("Adjustment not found for account");
        }

        return recalculateInternal(account);
    }

    @Override
    @Transactional
    public AccountEntity syncServiceSnapshots(Long accountId) {
        AccountEntity account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));
        return recalculateInternal(account);
    }

    @Override
    @Transactional
    public AccountEntity transitionState(Long accountId, AccountState targetState) {
        AccountEntity account = accountRepository.findByIdForUpdate(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + accountId));

        BookingEntity booking = account.getBookingEntity();
        if (targetState == AccountState.REFUNDED && booking != null && booking.getState() == BookingState.INTERRUPTED) {
            throw new BusinessRuleException("INTERRUPTED bookings require full stay payment and cannot generate a credit note");
        }

        if (targetState == AccountState.REFUNDED && account.getCreditNote() == null) {
            throw new BusinessRuleException("Cannot transition account to REFUNDED without an issued CreditNote");
        }

        account.setState(targetState);
        return accountRepository.save(account);
    }

    private AccountEntity recalculateInternal(AccountEntity account) {
        BigDecimal baseAmount = toScale2(account.getBaseAmount());
        BigDecimal servicesTotal = serviceSnapshotRepository.sumTotalSnapshotByAccountId(account.getId())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal adjustmentsTotal = adjustmentRepository.sumCalculatedAmountByAccountId(account.getId())
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal planDiscount = toScale2(account.getPlanDiscountSnapshot());

        // TODO: sumar solo pagos APPROVED desde PaymentRepository cuando exista
        BigDecimal paidAmount = BigDecimal.ZERO;
        if (account.getPayments() != null) {
            paidAmount = account.getPayments().stream()
                    .filter(p -> p.getStatus() == PaymentStatus.APPROVED && p.getAmount() != null)
                    .map(p -> BigDecimal.valueOf(p.getAmount()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add)
                    .setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal netTotal = baseAmount
                .add(adjustmentsTotal)
                .subtract(planDiscount)
                .add(servicesTotal)
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal remaining = netTotal.subtract(paidAmount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        boolean isPaid = remaining.compareTo(BigDecimal.ZERO) == 0;

        account.setServicesTotal(servicesTotal.doubleValue());
        account.setAdjustmentAmount(adjustmentsTotal.doubleValue());
        account.setPaidAmount(paidAmount.doubleValue());
        account.setRemainingAmount(remaining.doubleValue());
        account.setIsPaid(isPaid);

        BookingEntity booking = account.getBookingEntity();
        if (account.getState() != AccountState.CANCELLED && account.getState() != AccountState.REFUNDED) {
            if (isPaid) {
                account.setState(AccountState.PAID);
            } else if (account.getState() == AccountState.PAID
                    && booking != null
                    && booking.getState() == BookingState.CHECKED_IN) {
                account.setState(AccountState.OPEN);
            }
        }

        return accountRepository.save(account);
    }

    private PlanEntity selectBestPlan(List<PlanEntity> candidates, BookingEntity booking, BigDecimal baseAmount) {
        LocalDate checkIn = booking.getCheckIn();
        LocalDate checkOut = booking.getCheckOut();
        Long roomId = booking.getRoomEntity() != null ? booking.getRoomEntity().getId() : null;
        Long roomTypeId = (booking.getRoomEntity() != null && booking.getRoomEntity().getType() != null)
                ? booking.getRoomEntity().getType().getId()
                : null;

        return candidates.stream()
                .filter(p -> Boolean.TRUE.equals(p.getActive()))
                .filter(p -> !p.getValidFrom().isAfter(checkOut) && !p.getValidTo().isBefore(checkIn))
                .filter(p -> matchesScope(p, roomId, roomTypeId))
                .max(Comparator
                        .comparing((PlanEntity p) -> calculatePlanDiscount(p, baseAmount))
                        .thenComparing(PlanEntity::getCreatedAt, Comparator.nullsLast(Comparator.naturalOrder())))
                .orElse(null);
    }

    private boolean matchesScope(PlanEntity plan, Long roomId, Long roomTypeId) {
        if (plan.getRoom() != null && roomId != null) {
            return plan.getRoom().getId().equals(roomId);
        }
        if (plan.getRoomType() != null && roomTypeId != null) {
            return plan.getRoomType().getId().equals(roomTypeId);
        }
        return plan.getRoom() == null && plan.getRoomType() == null;
    }

    private BigDecimal calculatePlanDiscount(PlanEntity plan, BigDecimal baseAmount) {
        if (plan == null || plan.getDiscountValue() == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal value = BigDecimal.valueOf(plan.getDiscountValue());
        BigDecimal discount = plan.getDiscountType() == PlanDiscountType.PERCENTAGE
                ? baseAmount.multiply(value).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP)
                : value.setScale(2, RoundingMode.HALF_UP);

        if (plan.getMaxDiscountCap() != null) {
            BigDecimal cap = BigDecimal.valueOf(plan.getMaxDiscountCap()).setScale(2, RoundingMode.HALF_UP);
            discount = discount.min(cap);
        }
        return discount.min(baseAmount).max(BigDecimal.ZERO);
    }

    private BigDecimal extractBaseAmount(BookingEntity booking, long nights) {
        if (booking.getTotalPrice() != null) {
            return BigDecimal.valueOf(booking.getTotalPrice()).setScale(2, RoundingMode.HALF_UP);
        }
        RoomEntity room = booking.getRoomEntity();
        if (room != null && room.getType() != null && room.getType().getPricePerNight() != null) {
            return BigDecimal.valueOf(room.getType().getPricePerNight())
                    .multiply(BigDecimal.valueOf(nights))
                    .setScale(2, RoundingMode.HALF_UP);
        }
        return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal toScale2(Double value) {
        return BigDecimal.valueOf(value != null ? value : 0.0).setScale(2, RoundingMode.HALF_UP);
    }
}