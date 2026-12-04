package br.com.ipet.ordering.domain.model.schedule.appointment;

import br.com.ipet.ordering.domain.model.commons.exception.FieldCannotBeEmptyException;
import br.com.ipet.ordering.domain.model.commons.id.CompanyId;
import br.com.ipet.ordering.domain.model.company.CompanyNotFoundException;
import br.com.ipet.ordering.domain.model.company.Companies;
import br.com.ipet.ordering.domain.model.schedule.ScheduleAlreadyExistsException;
import br.com.ipet.ordering.domain.model.schedule.ScheduleStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatExceptionOfType;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AppointmentScheduleRegistrationServiceTest {

    @Mock
    private AppointmentSchedules appointmentSchedules;

    @Mock
    private Companies companies;

    @InjectMocks
    private AppointmentScheduleRegistrationService registrationService;

    @Test
    void givenCompanyWithoutSchedule_whenRegisteringSchedule_thenCreatesInactiveSchedule() {
        var companyId = new CompanyId();
        when(companies.exists(companyId)).thenReturn(true);
        when(appointmentSchedules.existsByCompany(companyId)).thenReturn(false);

        var schedule = registrationService.register(companyId, AppointmentCategory.HEALTH);

        assertThat(schedule.companyId()).isEqualTo(companyId);
        assertThat(schedule.category()).isEqualTo(AppointmentCategory.HEALTH);
        assertThat(schedule.status()).isEqualTo(ScheduleStatus.INACTIVE);
    }

    @Test
    void givenNullCompanyId_whenRegisteringSchedule_thenThrowsFieldCannotBeEmptyException() {
        assertThatExceptionOfType(FieldCannotBeEmptyException.class)
                .isThrownBy(() -> registrationService.register(null, AppointmentCategory.HEALTH));

        verifyNoInteractions(companies, appointmentSchedules);
    }

    @Test
    void givenNullCategory_whenRegisteringSchedule_thenThrowsFieldCannotBeEmptyException() {
        assertThatExceptionOfType(FieldCannotBeEmptyException.class)
                .isThrownBy(() -> registrationService.register(new CompanyId(), null));

        verifyNoInteractions(companies, appointmentSchedules);
    }

    @Test
    void givenUnknownCompany_whenRegisteringSchedule_thenThrowsCompanyNotFoundException() {
        var companyId = new CompanyId();
        when(companies.exists(companyId)).thenReturn(false);

        assertThatExceptionOfType(CompanyNotFoundException.class)
                .isThrownBy(() -> registrationService.register(companyId, AppointmentCategory.HEALTH));

        verifyNoInteractions(appointmentSchedules);
    }

    @Test
    void givenCompanyWithExistingSchedule_whenRegisteringSchedule_thenThrowsScheduleAlreadyExistsException() {
        var companyId = new CompanyId();
        when(companies.exists(companyId)).thenReturn(true);
        when(appointmentSchedules.existsByCompany(companyId)).thenReturn(true);

        assertThatExceptionOfType(ScheduleAlreadyExistsException.class)
                .isThrownBy(() -> registrationService.register(companyId, AppointmentCategory.HEALTH));
    }
}
