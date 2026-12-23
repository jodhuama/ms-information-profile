package ofju.information.profile.client;

import java.util.UUID;

public interface BulkFileGateway {

    void requireReady(UUID documentDirectoryId);
}
