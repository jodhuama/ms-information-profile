package ofju.information.profile.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import ofju.information.profile.dto.ErrorDtos.ExceptionDetail;
import ofju.information.profile.exception.ApiException;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static ofju.information.profile.validation.ProfileRules.MSG_FILE_NOT_BULK;
import static ofju.information.profile.validation.ProfileRules.MSG_FILE_NOT_FOUND;
import static ofju.information.profile.validation.ProfileRules.MSG_FILE_NOT_READY;

@ApplicationScoped
public class DocumentDirectoryClient implements BulkFileGateway {

    @ConfigProperty(name = "ofju.document-directory.url")
    Optional<String> baseUrl;

    @Inject
    ObjectMapper mapper;

    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();

    @Override
    public void requireReady(UUID documentDirectoryId) {
        JsonNode document = fetch(documentDirectoryId);
        if (!"CARGA_MASIVA".equals(document.path("documentType").asString(null))) {
            throw ApiException.badRequest(MSG_FILE_NOT_BULK, List.of(
                    new ExceptionDetail("TIPO_DOCUMENTO_INVALIDO", MSG_FILE_NOT_BULK, "documentDirectoryId", null)));
        }
        if (!"CIFRADO".equals(document.path("status").asString(null)) || !document.path("activeIndicator").asBoolean(false)) {
            throw ApiException.conflict(MSG_FILE_NOT_READY, List.of(
                    new ExceptionDetail("ARCHIVO_NO_DISPONIBLE", MSG_FILE_NOT_READY, "documentDirectoryId", null)));
        }
    }

    private JsonNode fetch(UUID documentDirectoryId) {
        String base = baseUrl.filter(url -> !url.isBlank())
                .orElseThrow(() -> unavailable("falta configurar ofju.document-directory.url"));
        URI uri = URI.create(base.replaceAll("/+$", "") + "/documents-directory/" + documentDirectoryId + "/retrieve");
        try {
            HttpResponse<String> response = http.send(
                    HttpRequest.newBuilder(uri).timeout(Duration.ofSeconds(10)).GET().build(),
                    HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 404) {
                throw ApiException.notFound(MSG_FILE_NOT_FOUND);
            }
            if (response.statusCode() != 200) {
                throw unavailable("respondió " + response.statusCode());
            }
            return mapper.readTree(response.body());
        } catch (IOException e) {
            throw unavailable("sin conexión");
        } catch (JacksonException e) {
            throw unavailable("respuesta no válida");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable("consulta interrumpida");
        }
    }

    private static ApiException unavailable(String cause) {
        return new ApiException(504, "No se pudo consultar el archivo en Document Directory: " + cause + ".", List.of());
    }
}
