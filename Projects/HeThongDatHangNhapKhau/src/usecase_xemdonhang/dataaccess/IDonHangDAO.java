// Tac gia    : Nguyen Duc Toan - 20235846
package usecase_xemdonhang.dataaccess;

import java.util.List;

import usecase_xemdonhang.domainmodel.DonHang;
import usecase_xemdonhang.domainmodel.Site;

public interface IDonHangDAO {

    List<DonHang> findAll(int page, int pageSize);

    DonHang findByCode(String maDonHang);

    List<DonHang> findByFilters(String keyword, String trangThai, String phuongTienVT);

    int countAll();

    Site findSiteByCode(String maSite);
}
