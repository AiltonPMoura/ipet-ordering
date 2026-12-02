package br.com.ipet.ordering.domain.model.schedule.appointment;

import br.com.ipet.ordering.domain.model.DomainException;
import br.com.ipet.ordering.domain.model.MessageCode;

public class AppointmentScheduleCannotBeActivatedWithoutWorkDaysException extends DomainException {
    public AppointmentScheduleCannotBeActivatedWithoutWorkDaysException() {
        super(MessageCode.AppointmentSchedule.CANNOT_BE_ACTIVATED_WITHOUT_WORK_DAYS);
    }
}
