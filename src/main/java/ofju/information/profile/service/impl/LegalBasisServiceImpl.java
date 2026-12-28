package ofju.information.profile.service.impl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import ofju.information.profile.client.BulkFileGateway;
import ofju.information.profile.constant.BatchStatus;
import ofju.information.profile.constant.LegalBasisListType;
import ofju.information.profile.constant.LoadMode;
import ofju.information.profile.constant.ProductBasisType;
import ofju.information.profile.dto.ErrorDtos.ExceptionDetail;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadRequest;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadResponse;
import ofju.information.profile.dto.InformationProfileDtos.LegalBasisPage;
import ofju.information.profile.dto.InformationProfileDtos.LegalBasisView;
import ofju.information.profile.dto.InformationProfileDtos.Pagination;
import ofju.information.profile.entity.LegalBasisBatch;
import ofju.information.profile.exception.ApiException;
import ofju.information.profile.mapper.InformationProfileMapper;
import ofju.information.profile.repository.LegalBasisBatchRepository;
import ofju.information.profile.repository.LegalBasisRepository;
import ofju.information.profile.service.LegalBasisCriteria;
import ofju.information.profile.service.LegalBasisService;
import ofju.information.profile.storage.LoadNoticeGateway;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static ofju.information.profile.validation.ProfileRules.MSG_LOAD_IN_PROGRESS;

@ApplicationScoped
public class LegalBasisServiceImpl implements LegalBasisService {

    static final Duration STALLED_AFTER = Duration.ofHours(1);
    private static final String STALLED_DETAIL =
            "[{\"row\":0,\"code\":\"CARGA_INTERRUMPIDA\",\"message\":\"La carga no terminó en el tiempo previsto.\"}]";

    @Inject
    LegalBasisRepository legalBasis;
    @Inject
    LegalBasisBatchRepository batches;
    @Inject
    InformationProfileMapper mapper;
    @Inject
    BulkFileGateway files;
    @Inject
    LoadNoticeGateway notices;

    @Override
    @Transactional
    public ExecuteLoadResponse executeLegalBasisLoad(ExecuteLoadRequest request, String requestedBy) {
        return startLoad(request.listType().name(), request.documentDirectoryId(), request.loadMode(), requestedBy);
    }

    @Override
    @Transactional
    public ExecuteLoadResponse executeProductBasisLoad(ProductBasisType baseType, UUID documentDirectoryId, LoadMode loadMode,
                                                       String requestedBy) {
        return startLoad(baseType.name(), documentDirectoryId, loadMode, requestedBy);
    }

    private ExecuteLoadResponse startLoad(String listType, UUID documentDirectoryId, LoadMode loadMode, String requestedBy) {
        files.requireReady(documentDirectoryId);
        closeStalledLoads(listType);
        if (batches.existsInProgress(listType)) {
            throw ApiException.conflict(MSG_LOAD_IN_PROGRESS, List.of(new ExceptionDetail(
                    "LISTA_EN_CARGA", MSG_LOAD_IN_PROGRESS, "listType", null)));
        }
        LegalBasisBatch batch = new LegalBasisBatch();
        batch.batchId = UUID.randomUUID();
        batch.listType = listType;
        batch.loadMode = loadMode.name();
        batch.sourceDocumentId = documentDirectoryId;
        batch.status = BatchStatus.EN_PROCESO.name();
        batch.startedAt = LocalDateTime.now(ZoneOffset.UTC);
        batch.loadedBy = requestedBy;
        batches.persistAndFlush(batch);
        notices.publish(batch.batchId);
        return new ExecuteLoadResponse(batch.batchId, BatchStatus.EN_PROCESO);
    }

    private void closeStalledLoads(String listType) {
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);
        for (LegalBasisBatch stalled : batches.inProgressSince(listType, now.minus(STALLED_AFTER))) {
            stalled.status = BatchStatus.FALLIDO.name();
            stalled.rejectedDetail = STALLED_DETAIL;
            stalled.finishedAt = now;
        }
    }

    @Override
    @Transactional
    public LegalBasisPage listLegalBasis(LegalBasisCriteria c) {
        LegalBasisListType listType = c.listType();
        List<LegalBasisView> data = legalBasis.page(listType, c.activeIndicator(), c.offset(), c.limit()).stream()
                .map(row -> mapper.toView(row.legalBasis(), row.documentTypeCode()))
                .toList();
        long total = legalBasis.count(listType, c.activeIndicator());
        return new LegalBasisPage(new Pagination(c.limit(), c.offset(), total), data);
    }
}
