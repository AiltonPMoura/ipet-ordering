package br.com.ipet.ordering.presentation.schedule.appointment;

import br.com.ipet.ordering.application.schedule.appointment.management.AppointmentScheduleApplicationService;
import br.com.ipet.ordering.application.schedule.appointment.management.AppointmentScheduleInput;
import br.com.ipet.ordering.application.schedule.appointment.query.AppointmentScheduleAvailabilityFilter;
import br.com.ipet.ordering.application.schedule.appointment.query.AppointmentScheduleDetailOutput;
import br.com.ipet.ordering.application.schedule.appointment.query.AppointmentScheduleQueryService;
import br.com.ipet.ordering.domain.model.commons.id.CompanyId;
import br.com.ipet.ordering.domain.model.schedule.ScheduleAvailabilityOutput;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

@RestController
@RequestMapping("/v1/appointment-schedules")
@RequiredArgsConstructor
public class AppointmentScheduleController {

    private final AppointmentScheduleApplicationService applicationService;
    private final AppointmentScheduleQueryService queryService;

    @PostMapping
    public ResponseEntity<Void> create(@RequestBody AppointmentScheduleInput input) {
        var companyId = UUID.fromString("01a1848b-77ee-7198-b159-11541ac98112");
        var appointmentScheduleId = applicationService.create(input, companyId);

        var url = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{appointmentScheduleId}")
                .buildAndExpand(appointmentScheduleId)
                .toUri();

        return ResponseEntity.created(url).build();
    }

    @PostMapping("/{appointmentScheduleId}/locked-dates")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addLockedDates(@PathVariable UUID appointmentScheduleId, @RequestBody Set<LocalDate> lockedDates) {
        var companyId = UUID.fromString("01a1848b-77ee-7198-b159-11541ac98112");
        applicationService.addLockedDates(appointmentScheduleId, companyId, lockedDates);
    }

    @DeleteMapping("/{appointmentScheduleId}/locked-dates")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeLockedDates(@PathVariable UUID appointmentScheduleId, @RequestBody Set<LocalDate> lockedDates) {
        var companyId = UUID.fromString("01a1848b-77ee-7198-b159-11541ac98112");
        applicationService.removeLockedDates(appointmentScheduleId, companyId, lockedDates);
    }

    @GetMapping("/{appointmentScheduleId}")
    public AppointmentScheduleDetailOutput findById(@PathVariable UUID appointmentScheduleId) {
        return queryService.findById(appointmentScheduleId);
    }

    @PostMapping("/availability")
    public ScheduleAvailabilityOutput findScheduleAvailability(@RequestBody AppointmentScheduleAvailabilityFilter filter) {
        var companyId = UUID.fromString("01a1848b-77ee-7198-b159-11541ac98112");
        return queryService.findScheduleAvailability(companyId, filter);
    }

    @PostMapping("/{appointmentScheduleId}/activate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void activate(@PathVariable UUID appointmentScheduleId) {
        var companyId = UUID.fromString("01a1848b-77ee-7198-b159-11541ac98112");
        applicationService.activate(appointmentScheduleId, companyId);
    }

    @PostMapping("/{appointmentScheduleId}/deactivate")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivate(@PathVariable UUID appointmentScheduleId) {
        var companyId = UUID.fromString("01a1848b-77ee-7198-b159-11541ac98112");
        applicationService.deactivate(appointmentScheduleId, companyId);
    }

}
