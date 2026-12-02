package br.com.ipet.ordering.domain.model.schedule.appointment;

import br.com.ipet.ordering.domain.model.DomainException;
import br.com.ipet.ordering.domain.model.MessageCode;

public class AppointmentScheduleCannotBeActivatedException extends DomainException {
    public AppointmentScheduleCannotBeActivatedException() {
        super(MessageCode.AppointmentSchedule.CANNOT_BE_ACTIVATED_WITHOUT_ACTIVE_PET_TRANSPORT);
    }
}
