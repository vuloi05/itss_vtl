package usecase_phanbo.dao;

import usecase_phanbo.entity.KetQuaPhanBo;
import java.util.List;

public interface IKetQuaPhanBoDAO {
    void saveAll(List<KetQuaPhanBo> dsKetQua);
    List<KetQuaPhanBo> findAll();
    void clear();
}
