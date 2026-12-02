package br.com.ipet.ordering.application.schedule.appointment.management;

import br.com.ipet.ordering.domain.model.commons.id.CompanyId;
import br.com.ipet.ordering.domain.model.commons.id.ScheduleId;
import br.com.ipet.ordering.domain.model.schedule.LockedDate;
import br.com.ipet.ordering.domain.model.schedule.ScheduleNotFoundException;
import br.com.ipet.ordering.domain.model.schedule.appointment.AppointmentCategory;
import br.com.ipet.ordering.domain.model.schedule.appointment.AppointmentScheduleActivationService;
import br.com.ipet.ordering.domain.model.schedule.appointment.AppointmentSchedule;
import br.com.ipet.ordering.domain.model.schedule.appointment.AppointmentScheduleRegistrationService;
import br.com.ipet.ordering.domain.model.schedule.appointment.AppointmentSchedules;
import br.com.ipet.ordering.domain.model.schedule.appointment.AppointmentWorkDayId;
import br.com.ipet.ordering.domain.model.schedule.appointment.LockedTime;
import br.com.ipet.ordering.domain.model.schedule.appointment.WorkingHours;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

import static br.com.ipet.ordering.domain.model.FieldValidator.requiresNonNull;


@Service
@RequiredArgsConstructor
@Transactional
public class AppointmentScheduleApplicationService {

    private final AppointmentScheduleRegistrationService appointmentScheduleRegistrationService;
    private final AppointmentScheduleActivationService appointmentScheduleActivationService;
    private final AppointmentSchedules appointmentSchedules;

    public UUID create(AppointmentScheduleInput input, UUID companyId) {
        requiresNonNull("input", input);
        requiresNonNull("companyId", companyId);

        var appointmentSchedule = appointmentScheduleRegistrationService.register(
                new CompanyId(companyId),
                AppointmentCategory.valueOf(input.category().name())
        );

        appointmentSchedules.add(appointmentSchedule);

        return appointmentSchedule.id().value();
    }

    public void addLockedDates(UUID scheduleId, UUID companyId, Set<LocalDate> dates) {
        requiresNonNull("dates", dates);
        requiresNonNull("companyId", companyId);

        var appointmentSchedule = this.findAppointmentSchedule(scheduleId);
        var lockedDates = this.buildLockedDates(dates);
        appointmentSchedule.addLockedDates(lockedDates, new CompanyId(companyId));

        appointmentSchedules.add(appointmentSchedule);
    }

    public void removeLockedDates(UUID scheduleId, UUID companyId, Set<LocalDate> dates) {
        requiresNonNull("dates", dates);
        requiresNonNull("companyId", companyId);

        var appointmentSchedule = this.findAppointmentSchedule(scheduleId);
        var lockedDates = this.buildLockedDates(dates);
        appointmentSchedule.removeLockedDates(lockedDates, new CompanyId(companyId));

        appointmentSchedules.add(appointmentSchedule);
    }

    public void addWorkDay(UUID scheduleId, UUID companyId, WorkDayInput input) {
        requiresNonNull("input", input);
        requiresNonNull("companyId", companyId);

        var appointmentSchedule = this.findAppointmentSchedule(scheduleId);
        appointmentSchedule.addWorkDay(input.dayOfWeek(), new WorkingHours(input.startTime(), input.endTime()), new CompanyId(companyId));

        appointmentSchedules.add(appointmentSchedule);
    }

    public void removeWorkDay(UUID scheduleId, UUID companyId, UUID workDayId) {
        requiresNonNull("workDayId", workDayId);
        requiresNonNull("companyId", companyId);

        var appointmentSchedule = this.findAppointmentSchedule(scheduleId);
        appointmentSchedule.removeWorkDay(new AppointmentWorkDayId(workDayId), new CompanyId(companyId));

        appointmentSchedules.add(appointmentSchedule);
    }

    public void updateWorkDay(UUID scheduleId, UUID companyId, UUID workDayId, WorkDayInput input) {
        requiresNonNull("workDayId", workDayId);
        requiresNonNull("input", input);
        requiresNonNull("companyId", companyId);

        var appointmentSchedule = this.findAppointmentSchedule(scheduleId);
        appointmentSchedule.changeWorkDayOfWeek(new AppointmentWorkDayId(workDayId), input.dayOfWeek(), new CompanyId(companyId));
        appointmentSchedule.changeWorkDayHours(new AppointmentWorkDayId(workDayId), new WorkingHours(input.startTime(), input.endTime()), new CompanyId(companyId));

        appointmentSchedules.add(appointmentSchedule);
    }

    public void changeLockedTime(UUID scheduleId, UUID workDayId, UUID companyId, Set<LockedTimeInput> inputs) {
        requiresNonNull("inputs", inputs);
        requiresNonNull("companyId", companyId);

        var appointmentSchedule = this.findAppointmentSchedule(scheduleId);

        var lockedTimeSlots = inputs.stream()
                .map(input -> new LockedTime(input.startTime(), input.endTime()))
                .collect(Collectors.toSet());

        appointmentSchedule.changeWorkDayLockedTime(
                new AppointmentWorkDayId(workDayId),
                lockedTimeSlots,
                new CompanyId(companyId)
        );

        appointmentSchedules.add(appointmentSchedule);
    }

    public void activate(UUID scheduleId, UUID companyId) {
        var appointmentSchedule = this.findAppointmentSchedule(scheduleId);
        appointmentScheduleActivationService.activate(appointmentSchedule, new CompanyId(companyId));
        appointmentSchedules.add(appointmentSchedule);
    }

    public void deactivate(UUID scheduleId, UUID companyId) {
        var appointmentSchedule = this.findAppointmentSchedule(scheduleId);
        appointmentSchedule.deactivate(new CompanyId(companyId));
        appointmentSchedules.add(appointmentSchedule);
    }

    private AppointmentSchedule findAppointmentSchedule(UUID scheduleId) {
        requiresNonNull("scheduleId", scheduleId);

        return appointmentSchedules.ofId(new ScheduleId(scheduleId))
                .orElseThrow(() -> new ScheduleNotFoundException("Schedule not found"));
    }

    private Set<LockedDate> buildLockedDates(Set<LocalDate> dates) {
        return dates.stream()
                .map(LockedDate::new)
                .collect(Collectors.toSet());
    }

}
