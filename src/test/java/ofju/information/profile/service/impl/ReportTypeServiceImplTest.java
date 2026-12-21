package ofju.information.profile.service.impl;

import ofju.information.profile.dto.InformationProfileDtos.ReportTypeList;
import ofju.information.profile.entity.CatalogItem;
import ofju.information.profile.mapper.InformationProfileMapperImpl;
import ofju.information.profile.repository.CatalogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ReportTypeServiceImplTest {

    private CatalogRepository catalogs;
    private ReportTypeServiceImpl service;

    @BeforeEach
    void setUp() {
        catalogs = mock(CatalogRepository.class);
        service = new ReportTypeServiceImpl();
        service.catalogs = catalogs;
        service.mapper = new InformationProfileMapperImpl();
    }

    @Test
    void reportTypesComeFromActiveCatalogItems() {
        CatalogItem item = new CatalogItem();
        item.code = "RPT_CARTAS";
        item.value = "Cartas de respuesta por periodo";
        when(catalogs.activeItems("TIPO_REPORTE")).thenReturn(List.of(item));

        ReportTypeList list = service.listReportTypes();

        assertEquals("RPT_CARTAS", list.data().get(0).reportTypeId());
        assertEquals("Cartas de respuesta por periodo", list.data().get(0).name());
    }
}
