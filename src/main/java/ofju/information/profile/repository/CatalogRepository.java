package ofju.information.profile.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;
import io.quarkus.panache.common.Sort;
import jakarta.enterprise.context.ApplicationScoped;
import ofju.information.profile.entity.CatalogItem;

import java.util.List;

@ApplicationScoped
public class CatalogRepository implements PanacheRepositoryBase<CatalogItem, Long> {

    private static final String OF_TYPE = "catalogTypeId in (select ct.id from CatalogType ct where ct.code = :code)";

    public List<CatalogItem> activeItems(String catalogTypeCode) {
        return list(filter(true), Sort.by("sortOrder"), params(catalogTypeCode, true));
    }

    public boolean codeExists(Integer catalogTypeId, String code) {
        return count("catalogTypeId = ?1 and code = ?2", catalogTypeId, code) > 0;
    }

    public boolean valueExists(Integer catalogTypeId, String value) {
        return count("catalogTypeId = ?1 and lower(trim(value)) = lower(?2)", catalogTypeId, value.trim()) > 0;
    }

    public List<CatalogItem> page(String catalogTypeCode, Boolean active, int offset, int limit) {
        return find(filter(active), Sort.by("sortOrder", "id"), params(catalogTypeCode, active))
                .range(offset, offset + limit - 1)
                .list();
    }

    public long count(String catalogTypeCode, Boolean active) {
        return count(filter(active), params(catalogTypeCode, active));
    }

    private static String filter(Boolean active) {
        return active == null ? OF_TYPE : OF_TYPE + " and activeIndicator = :active";
    }

    private static Parameters params(String catalogTypeCode, Boolean active) {
        Parameters params = Parameters.with("code", catalogTypeCode);
        return active == null ? params : params.and("active", active);
    }
}
