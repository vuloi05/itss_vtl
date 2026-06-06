package usecase_quanlyyeucau;

import service.*;
import dao.DanhMucHangSiteDAOImpl;
import dao.SiteDAOImpl;
import dao.YeuCauNhapHangDAOImpl;
import dto.LocSiteResult;
import dto.SiteGroupDTO;
import entity.ChiTietYeuCau;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

/**
 *
 * Data cố định trong DAO:
 *   YC id=1 : MH001, MH002  (CHO_XU_LY)
 *   YC id=2 : MH005, MH003  (CHO_XU_LY)
 *   YC id=3 : MH001         (DA_XU_LY)
 *
 * DanhMucHangSite:
 *   S01(JP) : MH001 MH002 MH004 MH007
 *   S02(KR) : MH002 MH003 MH005 MH007
 *   S03(CN) : MH001 MH003 MH005
 *   S04(TW) : MH001 MH002 MH004
 *   S05(SG) : MH004 MH006
 *   S06(MY) : MH003 MH005
 *   S07(TH) : MH002 MH007
 *
 * SiteDAO.findSitesByMaHangs() luôn trả về cả 7 site.
 */
public class YeuCauNhapHangServiceTest {

    private YeuCauNhapHangService service;
    private YeuCauNhapHangDAOImpl yeuCauDAO;

    @Before
    public void setUp() {
        yeuCauDAO = new YeuCauNhapHangDAOImpl();
        service = new YeuCauNhapHangService(
            yeuCauDAO,
            new SiteDAOImpl(),
            new DanhMucHangSiteDAOImpl()
        );
    }

    // ════════════════════════════════════════════════════════════════════════
    // PHẦN 1 — KIỂM THỬ HỘP ĐEN
    // ════════════════════════════════════════════════════════════════════════

    /**
     * [BB-TC01] Đầu vào hợp lệ, tất cả mặt hàng đều có site.
     * YC id=1: MH001, MH002
     *   → Cả 2 đều xuất hiện trong nhiều site → maHangKhongCoSite phải rỗng.
     */
    @Test
    public void bb_yeuCauHopLe_tatCaHangCoSite_khongCoHangThieu() {
        LocSiteResult result = service.locVaPhanNhomSite(1L);

        assertNotNull(result);
        assertTrue(
            "Phải có ít nhất 1 site nhận hàng",
            result.getSiteGroups().size() > 0
        );
        assertTrue(
            "Không được có mặt hàng thiếu site",
            result.getMaHangKhongCoSite().isEmpty()
        );
    }

    /**
     * [BB-TC02] Đầu vào hợp lệ, tất cả mặt hàng vẫn có site.
     * YC id=2: MH005, MH003
     *   → MH005: S02, S03, S06 | MH003: S02, S03, S06 → không thiếu site.
     */
    @Test
    public void bb_yeuCauHopLe_hangMH005MH003_deuCoSite() {
        LocSiteResult result = service.locVaPhanNhomSite(2L);

        assertNotNull(result);
        assertTrue(result.getMaHangKhongCoSite().isEmpty());
    }

    /**
     * [BB-TC03] Đầu vào là id không tồn tại → phải ném RuntimeException.
     */
    @Test(expected = RuntimeException.class)
    public void bb_yeuCauIdKhongTonTai_nemException() {
        service.locVaPhanNhomSite(999L);
    }

    /**
     * [BB-TC04] Kết quả trả về đúng kiểu LocSiteResult, không null.
     */
    @Test
    public void bb_ketQuaTraVe_dungKieu_khongNull() {
        LocSiteResult result = service.locVaPhanNhomSite(1L);
        assertNotNull(result);
        assertNotNull(result.getSiteGroups());
        assertNotNull(result.getMaHangKhongCoSite());
    }

    /**
     * [BB-TC05] yeuCauId được giữ nguyên trong kết quả trả về.
     */
    @Test
    public void bb_yeuCauId_duocGiuNguyenTrongKetQua() {
        LocSiteResult result = service.locVaPhanNhomSite(1L);
        assertEquals(Long.valueOf(1L), result.getYeuCauId());
    }


    // ════════════════════════════════════════════════════════════════════════
    // PHẦN 2 — KIỂM THỬ HỘP TRẮNG
    // ════════════════════════════════════════════════════════════════════════

