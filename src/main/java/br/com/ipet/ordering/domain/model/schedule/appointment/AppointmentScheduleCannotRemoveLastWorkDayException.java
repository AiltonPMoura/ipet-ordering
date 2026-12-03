package br.com.ipet.ordering.domain.model.schedule.appointment;

import br.com.ipet.ordering.domain.model.DomainException;
import br.com.ipet.ordering.domain.model.MessageCode;

public class AppointmentScheduleCannotRemoveLastWorkDayException extends DomainException {
    public AppointmentScheduleCannotRemoveLastWorkDayException() {
        super(MessageCode.AppointmentSchedule.CANNOT_REMOVE_LAST_WORK_DAY);
    }
}
