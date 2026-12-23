package ofju.information.profile.storage;

import java.util.UUID;

public interface LoadNoticeGateway {

    void publish(UUID batchId);
}
