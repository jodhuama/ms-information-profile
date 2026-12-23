package ofju.information.profile.service.impl;

import ofju.information.profile.client.BulkFileGateway;
import ofju.information.profile.constant.BatchStatus;
import ofju.information.profile.constant.LegalBasisListType;
import ofju.information.profile.constant.LoadMode;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadRequest;
import ofju.information.profile.dto.InformationProfileDtos.ExecuteLoadResponse;
import ofju.information.profile.dto.InformationProfileDtos.LegalBasisPage;
import ofju.information.profile.entity.LegalBasis;
import ofju.information.profile.entity.LegalBasisBatch;
import ofju.information.profile.exception.ApiException;
import ofju.information.profile.mapper.InformationProfileMapperImpl;
import ofju.information.profile.repository.LegalBasisBatchRepository;
import ofju.information.profile.repository.LegalBasisRepository;
import ofju.information.profile.repository.LegalBasisRow;
import ofju.information.profile.service.LegalBasisCriteria;
import ofju.information.profile.storage.LoadNoticeGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class LegalBasisServiceImplTest {

    private LegalBasisRepository legalBasis;
    private LegalBasisBatchRepository batches;
    private LegalBasisServiceImpl service;
    private BulkFileGateway files;
    private LoadNoticeGateway notices;

    @BeforeEach
    void setUp() {
        legalBasis = mock(LegalBasisRepository.class);
        batches = mock(LegalBasisBatchRepository.class);
        service = new LegalBasisServiceImpl();
        service.legalBasis = legalBasis;
        service.batches = batches;
        files = mock(BulkFileGateway.class);
        service.files = files;
        notices = mock(LoadNoticeGateway.class);
        service.notices = notices;
        service.mapper = new InformationProfileMapperImpl();
    }

    @Test
    void loadIsRejectedWhenSameListIsInProgress() {
        when(batches.existsInProgress("SENSIBLES")).thenReturn(true);
        ExecuteLoadRequest request = new ExecuteLoadRequest(LegalBasisListType.SENSIBLES, UUID.randomUUID(), LoadMode.REPLACE);

        ApiException e = assertThrows(ApiException.class, () -> service.executeLegalBasisLoad(request, "A12345"));

        assertEquals(409, e.status());
        assertEquals("LISTA_EN_CARGA", e.exceptionDetails().get(0).code());
        verify(batches, never()).persistAndFlush(any(LegalBasisBatch.class));
        verify(notices, never()).publish(any());
    }

    @Test
    void loadCreatesBatchInProgress() {
        when(batches.existsInProgress("SENSIBLES")).thenReturn(false);
        UUID document = UUID.randomUUID();

        ExecuteLoadResponse response = service.executeLegalBasisLoad(
                new ExecuteLoadRequest(LegalBasisListType.SENSIBLES, document, LoadMode.REPLACE), "A12345");

        assertEquals(BatchStatus.EN_PROCESO, response.status());
        assertTrue(response.batchId() != null);
        verify(files).requireReady(document);
        verify(batches).persistAndFlush(any(LegalBasisBatch.class));
        verify(notices).publish(response.batchId());
    }

    @Test
    void loadIsNotRegisteredWhenFileIsNotReady() {
        doThrow(ApiException.notFound("no existe")).when(files).requireReady(any());
        ExecuteLoadRequest request = new ExecuteLoadRequest(LegalBasisListType.SENSIBLES, UUID.randomUUID(), LoadMode.REPLACE);

        assertEquals(404, assertThrows(ApiException.class, () -> service.executeLegalBasisLoad(request, "A12345")).status());

        verify(batches, never()).persistAndFlush(any(LegalBasisBatch.class));
    }

    @Test
    void stalledLoadIsClosedBeforeRegisteringANewOne() {
        LegalBasisBatch stalled = new LegalBasisBatch();
        stalled.status = "EN_PROCESO";
        when(batches.inProgressSince(eq("SENSIBLES"), any())).thenReturn(List.of(stalled));

        service.executeLegalBasisLoad(
                new ExecuteLoadRequest(LegalBasisListType.SENSIBLES, UUID.randomUUID(), LoadMode.REPLACE), "A12345");

        assertEquals("FALLIDO", stalled.status);
        assertTrue(stalled.finishedAt != null);
    }

    @Test
    void legalBasisShowsOnlyLastFourDigits() {
        LegalBasis person = new LegalBasis();
        person.id = 7L;
        person.listType = "SENSIBLES";
        person.documentLast4 = "1234";
        person.fullName = "MARIA GARCIA";
        person.activeIndicator = true;
        person.batchId = UUID.randomUUID();
        person.loadedAt = LocalDateTime.of(2026, 12, 4, 11, 45);
        @SuppressWarnings("unchecked")
        List<LegalBasisRow> rows = List.of(new LegalBasisRow(person, "DNI"));
        when(legalBasis.page(eq(LegalBasisListType.SENSIBLES), any(), anyInt(), anyInt())).thenReturn(rows);
        when(legalBasis.count(eq(LegalBasisListType.SENSIBLES), any())).thenReturn(1L);

        LegalBasisPage page = service.listLegalBasis(new LegalBasisCriteria(LegalBasisListType.SENSIBLES, null, 20, 0));

        assertEquals("****1234", page.data().get(0).documentNumberMasked());
        assertEquals("DNI", page.data().get(0).documentTypeCode());
        assertEquals(LegalBasisListType.SENSIBLES, page.data().get(0).listType());
        assertEquals(1L, page.pagination().totalItems());
    }
}
