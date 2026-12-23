package ofju.information.profile.entity;

import io.quarkus.arc.Arc;
import io.quarkus.arc.ArcContainer;
import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import ofju.information.profile.security.CurrentUser;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@MappedSuperclass
public abstract class AuditLog {

    @Column(name = "created_at", nullable = false)
    public LocalDateTime createdAt;

    @Column(name = "created_by", nullable = false, length = 20)
    public String createdBy;

    @Column(name = "updated_at", nullable = false)
    public LocalDateTime updatedAt;

    @Column(name = "updated_by", nullable = false, length = 20)
    public String updatedBy;

    @Column(name = "active_indicator", nullable = false)
    public boolean activeIndicator = true;

    @PrePersist
    void stampCreation() {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        String actor = actorOrSystem();
        if (createdAt == null) {
            createdAt = now;
        }
        if (createdBy == null) {
            createdBy = actor;
        }
        if (updatedAt == null) {
            updatedAt = createdAt;
        }
        if (updatedBy == null) {
            updatedBy = createdBy;
        }
    }

    @PreUpdate
    void stampModification() {
        updatedAt = LocalDateTime.now(ZoneOffset.UTC);
        String actor = requestActor();
        if (actor != null) {
            updatedBy = actor;
        }
    }

    static String actorOrSystem() {
        String actor = requestActor();
        return actor != null ? actor : CurrentUser.SYSTEM;
    }

    static String requestActor() {
        ArcContainer container = Arc.container();
        if (container != null && container.requestContext().isActive()) {
            return container.instance(CurrentUser.class).get().id();
        }
        return null;
    }
}
