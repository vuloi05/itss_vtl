package usecase_xemdonhang.dataaccess;

import java.util.ArrayList;
import java.util.List;

import usecase_xemdonhang.domainmodel.MatHangDonHang;
import shared.database.SharedDataStore;
import shared.entity.SharedDonHang;
import shared.entity.SharedChiTietDonHang;

public class MatHangDonHangDAO {

    public MatHangDonHangDAO() {
    }

    public List<MatHangDonHang> findByOrderCode(String maDonHang) {
        List<MatHangDonHang> result = new ArrayList<>();
        List<SharedDonHang> sharedList = SharedDataStore.getInstance().getAllDonHang();
        
        for (SharedDonHang sdh : sharedList) {
            if (sdh.getId().equals(maDonHang)) {
                for (SharedChiTietDonHang sct : sdh.getChiTietList()) {
                    result.add(new MatHangDonHang(sct.getMaSanPham(), sct.getTenSanPham(), sct.getSoLuong(), "Cái", "Tàu"));
                }
                break;
            }
        }
        return result;
    }
}