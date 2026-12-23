package ofju.information.profile.repository;

import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.ApplicationScoped;
import ofju.information.profile.constant.LegalBasisListType;
import ofju.information.profile.entity.LegalBasis;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class LegalBasisRepository implements PanacheRepositoryBase<LegalBasis, Long> {

    public List<LegalBasisRow> page(LegalBasisListType listType, Boolean active, int offset, int limit) {
        return find("select lb, ci.code from LegalBasis lb, CatalogItem ci where ci.id = lb.documentTypeId"
                        + filters(listType, active) + " order by lb.id", params(listType, active))
                .project(LegalBasisRow.class)
                .range(offset, offset + limit - 1)
                .list();
    }

    public long count(LegalBasisListType listType, Boolean active) {
        return count("from LegalBasis lb where 1 = 1" + filters(listType, active), params(listType, active));
    }

    private static String filters(LegalBasisListType listType, Boolean active) {
        return (listType == null ? "" : " and lb.listType = :listType")
                + (active == null ? "" : " and lb.activeIndicator = :active");
    }

    private static Map<String, Object> params(LegalBasisListType listType, Boolean active) {
        Map<String, Object> params = new HashMap<>();
        if (listType != null) {
            params.put("listType", listType.name());
        }
        if (active != null) {
            params.put("active", active);
        }
        return params;
    }
}
