package ofju.information.profile.service;

import ofju.information.profile.dto.InformationProfileDtos.NonWorkingDayView;
import ofju.information.profile.dto.InformationProfileDtos.RegisterNonWorkingDayInput;

public interface NonWorkingDayService {
    NonWorkingDayView register(RegisterNonWorkingDayInput input);
}
