package com.proyectoGraduacionV20.backend.service;

import com.proyectoGraduacionV20.backend.enums.AccountState;
import com.proyectoGraduacionV20.backend.model.AccountEntity;

import java.math.BigDecimal;
import java.util.List;

public interface AccountService {

    AccountEntity createForBooking(Long bookingId);

    AccountEntity findById(Long accountId);

    AccountEntity findByBookingId(Long bookingId);

    AccountEntity findByQrBooking(String qrBooking);

    List<AccountEntity> findByUserId(Long userId);

    List<AccountEntity> findByState(AccountState state);

    AccountEntity recalculate(Long accountId);

    AccountEntity applyManualAdjustment(
            Long accountId,
            Long taxOrDiscountId,
            String code,
            String description,
            BigDecimal percentage,
            BigDecimal fixedAmount
    );

    AccountEntity removeManualAdjustment(Long accountId, Long adjustmentId);

    AccountEntity syncServiceSnapshots(Long accountId);

    AccountEntity transitionState(Long accountId, AccountState targetState);
}