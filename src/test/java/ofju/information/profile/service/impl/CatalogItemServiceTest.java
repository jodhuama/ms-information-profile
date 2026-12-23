package ofju.information.profile.service.impl;

import ofju.information.profile.dto.InformationProfileDtos.CatalogItemPage;
import ofju.information.profile.dto.InformationProfileDtos.CatalogItemView;
import ofju.information.profile.dto.InformationProfileDtos.RegisterCatalogItemInput;
import ofju.information.profile.dto.InformationProfileDtos.UpdateCatalogItemInput;
import ofju.information.profile.entity.CatalogItem;
import ofju.information.profile.entity.CatalogType;
import ofju.information.profile.exception.ApiException;
import ofju.information.profile.repository.CatalogRepository;
import ofju.information.profile.repository.CatalogTypeRepository;
import ofju.information.profile.service.CalendarService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CatalogItemServiceTest {

    private CatalogRepository catalogs;
    private CatalogTypeRepository types;
    private CatalogServiceImpl service;
    private CalendarService calendar;

    @BeforeEach
    void setUp() {
        catalogs = mock(CatalogRepository.class);
        service = new CatalogServiceImpl();
        service.catalogs = catalogs;
        types = mock(CatalogTypeRepository.class);
        service.types = types;
        calendar = mock(CalendarService.class);
        service.calendar = calendar;
    }

    private static CatalogType type() {
        CatalogType t = new CatalogType();
        t.id = 7;
        t.code = "RECEPTION_CHANNEL";
        return t;
    }

    private static CatalogItem item() {
        CatalogItem i = new CatalogItem();
        i.id = 1001L;
        i.catalogTypeId = 7;
        i.code = "CANAL_CORREO";
        i.value = "Correo electrÃ³nico";
        i.sortOrder = 10;
        i.activeIndicator = true;
        return i;
    }

    @Test
    void registerRejectsUnknownCatalogType() {
        when(types.findByCode("NO_EXISTE")).thenReturn(Optional.empty());

        ApiException e = assertThrows(ApiException.class, () ->
                service.registerCatalogItem(new RegisterCatalogItemInput("NO_EXISTE", "X", "Texto", null, null, null)));

        assertEquals(404, e.status());
        verify(catalogs, never()).persist(any(CatalogItem.class));
    }

    @Test
    void registerRejectsDuplicateCode() {
        when(types.findByCode("RECEPTION_CHANNEL")).thenReturn(Optional.of(type()));
        when(catalogs.codeExists(7, "CANAL_CORREO")).thenReturn(true);

        ApiException e = assertThrows(ApiException.class, () ->
                service.registerCatalogItem(new RegisterCatalogItemInput("RECEPTION_CHANNEL", "CANAL_CORREO", "Otro", 5, null, null)));

        assertEquals(409, e.status());
        assertEquals("CODIGO_DUPLICADO", e.exceptionDetails().get(0).code());
        verify(catalogs, never()).persist(any(CatalogItem.class));
    }

    @Test
    void registerPersistsActiveItemAndReturnsIt() {
        when(types.findByCode("RECEPTION_CHANNEL")).thenReturn(Optional.of(type()));
        when(catalogs.codeExists(7, "CANAL_WEB")).thenReturn(false);
        when(catalogs.valueExists(7, "Portal web")).thenReturn(false);

        CatalogItemView view = service.registerCatalogItem(
                new RegisterCatalogItemInput("RECEPTION_CHANNEL", "CANAL_WEB", " Portal web ", null, null, null));

        verify(catalogs).persist(any(CatalogItem.class));
        assertEquals("CANAL_WEB", view.code());
        assertEquals("Portal web", view.value());
        assertEquals(0, view.sortOrder());
        assertTrue(view.activeIndicator());
    }

    @Test
    void updateChangesValueAndStatusButNotCode() {
        CatalogItem existing = item();
        when(catalogs.findById(1001L)).thenReturn(existing);
        when(types.findById(7)).thenReturn(type());
        when(catalogs.valueExists(7, "Correo institucional")).thenReturn(false);

        CatalogItemView view = service.updateCatalogItem(1001L,
                new UpdateCatalogItemInput("Correo institucional", 20, false));

        assertEquals("CANAL_CORREO", view.code());
        assertEquals("Correo institucional", view.value());
        assertEquals(20, view.sortOrder());
        assertFalse(view.activeIndicator());
    }

    @Test
    void updateReturnsNotFoundForUnknownId() {
        when(catalogs.findById(99L)).thenReturn(null);

        ApiException e = assertThrows(ApiException.class, () ->
                service.updateCatalogItem(99L, new UpdateCatalogItemInput("Texto", null, null)));

        assertEquals(404, e.status());
    }

    @Test
    void listRejectsLimitOutOfRange() {
        ApiException e = assertThrows(ApiException.class, () ->
                service.listCatalogItems("RECEPTION_CHANNEL", null, 0, 0));

        assertEquals(400, e.status());
        verify(catalogs, never()).page(any(), any(), anyInt(), anyInt());
    }

    @Test
    void listReturnsOnlyActiveByDefaultWithPagination() {
        when(catalogs.page("RECEPTION_CHANNEL", true, 0, 20)).thenReturn(java.util.List.of(item()));
        when(catalogs.count("RECEPTION_CHANNEL", true)).thenReturn(1L);

        CatalogItemPage page = service.listCatalogItems("RECEPTION_CHANNEL", null, 20, 0);

        assertEquals(1L, page.pagination().totalItems());
        assertEquals("CANAL_CORREO", page.data().get(0).code());
        assertEquals("RECEPTION_CHANNEL", page.data().get(0).catalogType());
    }

    @Test
    void registerWithCatalogTypeFeriadoGoesToCalendar() {
        RegisterCatalogItemInput input = new RegisterCatalogItemInput("feriado", null, "Navidad", null,
                java.time.LocalDate.of(2026, 12, 25), true);
        CatalogItemView expected = new CatalogItemView(null, "feriado", "2026-12-25", "Navidad", 0, true);
        when(calendar.registerNonWorkingDay(input)).thenReturn(expected);

        CatalogItemView view = service.registerCatalogItem(input);

        assertEquals("2026-12-25", view.code());
        verify(catalogs, never()).persist(any(CatalogItem.class));
    }
}
