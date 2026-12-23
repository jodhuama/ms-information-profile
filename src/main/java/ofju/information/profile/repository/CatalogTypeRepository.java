package ofju.information.profile.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import ofju.information.profile.entity.CatalogType;

import java.util.Optional;

@ApplicationScoped
public class CatalogTypeRepository implements PanacheRepositoryBase<CatalogType, Integer> {

    public Optional<CatalogType> findByCode(String code) {
        return find("code", code).firstResultOptional();
    }
}
