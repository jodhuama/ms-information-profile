package ofju.information.profile.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "catalog_type")
public class CatalogType extends AuditLog {

    @Id
    @Column(name = "catalog_type_id")
    public Integer id;

    @Column(name = "code", nullable = false, length = 40)
    public String code;

    @Column(name = "name", nullable = false, length = 120)
    public String name;

    @Column(name = "group_name", nullable = false, length = 60)
    public String groupName;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "kind", nullable = false, length = 1)
    public String kind;
}
