param(
    [string]$Registro = 'http://localhost:8761/eureka',
    [string]$TokenCliente = $env:LOU_TOKEN_CLIENTE,
    [string]$HostPublicado
)

$ErrorActionPreference = 'Stop'
$servicios = @(
    @{ Nombre = 'ms-catalogo'; Puerto = 8081; Ruta = '/api/productos' }
    @{ Nombre = 'ms-solicitudes'; Puerto = 8082; Ruta = '/api/solicitudes/mias' }
    @{ Nombre = 'ms-usuarios'; Puerto = 8083; Ruta = '/.well-known/jwks.json' }
)

foreach ($servicio in $servicios) {
    $limite = (Get-Date).AddSeconds(120)
    do {
        $instancia = $null
        try {
            $registroApp = Invoke-RestMethod "$Registro/apps/$($servicio.Nombre)" -Headers @{ Accept = 'application/json' } -TimeoutSec 5
            $instancia = $registroApp.application.instance | Where-Object {
                $_.status -eq 'UP' -and $_.port.'$' -eq $servicio.Puerto
            } | Select-Object -First 1
        } catch {
            Write-Verbose $_.Exception.Message
        }
        if (!$instancia) { Start-Sleep -Seconds 2 }
    } until ($instancia -or (Get-Date) -ge $limite)

    if (!$instancia) { throw "Eureka no anunció $($servicio.Nombre) en el puerto $($servicio.Puerto)." }
    $origen = [System.UriBuilder]::new($instancia.homePageUrl)
    if ($HostPublicado) { $origen.Host = $HostPublicado }
    $url = [uri]::new($origen.Uri, $servicio.Ruta)
    if ($servicio.Nombre -eq 'ms-solicitudes') {
        if (!$TokenCliente) { throw "Para verificar las solicitudes propias, proporciona -TokenCliente con una sesión de ms-usuarios." }
        $null = Invoke-RestMethod -Uri $url -Headers @{ Authorization = "Bearer $TokenCliente" } -TimeoutSec 10
    } else {
        $null = Invoke-RestMethod -Uri $url -TimeoutSec 10
    }
    Write-Output "$($servicio.Nombre) UP - API disponible en $url"
}
