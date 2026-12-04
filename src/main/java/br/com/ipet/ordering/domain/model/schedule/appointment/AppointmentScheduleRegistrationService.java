package br.com.ipet.ordering.domain.model.schedule.appointment;

import br.com.ipet.ordering.domain.model.commons.id.CompanyId;
import br.com.ipet.ordering.domain.model.company.Companies;
import br.com.ipet.ordering.domain.model.company.CompanyNotFoundException;
import br.com.ipet.ordering.domain.model.schedule.ScheduleAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import static br.com.ipet.ordering.domain.model.FieldValidator.requiresNonNull;

@RequiredArgsConstructor
@Service
public class AppointmentScheduleRegistrationService {

    private final AppointmentSchedules appointmentSchedules;
    private final Companies companies;

    public AppointmentSchedule register(CompanyId companyId, AppointmentCategory category) {
        requiresNonNull("companyId", companyId);
        requiresNonNull("category", category);

        if (!companies.exists(companyId))
            throw new CompanyNotFoundException(companyId.toString());

        if (appointmentSchedules.existsByCompany(companyId))
            throw new ScheduleAlreadyExistsException();

        return AppointmentSchedule.create(companyId, category);
    }

}
