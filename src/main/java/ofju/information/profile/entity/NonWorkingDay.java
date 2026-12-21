package ofju.information.profile.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

@Entity
@Table(name = "non_working_day")
public class NonWorkingDay extends AuditLog {

    @Id
    @Column(name = "calendar_date")
    public LocalDate date;

    @Column(name = "day_type", nullable = false, length = 20)
    public String dayType;

    @Column(name = "description", nullable = false, length = 120)
    public String description;
}
