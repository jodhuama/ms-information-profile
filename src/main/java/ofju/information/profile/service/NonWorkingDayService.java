package ofju.information.profile.service;

import jakarta.validation.constraints.NotNull;
import ofju.information.profile.dto.InformationProfileDtos.NonWorkingDayView;
import ofju.information.profile.dto.InformationProfileDtos.RegisterNonWorkingDayInput;

import static ofju.information.profile.validation.ProfileRules.MSG_BODY;

public interface NonWorkingDayService {
    NonWorkingDayView register(@NotNull(message = MSG_BODY) RegisterNonWorkingDayInput input);
}
