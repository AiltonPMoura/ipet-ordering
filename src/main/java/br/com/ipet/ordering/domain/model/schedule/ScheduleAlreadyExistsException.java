package br.com.ipet.ordering.domain.model.schedule;

import br.com.ipet.ordering.domain.model.DomainException;
import br.com.ipet.ordering.domain.model.MessageCode;

public class ScheduleAlreadyExistsException extends DomainException {
    public ScheduleAlreadyExistsException() {
        super(MessageCode.Schedule.ALREADY_EXISTS);
    }
}
