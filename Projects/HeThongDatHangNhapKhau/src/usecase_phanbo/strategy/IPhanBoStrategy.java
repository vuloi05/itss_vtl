package usecase_phanbo.strategy;

import usecase_phanbo.dao.IThongTinKhoDAO;
import usecase_phanbo.dao.IThongTinSiteDAO;
import usecase_phanbo.entity.KetQuaPhanBo;
import usecase_phanbo.entity.MatHang;

import java.util.List;

/**
 * Interface cho thuật toán tính toán phân bổ.
 * Áp dụng Strategy Pattern để tuân thủ Open/Closed Principle.
 */
public interface IPhanBoStrategy {
    /**
     * Tính phân bổ cho 1 mặt hàng.
     *
     * @param matHang Mặt hàng cần phân bổ
     * @param khoDAO DAO truy xuất kho
     * @param siteDAO DAO truy xuất site
     * @return Danh sách kết quả phân bổ cho mặt hàng này
     */
    List<KetQuaPhanBo> tinhPhanBo(MatHang matHang, IThongTinKhoDAO khoDAO, IThongTinSiteDAO siteDAO);
}
