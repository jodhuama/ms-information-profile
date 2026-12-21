package ofju.information.profile.service.impl;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import ofju.information.profile.dto.InformationProfileDtos.ReportType;
import ofju.information.profile.dto.InformationProfileDtos.ReportTypeList;
import ofju.information.profile.mapper.InformationProfileMapper;
import ofju.information.profile.repository.CatalogRepository;
import ofju.information.profile.service.ReportTypeService;

import static ofju.information.profile.validation.ProfileRules.REPORT_TYPE_CATALOG;

import java.util.List;

@ApplicationScoped
public class ReportTypeServiceImpl implements ReportTypeService {

    @Inject
    CatalogRepository catalogs;
    @Inject
    InformationProfileMapper mapper;

    @Override
    @Transactional
    public ReportTypeList listReportTypes() {
        List<ReportType> data = catalogs.activeItems(REPORT_TYPE_CATALOG).stream()
                .map(item -> mapper.toReportType(item))
                .toList();
        return new ReportTypeList(data);
    }
}
