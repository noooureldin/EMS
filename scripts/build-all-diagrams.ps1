# Rebuilds docs/diagrams/00-all-diagrams.drawio from the individual diagram files.
# Run from the repo root:  powershell -ExecutionPolicy Bypass -File scripts\build-all-diagrams.ps1
# The individual files are the source of truth. Never edit 00-all-diagrams.drawio by hand.
$root = Split-Path -Parent $PSScriptRoot
$dir  = Join-Path $root 'docs\diagrams'
$order = @(
  'class-diagram','usecase-diagram',
  'sequence-1-startup','sequence-2-login','sequence-3-add-employee',
  'sequence-4-search-update','sequence-5-delete-employee','sequence-6-departments',
  'activity-add-employee','state-diagram','object-diagram','package-diagram',
  'gui\navigation','gui\wireframe-1-login','gui\wireframe-2-dashboard',
  'gui\wireframe-3-add-employee','gui\wireframe-4-view-employees',
  'gui\wireframe-5-search-update','gui\wireframe-6-departments','gui\theme-and-layout-rules'
)
$out = New-Object System.Xml.XmlDocument
$mx = $out.CreateElement('mxfile')
$mx.SetAttribute('host', 'app.diagrams.net')
[void]$out.AppendChild($mx)
$count = 0
foreach ($name in $order) {
    $path = Join-Path $dir ($name + '.drawio')
    if (-not (Test-Path $path)) { Write-Error "Missing file: $path"; exit 1 }
    $doc = New-Object System.Xml.XmlDocument
    $doc.Load($path)
    $page = $doc.SelectSingleNode('/mxfile/diagram')
    if ($null -eq $page) { Write-Error "No diagram page in $path"; exit 1 }
    [void]$mx.AppendChild($out.ImportNode($page, $true))
    $count++
}
$settings = New-Object System.Xml.XmlWriterSettings
$settings.Indent = $true
$settings.Encoding = New-Object System.Text.UTF8Encoding($false)
$target = Join-Path $dir '00-all-diagrams.drawio'
$writer = [System.Xml.XmlWriter]::Create($target, $settings)
$out.Save($writer)
$writer.Close()
Write-Host "Wrote $target with $count pages."
