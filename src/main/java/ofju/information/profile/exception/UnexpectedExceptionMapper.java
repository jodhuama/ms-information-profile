package ofju.information.profile.exception;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import ofju.information.profile.dto.ErrorDtos;
import org.jboss.logging.Logger;

import java.util.List;

@Provider
public class UnexpectedExceptionMapper implements ExceptionMapper<RuntimeException> {

    private static final Logger LOG = Logger.getLogger(UnexpectedExceptionMapper.class);

    @Override
    public Response toResponse(RuntimeException e) {
        if (e instanceof WebApplicationException web && web.getResponse() != null) {
            return web.getResponse();
        }
        LOG.error("Error no controlado en ms-information-profile", e);
        return Response.status(500).type(MediaType.APPLICATION_JSON)
                .entity(new ErrorDtos.ApiException("OJ0500", "INTERNAL_SERVER_ERROR",
                        "Error interno del servicio.", List.of()))
                .build();
    }
}
