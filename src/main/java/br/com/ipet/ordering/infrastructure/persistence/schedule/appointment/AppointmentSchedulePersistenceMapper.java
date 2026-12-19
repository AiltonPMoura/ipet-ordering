package br.com.ipet.ordering.infrastructure.persistence.schedule.appointment;

import br.com.ipet.ordering.domain.model.schedule.LockedDate;
import br.com.ipet.ordering.domain.model.schedule.appointment.AppointmentSchedule;
import br.com.ipet.ordering.domain.model.schedule.appointment.AppointmentWorkDay;
import br.com.ipet.ordering.domain.model.schedule.appointment.LockedTime;
import br.com.ipet.ordering.infrastructure.persistence.company.CompanyPersistenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AppointmentSchedulePersistenceMapper {

    private final CompanyPersistenceRepository companyPersistenceRepository;

    public AppointmentSchedulePersistenceEntity fromDomain(AppointmentSchedule appointmentSchedule) {
        return this.merge(new AppointmentSchedulePersistenceEntity(), appointmentSchedule);
    }

    public AppointmentSchedulePersistenceEntity merge(AppointmentSchedulePersistenceEntity appointmentSchedulePersistence,
                                                      AppointmentSchedule appointmentSchedule) {
        appointmentSchedulePersistence.setId(appointmentSchedule.id().value());
        appointmentSchedulePersistence.setCompany(companyPersistenceRepository.getReferenceById(appointmentSchedule.companyId().value()));
        appointmentSchedulePersistence.setCategory(appointmentSchedule.category().name());
        appointmentSchedulePersistence.setStatus(appointmentSchedule.status().name());
        appointmentSchedulePersistence.setCreatedAt(appointmentSchedule.createdAt());
        this.mergeWorkDays(appointmentSchedulePersistence, appointmentSchedule);
        this.mergeLockedDates(appointmentSchedulePersistence, appointmentSchedule);
        appointmentSchedulePersistence.addEvents(appointmentSchedule.domainEvents());
        return appointmentSchedulePersistence;
    }

    private void mergeWorkDays(AppointmentSchedulePersistenceEntity appointmentSchedulePersistence,
                               AppointmentSchedule appointmentSchedule) {
        var workDaysPersistence = appointmentSchedulePersistence.getWorkDays();
        var workDays = appointmentSchedule.workDays();

        if (workDaysPersistence.isEmpty()) {
            this.addNewWorkDays(workDaysPersistence, workDays, appointmentSchedulePersistence);
        } else {
            this.removeMissingWorkDays(workDaysPersistence, workDays);
            this.updateWorkDays(workDaysPersistence, workDays, appointmentSchedulePersistence);
        }
    }

    private void addNewWorkDays(Set<AppointmentWorkDayPersistenceEntity> workDaysPersistence,
                                Set<AppointmentWorkDay> workDays,
                                AppointmentSchedulePersistenceEntity appointmentSchedulePersistence) {
        workDays.forEach(workDay -> {
            var workDayPersistence = this.fromDomainWorkDay(workDay);
            workDayPersistence.setAppointmentSchedule(appointmentSchedulePersistence);
            workDaysPersistence.add(workDayPersistence);
        });
    }

    private void updateWorkDays(Set<AppointmentWorkDayPersistenceEntity> workDaysPersistence,
                                Set<AppointmentWorkDay> workDays,
                                AppointmentSchedulePersistenceEntity appointmentSchedulePersistence) {
        var workDaysPersistenceMap = workDaysPersistence.stream()
                .collect(Collectors.toMap(AppointmentWorkDayPersistenceEntity::getId, workDayPersistence -> workDayPersistence));

        workDays.forEach(workDay -> {
            var workDayPersistence = Optional.ofNullable(workDaysPersistenceMap.get(workDay.id().value()))
                    .map(persistence -> this.mergeWorkDay(persistence, workDay))
                    .orElseGet(() -> this.fromDomainWorkDay(workDay));

            workDayPersistence.setAppointmentSchedule(appointmentSchedulePersistence);
            workDaysPersistence.add(workDayPersistence);
        });
    }

    private void removeMissingWorkDays(Set<AppointmentWorkDayPersistenceEntity> workDaysPersistence,
                                      Set<AppointmentWorkDay> workDays) {
        var workDayIds = workDays.stream()
                .map(workDay -> workDay.id().value())
                .collect(Collectors.toSet());

        workDaysPersistence.removeIf(workDay -> !workDayIds.contains(workDay.getId()));
    }

    private AppointmentWorkDayPersistenceEntity fromDomainWorkDay(AppointmentWorkDay appointmentWorkDay) {
        return this.mergeWorkDay(new AppointmentWorkDayPersistenceEntity(), appointmentWorkDay);
    }

    private AppointmentWorkDayPersistenceEntity mergeWorkDay(AppointmentWorkDayPersistenceEntity workDayPersistence,
                                                             AppointmentWorkDay appointmentWorkDay) {
        workDayPersistence.setId(appointmentWorkDay.id().value());
        workDayPersistence.setDayOfWeek(appointmentWorkDay.dayOfWeek());
        workDayPersistence.setStartTime(appointmentWorkDay.workingHours().startTime());
        workDayPersistence.setEndTime(appointmentWorkDay.workingHours().endTime());
        this.mergeLockedTimes(workDayPersistence, appointmentWorkDay);
        return workDayPersistence;
    }

    private void mergeLockedDates(AppointmentSchedulePersistenceEntity appointmentSchedulePersistence,
                                  AppointmentSchedule appointmentSchedule) {
        var lockedDatesPersistence = appointmentSchedulePersistence.getLockedDates();

        lockedDatesPersistence.clear();

        lockedDatesPersistence.addAll(appointmentSchedule.lockedDates().stream()
                .map(LockedDate::date)
                .collect(Collectors.toSet()));
    }

    private void mergeLockedTimes(AppointmentWorkDayPersistenceEntity workDayPersistence,
                                  AppointmentWorkDay appointmentWorkDay) {

        var persistenceLockedTimes = workDayPersistence.getLockedTimeSlots();

        persistenceLockedTimes.clear();

        persistenceLockedTimes.addAll(appointmentWorkDay.lockedTimes().stream()
                .map(this::toLockedTimeEmbeddable)
                .collect(Collectors.toSet()));
    }

    private LockedTimeSlotEmbeddable toLockedTimeEmbeddable(LockedTime lockedTime) {
        return new LockedTimeSlotEmbeddable(lockedTime.startTime(), lockedTime.endTime());
    }

}
