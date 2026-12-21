package ofju.information.profile.service;

import ofju.information.profile.dto.InformationProfileDtos.CatalogItemView;
import ofju.information.profile.dto.InformationProfileDtos.RegisterCatalogItemInput;

public interface CalendarService {

    CatalogItemView registerNonWorkingDay(RegisterCatalogItemInput input);
}
