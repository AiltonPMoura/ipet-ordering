package br.com.ipet.ordering.presentation.schedule.appointment;

import br.com.ipet.ordering.application.schedule.appointment.management.AppointmentScheduleApplicationService;
import br.com.ipet.ordering.application.schedule.appointment.management.LockedTimeInput;
import br.com.ipet.ordering.application.schedule.appointment.management.WorkDayInput;
import br.com.ipet.ordering.domain.model.commons.id.CompanyId;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/v1/appointment-schedules/{appointmentScheduleId}/work-days")
@RequiredArgsConstructor
public class WorkDayController {

    private final AppointmentScheduleApplicationService appointmentScheduleApplicationService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void create(@PathVariable UUID appointmentScheduleId, @RequestBody WorkDayInput input) {
        var companyId = UUID.fromString("01a1848b-77ee-7198-b159-11541ac98112");
        appointmentScheduleApplicationService.addWorkDay(appointmentScheduleId, companyId, input);
    }

    @DeleteMapping("/{workDayId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID appointmentScheduleId, @PathVariable UUID workDayId) {
        var companyId = UUID.fromString("01a1848b-77ee-7198-b159-11541ac98112");
        appointmentScheduleApplicationService.removeWorkDay(appointmentScheduleId, companyId, workDayId);
    }

    @PutMapping("/{workDayId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable UUID appointmentScheduleId, @PathVariable UUID workDayId, @RequestBody WorkDayInput input) {
        var companyId = UUID.fromString("01a1848b-77ee-7198-b159-11541ac98112");
        appointmentScheduleApplicationService.changeWorkDay(appointmentScheduleId, companyId, workDayId, input);
    }

    @PutMapping("/{workDayId}/locked-times")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeLockedTime(@PathVariable UUID appointmentScheduleId,
                                 @PathVariable UUID workDayId,
                                 @RequestBody Set<LockedTimeInput> input) {
        var companyId = UUID.fromString("01a1848b-77ee-7198-b159-11541ac98112");
        appointmentScheduleApplicationService.changeLockedTime(appointmentScheduleId, workDayId, companyId, input);
    }

}
