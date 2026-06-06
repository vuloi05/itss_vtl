package usecase_phanbo.dao;

import usecase_phanbo.entity.YeuCauNhapHang;
import java.util.List;

public interface IYeuCauNhapHangDAO {
    List<YeuCauNhapHang> findByTrangThai(String trangThai);
    YeuCauNhapHang findById(String yeuCauID);
    void updateTrangThai(String yeuCauID, String trangThaiMoi);
}
