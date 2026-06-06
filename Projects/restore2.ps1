$dst = 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src'

# Backup modified files
Copy-Item "$dst\main\MainApplication.java" 'C:\DU_AN\itss_vtl\Projects\MainApplication.java.bak' -Force
Copy-Item "$dst\usecase_phanbo\view\PhanBoView.java" 'C:\DU_AN\itss_vtl\Projects\PhanBoView.java.bak' -Force

# Delete everything else
Remove-Item -Recurse -Force "$dst\*"

# Copy from original locations (putting them in their respective packages)
# Wait! In the original code, the packages are already named `usecase_...` right?
# Let's just copy everything into src.
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Vu Tien Loi\PhanBoTuDong_Refactored\src\*' "$dst\"
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Ha Trong Thang\src\*' "$dst\"
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Nguyen Duc Toan\XemChiTietDonHang\src\*' "$dst\"
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Nguyen Hai Dang\src\*' "$dst\"
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Tran Van Manh\NhapSoLuongTonKho\src\*' "$dst\"
Copy-Item -Recurse -Force 'C:\DU_AN\itss_vtl\Trinh Ngoc Quy\src\*' "$dst\"

# Strip BOM carefully using byte arrays
$files = Get-ChildItem -Path $dst -Filter *.java -Recurse
foreach ($f in $files) {
    $bytes = [System.IO.File]::ReadAllBytes($f.FullName)
    if ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
        [System.IO.File]::WriteAllBytes($f.FullName, $bytes[3..($bytes.Length-1)])
    }
}

# Restore modified files
Copy-Item 'C:\DU_AN\itss_vtl\Projects\MainApplication.java.bak' "$dst\main\MainApplication.java" -Force

# We MUST fix the encoding of PhanBoView.java.bak because it was corrupted too!
$content = [System.IO.File]::ReadAllText('C:\DU_AN\itss_vtl\Projects\PhanBoView.java.bak', [System.Text.Encoding]::UTF8)
$bytes = [System.Text.Encoding]::GetEncoding(1252).GetBytes($content)
$recovered = [System.Text.Encoding]::UTF8.GetString($bytes)
[System.IO.File]::WriteAllText("$dst\usecase_phanbo\view\PhanBoView.java", $recovered, [System.Text.Encoding]::UTF8)

# Patch YeuCauNhapHangDAOImpl
$f1 = "$dst\usecase_quanlyyeucau\dao\YeuCauNhapHangDAOImpl.java"
$text1 = [System.IO.File]::ReadAllText($f1, [System.Text.Encoding]::UTF8)
$text1 = $text1 -replace 'entity\.ChiTietYeuCau', 'usecase_quanlyyeucau.entity.ChiTietYeuCau'
[System.IO.File]::WriteAllText($f1, $text1, [System.Text.Encoding]::UTF8)

# Patch ManHinhDoiChieuNhapKho
$f2 = "$dst\usecase_doichieu\view\ManHinhDoiChieuNhapKho.java"
$text2 = [System.IO.File]::ReadAllText($f2, [System.Text.Encoding]::UTF8)
$text2 = $text2 -replace 'new view\.ManHinhDoiChieuNhapKho', 'new usecase_doichieu.view.ManHinhDoiChieuNhapKho'
[System.IO.File]::WriteAllText($f2, $text2, [System.Text.Encoding]::UTF8)

# Patch Main.java which might conflict, so delete it
Remove-Item -Force "$dst\Main.java" -ErrorAction SilentlyContinue

