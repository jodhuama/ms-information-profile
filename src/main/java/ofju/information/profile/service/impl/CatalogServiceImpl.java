package ofju.information.profile.service.impl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import ofju.information.profile.dto.ErrorDtos.ExceptionDetail;
import ofju.information.profile.dto.InformationProfileDtos.CatalogItemPage;
import ofju.information.profile.dto.InformationProfileDtos.CatalogItemView;
import ofju.information.profile.dto.InformationProfileDtos.Pagination;
import ofju.information.profile.dto.InformationProfileDtos.RegisterCatalogItemInput;
import ofju.information.profile.dto.InformationProfileDtos.UpdateCatalogItemInput;
import ofju.information.profile.entity.CatalogItem;
import ofju.information.profile.entity.CatalogType;
import ofju.information.profile.exception.ApiException;
import ofju.information.profile.repository.CatalogRepository;
import ofju.information.profile.repository.CatalogTypeRepository;
import ofju.information.profile.service.CalendarService;
import ofju.information.profile.service.CatalogService;
import ofju.information.profile.util.Texts;

import java.util.List;

import static ofju.information.profile.validation.ProfileRules.CALENDAR_TYPE;
import static ofju.information.profile.validation.ProfileRules.LIMIT_MAX;
import static ofju.information.profile.validation.ProfileRules.MSG_CATALOG_REQUIRED;
import static ofju.information.profile.validation.ProfileRules.MSG_CODE_DUPLICATE;
import static ofju.information.profile.validation.ProfileRules.MSG_ITEM_NOT_FOUND;
import static ofju.information.profile.validation.ProfileRules.MSG_TYPE_NOT_FOUND;
import static ofju.information.profile.validation.ProfileRules.MSG_VALUE_DUPLICATE;
import static ofju.information.profile.validation.ProfileRules.LIMIT_MIN;
import static ofju.information.profile.validation.ProfileRules.MSG_LIMIT;
import static ofju.information.profile.validation.ProfileRules.MSG_OFFSET;
import static ofju.information.profile.validation.ProfileRules.OFFSET_MAX;
import static ofju.information.profile.validation.ProfileRules.OFFSET_MIN;

@ApplicationScoped
public class CatalogServiceImpl implements CatalogService {

    @Inject
    CatalogRepository catalogs;
    @Inject
    CatalogTypeRepository types;
    @Inject
    CalendarService calendar;

    @Override
    @Transactional
    public CatalogItemView registerCatalogItem(RegisterCatalogItemInput input) {
        if (CALENDAR_TYPE.equalsIgnoreCase(Texts.trimToNull(input.catalogType()))) {
            return calendar.registerNonWorkingDay(input);
        }
        String typeCode = Texts.trimToNull(input.catalogType());
        String code = Texts.trimToNull(input.code());
        String value = Texts.trimToNull(input.value());
        if (typeCode == null || code == null || value == null) {
            throw ApiException.badRequest(MSG_CATALOG_REQUIRED, List.of(new ExceptionDetail(
                    "CAMPO_REQUERIDO", MSG_CATALOG_REQUIRED, null, null)));
        }
        CatalogType type = types.findByCode(typeCode)
                .orElseThrow(() -> ApiException.notFound(MSG_TYPE_NOT_FOUND));
        if (catalogs.codeExists(type.id, code)) {
            throw ApiException.conflict(MSG_CODE_DUPLICATE, List.of(new ExceptionDetail(
                    "CODIGO_DUPLICADO", MSG_CODE_DUPLICATE, null, null)));
        }
        if (catalogs.valueExists(type.id, value)) {
            throw ApiException.conflict(MSG_VALUE_DUPLICATE, List.of(new ExceptionDetail(
                    "VALOR_DUPLICADO", MSG_VALUE_DUPLICATE, null, null)));
        }
        CatalogItem item = new CatalogItem();
        item.catalogTypeId = type.id;
        item.code = code;
        item.value = value;
        item.sortOrder = input.sortOrder() == null ? 0 : input.sortOrder();
        catalogs.persist(item);
        return toCatalogView(item, type.code);
    }

    @Override
    @Transactional
    public CatalogItemView updateCatalogItem(Long catalogItemId, UpdateCatalogItemInput input) {
        CatalogItem item = findCatalogItem(catalogItemId);
        if (input.value() != null) {
            String value = Texts.trimToNull(input.value());
            if (value == null) {
                throw ApiException.badRequest(MSG_CATALOG_REQUIRED, List.of(new ExceptionDetail(
                        "CAMPO_REQUERIDO", MSG_CATALOG_REQUIRED, null, null)));
            }
            if (!value.equals(item.value) && catalogs.valueExists(item.catalogTypeId, value)) {
                throw ApiException.conflict(MSG_VALUE_DUPLICATE, List.of(new ExceptionDetail(
                        "VALOR_DUPLICADO", MSG_VALUE_DUPLICATE, null, null)));
            }
            item.value = value;
        }
        if (input.sortOrder() != null) {
            item.sortOrder = input.sortOrder();
        }
        if (input.activeIndicator() != null) {
            item.activeIndicator = input.activeIndicator();
        }
        return toCatalogView(item, types.findById(item.catalogTypeId).code);
    }

    @Override
    @Transactional
    public CatalogItemView getCatalogItem(Long catalogItemId) {
        CatalogItem item = findCatalogItem(catalogItemId);
        return toCatalogView(item, types.findById(item.catalogTypeId).code);
    }

    @Override
    @Transactional
    public CatalogItemPage listCatalogItems(String catalogType, Boolean active, int limit, int offset) {
        String typeCode = Texts.trimToNull(catalogType);
        if (typeCode == null) {
            throw ApiException.badRequest(MSG_CATALOG_REQUIRED, List.of(new ExceptionDetail(
                    "CAMPO_REQUERIDO", MSG_CATALOG_REQUIRED, null, null)));
        }
        if (limit < LIMIT_MIN || limit > LIMIT_MAX) {
            throw ApiException.badRequest(MSG_LIMIT, List.of(new ExceptionDetail("LIMITE_INVALIDO", MSG_LIMIT, null, null)));
        }
        if (offset < OFFSET_MIN || offset > OFFSET_MAX) {
            throw ApiException.badRequest(MSG_OFFSET, List.of(new ExceptionDetail("DESPLAZAMIENTO_INVALIDO", MSG_OFFSET, null, null)));
        }
        Boolean onlyActive = active == null ? Boolean.TRUE : active;
        List<CatalogItemView> data = catalogs.page(typeCode, onlyActive, offset, limit).stream()
                .map(item -> toCatalogView(item, typeCode))
                .toList();
        long total = catalogs.count(typeCode, onlyActive);
        return new CatalogItemPage(new Pagination(limit, offset, total), data);
    }

    private CatalogItem findCatalogItem(Long catalogItemId) {
        CatalogItem item = catalogs.findById(catalogItemId);
        if (item == null) {
            throw ApiException.notFound(MSG_ITEM_NOT_FOUND);
        }
        return item;
    }

    private static CatalogItemView toCatalogView(CatalogItem item, String catalogTypeCode) {
        return new CatalogItemView(item.id, catalogTypeCode, item.code, item.value, item.sortOrder, item.activeIndicator);
    }
}
