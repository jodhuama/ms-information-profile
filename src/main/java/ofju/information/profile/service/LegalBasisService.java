package ofju.information.profile.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadRequest;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadResponse;
import ofju.information.profile.dto.InformationProfileDtos.LegalBasisPage;

import static ofju.information.profile.validation.ProfileRules.MSG_BODY;

public interface LegalBasisService {

    ExecuteLoadResponse executeLegalBasisLoad(@NotNull(message = MSG_BODY) @Valid ExecuteLoadRequest request, String requestedBy);

    LegalBasisPage listLegalBasis(@Valid LegalBasisCriteria criteria);
}
