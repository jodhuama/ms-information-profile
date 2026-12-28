package ofju.information.profile.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import ofju.information.profile.constant.LoadMode;
import ofju.information.profile.constant.ProductBasisType;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadRequest;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadResponse;
import ofju.information.profile.dto.InformationProfileDtos.LegalBasisPage;

import java.util.UUID;

import static ofju.information.profile.validation.ProfileRules.MSG_BASE_TYPE;
import static ofju.information.profile.validation.ProfileRules.MSG_BODY;
import static ofju.information.profile.validation.ProfileRules.MSG_DOCUMENT;
import static ofju.information.profile.validation.ProfileRules.MSG_LOAD_MODE;

public interface LegalBasisService {

    ExecuteLoadResponse executeLegalBasisLoad(@NotNull(message = MSG_BODY) @Valid ExecuteLoadRequest request, String requestedBy);

    ExecuteLoadResponse executeProductBasisLoad(@NotNull(message = MSG_BASE_TYPE) ProductBasisType baseType,
                                                @NotNull(message = MSG_DOCUMENT) UUID documentDirectoryId,
                                                @NotNull(message = MSG_LOAD_MODE) LoadMode loadMode, String requestedBy);

    LegalBasisPage listLegalBasis(@Valid LegalBasisCriteria criteria);
}
