package usecase_quanlyyeucau.dao;

import usecase_quanlyyeucau.entity.YeuCauNhapHang;
import java.util.List;
import java.util.Optional;

public interface YeuCauNhapHangDAO {
    
    List<YeuCauNhapHang> findByTrangThai(String trangThai);
    
    Optional<YeuCauNhapHang> findById(Long id);
    
    YeuCauNhapHang save(YeuCauNhapHang yeuCauNhapHang);
    
    
}