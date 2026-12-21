package ofju.information.profile.service;

import jakarta.validation.Valid;
import ofju.information.profile.dto.InformationProfileDtos.CatalogItemPage;
import ofju.information.profile.dto.InformationProfileDtos.CatalogItemView;
import ofju.information.profile.dto.InformationProfileDtos.RegisterCatalogItemInput;
import ofju.information.profile.dto.InformationProfileDtos.UpdateCatalogItemInput;

public interface CatalogService {

    CatalogItemView registerCatalogItem(@Valid RegisterCatalogItemInput input);

    CatalogItemView updateCatalogItem(Long catalogItemId, @Valid UpdateCatalogItemInput input);

    CatalogItemView getCatalogItem(Long catalogItemId);

    CatalogItemPage listCatalogItems(String catalogType, Boolean active, int limit, int offset);
}
