package ofju.information.profile.storage;

import com.azure.core.util.BinaryData;
import com.azure.identity.DefaultAzureCredentialBuilder;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import com.azure.storage.common.policy.RequestRetryOptions;
import com.azure.storage.common.policy.RetryPolicyType;
import jakarta.enterprise.context.ApplicationScoped;
import ofju.information.profile.exception.ApiException;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ApplicationScoped
public class BlobLoadNoticeGateway implements LoadNoticeGateway {

    private static final Logger LOG = Logger.getLogger(BlobLoadNoticeGateway.class);

    @ConfigProperty(name = "ofju.storage.account-url")
    Optional<String> accountUrl;

    @ConfigProperty(name = "ofju.storage.local-connection")
    Optional<String> localConnection;

    @ConfigProperty(name = "ofju.storage.legal-basis-container")
    String containerName;

    private volatile BlobContainerClient container;

    @Override
    public void publish(UUID batchId) {
        try {
            container().getBlobClient(batchId.toString()).upload(BinaryData.fromString(batchId.toString()));
        } catch (RuntimeException e) {
            LOG.errorf(e, "No se pudo publicar el aviso del lote %s", batchId);
            throw new ApiException(504, "No se pudo iniciar la carga: el almacenamiento no está disponible.", List.of());
        }
    }

    private BlobContainerClient container() {
        if (container == null) {
            Optional<String> local = localConnection.filter(c -> !c.isBlank());
            BlobServiceClientBuilder builder = new BlobServiceClientBuilder()
                    .retryOptions(new RequestRetryOptions(RetryPolicyType.FIXED, 2, 10, 500L, 500L, null));
            if (local.isPresent()) {
                builder.connectionString(local.get());
            } else {
                builder.endpoint(accountUrl.filter(u -> !u.isBlank())
                                .orElseThrow(() -> new IllegalStateException("Falta configurar ofju.storage.account-url")))
                        .credential(new DefaultAzureCredentialBuilder().build());
            }
            BlobContainerClient client = builder.buildClient().getBlobContainerClient(containerName);
            if (local.isPresent()) {
                client.createIfNotExists();
            }
            container = client;
        }
        return container;
    }
}
