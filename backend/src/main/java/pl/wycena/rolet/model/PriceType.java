package pl.wycena.rolet.model;

// typy stawek cenowych
public enum PriceType {
    M2("m2"),
    MBS("mbS"),
    MBW("mbW"),
    SZT("szt"),
    PERCENT("%");

    private final String code;

    PriceType(String code) {
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    // mapowanie kodu typu ceny (m2, mbS, mbW, szt, %) na enum
    public static PriceType fromCode(String code) {
        if (code == null) {
            throw new IllegalArgumentException("Typ ceny nie może być pusty");
        }
        for (PriceType type : values()) {
            if (type.code.equalsIgnoreCase(code.trim())) {
                return type;
            }
        }
        throw new IllegalArgumentException("Nieznany typ ceny: " + code);
    }
}
