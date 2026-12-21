package ofju.information.profile.service;

import jakarta.validation.Valid;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadRequest;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadResponse;
import ofju.information.profile.dto.InformationProfileDtos.LegalBasisPage;

public interface LegalBasisService {

    ExecuteLoadResponse executeLegalBasisLoad(@Valid ExecuteLoadRequest request, String requestedBy);

    LegalBasisPage listLegalBasis(@Valid LegalBasisCriteria criteria);
}
