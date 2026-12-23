package ofju.information.profile.service.impl;

import ofju.information.profile.dto.InformationProfileDtos.CatalogItemView;
import ofju.information.profile.dto.InformationProfileDtos.RegisterCatalogItemInput;
import ofju.information.profile.entity.NonWorkingDay;
import ofju.information.profile.exception.ApiException;
import ofju.information.profile.repository.NonWorkingDayRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CalendarServiceImplTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 25);

    private NonWorkingDayRepository days;
    private CalendarServiceImpl service;

    @BeforeEach
    void setUp() {
        days = mock(NonWorkingDayRepository.class);
        service = new CalendarServiceImpl();
        service.days = days;
    }

    private static NonWorkingDay existing(boolean active) {
        NonWorkingDay d = new NonWorkingDay();
        d.date = DATE;
        d.dayType = "FERIADO";
        d.description = "Navidad";
        d.activeIndicator = active;
        d.createdBy = "SYSTEM";
        return d;
    }

    @Test
    void newDayRequiresDescription() {
        when(days.findById(DATE)).thenReturn(null);

        ApiException e = assertThrows(ApiException.class, () ->
                service.registerNonWorkingDay(new RegisterCatalogItemInput("feriado", null, "   ", null, DATE, null)));

        assertEquals(400, e.status());
        assertEquals("DESCRIPCION_REQUERIDA", e.exceptionDetails().get(0).code());
        verify(days, never()).persist(any(NonWorkingDay.class));
    }

    @Test
    void newDayIsSavedAsFeriadoAndAnsweredByDate() {
        when(days.findById(DATE)).thenReturn(null);

        CatalogItemView view = service.registerNonWorkingDay(
                new RegisterCatalogItemInput("feriado", null, " Navidad ", null, DATE, null));

        verify(days).persist(any(NonWorkingDay.class));
        assertEquals("2026-12-25", view.code());
        assertEquals("Navidad", view.value());
        assertTrue(view.activeIndicator());
    }

    @Test
    void existingDayIsDeactivatedKeepingDescription() {
        when(days.findById(DATE)).thenReturn(existing(true));

        CatalogItemView view = service.registerNonWorkingDay(
                new RegisterCatalogItemInput("feriado", null, null, null, DATE, false));

        assertFalse(view.activeIndicator());
        assertEquals("Navidad", view.value());
        verify(days, never()).persist(any(NonWorkingDay.class));
    }

    @Test
    void dateIsRequired() {
        ApiException e = assertThrows(ApiException.class, () ->
                service.registerNonWorkingDay(new RegisterCatalogItemInput("feriado", null, "Navidad", null, null, null)));

        assertEquals(400, e.status());
        assertEquals("FECHA_REQUERIDA", e.exceptionDetails().get(0).code());
    }
}
