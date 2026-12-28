package com.proyectoGraduacionV20.backend.service;

import com.proyectoGraduacionV20.backend.dto.request.BookingCancellationRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.BookingConfirmationEmailRequestDTO;
import com.proyectoGraduacionV20.backend.dto.request.BookingCreateRequestDTO;
import com.proyectoGraduacionV20.backend.dto.response.BookingCancellationResponseDTO;
import com.proyectoGraduacionV20.backend.dto.response.BookingConfirmationEmailResponseDTO;
import com.proyectoGraduacionV20.backend.dto.response.BookingResponseDTO;

import java.util.List;

public interface BookingService {

    List<BookingResponseDTO> findAll();

    BookingResponseDTO findById(Long id);

    BookingResponseDTO findByQr(String qrBooking);

    BookingResponseDTO create(BookingCreateRequestDTO request);

    BookingResponseDTO confirmManually(Long id);

    BookingResponseDTO linkUser(Long id, Long userId);

    BookingResponseDTO checkIn(Long id, Long userId);

    BookingResponseDTO interrupt(Long id);

    BookingCancellationResponseDTO cancel(Long id, BookingCancellationRequestDTO request);

    BookingConfirmationEmailResponseDTO sendConfirmationEmail(Long id, BookingConfirmationEmailRequestDTO request);
}