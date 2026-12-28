package ofju.information.profile.validation;

public final class ProfileRules {

    public static final String NOT_BLANK = "^(?!\\s*$)[\\s\\S]*$";

    public static final int DESCRIPTION_MAX = 120;

    public static final int LIMIT_MIN = 1;
    public static final int LIMIT_MAX = 50;
    public static final int OFFSET_MIN = 0;
    public static final int OFFSET_MAX = 10000;

    public static final String MSG_BODY = "Los datos de la solicitud son obligatorios.";
    public static final String MSG_DATE = "La fecha del día no hábil es obligatoria.";
    public static final String MSG_ACTIVE = "El indicador de activo es obligatorio.";
    public static final String MSG_DESCRIPTION = "La descripción debe tener entre 1 y " + DESCRIPTION_MAX + " caracteres.";
    public static final String MSG_BASE_TYPE = "El tipo de base debe ser PEP_MEDIATICOS, SENSIBLES, CAJA_SEGURIDAD, FIDEICOMISO o CUENTAS_REUTILIZADAS.";
    public static final String MSG_LIST_TYPE = "La lista debe ser PEP_MEDIATICOS o SENSIBLES.";
    public static final String MSG_LOAD_MODE = "El modo de carga debe ser REPLACE o APPEND.";
    public static final String MSG_DOCUMENT = "El identificador del documento es obligatorio.";
    public static final String MSG_FROM = "La fecha inicial es obligatoria.";
    public static final String MSG_TO = "La fecha final es obligatoria.";
    public static final String MSG_LIMIT = "El límite debe estar entre " + LIMIT_MIN + " y " + LIMIT_MAX + ".";
    public static final String MSG_OFFSET = "El desplazamiento debe estar entre " + OFFSET_MIN + " y " + OFFSET_MAX + ".";
    public static final String MSG_RANGE = "El rango es inválido: la fecha inicial es posterior a la final.";
    public static final String MSG_LOAD_IN_PROGRESS = "Ya hay una carga en proceso para esta lista.";
    public static final String MSG_FILE_NOT_FOUND = "El archivo no existe en Document Directory.";
    public static final String MSG_FILE_NOT_BULK = "El archivo debe estar registrado como CARGA_MASIVA.";
    public static final String MSG_FILE_NOT_READY = "El archivo no está activo o todavía no terminó de cifrarse.";

    public static final String MSG_PATH_ID = "El identificador tiene un formato inválido.";

    public static final String REPORT_TYPE_CATALOG = "TIPO_REPORTE";

    public static final String MSG_CATALOG_REQUIRED = "El tipo de catálogo, el código y el texto son obligatorios.";
    public static final String MSG_TYPE_NOT_FOUND = "El tipo de catálogo no existe.";
    public static final String MSG_ITEM_NOT_FOUND = "El elemento de catálogo no existe.";
    public static final String MSG_CODE_DUPLICATE = "Ya existe un elemento con ese código en el catálogo.";
    public static final String MSG_VALUE_DUPLICATE = "Ya existe un elemento con ese texto en el catálogo.";

    public static final String CALENDAR_TYPE = "feriado";
    public static final String MSG_DESCRIPTION_REQUIRED_NEW_DAY = "La descripción es obligatoria para un día nuevo.";

    private ProfileRules() {
    }
}
