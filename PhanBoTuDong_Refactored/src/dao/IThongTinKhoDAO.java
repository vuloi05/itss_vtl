package dao;

import entity.ThongTinKho;
import java.util.List;

public interface IThongTinKhoDAO {
    List<ThongTinKho> findByMaHang(String maHang);
}
