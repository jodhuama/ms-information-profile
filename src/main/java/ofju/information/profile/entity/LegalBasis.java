package ofju.information.profile.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "legal_basis")
public class LegalBasis extends AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "legal_basis_id")
    public Long id;

    @Column(name = "list_type", nullable = false, length = 20)
    public String listType;

    @Column(name = "document_type_id", nullable = false)
    public Long documentTypeId;

    @Column(name = "document_number", nullable = false, length = 20)
    public String documentNumber;

    @Column(name = "document_hash", nullable = false, length = 32)
    public byte[] documentHash;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "document_last4", nullable = false, length = 4)
    public String documentLast4;

    @Column(name = "full_name", length = 300)
    public String fullName;

    @Column(name = "reason", length = 300)
    public String reason;
    @Column(name = "batch_id", nullable = false)
    public UUID batchId;

    @Column(name = "loaded_at", nullable = false)
    public LocalDateTime loadedAt;
}
