# Servicio de usuarios

Spring Boot, H2 en archivo y Eureka. Desde esta carpeta, con JDK 17 o 21, configura la contraseña de un almacén dedicado a los JWT. La clave se crea una sola vez y se conserva en `data/usuarios.p12`. La firma de Android usa un almacén distinto.

```powershell
$env:USUARIOS_KEYSTORE_PASSWORD = Read-Host 'Contraseña para el almacén JWT (mínimo 6 caracteres)' -MaskInput
New-Item -ItemType Directory -Force data | Out-Null
if (!(Test-Path data/usuarios.p12)) {
    & "$env:JAVA_HOME/bin/keytool" -genkeypair -alias usuarios -keyalg RSA -keysize 3072 -validity 3650 -dname 'CN=ms-usuarios' -storetype PKCS12 -keystore data/usuarios.p12 -storepass:env USUARIOS_KEYSTORE_PASSWORD
}
$env:SPRING_PROFILES_ACTIVE = 'demo'
$env:USUARIOS_DEMO_PASSWORD = Read-Host 'Contraseña de las cuentas demo (8 a 256 caracteres)' -MaskInput
.\gradlew.bat bootRun
```

Los ejemplos usan PowerShell 7. Al reiniciar, usa la misma contraseña del almacén. En el perfil demo se crean una sola vez `admin@lou.demo`, `ana@lou.demo` y `pedro@lou.demo`. Los registros públicos reciben el rol CLIENTE. Para trabajar sin cuentas precargadas, omite las variables del perfil demo.

| Método y ruta | Entrada | Resultado |
|---|---|---|
| POST /api/auth/registro | nombre, alias, correo, contrasena | 201 con perfil. 400 por validación y 409 por correo o alias ocupado. |
| POST /api/auth/login | correo, contrasena | 200 con token, vence y perfil. 401 con credenciales incorrectas. |
| GET /api/usuarios/me | Bearer token | Perfil propio. |
| PATCH /api/usuarios/me | Bearer token, nombre y alias | Perfil actualizado. |
| GET /.well-known/jwks.json | Pública | Clave de verificación para los servicios. |

Los tokens RS256 duran una hora. El sujeto es el ID global, el emisor es `ms-usuarios`, la audiencia es `lou-macrame` y el campo de rol es `rol`. Ejecuta `.\gradlew.bat test` para probar el servicio con H2 en memoria y claves de prueba temporales. El puerto de la API es 8083.
