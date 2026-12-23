package ofju.information.profile.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import ofju.information.profile.entity.NonWorkingDay;

import java.time.LocalDate;

@ApplicationScoped
public class NonWorkingDayRepository implements PanacheRepositoryBase<NonWorkingDay, LocalDate> {
}
