$ErrorActionPreference = "Stop"

$rootDir = Split-Path -Parent $PSScriptRoot
$srcDir = Join-Path $rootDir "ref\hymn"
$dstDir = Join-Path $rootDir "app\src\main\assets\hymn_scores"
New-Item -ItemType Directory -Force -Path $dstDir | Out-Null

$key = [System.Text.Encoding]::UTF8.GetBytes("OurFathe")
$des = [System.Security.Cryptography.DES]::Create()
$des.Mode = [System.Security.Cryptography.CipherMode]::ECB
$des.Padding = [System.Security.Cryptography.PaddingMode]::None
$iv = [byte[]]@(0,0,0,0,0,0,0,0)

$files = Get-ChildItem -Path $srcDir -File | Sort-Object Name
$ok = 0
$fail = 0
$chunkSize = 8192

foreach ($f in $files) {
    $bytes = [System.IO.File]::ReadAllBytes($f.FullName)
    $encLen = [Math]::Floor($bytes.Length / $chunkSize) * $chunkSize
    $rem = $bytes.Length - $encLen

    $outBytes = New-Object byte[] $bytes.Length
    if ($encLen -gt 0) {
        $dec = $des.CreateDecryptor($key, $iv)
        $decPart = $dec.TransformFinalBlock($bytes, 0, $encLen)
        $dec.Dispose()
        [System.Buffer]::BlockCopy($decPart, 0, $outBytes, 0, $encLen)
    }
    if ($rem -gt 0) {
        [System.Buffer]::BlockCopy($bytes, $encLen, $outBytes, $encLen, $rem)
    }

    $hdr = [System.Text.Encoding]::ASCII.GetString($outBytes, 0, 6)
    if (($hdr -eq "GIF89a" -or $hdr -eq "GIF87a") -and $outBytes[$outBytes.Length - 1] -eq 0x3b) {
        $ok++
    } else {
        $fail++
        Write-Warning "Header/Trailer check warning for $($f.Name): hdr=$hdr last=$($outBytes[$outBytes.Length - 1].ToString('x2'))"
    }

    $outPath = Join-Path $dstDir "$($f.Name).gif"
    [System.IO.File]::WriteAllBytes($outPath, $outBytes)
}

$des.Dispose()
Write-Output "Decrypted $ok / $($files.Count) hymn scores cleanly (warnings: $fail) -> $dstDir"
