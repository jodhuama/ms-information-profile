package ofju.information.profile.controller;

import jakarta.inject.Inject;
import jakarta.ws.rs.core.Response;
import ofju.information.profile.api.CrInformationProfileApi;
import ofju.information.profile.constant.PaginationDefaults;
import ofju.information.profile.dto.InformationProfileDtos.RegisterCatalogItemInput;
import ofju.information.profile.dto.InformationProfileDtos.UpdateCatalogItemInput;
import ofju.information.profile.service.CatalogService;

import java.time.OffsetDateTime;
import java.util.UUID;

public class CatalogController implements CrInformationProfileApi {

    @Inject
    CatalogService service;

    @Override
    public Response registerCatalogItem(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, RegisterCatalogItemInput registerCatalogItemInput, String authorization) {
        return Response.status(201).entity(service.registerCatalogItem(registerCatalogItemInput)).build();
    }

    @Override
    public Response updateCatalogItem(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, Long informationProfileId, UpdateCatalogItemInput updateCatalogItemInput, String authorization) {
        return Response.ok(service.updateCatalogItem(informationProfileId, updateCatalogItemInput)).build();
    }

    @Override
    public Response getCatalogItem(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, Long informationProfileId, String authorization) {
        return Response.ok(service.getCatalogItem(informationProfileId)).build();
    }

    @Override
    public Response listCatalogItems(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, String catalogType, String authorization, Boolean activeIndicator, Integer limit, Integer offset) {
        return Response.ok(service.listCatalogItems(catalogType, activeIndicator,
                limit == null ? PaginationDefaults.LIMIT : limit,
                offset == null ? PaginationDefaults.OFFSET : offset)).build();
    }
}
