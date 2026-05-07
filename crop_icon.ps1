Add-Type -AssemblyName System.Drawing
$srcPath = "D:\coding\savera last war\icon debt sleep.png"
$dstPath = "D:\coding\savera last war\savera_mobile-main\app\src\main\res\drawable\ic_debt_sleep.png"
$bmp = [System.Drawing.Bitmap]::new($srcPath)
$minX = $bmp.Width; $maxX = 0; $minY = $bmp.Height; $maxY = 0
for ($y = 0; $y -lt $bmp.Height; $y++) {
    for ($x = 0; $x -lt $bmp.Width; $x++) {
        $px = $bmp.GetPixel($x, $y)
        if ($px.A -gt 10) {
            if ($x -lt $minX) { $minX = $x }
            if ($x -gt $maxX) { $maxX = $x }
            if ($y -lt $minY) { $minY = $y }
            if ($y -gt $maxY) { $maxY = $y }
        }
    }
}
Write-Host "Content bounds: ($minX,$minY) to ($maxX,$maxY)"
$pad = [int](([Math]::Max($maxX - $minX, $maxY - $minY)) * 0.05)
$x1 = [Math]::Max(0, $minX - $pad)
$y1 = [Math]::Max(0, $minY - $pad)
$x2 = [Math]::Min($bmp.Width - 1, $maxX + $pad)
$y2 = [Math]::Min($bmp.Height - 1, $maxY + $pad)
$cw = $x2 - $x1 + 1
$ch = $y2 - $y1 + 1
$cropped = [System.Drawing.Bitmap]::new($cw, $ch)
$g = [System.Drawing.Graphics]::FromImage($cropped)
$g.DrawImage($bmp, [System.Drawing.Rectangle]::new(0, 0, $cw, $ch), [System.Drawing.Rectangle]::new($x1, $y1, $cw, $ch), [System.Drawing.GraphicsUnit]::Pixel)
$g.Dispose()
$cropped.Save($dstPath, [System.Drawing.Imaging.ImageFormat]::Png)
$cropped.Dispose()
$bmp.Dispose()
Write-Host "Saved: ${cw}x${ch} to $dstPath"