    /**
     * [WB-TC01] Nhánh: existsBySiteMaSiteAndMaHang trả false
     * → Hàng đó KHÔNG được thêm vào hangCuaSite của site đó
     *
     * S05(SG) chỉ có MH004, MH006 → không có MH001, MH002
     * Verify: S05 không xuất hiện trong siteGroups của YC id=1
     */
    @Test
    public void wb_siteKhongCungCapHang_khongDuocThemVaoSiteGroups() {
        LocSiteResult result = service.locVaPhanNhomSite(1L);

        boolean s05CoTrong = result.getSiteGroups().stream()
            .anyMatch(g -> g.getSite().getMaSite().equals("S05"));

        assertFalse("S05 không có MH001/MH002, không được xuất hiện", s05CoTrong);
    }

    /**
     * [WB-TC02] Nhánh: hangCuaSite.isEmpty() == true
     * → SiteGroupDTO không được tạo cho site đó
     *
     * Tương tự WB-TC02: S05 không cung cấp MH001 lẫn MH002
     * → hangCuaSite của S05 rỗng → không add vào siteGroups
     */
    @Test
    public void wb_hangCuaSiteRong_siteKhongDuocTaoDTOGroup() {
        LocSiteResult result = service.locVaPhanNhomSite(1L);

        // S05 và S06 đều không có MH001/MH002
        long soSiteKhongLienQuan = result.getSiteGroups().stream()
            .filter(g ->
                g.getSite().getMaSite().equals("S05") ||
                g.getSite().getMaSite().equals("S06")
            ).count();

        assertEquals("S05 và S06 phải bị loại hoàn toàn", 0L, soSiteKhongLienQuan);
    }

    /**
     * [WB-TC03] Nhánh: maHangDaCoSite.contains() == false
     * → Hàng đó được add vào maHangKhongCoSite
     *
     * Tạo yêu cầu mới chứa mã hàng "MH_FAKE" không có trong bất kỳ site nào.
     */
    @Test
    public void wb_maHangKhongCoSiteNao_duocAddVaoListThieu() {
        // Tạo yêu cầu mới có hàng không tồn tại trong DanhMucHangSite
        entity.YeuCauNhapHang ycMoi = new entity.YeuCauNhapHang("YC_TEST", "CHO_XU_LY");
        entity.ChiTietYeuCau ctFake = new entity.ChiTietYeuCau();
        ctFake.setMaHang("MH_FAKE");
        ycMoi.setChiTietYeuCaus(List.of(ctFake));
        yeuCauDAO.save(ycMoi); // id tự sinh = 4

        LocSiteResult result = service.locVaPhanNhomSite(4L);

        assertTrue(
            "MH_FAKE phải nằm trong danh sách hàng thiếu site",
            result.getMaHangKhongCoSite().contains("MH_FAKE")
        );
    }

    /**
     * [WB-TC04] Nhánh: maHangDaCoSite.contains() == true
     * → Hàng đó KHÔNG được add vào maHangKhongCoSite
     *
     * YC id=1: MH001, MH002 đều có site → list thiếu phải rỗng
     */
    @Test
    public void wb_maHangDaCoSite_khongDuocAddVaoListThieu() {
        LocSiteResult result = service.locVaPhanNhomSite(1L);

        assertFalse(
            "MH001 đã có site, không được nằm trong list thiếu",
            result.getMaHangKhongCoSite().contains("MH001")
        );
        assertFalse(
            "MH002 đã có site, không được nằm trong list thiếu",
            result.getMaHangKhongCoSite().contains("MH002")
        );
    }

    /**
     * [WB-TC05] Kiểm tra vòng for ngoài (duyệt từng site)
     * SiteDAO trả về 7 site → method phải duyệt đủ 7,
     * chỉ giữ lại những site có ít nhất 1 hàng khớp.
     *
     * YC id=1 (MH001, MH002):
     *   Có hàng : S01, S02, S03, S04, S07  → 5 site
     *   Không có: S05, S06               → 2 site bị loại
     */
    @Test
    public void wb_vongLapSite_chiGiuSiteCoBatKyHangKhop() {
        LocSiteResult result = service.locVaPhanNhomSite(1L);

        // Đúng 5 site có MH001 hoặc MH002
        assertEquals("Phải có đúng 5 site sau khi lọc", 5, result.getSiteGroups().size());
    }
}
