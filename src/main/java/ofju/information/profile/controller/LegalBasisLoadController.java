package ofju.information.profile.controller;

import jakarta.inject.Inject;
import jakarta.validation.Valid;
import jakarta.ws.rs.core.Response;
import ofju.information.profile.api.BqLegalBasisLoadApi;
import ofju.information.profile.constant.LegalBasisListType;
import ofju.information.profile.constant.ProductBasisType;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadRequest;
import ofju.information.profile.dto.InformationProfileDtos.LegalBasisLoadInput;
import ofju.information.profile.exception.ApiException;
import ofju.information.profile.security.CurrentUser;
import ofju.information.profile.service.LegalBasisService;
import ofju.information.profile.validation.ProfileRules;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

public class LegalBasisLoadController implements BqLegalBasisLoadApi {

    @Inject
    LegalBasisService service;
    @Inject
    CurrentUser currentUser;

    @Override
    public Response executeLegalBasisLoadByBaseType(UUID requestID, OffsetDateTime requestDate, String appCode, String callerName, String ocpApimSubscriptionKey, String baseType, LegalBasisLoadInput body, String authorization) {
        if (body == null) {
            throw ApiException.badRequest(ProfileRules.MSG_BODY);
        }
        Optional<ProductBasisType> product = Stream.of(ProductBasisType.values()).filter(t -> t.name().equals(baseType)).findFirst();
        if (product.isPresent()) {
            return Response.status(202).entity(service.executeProductBasisLoad(product.get(), body.documentDirectoryId(),
                    body.loadMode(), currentUser.id())).build();
        }
        ExecuteLoadRequest request = new ExecuteLoadRequest(parseBaseType(baseType), body.documentDirectoryId(), body.loadMode());
        return Response.status(202).entity(service.executeLegalBasisLoad(request, currentUser.id())).build();
    }

    static LegalBasisListType parseBaseType(String baseType) {
        try {
            return LegalBasisListType.valueOf(baseType);
        } catch (IllegalArgumentException | NullPointerException e) {
            throw ApiException.badRequest(ProfileRules.MSG_BASE_TYPE);
        }
    }
}
