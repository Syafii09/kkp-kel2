param([switch]$Uji,[switch]$UjiForm,[switch]$Minimal,[switch]$UjiPresentasi)
if (($UjiPresentasi -and ($Uji -or $UjiForm -or $Minimal)) -or ($Uji -and $UjiForm)) {
    throw 'Pilih satu mode demo atau pengujian.'
}
Push-Location -LiteralPath $PSScriptRoot
$lama=@{}
foreach($k in 'JAVA_HOME','MYSQL_PWD','TEST_PORT','KKP_URL','KKP_PASSWORD','KKP_USER'){
    $lama[$k]=[Environment]::GetEnvironmentVariable($k)
}
try {
$env:JAVA_HOME='C:\Program Files\Apache NetBeans\jdk';$ant='C:\Program Files\Apache NetBeans\extide\ant\bin\ant.bat';$db='C:\xampp\mysql\bin';
$ErrorActionPreference='Stop'
$base=(New-Item -ItemType Directory -Path (Join-Path $env:TEMP ('kkpaudit'+[guid]::NewGuid().ToString('N')))).FullName
$env:MYSQL_PWD=[guid]::NewGuid().ToString('N')
$port=Get-Random -Minimum 41000 -Maximum 48000
$env:TEST_PORT=$port
$src=Get-Content -Raw -Encoding UTF8 '.\database\skema-demo.sql'
$cp=(Resolve-Path '.\dist-revisi\KKP_Kel2.jar').Path
$testSource=(Resolve-Path '.\test\Uji.java').Path
$mig=Get-Content -Raw -Encoding UTF8 '.\database\migrations\2026_12_pinjaman.sql'
$mig += [Environment]::NewLine + (Get-Content -Raw -Encoding UTF8 '.\database\migrations\2026_12_shu.sql')
$mig += [Environment]::NewLine + (Get-Content -Raw -Encoding UTF8 '.\database\migrations\2026_12_shu_draft.sql')
$seed=if($Uji -or $UjiForm -or $Minimal){'.\database\contoh.sql'}else{'.\database\presentasi.sql'}
$contoh=Get-Content -Raw -Encoding UTF8 $seed
if ($UjiPresentasi) { $testSource=(Resolve-Path '.\test\UjiPresentasi.java').Path }
if ($UjiForm) { $testSource=(Resolve-Path '.\test\UjiForm.java').Path }
Set-Location $base
& "$db\mysql_install_db.exe" "--datadir=$base\data" "--password=$env:MYSQL_PWD" "--port=$port" -s
if($LASTEXITCODE){throw 'init'}
$proc=Start-Process "$db\mysqld.exe" -ArgumentList @('--no-defaults','--basedir=C:\xampp\mysql',('--datadir="'+$base+'\data"'),'--bind-address=127.0.0.1',"--port=$port",'--skip-log-bin','--local-infile=0','--console') -WindowStyle Hidden -PassThru -RedirectStandardError "$base\startup.log"
$opts=@('--no-defaults','-h127.0.0.1',"-P$port",'-uroot','--protocol=tcp','--default-character-set=utf8mb4')
Start-Sleep -Seconds 3
if($proc.HasExited){Get-Content startup.log -Tail 4;throw 'startup'}
try{
$actual=& "$db\mysql.exe" @opts -N -r -e 'select @@datadir'
$actual=$actual.Replace('/','\');if(!$actual -or $actual.TrimEnd('\') -ne "$base\data"){throw 'wrong instance'}
$OutputEncoding=[Text.UTF8Encoding]::new($false)
("CREATE DATABASE audit; USE audit; SET FOREIGN_KEY_CHECKS=0;"+[Environment]::NewLine+$src) | & "$db\mysql.exe" @opts 2> import.log
if($LASTEXITCODE){throw 'import'}
$mig | & "$db\mysql.exe" @opts audit
if($LASTEXITCODE){throw 'migrasi'}
$env:KKP_URL="jdbc:mysql://127.0.0.1:$port/audit?useSSL=false&serverTimezone=Asia/Jakarta"
$env:KKP_PASSWORD=$env:MYSQL_PWD
$env:KKP_USER="root"
$contoh | & "$db\mysql.exe" @opts audit
if($LASTEXITCODE){throw 'contoh'}
$opsi=@('--add-opens=java.base/java.lang=ALL-UNNAMED','--add-opens=java.base/java.util=ALL-UNNAMED','--add-opens=java.base/java.text=ALL-UNNAMED','--enable-native-access=ALL-UNNAMED')
if($Uji -or $UjiForm -or $UjiPresentasi) {
& "$env:JAVA_HOME\bin\javac.exe" -proc:none -cp $cp -d . $testSource
if($LASTEXITCODE){throw 'compile'}
if($UjiPresentasi){
    & "$env:JAVA_HOME\bin\java.exe" @opsi '-Djava.awt.headless=true' -cp ".;$cp" view.UjiPresentasi
}elseif($UjiForm){
    & "$env:JAVA_HOME\bin\java.exe" @opsi -cp ".;$cp" view.UjiForm
}else{
    & "$env:JAVA_HOME\bin\java.exe" @opsi '-Djava.awt.headless=true' -cp ".;$cp" view.Uji
}
if($LASTEXITCODE){throw 'test'}
} else {
Write-Host 'DEMO SEMENTARA | Login Admin Uji | Kata sandi lokal-uji | Tutup aplikasi untuk menghentikan server uji.'
& "$env:JAVA_HOME\bin\java.exe" @opsi -jar $cp
}
}finally{if(!$proc.HasExited -and $actual -and $actual.TrimEnd('\') -eq "$base\data"){& "$db\mysqladmin.exe" @opts shutdown; "test instance stopped="+$proc.WaitForExit(7000)}}

} finally {
    Pop-Location
    foreach($k in $lama.Keys){[Environment]::SetEnvironmentVariable($k,$lama[$k])}
}
