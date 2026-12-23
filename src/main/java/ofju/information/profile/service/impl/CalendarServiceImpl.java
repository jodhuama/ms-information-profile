package ofju.information.profile.service.impl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import ofju.information.profile.dto.ErrorDtos.ExceptionDetail;
import ofju.information.profile.dto.InformationProfileDtos.CatalogItemView;
import ofju.information.profile.dto.InformationProfileDtos.RegisterCatalogItemInput;
import ofju.information.profile.entity.NonWorkingDay;
import ofju.information.profile.exception.ApiException;
import ofju.information.profile.repository.NonWorkingDayRepository;
import ofju.information.profile.service.CalendarService;
import ofju.information.profile.util.Texts;

import java.util.List;

import static ofju.information.profile.validation.ProfileRules.CALENDAR_TYPE;
import static ofju.information.profile.validation.ProfileRules.DESCRIPTION_MAX;
import static ofju.information.profile.validation.ProfileRules.MSG_DATE;
import static ofju.information.profile.validation.ProfileRules.MSG_DESCRIPTION;
import static ofju.information.profile.validation.ProfileRules.MSG_DESCRIPTION_REQUIRED_NEW_DAY;

@ApplicationScoped
public class CalendarServiceImpl implements CalendarService {

    static final String DAY_TYPE_FERIADO = "FERIADO";

    @Inject
    NonWorkingDayRepository days;

    @Override
    @Transactional
    public CatalogItemView registerNonWorkingDay(RegisterCatalogItemInput input) {
        if (input.date() == null) {
            throw ApiException.badRequest(MSG_DATE, List.of(new ExceptionDetail("FECHA_REQUERIDA", MSG_DATE, "date", null)));
        }
        String description = Texts.trimToNull(input.value());
        if (description != null && description.length() > DESCRIPTION_MAX) {
            throw ApiException.badRequest(MSG_DESCRIPTION, List.of(new ExceptionDetail("DESCRIPCION_INVALIDA", MSG_DESCRIPTION, "value", null)));
        }
        NonWorkingDay day = days.findById(input.date());
        if (day == null) {
            if (description == null) {
                throw ApiException.badRequest(MSG_DESCRIPTION_REQUIRED_NEW_DAY, List.of(new ExceptionDetail(
                        "DESCRIPCION_REQUERIDA", MSG_DESCRIPTION_REQUIRED_NEW_DAY, "value", null)));
            }
            day = new NonWorkingDay();
            day.date = input.date();
            day.dayType = DAY_TYPE_FERIADO;
            day.description = description;
            day.activeIndicator = input.activeIndicator() == null || input.activeIndicator();
            days.persist(day);
        } else {
            if (description != null) {
                day.description = description;
            }
            if (input.activeIndicator() != null) {
                day.activeIndicator = input.activeIndicator();
            }
        }
        return new CatalogItemView(null, CALENDAR_TYPE, day.date.toString(), day.description, 0, day.activeIndicator);
    }
}
