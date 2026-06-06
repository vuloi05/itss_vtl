package usecase_phanbo.dao;

import usecase_phanbo.entity.ThongTinKho;
import java.util.List;

public interface IThongTinKhoDAO {
    List<ThongTinKho> findByMaHang(String maHang);
}
