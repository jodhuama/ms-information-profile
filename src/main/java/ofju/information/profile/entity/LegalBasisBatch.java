package ofju.information.profile.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.hibernate.Length;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "legal_basis_batch")
public class LegalBasisBatch extends AuditLog {

    @Id
    @Column(name = "batch_id")
    public UUID batchId;

    @Column(name = "list_type", nullable = false, length = 20)
    public String listType;

    @Column(name = "load_mode", nullable = false, length = 10)
    public String loadMode;

    @Column(name = "source_document_id", nullable = false)
    public UUID sourceDocumentId;

    @Column(name = "status", nullable = false, length = 15)
    public String status;

    @Column(name = "rows_total")
    public Integer rowsTotal;

    @Column(name = "rows_loaded")
    public Integer rowsLoaded;

    @Column(name = "rows_rejected")
    public Integer rowsRejected;

    @Column(name = "rejected_detail", length = Length.LONG32)
    public String rejectedDetail;

    @Column(name = "started_at", nullable = false)
    public LocalDateTime startedAt;

    @Column(name = "finished_at")
    public LocalDateTime finishedAt;

    @Column(name = "loaded_by", nullable = false, length = 20)
    public String loadedBy;
}
