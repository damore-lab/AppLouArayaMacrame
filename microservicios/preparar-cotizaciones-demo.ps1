param([string]$Usuarios = 'http://localhost:8083', [string]$Solicitudes = 'http://localhost:8082')

$ErrorActionPreference = 'Stop'
if (!$env:USUARIOS_DEMO_PASSWORD) { throw 'Define USUARIOS_DEMO_PASSWORD con la contraseña del perfil demo.' }

foreach ($alias in 'ana', 'pedro') {
    $credenciales = @{ correo = "$alias@lou.demo"; contrasena = $env:USUARIOS_DEMO_PASSWORD }
    $sesion = Invoke-RestMethod "$Usuarios/api/auth/login" -Method Post -ContentType 'application/json' -Body ($credenciales | ConvertTo-Json)
    $headers = @{ Authorization = "Bearer $($sesion.token)" }
    $mias = Invoke-RestMethod "$Solicitudes/api/solicitudes/mias" -Headers $headers
    $evento = "Feria de demostracion - $alias"
    if ($mias | Where-Object evento -eq $evento) {
        Write-Output "Cotización de $alias ya disponible."
        continue
    }
    $datos = @{ evento = $evento; medidas = '90 x 70 cm'; material = 'Algodon'; colores = 'Crudo'; fecha = '2026-12-15' }
    $creada = Invoke-RestMethod "$Solicitudes/api/solicitudes" -Headers $headers -Method Post -ContentType 'application/json' -Body ($datos | ConvertTo-Json)
    if ($creada.usuarioId -ne $sesion.perfil.id) { throw "Propietario inesperado en la cotización de $alias." }
    Write-Output "Cotización de $alias creada."
}
