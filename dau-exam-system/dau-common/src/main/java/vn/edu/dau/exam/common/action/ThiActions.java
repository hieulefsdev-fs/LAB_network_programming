package vn.edu.dau.exam.common.action;

/** MOD-05 Thi và giám sát thi, MOD-06 Ôn tập. */
public final class ThiActions {
    // Sinh viên
    public static final String LICH_THI = "SV_LICH_THI";
    public static final String VAO_THI = "SV_VAO_THI";
    public static final String LUU_DAP_AN = "SV_LUU_DAP_AN";
    public static final String NOP_BAI = "SV_NOP_BAI";
    public static final String ANH = "SV_ANH";
    public static final String KET_QUA = "SV_KET_QUA";
    public static final String PHUC_KHAO = "SV_PHUC_KHAO";
    public static final String ON_HOC_PHAN = "SV_ON_HOC_PHAN";
    public static final String ON_TAO = "SV_ON_TAO";
    public static final String ON_NOP = "SV_ON_NOP";
    public static final String ON_LICH_SU = "SV_ON_LICH_SU";
    public static final String ON_XEM = "SV_ON_XEM";
    // Cán bộ coi thi / Phòng Khảo thí
    public static final String LICH_COI_THI = "GS_LICH_COI_THI";
    public static final String PHONG_DS = "GS_PHONG_DS";
    public static final String PHAT_MA = "GS_PHAT_MA";
    public static final String THI_SINH = "GS_THI_SINH";
    public static final String DUNG_BAI = "GS_DUNG_BAI";
    public static final String KY_BIEN_BAN = "GS_KY_BIEN_BAN";
    // EVENT server đẩy
    public static final String EVENT_PHONG_MO = "PHONG_MO";
    public static final String EVENT_KET_THUC = "BAI_LAM_KET_THUC";
    public static final String EVENT_GIAM_SAT = "GIAM_SAT";

    private ThiActions() {}
}