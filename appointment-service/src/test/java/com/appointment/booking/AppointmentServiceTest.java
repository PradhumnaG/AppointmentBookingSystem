package com.appointment.booking;

import com.appointment.booking.client.DoctorClient;
import com.appointment.booking.client.NotificationClient;
import com.appointment.booking.dto.AppointmentDtos.*;
import com.appointment.booking.model.Appointment;
import com.appointment.booking.repository.AppointmentRepository;
import com.appointment.booking.service.AppointmentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AppointmentServiceTest {

    @Mock AppointmentRepository appointmentRepository;
    @Mock DoctorClient          doctorClient;
    @Mock NotificationClient    notificationClient;

    @InjectMocks AppointmentService appointmentService;

    private Appointment sampleAppt;

    @BeforeEach
    void setUp() {
        sampleAppt = Appointment.builder()
                .id(1L)
                .patientId(10L)
                .doctorId(20L)
                .slotId(30L)
                .status(Appointment.Status.CONFIRMED)
                .build();
    }

    @Test
    void book_success() {
        BookRequest req = new BookRequest();
        req.setDoctorId(20L);
        req.setSlotId(30L);
        req.setReason("Fever");

        when(appointmentRepository.existsBySlotId(30L)).thenReturn(false);
        when(doctorClient.bookSlot(30L)).thenReturn(ResponseEntity.ok().build());
        when(appointmentRepository.save(any())).thenReturn(sampleAppt);
        when(notificationClient.sendNotification(any())).thenReturn(ResponseEntity.ok().build());

        AppointmentResponse resp = appointmentService.book(10L, req);

        assertThat(resp.getPatientId()).isEqualTo(10L);
        assertThat(resp.getStatus()).isEqualTo(Appointment.Status.CONFIRMED);
        verify(doctorClient).bookSlot(30L);
        verify(appointmentRepository).save(any(Appointment.class));
    }

    @Test
    void book_slotAlreadyBooked_throws() {
        BookRequest req = new BookRequest();
        req.setSlotId(30L);
        when(appointmentRepository.existsBySlotId(30L)).thenReturn(true);

        assertThatThrownBy(() -> appointmentService.book(10L, req))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("already booked");
    }

    @Test
    void getPatientAppointments_returnsAll() {
        when(appointmentRepository.findByPatientIdOrderByCreatedAtDesc(10L))
                .thenReturn(List.of(sampleAppt));

        List<AppointmentResponse> list = appointmentService.getPatientAppointments(10L);

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getDoctorId()).isEqualTo(20L);
    }

    @Test
    void cancel_byPatient_releasesSlot() {
        UpdateStatusRequest req = new UpdateStatusRequest();
        req.setStatus(Appointment.Status.CANCELLED);

        when(appointmentRepository.findById(1L)).thenReturn(Optional.of(sampleAppt));
        when(doctorClient.releaseSlot(30L)).thenReturn(ResponseEntity.ok().build());
        when(appointmentRepository.save(any())).thenReturn(sampleAppt);
        when(notificationClient.sendNotification(any())).thenReturn(ResponseEntity.ok().build());

        appointmentService.updateStatus(1L, req, 10L, "PATIENT");

        verify(doctorClient).releaseSlot(30L);
    }
}
