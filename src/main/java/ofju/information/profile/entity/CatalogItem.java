package ofju.information.profile.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "catalog_item")
public class CatalogItem extends AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "catalog_item_id")
    public Long id;

    @Column(name = "catalog_type_id", nullable = false)
    public Integer catalogTypeId;

    @Column(name = "code", nullable = false, length = 60)
    public String code;

    @Column(name = "value", nullable = false, length = 250)
    public String value;

    @Column(name = "sort_order", nullable = false)
    public int sortOrder;
}
