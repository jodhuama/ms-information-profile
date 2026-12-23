package ofju.information.profile.service;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import ofju.information.profile.dto.InformationProfileDtos.CatalogItemPage;
import ofju.information.profile.dto.InformationProfileDtos.CatalogItemView;
import ofju.information.profile.dto.InformationProfileDtos.RegisterCatalogItemInput;
import ofju.information.profile.dto.InformationProfileDtos.UpdateCatalogItemInput;

import static ofju.information.profile.validation.ProfileRules.MSG_BODY;

public interface CatalogService {

    CatalogItemView registerCatalogItem(@NotNull(message = MSG_BODY) @Valid RegisterCatalogItemInput input);

    CatalogItemView updateCatalogItem(Long catalogItemId, @NotNull(message = MSG_BODY) @Valid UpdateCatalogItemInput input);

    CatalogItemView getCatalogItem(Long catalogItemId);

    CatalogItemPage listCatalogItems(String catalogType, Boolean active, int limit, int offset);
}
