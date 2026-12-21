package ofju.information.profile.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import ofju.information.profile.entity.NonWorkingDay;

import java.time.LocalDate;

@ApplicationScoped
public class NonWorkingDayRepository {

    @Inject
    EntityManager em;

    public NonWorkingDay findByDate(LocalDate date) {
        return em.find(NonWorkingDay.class, date);
    }

    public void save(NonWorkingDay day) {
        em.persist(day);
    }
}
