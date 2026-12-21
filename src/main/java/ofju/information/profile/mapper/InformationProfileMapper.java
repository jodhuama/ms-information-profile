package ofju.information.profile.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import ofju.information.profile.constant.LegalBasisListType;
import ofju.information.profile.dto.InformationProfileDtos.LegalBasisView;
import ofju.information.profile.dto.InformationProfileDtos.ReportType;
import ofju.information.profile.entity.CatalogItem;
import ofju.information.profile.entity.LegalBasis;

@Mapper(componentModel = MappingConstants.ComponentModel.CDI)
public interface InformationProfileMapper {

    default LegalBasisView toView(LegalBasis person, String documentTypeCode) {
        return new LegalBasisView(
                person.id,
                LegalBasisListType.valueOf(person.listType),
                documentTypeCode,
                "****" + person.documentLast4,
                person.fullName,
                person.reason,
                person.activeIndicator,
                person.loadedAt,
                person.batchId);
    }

    default ReportType toReportType(CatalogItem item) {
        return new ReportType(item.code, item.value);
    }
}
