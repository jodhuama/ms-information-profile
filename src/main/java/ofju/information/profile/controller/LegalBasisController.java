package ofju.information.profile.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import ofju.information.profile.api.BqLegalBasisApi;
import ofju.information.profile.constant.LegalBasisListType;
import ofju.information.profile.constant.PaginationDefaults;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadRequest;
import ofju.information.profile.security.CurrentUser;
import ofju.information.profile.service.LegalBasisService;
import ofju.information.profile.service.LegalBasisCriteria;

import java.time.OffsetDateTime;
import java.util.UUID;

public class LegalBasisController implements BqLegalBasisApi {

    @Inject
    LegalBasisService service;
    @Inject
    CurrentUser currentUser;

    @Override
    public Response executeLegalBasisLoad(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, ExecuteLoadRequest body, String authorization) {
        return Response.status(202).entity(service.executeLegalBasisLoad(body, currentUser.id())).build();
    }

    @Override
    public Response listLegalBasis(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, String authorization, LegalBasisListType listType, Boolean activeIndicator, Integer limit, Integer offset) {
        LegalBasisCriteria criteria = new LegalBasisCriteria(listType, activeIndicator,
                limit == null ? PaginationDefaults.LIMIT : limit,
                offset == null ? PaginationDefaults.OFFSET : offset);
        return Response.ok(service.listLegalBasis(criteria)).build();
    }
}
