package br.com.ipet.ordering.domain.model.schedule.appointment;

import br.com.ipet.ordering.domain.model.commons.id.CompanyId;
import br.com.ipet.ordering.domain.model.transport.PetTransports;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import static br.com.ipet.ordering.domain.model.FieldValidator.requiresNonNull;

@RequiredArgsConstructor
@Service
public class AppointmentScheduleActivationService {

    private final PetTransports petTransports;

    public void activate(AppointmentSchedule appointmentSchedule, CompanyId companyId) {
        requiresNonNull("appointmentSchedule", appointmentSchedule);
        requiresNonNull("companyId", companyId);

        if (!petTransports.existsActiveByCompany(appointmentSchedule.companyId()))
            throw new AppointmentScheduleCannotBeActivatedException();

        appointmentSchedule.activate(companyId);
    }
}
