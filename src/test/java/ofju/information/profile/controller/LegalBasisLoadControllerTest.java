package ofju.information.profile.controller;

import jakarta.ws.rs.core.Response;
import ofju.information.profile.constant.BatchStatus;
import ofju.information.profile.constant.LegalBasisListType;
import ofju.information.profile.constant.LoadMode;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadRequest;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadResponse;
import ofju.information.profile.dto.InformationProfileDtos.LegalBasisLoadInput;
import ofju.information.profile.exception.ApiException;
import ofju.information.profile.security.CurrentUser;
import ofju.information.profile.service.LegalBasisService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegalBasisLoadControllerTest {

    private static final UUID DOCUMENT = UUID.fromString("5c8d2e7f-1a3b-4c5d-8e9f-0a1b2c3d4e5f");

    private LegalBasisService service;
    private LegalBasisLoadController controller;

    @BeforeEach
    void setUp() {
        service = mock(LegalBasisService.class);
        CurrentUser currentUser = mock(CurrentUser.class);
        when(currentUser.id()).thenReturn("1234567");
        controller = new LegalBasisLoadController();
        controller.service = service;
        controller.currentUser = currentUser;
    }

    @Test
    void mapsPathBaseTypeToListTypeAndReturns202() {
        UUID batchId = UUID.randomUUID();
        when(service.executeLegalBasisLoad(any(), eq("1234567")))
                .thenReturn(new ExecuteLoadResponse(batchId, BatchStatus.EN_PROCESO));

        Response response = controller.executeLegalBasisLoadByBaseType(null, OffsetDateTime.now(), null, null, null,
                "SENSIBLES", new LegalBasisLoadInput(DOCUMENT, LoadMode.REPLACE), null);

        ArgumentCaptor<ExecuteLoadRequest> captor = ArgumentCaptor.forClass(ExecuteLoadRequest.class);
        verify(service).executeLegalBasisLoad(captor.capture(), eq("1234567"));
        assertEquals(LegalBasisListType.SENSIBLES, captor.getValue().listType());
        assertEquals(DOCUMENT, captor.getValue().documentDirectoryId());
        assertEquals(LoadMode.REPLACE, captor.getValue().loadMode());
        assertEquals(202, response.getStatus());
    }

    @Test
    void productBasesUseTheirOwnLoad() {
        when(service.executeProductBasisLoad(ofju.information.profile.constant.ProductBasisType.CAJA_SEGURIDAD, DOCUMENT,
                LoadMode.APPEND, "1234567")).thenReturn(new ExecuteLoadResponse(UUID.randomUUID(), BatchStatus.EN_PROCESO));

        Response response = controller.executeLegalBasisLoadByBaseType(null, OffsetDateTime.now(), null, null, null,
                "CAJA_SEGURIDAD", new LegalBasisLoadInput(DOCUMENT, LoadMode.APPEND), null);

        assertEquals(202, response.getStatus());
        verify(service, org.mockito.Mockito.never()).executeLegalBasisLoad(any(), any());
    }

    @Test
    void rejectsUnknownBaseType() {
        ApiException e = assertThrows(ApiException.class, () -> LegalBasisLoadController.parseBaseType("OTRA"));
        assertEquals(400, e.status());
    }
}
