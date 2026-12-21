package ofju.information.profile.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import ofju.information.profile.api.BqReportTypeApi;
import ofju.information.profile.service.ReportTypeService;

import java.time.OffsetDateTime;
import java.util.UUID;

public class ReportTypeController implements BqReportTypeApi {

    @Inject
    ReportTypeService service;

    @Override
    public Response listReportTypes(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, String authorization) {
        return Response.ok(service.listReportTypes()).build();
    }
}
