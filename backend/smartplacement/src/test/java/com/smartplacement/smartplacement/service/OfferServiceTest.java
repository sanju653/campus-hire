package com.smartplacement.smartplacement.service;

import com.smartplacement.smartplacement.dto.OfferResponse;
import com.smartplacement.smartplacement.entity.*;
import com.smartplacement.smartplacement.entity.Offer.OfferStatus;
import com.smartplacement.smartplacement.exception.BadRequestException;
import com.smartplacement.smartplacement.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfferServiceTest {

    @Mock
    private OfferRepository offerRepository;
    @Mock
    private PlacementRecordRepository placementRecordRepository;
    @Mock
    private StudentRepository studentRepository;
    @Mock
    private CompanyRepository companyRepository;
    @Mock
    private JobRepository jobRepository;
    @Mock
    private JobApplicationRepository applicationRepository;
    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private OfferService offerService;

    private Offer pendingOffer;
    private Student student;
    private JobApplication application;

    @BeforeEach
    void setUp() {
        User user = User.builder().id(1L).firstName("Sanju").lastName("Sahu").build();
        student = Student.builder().id(10L).user(user).rollNumber("CS101").department("CSE").isPlaced(false).build();
        Company company = Company.builder().id(2L).name("Microsoft").build();
        Job job = Job.builder().id(5L).title("SDE-1").company(company).build();

        application = JobApplication.builder()
                .id(20L)
                .student(student)
                .job(job)
                .status(JobApplication.ApplicationStatus.OFFER_RECEIVED)
                .build();

        pendingOffer = Offer.builder()
                .id(50L)
                .student(student)
                .company(company)
                .job(job)
                .ctc(18.5)
                .acceptanceDeadline(LocalDateTime.now().plusDays(5))
                .status(OfferStatus.PENDING)
                .build();
    }

    @Test
    void acceptOffer_updatesStudentCreatesPlacementRecordAndUpdatesApplication() {
        when(offerRepository.findById(50L)).thenReturn(Optional.of(pendingOffer));
        when(applicationRepository.findByStudentIdAndJobId(10L, 5L)).thenReturn(Optional.of(application));

        OfferResponse response = offerService.acceptOffer(50L);

        assertEquals(OfferStatus.ACCEPTED, response.getStatus());
        assertTrue(student.getIsPlaced());
        assertEquals(JobApplication.ApplicationStatus.OFFER_ACCEPTED, application.getStatus());
        verify(placementRecordRepository, times(1)).save(any(PlacementRecord.class));
        verify(studentRepository, times(1)).save(student);
    }

    @Test
    void acceptOffer_throwsWhenDeadlineExpired() {
        pendingOffer.setAcceptanceDeadline(LocalDateTime.now().minusDays(1));
        when(offerRepository.findById(50L)).thenReturn(Optional.of(pendingOffer));

        assertThrows(BadRequestException.class, () -> offerService.acceptOffer(50L));
        verify(placementRecordRepository, never()).save(any());
    }

    @Test
    void acceptOffer_throwsWhenAlreadyAccepted() {
        pendingOffer.setStatus(OfferStatus.ACCEPTED);
        when(offerRepository.findById(50L)).thenReturn(Optional.of(pendingOffer));

        assertThrows(BadRequestException.class, () -> offerService.acceptOffer(50L));
    }

    @Test
    void declineOffer_updatesStatusToDeclined() {
        when(offerRepository.findById(50L)).thenReturn(Optional.of(pendingOffer));
        when(offerRepository.save(any(Offer.class))).thenAnswer(inv -> inv.getArgument(0));
        when(applicationRepository.findByStudentIdAndJobId(10L, 5L)).thenReturn(Optional.of(application));

        OfferResponse response = offerService.declineOffer(50L);

        assertEquals(OfferStatus.DECLINED, response.getStatus());
        assertEquals(JobApplication.ApplicationStatus.OFFER_DECLINED, application.getStatus());
        verify(placementRecordRepository, never()).save(any());
    }
}
