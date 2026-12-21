package ofju.information.profile.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import ofju.information.profile.entity.LegalBasisBatch;

import java.util.UUID;

@ApplicationScoped
public class LegalBasisBatchRepository implements PanacheRepositoryBase<LegalBasisBatch, UUID> {

    public boolean existsInProgress(String listType) {
        return count("listType = ?1 and status = ?2", listType, "EN_PROCESO") > 0;
    }
}
