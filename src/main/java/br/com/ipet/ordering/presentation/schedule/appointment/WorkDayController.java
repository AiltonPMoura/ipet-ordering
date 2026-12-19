package br.com.ipet.ordering.presentation.schedule.appointment;

import br.com.ipet.ordering.application.schedule.appointment.management.AppointmentScheduleApplicationService;
import br.com.ipet.ordering.application.schedule.appointment.management.LockedTimeInput;
import br.com.ipet.ordering.application.schedule.appointment.management.WorkDayInput;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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
        var companyId = UUID.fromString("01a28fe9-9ee2-723b-a98a-22a0ad56fd06");
        appointmentScheduleApplicationService.addWorkDay(appointmentScheduleId, companyId, input);
    }

    @DeleteMapping("/{workDayId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID appointmentScheduleId, @PathVariable UUID workDayId) {
        var companyId = UUID.fromString("01a28fe9-9ee2-723b-a98a-22a0ad56fd06");
        appointmentScheduleApplicationService.removeWorkDay(appointmentScheduleId, companyId, workDayId);
    }

    @PutMapping("/{workDayId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void update(@PathVariable UUID appointmentScheduleId, @PathVariable UUID workDayId, @RequestBody WorkDayInput input) {
        var companyId = UUID.fromString("01a28fe9-9ee2-723b-a98a-22a0ad56fd06");
        appointmentScheduleApplicationService.changeWorkDay(appointmentScheduleId, companyId, workDayId, input);
    }

    @PutMapping("/{workDayId}/locked-times")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void changeLockedTime(@PathVariable UUID appointmentScheduleId,
                                 @PathVariable UUID workDayId,
                                 @RequestBody Set<LockedTimeInput> input) {
        var companyId = UUID.fromString("01a28fe9-9ee2-723b-a98a-22a0ad56fd06");
        appointmentScheduleApplicationService.changeLockedTime(appointmentScheduleId, workDayId, companyId, input);
    }

}
