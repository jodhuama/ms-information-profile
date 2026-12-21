package ofju.information.profile.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import ofju.information.profile.api.BqNonWorkingDayApi;
import ofju.information.profile.dto.InformationProfileDtos.RegisterNonWorkingDayInput;
import ofju.information.profile.service.NonWorkingDayService;

import java.time.OffsetDateTime;
import java.util.UUID;

public class NonWorkingDayController implements BqNonWorkingDayApi {

    @Inject
    NonWorkingDayService service;

    @Override
    public Response registerNonWorkingDay(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, RegisterNonWorkingDayInput body, String authorization) {
        return Response.status(201).entity(service.register(body)).build();
    }
}
