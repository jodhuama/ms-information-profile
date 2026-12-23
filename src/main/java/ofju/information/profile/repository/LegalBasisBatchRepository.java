package ofju.information.profile.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import ofju.information.profile.entity.LegalBasisBatch;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@ApplicationScoped
public class LegalBasisBatchRepository implements PanacheRepositoryBase<LegalBasisBatch, UUID> {

    public boolean existsInProgress(String listType) {
        return count("listType = ?1 and status = ?2", listType, "EN_PROCESO") > 0;
    }

    public List<LegalBasisBatch> inProgressSince(String listType, LocalDateTime limit) {
        return list("listType = ?1 and status = ?2 and startedAt < ?3", listType, "EN_PROCESO", limit);
    }
}
