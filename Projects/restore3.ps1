$dst = 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src'

# Note: I am NOT copying Vu Tien Loi because PhanBoView.java is already perfect in $dst.
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Ha Trong Thang\src\*' "$dst\"
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Nguyen Duc Toan\XemChiTietDonHang\src\*' "$dst\"
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Nguyen Hai Dang\src\*' "$dst\"
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Tran Van Manh\NhapSoLuongTonKho\src\*' "$dst\"
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Trinh Ngoc Quy\src\*' "$dst\"

# Strip BOM carefully using byte arrays ONLY for the newly copied files
# Actually, let's just do it for all java files
$files = Get-ChildItem -Path $dst -Filter *.java -Recurse
foreach ($f in $files) {
    $bytes = [System.IO.File]::ReadAllBytes($f.FullName)
    if ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
        [System.IO.File]::WriteAllBytes($f.FullName, $bytes[3..($bytes.Length-1)])
    }
}

# Cross-module patches
$f1 = "$dst\usecase_quanlyyeucau\dao\YeuCauNhapHangDAOImpl.java"
if (Test-Path $f1) {
    $text1 = [System.IO.File]::ReadAllText($f1, [System.Text.Encoding]::UTF8)
    $text1 = $text1 -replace 'entity\.ChiTietYeuCau', 'usecase_quanlyyeucau.entity.ChiTietYeuCau'
    [System.IO.File]::WriteAllText($f1, $text1, [System.Text.Encoding]::UTF8)
}

$f2 = "$dst\usecase_doichieu\view\ManHinhDoiChieuNhapKho.java"
if (Test-Path $f2) {
    $text2 = [System.IO.File]::ReadAllText($f2, [System.Text.Encoding]::UTF8)
    $text2 = $text2 -replace 'new view\.ManHinhDoiChieuNhapKho', 'new usecase_doichieu.view.ManHinhDoiChieuNhapKho'
    [System.IO.File]::WriteAllText($f2, $text2, [System.Text.Encoding]::UTF8)
}

# Clean up any leftover Main.java from the copied projects
Get-ChildItem -Path $dst -Filter Main.java -Recurse | Where-Object { $_.FullName -notmatch 'main\\MainApplication.java' } | Remove-Item -Force

