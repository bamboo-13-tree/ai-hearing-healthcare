# One test-only Oracle password, one FastAPI/Vite/Spring Boot session.
# The browser steps are coordinated through build/final-e2e-stage.txt.
& {
    $root = (Resolve-Path (Join-Path $PSScriptRoot '..\..')).Path
    Set-Location -LiteralPath $root
    $fastapi = $null
    $vite = $null
    $measure = $null
    $securePassword = $null
    $ptr = [IntPtr]::Zero
    $passwordSet = $false
    $prefixSet = $false
    $oldOmp = $env:OMP_NUM_THREADS
    $oldOpenBlas = $env:OPENBLAS_NUM_THREADS
    $resourceCsv = Join-Path $root 'build\final-system-resources.csv'
    $stageFile = Join-Path $root 'build\final-e2e-stage.txt'

    function Wait-Ready($url) {
        for ($i = 0; $i -lt 60; $i++) {
            try {
                if ((Invoke-WebRequest $url -UseBasicParsing -TimeoutSec 2).StatusCode -eq 200) { return }
            } catch {}
            Start-Sleep -Seconds 1
        }
        throw "Server not ready: $url"
    }

    try {
        if (Get-NetTCPConnection -LocalPort 8000,5174,8088 -State Listen -ErrorAction SilentlyContinue) {
            throw 'Test ports already occupied (8000,5174,8088).'
        }
        if (Test-Path Env:\HEARING_TEST_DB_PASSWORD) { throw 'Remove the previous test password environment variable before running.' }
        $ollama = Invoke-RestMethod 'http://127.0.0.1:11434/api/tags' -TimeoutSec 5
        if ('gemma3:4b' -notin $ollama.models.name) { throw 'Required local model gemma3:4b not found.' }
        Remove-Item -LiteralPath $stageFile,$resourceCsv -ErrorAction SilentlyContinue
        $env:HEARING_FINAL_E2E_PREFIX = 'final_' + [Guid]::NewGuid().ToString('N').Substring(0,12)
        $prefixSet = $true
        $env:OMP_NUM_THREADS = '1'
        $env:OPENBLAS_NUM_THREADS = '1'
        $measure = Start-Job -ArgumentList $resourceCsv -ScriptBlock {
            param($outputFile)
            function ListenerMemory($port) {
                $listener = Get-NetTCPConnection -LocalPort $port -State Listen -ErrorAction SilentlyContinue | Select-Object -First 1
                if ($listener) {
                    $process = Get-Process -Id $listener.OwningProcess -ErrorAction SilentlyContinue
                    if ($process) {
                        return [PSCustomObject]@{ Id = $process.Id; WorkingMiB = [math]::Round($process.WorkingSet64 / 1MB, 2); PeakMiB = [math]::Round($process.PeakWorkingSet64 / 1MB, 2) }
                    }
                }
                return [PSCustomObject]@{ Id = $null; WorkingMiB = $null; PeakMiB = $null }
            }
            $gpuCommand = Get-Command nvidia-smi.exe -ErrorAction SilentlyContinue
            while ($true) {
                $time = [DateTimeOffset]::UtcNow.ToString('o')
                $os = Get-CimInstance Win32_OperatingSystem
                $spring = ListenerMemory 8088
                $vite = ListenerMemory 5174
                $fastapi = ListenerMemory 8000
                $ollama = ListenerMemory 11434
                $oracle = Get-Process -Name 'oracle' -ErrorAction SilentlyContinue
                $ollamaWorkers = Get-Process -Name 'ollama*' -ErrorAction SilentlyContinue
                $gpuMiB = $null; $gpuUtilization = $null
                if ($gpuCommand) {
                    $gpuLine = & $gpuCommand.Source '--query-gpu=memory.used,utilization.gpu' '--format=csv,noheader,nounits' 2>$null | Select-Object -First 1
                    if ($gpuLine -match '^\s*(\d+)\s*,\s*(\d+)\s*$') {
                        $gpuMiB = [int]$Matches[1]; $gpuUtilization = [int]$Matches[2]
                    }
                }
                [PSCustomObject]@{
                    utc = $time
                    system_used_ram_mib = [math]::Round(($os.TotalVisibleMemorySize - $os.FreePhysicalMemory) / 1024, 2)
                    spring_pid = $spring.Id; spring_ws_mib = $spring.WorkingMiB; spring_peak_ws_mib = $spring.PeakMiB
                    vite_pid = $vite.Id; vite_ws_mib = $vite.WorkingMiB; vite_peak_ws_mib = $vite.PeakMiB
                    fastapi_pid = $fastapi.Id; fastapi_ws_mib = $fastapi.WorkingMiB; fastapi_peak_ws_mib = $fastapi.PeakMiB
                    ollama_pid = $ollama.Id; ollama_ws_mib = $ollama.WorkingMiB; ollama_peak_ws_mib = $ollama.PeakMiB
                    ollama_all_process_ws_mib = [math]::Round((($ollamaWorkers | Measure-Object WorkingSet64 -Sum).Sum) / 1MB, 2)
                    oracle_all_process_ws_mib = if ($oracle) { [math]::Round((($oracle | Measure-Object WorkingSet64 -Sum).Sum) / 1MB, 2) } else { $null }
                    gpu_used_vram_mib = $gpuMiB; gpu_utilization_percent = $gpuUtilization
                } | Export-Csv -LiteralPath $outputFile -NoTypeInformation -Append
                Start-Sleep -Seconds 1
            }
        }

        $fastapi = Start-Process -FilePath '.\.venv\Scripts\python.exe' `
            -ArgumentList '-m uvicorn python.main:app --host 127.0.0.1 --port 8000 --workers 1 --no-access-log' `
            -WindowStyle Hidden -PassThru
        Wait-Ready 'http://127.0.0.1:8000/openapi.json'
        Write-Host 'FASTAPI_READY=PASS'
        $vite = Start-Process -FilePath 'node.exe' `
            -ArgumentList 'node_modules/vite/bin/vite.js --host 127.0.0.1 --port 5174 --strictPort --bypass-lock' `
            -WindowStyle Hidden -PassThru
        Wait-Ready 'http://127.0.0.1:5174/'
        Write-Host 'VITE_READY=PASS'
        $securePassword = Read-Host 'Oracle test account password' -AsSecureString
        $ptr = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)
        $env:HEARING_TEST_DB_PASSWORD = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($ptr)
        $passwordSet = $true
        if ([string]::IsNullOrWhiteSpace($env:HEARING_TEST_DB_PASSWORD)) { throw 'PASSWORD_ENV_CHECK=FAIL' }
        Write-Host 'PASSWORD_ENV_CHECK=PASS'
        Write-Host "E2E_OWNER=$($env:HEARING_FINAL_E2E_PREFIX)_owner"
        Write-Host "E2E_ADMIN=$($env:HEARING_FINAL_E2E_PREFIX)_admin"
        Write-Host "BROWSER_STAGE_FILE=$stageFile"
        .\gradlew.bat --no-daemon --console=plain --info test --tests 'kim.boot.hearinghealthcare.FinalSystemOracleIntegrationTests'
        Write-Host "TEST_EXIT_CODE=$LASTEXITCODE"
    } finally {
        if ($passwordSet) { Remove-Item Env:\HEARING_TEST_DB_PASSWORD -ErrorAction SilentlyContinue }
        if ($prefixSet) { Remove-Item Env:\HEARING_FINAL_E2E_PREFIX -ErrorAction SilentlyContinue }
        if ($ptr -ne [IntPtr]::Zero) { [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($ptr) }
        if ($securePassword) { $securePassword.Dispose() }
        if ($null -eq $oldOmp) { Remove-Item Env:\OMP_NUM_THREADS -ErrorAction SilentlyContinue } else { $env:OMP_NUM_THREADS = $oldOmp }
        if ($null -eq $oldOpenBlas) { Remove-Item Env:\OPENBLAS_NUM_THREADS -ErrorAction SilentlyContinue } else { $env:OPENBLAS_NUM_THREADS = $oldOpenBlas }
        foreach ($process in @($fastapi,$vite)) {
            if ($process -and !$process.HasExited) { taskkill.exe /PID $process.Id /T /F }
        }
        if ($measure) {
            Stop-Job -Job $measure -ErrorAction SilentlyContinue
            Remove-Job -Job $measure -ErrorAction SilentlyContinue
        }
        if (Test-Path -LiteralPath $resourceCsv) { Write-Host "RESOURCE_SAMPLES=$resourceCsv" }
    }
}
