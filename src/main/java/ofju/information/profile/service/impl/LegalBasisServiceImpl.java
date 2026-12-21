package ofju.information.profile.service.impl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import ofju.information.profile.constant.BatchStatus;
import ofju.information.profile.constant.LegalBasisListType;
import ofju.information.profile.dto.ErrorDtos.ExceptionDetail;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadRequest;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadResponse;
import ofju.information.profile.dto.InformationProfileDtos.LegalBasisPage;
import ofju.information.profile.dto.InformationProfileDtos.LegalBasisView;
import ofju.information.profile.dto.InformationProfileDtos.Pagination;
import ofju.information.profile.entity.LegalBasis;
import ofju.information.profile.entity.LegalBasisBatch;
import ofju.information.profile.exception.ApiException;
import ofju.information.profile.mapper.InformationProfileMapper;
import ofju.information.profile.repository.LegalBasisBatchRepository;
import ofju.information.profile.repository.LegalBasisRepository;
import ofju.information.profile.service.LegalBasisCriteria;
import ofju.information.profile.service.LegalBasisService;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

import static ofju.information.profile.validation.ProfileRules.MSG_LOAD_IN_PROGRESS;

@ApplicationScoped
public class LegalBasisServiceImpl implements LegalBasisService {

    @Inject
    LegalBasisRepository legalBasis;
    @Inject
    LegalBasisBatchRepository batches;
    @Inject
    InformationProfileMapper mapper;

    @Override
    @Transactional
    public ExecuteLoadResponse executeLegalBasisLoad(ExecuteLoadRequest request, String requestedBy) {
        String listType = request.listType().name();
        if (batches.existsInProgress(listType)) {
            throw ApiException.conflict(MSG_LOAD_IN_PROGRESS, List.of(new ExceptionDetail(
                    "LISTA_EN_CARGA", MSG_LOAD_IN_PROGRESS, "listType", null)));
        }
        LegalBasisBatch batch = new LegalBasisBatch();
        batch.batchId = UUID.randomUUID();
        batch.listType = listType;
        batch.loadMode = request.loadMode().name();
        batch.sourceDocumentId = request.documentDirectoryId();
        batch.status = BatchStatus.EN_PROCESO.name();
        batch.startedAt = LocalDateTime.now(ZoneOffset.UTC);
        batch.loadedBy = requestedBy;
        batches.persist(batch);
        return new ExecuteLoadResponse(batch.batchId, BatchStatus.EN_PROCESO);
    }

    @Override
    @Transactional
    public LegalBasisPage listLegalBasis(LegalBasisCriteria c) {
        LegalBasisListType listType = c.listType();
        List<LegalBasisView> data = legalBasis.page(listType, c.activeIndicator(), c.offset(), c.limit()).stream()
                .map(row -> mapper.toView((LegalBasis) row[0], (String) row[1]))
                .toList();
        long total = legalBasis.count(listType, c.activeIndicator());
        return new LegalBasisPage(new Pagination(c.limit(), c.offset(), total), data);
    }
}
