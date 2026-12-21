package ofju.information.profile.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import ofju.information.profile.constant.LegalBasisListType;
import ofju.information.profile.entity.LegalBasis;

import java.util.List;

@ApplicationScoped
public class LegalBasisRepository {

    @Inject
    EntityManager em;

    public List<Object[]> page(LegalBasisListType listType, Boolean active, int offset, int limit) {
        TypedQuery<Object[]> query = em.createQuery(
                "select lb, ci.code from LegalBasis lb, CatalogItem ci where ci.id = lb.documentTypeId"
                        + filters(listType, active) + " order by lb.id", Object[].class);
        bind(query, listType, active);
        query.setFirstResult(offset);
        query.setMaxResults(limit);
        return query.getResultList();
    }

    public long count(LegalBasisListType listType, Boolean active) {
        TypedQuery<Long> query = em.createQuery(
                "select count(lb) from LegalBasis lb where 1 = 1" + filters(listType, active), Long.class);
        bind(query, listType, active);
        return query.getSingleResult();
    }

    private static String filters(LegalBasisListType listType, Boolean active) {
        StringBuilder q = new StringBuilder();
        if (listType != null) {
            q.append(" and lb.listType = :listType");
        }
        if (active != null) {
            q.append(" and lb.activeIndicator = :active");
        }
        return q.toString();
    }

    private static void bind(TypedQuery<?> query, LegalBasisListType listType, Boolean active) {
        if (listType != null) {
            query.setParameter("listType", listType.name());
        }
        if (active != null) {
            query.setParameter("active", active);
        }
    }
}
