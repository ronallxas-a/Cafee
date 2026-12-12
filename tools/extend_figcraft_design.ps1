param(
    [string]$Document = (Join-Path $PSScriptRoot '..\docs\KopiAI_Redesign.figcraft')
)

$ErrorActionPreference = 'Stop'
Add-Type -AssemblyName System.IO.Compression
Add-Type -AssemblyName System.IO.Compression.FileSystem

$documentPath = [IO.Path]::GetFullPath($Document)
$workDir = Join-Path ([IO.Path]::GetTempPath()) ('kopiai-figcraft-' + [guid]::NewGuid())
[IO.Directory]::CreateDirectory($workDir) | Out-Null

try {
    [IO.Compression.ZipFile]::ExtractToDirectory($documentPath, $workDir)
    $jsonPath = Join-Path $workDir 'document.json'
    $design = Get-Content -Raw $jsonPath | ConvertFrom-Json -AsHashtable -Depth 100

    if ($design.nodes.Values | Where-Object { $_.name -eq 'Supervisor & Supporting' }) {
        Write-Output 'Halaman Supervisor & Pendukung sudah tersedia; dokumen tidak diubah.'
        exit 0
    }

    $nextId = ([int](($design.nodes.Keys | ForEach-Object { [int]$_ } | Measure-Object -Maximum).Maximum)) + 1
    $espresso = @{ r = 0.12941177; g = 0.09411765; b = 0.07058824; a = 1.0 }
    $brown = @{ r = 0.34901962; g = 0.20784314; b = 0.12156863; a = 1.0 }
    $caramel = @{ r = 0.65882355; g = 0.47450980; b = 0.30588236; a = 1.0 }
    $cream = @{ r = 1.0; g = 0.97647060; b = 0.94901960; a = 1.0 }
    $warm = @{ r = 0.94509804; g = 0.89411765; b = 0.82352940; a = 1.0 }
    $green = @{ r = 0.18039216; g = 0.49019608; b = 0.19607843; a = 1.0 }
    $orange = @{ r = 0.90196080; g = 0.31764707; b = 0.0; a = 1.0 }
    $red = @{ r = 0.77647060; g = 0.15686275; b = 0.15686275; a = 1.0 }
    $muted = @{ r = 0.66; g = 0.58; b = 0.51; a = 1.0 }

    function Solid([hashtable]$color) { return @(@{ type = 'solid'; color = $color; opacity = 1.0; visible = $true; blend = 'normal' }) }
    function Add-Node([hashtable]$node) { $script:design.nodes[([string]$node.id)] = $node; $script:nextId++ }
    function Add-Frame([int]$parent, [string]$name, [double]$x, [double]$y, [double]$w, [double]$h, [hashtable]$fill, [double]$radius = 16) {
        $id = $script:nextId
        Add-Node @{ id = $id; name = $name; type = 'frame'; parent = $parent; transform = @(1.0,0.0,0.0,1.0,$x,$y); width = $w; height = $h; fills = Solid $fill; corners = @{ radii = @($radius,$radius,$radius,$radius); smoothing = 0.0 }; clip = $true }
        $script:design.nodes[([string]$parent)].children += $id
        return $id
    }
    function Add-Text([int]$parent, [string]$name, [string]$text, [double]$x, [double]$y, [double]$size, [hashtable]$fill, [bool]$bold = $false, [double]$width = 330) {
        $id = $script:nextId
        $style = @{ font_family = 'Inter'; font_style = $(if ($bold) {'Bold'} else {'Regular'}); font_size = $size; line_height = @{ unit = 'auto' }; letter_spacing = @{ unit = 'percent'; value = 0.0 }; decoration = 'none'; case = 'original'; fills = $null; link = $null }
        Add-Node @{ id = $id; name = $name; type = 'text'; characters = $text; style = $style; parent = $parent; blend = 'normal'; transform = @(1.0,0.0,0.0,1.0,$x,$y); width = $width; height = ($size + 5); fills = Solid $fill; child_layout = @{ sizing_h = 'hug'; sizing_v = 'hug'; absolute = $false; min_w = $null; max_w = $null; min_h = $null; max_h = $null; grid_column = $null; grid_row = $null; grid_column_span = 0; grid_row_span = 0 } }
        $script:design.nodes[([string]$parent)].children += $id
    }
    function Add-Card([int]$screen, [string]$title, [string]$body, [string]$badge, [hashtable]$badgeColor, [double]$y) {
        Add-Frame $screen "Card $title" 20 $y 350 96 $cream 16 | Out-Null
        Add-Text $screen "$title title" $title 35 ($y + 15) 14 $espresso $true 220
        Add-Text $screen "$title body" $body 35 ($y + 40) 11 $muted $false 250
        $badgeWidth = [Math]::Max(68, $badge.Length * 6.4 + 18)
        Add-Frame $screen "$title badge" (355 - $badgeWidth) ($y + 14) $badgeWidth 24 $badgeColor 12 | Out-Null
        Add-Text $screen "$title badge text" $badge (362 - $badgeWidth) ($y + 20) 9 $(if ($badgeColor -eq $warm) {$orange} else {$cream}) $true ($badgeWidth - 8)
    }
    function Add-Screen([int]$page, [string]$name, [double]$x, [double]$y, [string]$role, [string]$title, [string]$subtitle, [array]$cards) {
        $screen = Add-Frame $page $name $x $y 390 844 $espresso 28
        Add-Text $screen 'Role label' $role 20 22 10 $caramel $true
        Add-Text $screen 'Screen title' $title 20 42 20 $cream $true
        Add-Text $screen 'Screen subtitle' $subtitle 20 69 10 $muted $false
        Add-Frame $screen 'Top divider' 20 91 350 1 $brown 0 | Out-Null
        $currentY = 110
        foreach ($card in $cards) { Add-Card $screen $card[0] $card[1] $card[2] $card[3] $currentY; $currentY += 108 }
        Add-Frame $screen 'Primary action' 20 700 350 52 $caramel 14 | Out-Null
        Add-Text $screen 'Primary action label' $cards[0][4] 42 718 13 $cream $true 310
        Add-Frame $screen 'Bottom navigation' 0 770 390 74 $brown 0 | Out-Null
        Add-Text $screen 'Bottom navigation labels' 'Dashboard     Operasional     Laporan     Akun' 22 797 10 $warm $false 350
    }

    $pageId = $nextId
    Add-Node @{ id = $pageId; name = 'Supervisor & Supporting'; type = 'page'; background = $espresso; flows = @(); prototype = @{ device = 'None'; background = $espresso; rotation = 'portrait' }; children = @(); width = 0.0; height = 0.0 }

    Add-Screen $pageId 'Supervisor - 01 Dasbor Operasional' 50 50 'SUPERVISOR · KONTROL OPERASIONAL' 'Dasbor Shift Hari Ini' 'Pantau staf, antrean, stok, dan transaksi dari satu tempat.' @(
        @('Ringkasan shift', '42 pesanan · Rp 3.450.000 omzet hari ini', 'AKTIF', $green, 'Buka detail operasional'),
        @('Antrean perlu tindakan', '3 pesanan menunggu pembayaran dan 2 pesanan belum diracik.', '5 TINDAKAN', $orange, ''),
        @('Kehadiran staf', 'Kasir, barista, waiter, dan koki sudah tercatat on-duty.', '4 HADIR', $green, ''),
        @('Stok perlu dicek', 'Susu Fresh Milk dan Cup Premium mendekati batas minimum.', '2 KRITIS', $red, '')
    )
    Add-Screen $pageId 'Supervisor - 02 Validasi Stock Opname' 480 50 'SUPERVISOR · VALIDASI STOK' 'Persetujuan Stock Opname' 'Periksa selisih fisik sebelum stok sistem diperbarui.' @(
        @('Sesi opname #OPN-20261105-01', 'Dihitung Doni · 14:15 WIB · Area Bar', 'MENUNGGU', $orange, 'Setujui hasil opname'),
        @('Biji kopi Arabika', 'Sistem 14 kg · Fisik 13,45 kg · Selisih -550 gram', 'SELISIH', $red, ''),
        @('Cup Premium Reusable', 'Sistem 120 pcs · Fisik 118 pcs · Selisih -2 pcs', 'SELISIH', $red, ''),
        @('Catatan audit', 'Minta bukti foto dan alasan untuk setiap selisih signifikan.', 'WAJIB CEK', $warm, '')
    )
    Add-Screen $pageId 'Supervisor - 03 Laporan & Audit' 910 50 'SUPERVISOR · LAPORAN HARIAN' 'Laporan & Audit' 'Ringkas performa operasional dan tandai hal yang perlu tindak lanjut.' @(
        @('Penjualan per shift', 'Shift siang mencapai 86% dari target harian.', 'POSITIF', $green, 'Simpan laporan shift'),
        @('Menu terlaris', 'Kopi Susu Aren 18 porsi · Matcha Latte 12 porsi.', 'TOP MENU', $warm, ''),
        @('Pembatalan pesanan', '1 pembatalan hari ini; alasan tercatat oleh kasir.', 'DIAUDIT', $green, ''),
        @('Catatan supervisor', 'Tambahkan ringkasan kendala untuk admin sebelum tutup hari.', 'DRAF', $warm, '')
    )
    Add-Screen $pageId 'Admin - 07 Manajemen Pegawai' 50 950 'ADMIN · MANAJEMEN TIM' 'Pegawai & Jadwal Kerja' 'Kelola akun, akses, dan jadwal on-duty semua staf.' @(
        @('Staf bertugas hari ini', 'Rina · Doni · Bagas · Joko sedang berada dalam shift.', '4 ON-DUTY', $green, 'Tambah akun pegawai'),
        @('Akun menunggu aktivasi', '1 akun kasir baru perlu verifikasi nomor telepon.', '1 PENDING', $orange, ''),
        @('Pembagian peran', 'Kasir 2 · Barista 2 · Waiter 2 · Koki 1 · Supervisor 1.', '8 AKUN', $warm, ''),
        @('Jadwal besok', 'Draf jadwal pagi dan siang siap ditinjau sebelum publikasi.', 'DRAF', $warm, '')
    )
    Add-Screen $pageId 'Admin - 08 Pembayaran & Transfer' 480 950 'ADMIN · KEUANGAN' 'Pembayaran & Tujuan Transfer' 'Kelola metode pembayaran resmi dan rekonsiliasi transaksi.' @(
        @('Status pembayaran hari ini', '39 lunas · 3 menunggu bayar · 0 transaksi gagal.', '39 LUNAS', $green, 'Kelola metode pembayaran'),
        @('DANA e-Wallet', '0812-9876-5432 a/n KopiAI Official · status aktif.', 'AKTIF', $green, ''),
        @('Bank Mandiri', '137-00-1234567-8 a/n CV Kopi A/I · status aktif.', 'AKTIF', $green, ''),
        @('Rekonsiliasi transfer', '2 pembayaran transfer perlu dicocokkan dengan mutasi rekening.', 'PERLU CEK', $orange, '')
    )

    $design.next_id = $nextId
    $design | ConvertTo-Json -Depth 100 -Compress | Set-Content -NoNewline -Encoding utf8 $jsonPath
    $backupPath = "$documentPath.bak"
    Copy-Item -LiteralPath $documentPath -Destination $backupPath -Force
    Remove-Item -LiteralPath $documentPath -Force
    [IO.Compression.ZipFile]::CreateFromDirectory($workDir, $documentPath, [IO.Compression.CompressionLevel]::Optimal, $false)
    Write-Output "Desain dilengkapi: $documentPath"
    Write-Output "Cadangan dibuat: $backupPath"
}
finally {
    if (Test-Path -LiteralPath $workDir) { Remove-Item -LiteralPath $workDir -Recurse -Force }
}
