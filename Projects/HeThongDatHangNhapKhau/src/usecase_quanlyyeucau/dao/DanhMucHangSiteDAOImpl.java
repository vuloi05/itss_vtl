package usecase_quanlyyeucau.dao;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DanhMucHangSiteDAOImpl implements DanhMucHangSiteDAO {
    
    private final Map<String, List<String>> danhMucSite = new HashMap<>();

    public DanhMucHangSiteDAOImpl() {
        initMockData();
    }

    private void initMockData() {
        // Site S01 (Nhật Bản)
        danhMucSite.put("S01", Arrays.asList("MH001", "MH002", "MH004", "MH007", "MH008", "MH009", "MH010"));
        
        // Site S02 (Hàn Quốc)
        danhMucSite.put("S02", Arrays.asList("MH002", "MH003", "MH005", "MH007", "MH008", "MH009", "MH010"));
        
        // Site S03 (Trung Quốc)
        danhMucSite.put("S03", Arrays.asList("MH001", "MH003", "MH005"));
        
        // Site S04 (Đài Loan)
        danhMucSite.put("S04", Arrays.asList("MH001", "MH002", "MH004"));
        
        // Site S05 (Singapore)
        danhMucSite.put("S05", Arrays.asList("MH004", "MH006"));
        
        // Site S06 (Malaysia)
        danhMucSite.put("S06", Arrays.asList("MH003", "MH005"));
        
        // Site S07 (Thái Lan)
        danhMucSite.put("S07", Arrays.asList("MH002", "MH007"));
    }

    @Override
    public boolean existsBySiteMaSiteAndMaHang(String maSite, String maHang) {
        List<String> hangCuaSite = danhMucSite.get(maSite);
        return hangCuaSite != null && hangCuaSite.contains(maHang);
    }
}