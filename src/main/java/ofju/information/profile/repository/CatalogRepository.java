package ofju.information.profile.repository;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.persistence.EntityManager;
import ofju.information.profile.entity.CatalogItem;
import ofju.information.profile.entity.CatalogType;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class CatalogRepository {

    @Inject
    EntityManager em;

    public List<CatalogItem> activeItems(String catalogTypeCode) {
        return em.createQuery(
                        "select ci from CatalogItem ci, CatalogType ct where ci.catalogTypeId = ct.id"
                                + " and ct.code = :code and ci.activeIndicator = true order by ci.sortOrder",
                        CatalogItem.class)
                .setParameter("code", catalogTypeCode)
                .getResultList();
    }

    public Optional<CatalogType> typeByCode(String code) {
        return em.createQuery("select ct from CatalogType ct where ct.code = :code", CatalogType.class)
                .setParameter("code", code)
                .getResultStream()
                .findFirst();
    }

    public CatalogType typeById(Integer id) {
        return em.find(CatalogType.class, id);
    }

    public CatalogItem findItem(Long id) {
        return em.find(CatalogItem.class, id);
    }

    public boolean codeExists(Integer catalogTypeId, String code) {
        return em.createQuery("select count(ci) from CatalogItem ci where ci.catalogTypeId = :type and ci.code = :code",
                        Long.class)
                .setParameter("type", catalogTypeId)
                .setParameter("code", code)
                .getSingleResult() > 0;
    }

    public boolean valueExists(Integer catalogTypeId, String value) {
        return em.createQuery("select count(ci) from CatalogItem ci where ci.catalogTypeId = :type"
                                + " and lower(trim(ci.value)) = lower(:value)", Long.class)
                .setParameter("type", catalogTypeId)
                .setParameter("value", value.trim())
                .getSingleResult() > 0;
    }

    public List<CatalogItem> page(String catalogTypeCode, Boolean active, int offset, int limit) {
        var query = em.createQuery("select ci from CatalogItem ci, CatalogType ct where ci.catalogTypeId = ct.id"
                        + " and ct.code = :code" + filter(active) + " order by ci.sortOrder, ci.id", CatalogItem.class)
                .setParameter("code", catalogTypeCode);
        if (active != null) {
            query.setParameter("active", active);
        }
        return query.setFirstResult(offset).setMaxResults(limit).getResultList();
    }

    public long count(String catalogTypeCode, Boolean active) {
        var query = em.createQuery("select count(ci) from CatalogItem ci, CatalogType ct where ci.catalogTypeId = ct.id"
                        + " and ct.code = :code" + filter(active), Long.class)
                .setParameter("code", catalogTypeCode);
        if (active != null) {
            query.setParameter("active", active);
        }
        return query.getSingleResult();
    }

    public void save(CatalogItem item) {
        em.persist(item);
    }

    private static String filter(Boolean active) {
        return active == null ? "" : " and ci.activeIndicator = :active";
    }
}
