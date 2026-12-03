package br.com.ipet.ordering.domain.model.schedule.appointment;

import br.com.ipet.ordering.domain.model.commons.exception.FieldCannotBeEmptyException;
import br.com.ipet.ordering.domain.model.commons.id.CompanyId;
import br.com.ipet.ordering.domain.model.schedule.ScheduleStatus;
import br.com.ipet.ordering.domain.model.transport.PetTransports;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentScheduleActivationServiceTest {

    @Mock
    private PetTransports petTransports;

    @InjectMocks
    private AppointmentScheduleActivationService activationService;

    @Test
    void givenNoActivePetTransport_whenActivatingSchedule_thenThrowsExceptionAndKeepsScheduleInactive() {
        var companyId = new CompanyId();
        var schedule = scheduleWithWorkDay(companyId);
        when(petTransports.existsActiveByCompany(companyId)).thenReturn(false);

        assertThatExceptionOfType(AppointmentScheduleCannotBeActivatedException.class)
                .isThrownBy(() -> activationService.activate(schedule, companyId));

        assertThat(schedule.status()).isEqualTo(ScheduleStatus.INACTIVE);
        verify(petTransports).existsActiveByCompany(companyId);
    }

    @Test
    void givenActivePetTransport_whenActivatingSchedule_thenActivatesSchedule() {
        var companyId = new CompanyId();
        var schedule = scheduleWithWorkDay(companyId);
        when(petTransports.existsActiveByCompany(companyId)).thenReturn(true);

        activationService.activate(schedule, companyId);

        assertThat(schedule.status()).isEqualTo(ScheduleStatus.ACTIVE);
        verify(petTransports).existsActiveByCompany(companyId);
    }

    @Test
    void givenNullSchedule_whenActivating_thenThrowsFieldCannotBeEmptyException() {
        assertThatExceptionOfType(FieldCannotBeEmptyException.class)
                .isThrownBy(() -> activationService.activate(null, new CompanyId()));

        verifyNoInteractions(petTransports);
    }

    @Test
    void givenNullCompanyId_whenActivating_thenThrowsFieldCannotBeEmptyException() {
        assertThatExceptionOfType(FieldCannotBeEmptyException.class)
                .isThrownBy(() -> activationService.activate(scheduleWithWorkDay(new CompanyId()), null));

        verifyNoInteractions(petTransports);
    }

    private AppointmentSchedule scheduleWithWorkDay(CompanyId companyId) {
        var schedule = AppointmentSchedule.create(companyId, AppointmentCategory.HEALTH);
        schedule.addWorkDay(
                DayOfWeek.MONDAY,
                new WorkingHours(LocalTime.of(9, 0), LocalTime.of(17, 0)),
                companyId
        );
        return schedule;
    }
}
