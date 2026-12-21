package ofju.information.profile.security;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.core.HttpHeaders;

@RequestScoped
public class CurrentUser {

    public static final String HEADER = "X-User-Id";
    public static final String SYSTEM = "SYSTEM";

    @Inject
    HttpHeaders headers;

    public String id() {
        String value = headers.getHeaderString(HEADER);
        if (value == null || value.isBlank()) {
            return SYSTEM;
        }
        String trimmed = value.trim();
        return trimmed.length() > 20 ? trimmed.substring(0, 20) : trimmed;
    }
}
