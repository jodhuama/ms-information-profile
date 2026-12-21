package ofju.information.profile.dto;

import java.util.List;

public final class ErrorDtos {

    private ErrorDtos() {
    }

    public record ApiException(String code, String errorType, String description,
                               List<ExceptionDetail> exceptionDetails) {
    }

    public record ExceptionDetail(String code, String description, String path, String url) {
    }
}
