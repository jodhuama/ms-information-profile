package ofju.information.profile.service.impl;

import ofju.information.profile.dto.InformationProfileDtos.NonWorkingDayView;
import ofju.information.profile.dto.InformationProfileDtos.RegisterNonWorkingDayInput;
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

class NonWorkingDayServiceImplTest {

    private static final LocalDate DATE = LocalDate.of(2026, 12, 25);

    private NonWorkingDayRepository days;
    private NonWorkingDayServiceImpl service;

    @BeforeEach
    void setUp() {
        days = mock(NonWorkingDayRepository.class);
        service = new NonWorkingDayServiceImpl();
        service.days = days;
    }

    @Test
    void newDayIsSavedAsFeriado() {
        when(days.findByDate(DATE)).thenReturn(null);

        NonWorkingDayView view = service.register(new RegisterNonWorkingDayInput(DATE, " Navidad ", null));

        verify(days).save(any(NonWorkingDay.class));
        assertEquals("FERIADO", view.dayType());
        assertEquals("Navidad", view.description());
        assertTrue(view.activeIndicator());
    }

    @Test
    void newDayWithoutDescriptionIsRejected() {
        when(days.findByDate(DATE)).thenReturn(null);

        ApiException e = assertThrows(ApiException.class,
                () -> service.register(new RegisterNonWorkingDayInput(DATE, "   ", null)));

        assertEquals(400, e.status());
        verify(days, never()).save(any(NonWorkingDay.class));
    }

    @Test
    void existingDayIsDeactivatedKeepingDescription() {
        NonWorkingDay existing = new NonWorkingDay();
        existing.date = DATE;
        existing.dayType = "FERIADO";
        existing.description = "Navidad";
        existing.activeIndicator = true;
        when(days.findByDate(DATE)).thenReturn(existing);

        NonWorkingDayView view = service.register(new RegisterNonWorkingDayInput(DATE, null, false));

        assertFalse(view.activeIndicator());
        assertEquals("Navidad", view.description());
    }
}
