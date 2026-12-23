package ofju.information.profile.exception;

import ofju.information.profile.dto.ErrorDtos;

import java.util.List;

public class ApiException extends RuntimeException {

    private final int status;
    private final String code;
    private final String errorType;
    private final List<ErrorDtos.ExceptionDetail> exceptionDetails;

    public ApiException(int status, String message, List<ErrorDtos.ExceptionDetail> exceptionDetails) {
        super(message);
        this.status = status;
        String[] classification = classify(status);
        this.code = classification[0];
        this.errorType = classification[1];
        this.exceptionDetails = exceptionDetails == null ? List.of() : List.copyOf(exceptionDetails);
    }

    public static ApiException badRequest(String message) {
        return new ApiException(400, message, List.of());
    }

    public static ApiException badRequest(String message, List<ErrorDtos.ExceptionDetail> details) {
        return new ApiException(400, message, details);
    }

    public static ApiException notFound(String message) {
        return new ApiException(404, message, List.of());
    }

    public static ApiException conflict(String message, List<ErrorDtos.ExceptionDetail> details) {
        return new ApiException(409, message, details);
    }

    public int status() {
        return status;
    }

    public String code() {
        return code;
    }

    public String errorType() {
        return errorType;
    }

    public List<ErrorDtos.ExceptionDetail> exceptionDetails() {
        return exceptionDetails;
    }

    public ErrorDtos.ApiException toBody() {
        return new ErrorDtos.ApiException(code, errorType, getMessage(), exceptionDetails);
    }

    private static String[] classify(int status) {
        return switch (status) {
            case 400 -> new String[]{"OJ0400", "BAD_REQUEST"};
            case 401 -> new String[]{"OJ0401", "UNAUTHORIZED"};
            case 404 -> new String[]{"OJ0404", "NOT_FOUND"};
            case 409 -> new String[]{"OJ0409", "CONFLICT"};
            case 504 -> new String[]{"OJ0504", "GATEWAY_TIMEOUT"};
            case 429 -> new String[]{"OJ0429", "TOO_MANY_REQUESTS"};
            default -> new String[]{"OJ0500", "INTERNAL_SERVER_ERROR"};
        };
    }
}
