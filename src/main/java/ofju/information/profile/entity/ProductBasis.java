package ofju.information.profile.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import org.hibernate.Length;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "product_basis", indexes = {
        @Index(name = "ix_product_basis_document", columnList = "base_type, document_hash"),
        @Index(name = "ix_product_basis_holder", columnList = "base_type, holder_key"),
        @Index(name = "ix_product_basis_product", columnList = "base_type, product_number")})
public class ProductBasis extends AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "product_basis_id")
    public Long id;

    @Column(name = "base_type", nullable = false, length = 20)
    public String baseType;

    @Column(name = "record_hash", nullable = false, length = 32)
    public byte[] recordHash;

    @Column(name = "product_number", length = 60)
    public String productNumber;

    @Column(name = "commercial_number", length = 60)
    public String commercialNumber;

    @Column(name = "product_name", length = 300)
    public String productName;

    @Column(name = "document_type_id")
    public Long documentTypeId;

    @Column(name = "document_number", length = 20)
    public String documentNumber;

    @Column(name = "document_hash", length = 32)
    public byte[] documentHash;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "document_last4", length = 4)
    public String documentLast4;

    @Column(name = "holder_name", length = 300)
    public String holderName;

    @Column(name = "holder_key", length = 300)
    public String holderKey;

    @Column(name = "source_status", length = 100)
    public String sourceStatus;

    @Column(name = "detail", length = Length.LONG32)
    public String detail;

    @Column(name = "batch_id", nullable = false)
    public UUID batchId;

    @Column(name = "loaded_at", nullable = false)
    public LocalDateTime loadedAt;
}
