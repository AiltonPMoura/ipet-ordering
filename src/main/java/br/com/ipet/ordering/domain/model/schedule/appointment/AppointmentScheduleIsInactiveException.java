package br.com.ipet.ordering.domain.model.schedule.appointment;

import br.com.ipet.ordering.domain.model.DomainException;
import br.com.ipet.ordering.domain.model.MessageCode;

public class AppointmentScheduleIsInactiveException extends DomainException {
    public AppointmentScheduleIsInactiveException() {
        super(MessageCode.AppointmentSchedule.INACTIVE);
    }
}
