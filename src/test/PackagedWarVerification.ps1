# Actual deployment of the built Boot WAR as ROOT.war using the existing external Tomcat.
# All deployment files stay in an isolated, ignored build directory.
& {
    $root = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
    Set-Location -LiteralPath $root
    $war = Join-Path $root 'build\libs\hearinghealthcare-0.0.1-SNAPSHOT.war'
    $tomcatHome = 'C:\apache-tomcat-11.0.25'
    $base = Join-Path $root ('build\tomcat-war-' + [Guid]::NewGuid().ToString('N').Substring(0,12))
    $stageFile = Join-Path $root 'build\packaged-war-stage.txt'
    $browserMarker = Join-Path $root 'build\packaged-browser-observed.txt'
    $fastapi = $null; $tomcat = $null; $securePassword = $null
    $ptr = [IntPtr]::Zero; $passwordSet = $false; $testExit = -1
    $envNames = @('CATALINA_HOME','CATALINA_BASE','JAVA_HOME','JRE_HOME','SPRING_DATASOURCE_URL','SPRING_DATASOURCE_USERNAME',
        'SPRING_DATASOURCE_PASSWORD','SPRING_JPA_HIBERNATE_DDL_AUTO','SPRING_SQL_INIT_MODE','HEARING_PACKAGED_WAR_CHECK',
        'OMP_NUM_THREADS','OPENBLAS_NUM_THREADS')
    $prior = @{}
    foreach ($name in $envNames) { $prior[$name] = [Environment]::GetEnvironmentVariable($name, 'Process') }

    function Wait-Ready($url, $seconds) {
        for ($i = 0; $i -lt $seconds; $i++) {
            try {
                if ((Invoke-WebRequest $url -UseBasicParsing -TimeoutSec 2).StatusCode -eq 200) { return }
            } catch {}
            Start-Sleep -Seconds 1
        }
        throw "Server not ready: $url"
    }

    try {
        if (!(Test-Path -LiteralPath $war) -or !(Test-Path -LiteralPath "$tomcatHome\bin\catalina.bat")) { throw 'WAR or approved Tomcat not found.' }
        if (Get-NetTCPConnection -LocalPort 8000,8088,5174,18005 -State Listen -ErrorAction SilentlyContinue) { throw 'Required test ports already occupied.' }
        if (Test-Path Env:\HEARING_TEST_DB_PASSWORD) { throw 'Remove the previous test password environment variable before running.' }
        $ollama = Invoke-RestMethod 'http://127.0.0.1:11434/api/tags' -TimeoutSec 5
        if ('gemma3:4b' -notin $ollama.models.name) { throw 'Required gemma3:4b not found.' }
        Remove-Item -LiteralPath $stageFile,$browserMarker -ErrorAction SilentlyContinue
        foreach ($folder in @('conf','logs','temp','webapps','work')) { New-Item -ItemType Directory -Path (Join-Path $base $folder) -Force | Out-Null }
        foreach ($file in @('catalina.properties','web.xml','context.xml','logging.properties')) {
            Copy-Item -LiteralPath (Join-Path "$tomcatHome\conf" $file) -Destination (Join-Path "$base\conf" $file)
        }
        @'
<?xml version="1.0" encoding="UTF-8"?>
<Server port="18005" address="127.0.0.1" shutdown="SHUTDOWN">
    <Service name="Catalina">
        <Connector port="8088" address="127.0.0.1" protocol="HTTP/1.1" connectionTimeout="20000" />
        <Engine name="Catalina" defaultHost="localhost">
            <Host name="localhost" appBase="webapps" unpackWARs="true" autoDeploy="false" deployOnStartup="true" />
        </Engine>
    </Service>
</Server>
'@ | Set-Content -LiteralPath "$base\conf\server.xml" -Encoding UTF8
        Copy-Item -LiteralPath $war -Destination "$base\webapps\ROOT.war"
        $digest = (Get-FileHash -LiteralPath $war -Algorithm SHA256).Hash
        if ((Get-FileHash -LiteralPath "$base\webapps\ROOT.war" -Algorithm SHA256).Hash -ne $digest) { throw 'WAR copy hash mismatch.' }
        Write-Host "WAR_SHA256=$digest"
        Write-Host "TOMCAT_TEST_BASE=$base"

        # No test Oracle credentials are inherited by the Python service.
        $env:OMP_NUM_THREADS = '1'; $env:OPENBLAS_NUM_THREADS = '1'
        $fastapi = Start-Process -FilePath '.\.venv\Scripts\python.exe' `
            -ArgumentList '-m uvicorn python.main:app --host 127.0.0.1 --port 8000 --workers 1 --no-access-log' `
            -WindowStyle Hidden -PassThru
        Wait-Ready 'http://127.0.0.1:8000/openapi.json' 60
        Write-Host 'FASTAPI_READY=PASS'

        $securePassword = Read-Host 'Oracle test account password' -AsSecureString
        $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
        $env:HEARING_TEST_DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)
        $passwordSet = $true
        if ([string]::IsNullOrWhiteSpace($env:HEARING_TEST_DB_PASSWORD)) { throw 'PASSWORD_ENV_CHECK=FAIL' }
        Write-Host 'PASSWORD_ENV_CHECK=PASS'
        $env:CATALINA_HOME = $tomcatHome; $env:CATALINA_BASE = $base
        $env:JAVA_HOME = Split-Path -Parent (Split-Path -Parent (Get-Command java.exe).Source)
        $env:JRE_HOME = $env:JAVA_HOME
        $env:SPRING_DATASOURCE_URL = 'jdbc:oracle:thin:@//localhost:1521/FREEPDB1'
        $env:SPRING_DATASOURCE_USERNAME = 'HEARINGHEALTHCARE_TEST'
        $env:SPRING_DATASOURCE_PASSWORD = $env:HEARING_TEST_DB_PASSWORD
        $env:SPRING_JPA_HIBERNATE_DDL_AUTO = 'validate'
        $env:SPRING_SQL_INIT_MODE = 'never'
        $stdout = Join-Path $base 'logs\war-stdout.log'; $stderr = Join-Path $base 'logs\war-stderr.log'
        $tomcat = Start-Process -FilePath 'cmd.exe' -ArgumentList '/c', "$tomcatHome\bin\catalina.bat", 'run' `
            -RedirectStandardOutput $stdout -RedirectStandardError $stderr -WindowStyle Hidden -PassThru
        Wait-Ready 'http://127.0.0.1:8088/api/products' 90
        $schemaLog = @(Select-String -LiteralPath $stdout,$stderr -Pattern 'Default catalog/schema:.*HEARINGHEALTHCARE_TEST')
        $pdbLog = @(Select-String -LiteralPath $stdout,$stderr -Pattern 'Database JDBC URL.*FREEPDB1')
        if ($schemaLog.Count -eq 0 -or $pdbLog.Count -eq 0) { throw 'Actual packaged application test schema/PDB log not verified; fixture DML prohibited.' }
        Write-Host 'TOMCAT_WAR_READY=PASS'
        Set-Content -LiteralPath $stageFile -Value @('PACKAGED_BROWSER_READY',"base=$base","war_sha256=$digest") -Encoding UTF8
        Write-Host 'PACKAGED_BROWSER_READY'
        $deadline = (Get-Date).AddMinutes(15)
        while (!(Test-Path -LiteralPath $browserMarker) -and (Get-Date) -lt $deadline) { Start-Sleep -Seconds 1 }
        if (!(Test-Path -LiteralPath $browserMarker)) { throw 'Packaged browser observation timed out.' }
        if ((Get-Content -LiteralPath $browserMarker -Raw).Trim() -ne 'PACKAGED_BROWSER_PASS') { throw 'Packaged browser observation did not pass.' }

        $env:HEARING_PACKAGED_WAR_CHECK = 'true'
        .\gradlew.bat --no-daemon --console=plain test --tests 'kim.boot.hearinghealthcare.PackagedWarHttpIntegrationTests'
        $testExit = $LASTEXITCODE
        Write-Host "TEST_EXIT_CODE=$testExit"
    } finally {
        if ($tomcat -and !$tomcat.HasExited) {
            & "$tomcatHome\bin\catalina.bat" stop
            if (!$tomcat.WaitForExit(30000)) {
                Write-Host 'TOMCAT_GRACEFUL_SHUTDOWN=FAIL'
                taskkill.exe /PID $tomcat.Id /T /F
            } else {
                Write-Host 'TOMCAT_GRACEFUL_SHUTDOWN=PASS'
            }
        }
        if ($fastapi -and !$fastapi.HasExited) { taskkill.exe /PID $fastapi.Id /T /F }
        if ($passwordSet) { Remove-Item Env:\HEARING_TEST_DB_PASSWORD -ErrorAction SilentlyContinue }
        if ($ptr -ne [IntPtr]::Zero) { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
        if ($securePassword) { $securePassword.Dispose() }
        foreach ($name in $envNames) { [Environment]::SetEnvironmentVariable($name, $prior[$name], 'Process') }
        Write-Host "TOMCAT_TEST_BASE=$base"
        Write-Host "PACKAGED_VERIFICATION_EXIT=$testExit"
    }
}
