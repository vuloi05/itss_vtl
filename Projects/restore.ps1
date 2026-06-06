Remove-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src\*'

Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Vu Tien Loi\PhanBoTuDong_Refactored\src\*' 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src\'
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Ha Trong Thang\DoiChieuNhapKho\src\*' 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src\'
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Nguyen Duc Toan\XemChiTietDonHang\src\*' 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src\'
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Nguyen Hai Dang\QuanLyYeuCauNhapHang\src\*' 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src\'
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Tran Van Manh\NhapSoLuongTonKho\src\*' 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src\'
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Trinh Ngoc Quy\LapYeuCauNhapHang\src\*' 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src\'

$files = Get-ChildItem -Path 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src' -Filter *.java -Recurse
foreach ($f in $files) {
    $bytes = [System.IO.File]::ReadAllBytes($f.FullName)
    if ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
        [System.IO.File]::WriteAllBytes($f.FullName, $bytes[3..($bytes.Length-1)])
    }
}

$f1 = 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src\usecase_quanlyyeucau\dao\YeuCauNhapHangDAOImpl.java'
$text1 = [System.IO.File]::ReadAllText($f1, [System.Text.Encoding]::UTF8)
$text1 = $text1 -replace 'entity\.ChiTietYeuCau', 'usecase_quanlyyeucau.entity.ChiTietYeuCau'
[System.IO.File]::WriteAllText($f1, $text1, [System.Text.Encoding]::UTF8)

$f2 = 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src\usecase_doichieu\view\ManHinhDoiChieuNhapKho.java'
$text2 = [System.IO.File]::ReadAllText($f2, [System.Text.Encoding]::UTF8)
$text2 = $text2 -replace 'new view\.ManHinhDoiChieuNhapKho', 'new usecase_doichieu.view.ManHinhDoiChieuNhapKho'
[System.IO.File]::WriteAllText($f2, $text2, [System.Text.Encoding]::UTF8)

