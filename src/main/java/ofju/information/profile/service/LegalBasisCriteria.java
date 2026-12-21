package ofju.information.profile.service;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import ofju.information.profile.constant.LegalBasisListType;

import static ofju.information.profile.validation.ProfileRules.LIMIT_MAX;
import static ofju.information.profile.validation.ProfileRules.LIMIT_MIN;
import static ofju.information.profile.validation.ProfileRules.MSG_LIMIT;
import static ofju.information.profile.validation.ProfileRules.MSG_OFFSET;
import static ofju.information.profile.validation.ProfileRules.OFFSET_MAX;
import static ofju.information.profile.validation.ProfileRules.OFFSET_MIN;

public record LegalBasisCriteria(
        LegalBasisListType listType,
        Boolean activeIndicator,
        @Min(value = LIMIT_MIN, message = MSG_LIMIT) @Max(value = LIMIT_MAX, message = MSG_LIMIT) int limit,
        @Min(value = OFFSET_MIN, message = MSG_OFFSET) @Max(value = OFFSET_MAX, message = MSG_OFFSET) int offset) {
}
