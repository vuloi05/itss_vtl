$dst = 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src'
Remove-Item -Recurse -Force "$dst\*"

$mappings = @{
    'Vu Tien Loi\PhanBoTuDong_Refactored' = 'usecase_phanbo'
    'Ha Trong Thang' = 'usecase_doichieu'
    'Nguyen Duc Toan\XemChiTietDonHang' = 'usecase_xemdonhang'
    'Nguyen Hai Dang' = 'usecase_quanlyyeucau'
    'Tran Van Manh\NhapSoLuongTonKho' = 'usecase_tonkho'
    'Trinh Ngoc Quy' = 'usecase_lapyeucau'
}

foreach ($key in $mappings.Keys) {
    $src = "C:\DU_AN\itss_vtl\$key\src"
    $pkg = $mappings[$key]
    $target = "$dst\$pkg"
    
    New-Item -ItemType Directory -Force -Path $target | Out-Null
    Copy-Item -Recurse -Force "$src\*" "$target\"
    
    $files = Get-ChildItem -Path $target -Filter *.java -Recurse
    foreach ($f in $files) {
        $bytes = [System.IO.File]::ReadAllBytes($f.FullName)
        if ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
            $bytes = $bytes[3..($bytes.Length-1)]
        }
        $content = [System.Text.Encoding]::UTF8.GetString($bytes)
        
        # Adjust packages and imports
        $content = $content -replace '(?m)^package\s+([a-zA-Z0-9_.]+)\s*;', ("package ${pkg}.`$1;")
        $content = $content -replace '(?m)^import\s+((?!java|javax|org|com)[a-zA-Z0-9_.]+)\s*;', ("import ${pkg}.`$1;")
        
        [System.IO.File]::WriteAllText($f.FullName, $content, [System.Text.Encoding]::UTF8)
    }
}

# Cross-module patches
$f1 = "$dst\usecase_quanlyyeucau\dao\YeuCauNhapHangDAOImpl.java"
$text1 = [System.IO.File]::ReadAllText($f1, [System.Text.Encoding]::UTF8)
$text1 = $text1 -replace 'usecase_quanlyyeucau\.entity\.ChiTietYeuCau', 'entity.ChiTietYeuCau' # Oops wait, the original was `entity.ChiTietYeuCau`, and I changed it to `usecase_quanlyyeucau.entity.ChiTietYeuCau`
$text1 = $text1 -replace '(?m)^import\s+entity\.ChiTietYeuCau\s*;', 'import usecase_quanlyyeucau.entity.ChiTietYeuCau;'
[System.IO.File]::WriteAllText($f1, $text1, [System.Text.Encoding]::UTF8)

$f2 = "$dst\usecase_doichieu\view\ManHinhDoiChieuNhapKho.java"
$text2 = [System.IO.File]::ReadAllText($f2, [System.Text.Encoding]::UTF8)
$text2 = $text2 -replace 'new view\.ManHinhDoiChieuNhapKho', 'new usecase_doichieu.view.ManHinhDoiChieuNhapKho'
[System.IO.File]::WriteAllText($f2, $text2, [System.Text.Encoding]::UTF8)

