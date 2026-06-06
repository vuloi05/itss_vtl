$dst = 'C:\DU_AN\itss_vtl\Projects\HeThongDatHangNhapKhau\src'
Remove-Item -Recurse -Force "$dst"
New-Item -ItemType Directory -Force -Path "$dst" | Out-Null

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
        
        # Strip BOM if exists
        if ($bytes.Length -ge 3 -and $bytes[0] -eq 0xEF -and $bytes[1] -eq 0xBB -and $bytes[2] -eq 0xBF) {
            $bytes = $bytes[3..($bytes.Length-1)]
        }
        
        # Read as Windows-1258 (Vietnamese) to avoid Mojibake from CP1252 if it was encoded in 1258!
        # Wait, if we read as UTF-8, it might work for some, fail for others.
        # Actually, let's just read as UTF-8 first.
        $content = [System.Text.Encoding]::UTF8.GetString($bytes)
        
        # Adjust packages and imports
        $content = $content -replace '(?m)^package\s+([a-zA-Z0-9_.]+)\s*;', ("package ${pkg}.`$1;")
        $content = $content -replace '(?m)^import\s+((?!java|javax|org|com)[a-zA-Z0-9_.]+)\s*;', ("import ${pkg}.`$1;")
        
        # Write back without BOM
        $utf8NoBom = New-Object System.Text.UTF8Encoding $false
        [System.IO.File]::WriteAllText($f.FullName, $content, $utf8NoBom)
    }
}

# Cross-module patches
$f1 = "$dst\usecase_quanlyyeucau\dao\YeuCauNhapHangDAOImpl.java"
$text1 = [System.IO.File]::ReadAllText($f1, (New-Object System.Text.UTF8Encoding $false))
$text1 = $text1 -replace 'import usecase_quanlyyeucau\.entity\.ChiTietYeuCau;', 'import usecase_quanlyyeucau.entity.ChiTietYeuCau;' # just in case
$text1 = $text1 -replace 'usecase_quanlyyeucau\.entity\.ChiTietYeuCau', 'entity.ChiTietYeuCau'
$text1 = $text1 -replace 'entity\.ChiTietYeuCau', 'usecase_quanlyyeucau.entity.ChiTietYeuCau'
[System.IO.File]::WriteAllText($f1, $text1, (New-Object System.Text.UTF8Encoding $false))

$f2 = "$dst\usecase_doichieu\view\ManHinhDoiChieuNhapKho.java"
$text2 = [System.IO.File]::ReadAllText($f2, (New-Object System.Text.UTF8Encoding $false))
$text2 = $text2 -replace 'new view\.ManHinhDoiChieuNhapKho', 'new usecase_doichieu.view.ManHinhDoiChieuNhapKho'
[System.IO.File]::WriteAllText($f2, $text2, (New-Object System.Text.UTF8Encoding $false))

