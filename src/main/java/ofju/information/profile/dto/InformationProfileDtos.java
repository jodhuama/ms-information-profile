package ofju.information.profile.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import ofju.information.profile.constant.BatchStatus;
import ofju.information.profile.constant.LegalBasisListType;
import ofju.information.profile.constant.LoadMode;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static ofju.information.profile.validation.ProfileRules.DESCRIPTION_MAX;
import static ofju.information.profile.validation.ProfileRules.MSG_ACTIVE;
import static ofju.information.profile.validation.ProfileRules.MSG_DATE;
import static ofju.information.profile.validation.ProfileRules.MSG_DESCRIPTION;
import static ofju.information.profile.validation.ProfileRules.MSG_DOCUMENT;
import static ofju.information.profile.validation.ProfileRules.MSG_LIST_TYPE;
import static ofju.information.profile.validation.ProfileRules.MSG_LOAD_MODE;
import static ofju.information.profile.validation.ProfileRules.NOT_BLANK;

public final class InformationProfileDtos {

    private InformationProfileDtos() {
    }

    public record Pagination(int limit, int offset, long totalItems) {
    }

    public record LegalBasisView(Long legalBasisId, LegalBasisListType listType, String documentTypeCode,
                                 String documentNumberMasked, String fullName, String reason,
                                 boolean activeIndicator, LocalDateTime loadedAt, UUID batchId) {
    }

    public record LegalBasisPage(Pagination pagination, List<LegalBasisView> data) {
    }

    public record ExecuteLoadRequest(
            @NotNull(message = MSG_LIST_TYPE) LegalBasisListType listType,
            @NotNull(message = MSG_DOCUMENT) UUID documentDirectoryId,
            @NotNull(message = MSG_LOAD_MODE) LoadMode loadMode) {
    }

    public record ExecuteLoadResponse(UUID batchId, BatchStatus status) {
    }

    public record LegalBasisLoadInput(
            @NotNull(message = MSG_DOCUMENT) UUID documentDirectoryId,
            @NotNull(message = MSG_LOAD_MODE) LoadMode loadMode) {
    }

    public record ReportType(String reportTypeId, String name) {
    }

    public record ReportTypeList(List<ReportType> data) {
    }

    public record RegisterCatalogItemInput(String catalogType, String code, String value, Integer sortOrder,
                                           LocalDate date, Boolean activeIndicator) {
    }

    public record UpdateCatalogItemInput(String value, Integer sortOrder, Boolean activeIndicator) {
    }

    public record CatalogItemView(Long catalogItemId, String catalogType, String code, String value,
                                  int sortOrder, boolean activeIndicator) {
    }

    public record CatalogItemPage(Pagination pagination, List<CatalogItemView> data) {
    }

    public record RegisterNonWorkingDayInput(LocalDate date, String description, Boolean activeIndicator) {
    }

    public record NonWorkingDayView(LocalDate date, String dayType, String description, boolean activeIndicator) {
    }
}
