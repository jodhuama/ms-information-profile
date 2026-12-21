package ofju.information.profile.exception;

import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import ofju.information.profile.dto.ErrorDtos.ExceptionDetail;

import java.time.DateTimeException;
import java.util.List;

import static ofju.information.profile.validation.ProfileRules.MSG_PATH_ID;

@Provider
public class ParameterFormatExceptionMapper implements ExceptionMapper<NotFoundException> {

    @Override
    public Response toResponse(NotFoundException e) {
        if (isConversionFailure(e.getCause())) {
            ApiException bad = ApiException.badRequest(MSG_PATH_ID, List.of(new ExceptionDetail(
                    "FORMATO_INVALIDO", MSG_PATH_ID, null, null)));
            return Response.status(400).type(MediaType.APPLICATION_JSON).entity(bad.toBody()).build();
        }
        return Response.status(404).build();
    }

    private static boolean isConversionFailure(Throwable cause) {
        return cause instanceof NumberFormatException
                || cause instanceof IllegalArgumentException
                || cause instanceof DateTimeException;
    }
}
