package br.com.ipet.ordering.domain.model.schedule.appointment;

import br.com.ipet.ordering.domain.model.commons.exception.FieldCannotBeEmptyException;
import br.com.ipet.ordering.domain.model.commons.id.CompanyId;
import br.com.ipet.ordering.domain.model.commons.id.ScheduleId;
import br.com.ipet.ordering.domain.model.schedule.ScheduleStatus;
import br.com.ipet.ordering.domain.model.transport.PetTransports;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentScheduleActivationServiceTest {

    @Mock
    private PetTransports petTransports;

    @InjectMocks
    private AppointmentScheduleActivationService activationService;

    @Test
    void givenActivePetTransport_whenActivatingSchedule_thenActivatesSchedule() {
        var companyId = new CompanyId();
        var schedule = existingScheduleWithWorkDay(companyId);
        when(petTransports.existsActiveByCompany(companyId)).thenReturn(true);

        activationService.activate(schedule, companyId);

        assertThat(schedule.status()).isEqualTo(ScheduleStatus.ACTIVE);
    }

    @Test
    void givenNoActivePetTransport_whenActivatingSchedule_thenThrowsException() {
        var companyId = new CompanyId();
        var schedule = existingScheduleWithWorkDay(companyId);
        when(petTransports.existsActiveByCompany(companyId)).thenReturn(false);

        assertThatExceptionOfType(AppointmentScheduleCannotBeActivatedException.class)
                .isThrownBy(() -> activationService.activate(schedule, companyId));
    }

    @Test
    void givenNullSchedule_whenActivating_thenThrowsException() {
        assertThatExceptionOfType(FieldCannotBeEmptyException.class)
                .isThrownBy(() -> activationService.activate(null, new CompanyId()));

        verifyNoInteractions(petTransports);
    }

    @Test
    void givenNullCompanyId_whenActivating_thenThrowsException() {
        assertThatExceptionOfType(FieldCannotBeEmptyException.class)
                .isThrownBy(() -> activationService.activate(existingScheduleWithWorkDay(new CompanyId()), null));

        verifyNoInteractions(petTransports);
    }

    private AppointmentSchedule existingScheduleWithWorkDay(CompanyId companyId) {
        var scheduleId = new ScheduleId();
        var workDay = AppointmentWorkDay.existing()
                .id(new AppointmentWorkDayId())
                .scheduleId(scheduleId)
                .dayOfWeek(DayOfWeek.MONDAY)
                .workingHours(new WorkingHours(LocalTime.of(9, 0), LocalTime.of(17, 0)))
                .lockedTimes(Set.of())
                .build();

        return AppointmentSchedule.existing()
                .id(scheduleId)
                .companyId(companyId)
                .category(AppointmentCategory.HEALTH)
                .status(ScheduleStatus.INACTIVE)
                .workDays(Set.of(workDay))
                .lockedDates(Set.of())
                .createdAt(OffsetDateTime.now(ZoneOffset.UTC))
                .build();
    }
}
