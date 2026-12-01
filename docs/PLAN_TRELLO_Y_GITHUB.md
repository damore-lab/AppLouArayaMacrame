# Plan de trabajo en equipo (GitHub + Trello)

> **Importante:** la pauta evalúa evidencia REAL: commits por integrante, ramas y tarjetas asignadas. Nada de esto puede inventarse ni hacerse al final en un solo commit. Cada uno debe subir lo que de verdad desarrolla y entiende, desde su propia cuenta de GitHub.
> Además: cambios en el repositorio **después de la fecha límite** dan nota 1.0, y la entrega en AVA la hace un solo integrante. Confirmen la fecha exacta (semana 15) antes de hacer el último push.

## Trello – tablero sugerido
Listas: `Backlog` · `En progreso` · `En revisión` · `Hecho`. Cada tarjeta con responsable, fecha y checklist.

| Tarjeta | Sugerencia de reparto (ajústenlo a lo que realmente hace cada uno) |
|---|---|
| Diseñar entidades y endpoints de `ms-catalogo` | Integrante A |
| Implementar `ms-catalogo` (CRUD productos/campañas) | Integrante A |
| Implementar `ms-solicitudes` (CRUD y estados) | Integrante B |
| Pruebas de los microservicios | Cada uno las de su servicio |
| Capa Retrofit + repositorio en la app | Integrante A |
| Conectar ViewModels y pantallas (estados de error/carga) | Integrante B |
| Integrar API externa de clima | Integrante B |
| Pruebas unitarias de la app + JaCoCo | Compartida |
| Firma del APK y `.jks` | Integrante A |
| README, capturas y documentación | Integrante B |
| Ensayo de defensa (cada uno recorre todo) | Ambos |

## GitHub – flujo recomendado
- Rama `main` estable; ramas `feature/ms-catalogo`, `feature/ms-solicitudes`, `feature/retrofit-app`, `feature/clima`, `feature/tests`, `feature/firma-apk`.
- Commits pequeños y con mensaje claro (`feat: endpoint GET /api/productos`, `test: pruebas de ComercioRepository`).
- Pull requests entre ramas, revisados por la otra persona.
- Repositorio **público** y con acceso al docente.
- Cada commit lo debe hacer quien escribió ese código (`git config user.name` / `user.email` con su cuenta).

## Capturas para el README (carpeta `docs/capturas/`)
1. `apk-firmado.png`: APK en `app/build/outputs/apk/release/` + resultado de `apksigner verify --print-certs`.
2. `jks.png`: la carpeta `keystore/` con el `.jks` y el bloque `signingConfigs`.
3. `microservicios.png`: ambos microservicios corriendo y una respuesta en el navegador.
4. `cobertura.png`: reporte JaCoCo.
5. `trello.png` y `github-commits.png`: tablero con tarjetas por integrante y gráfico de commits.

## Entrega
Subir a AVA grupal el mismo contenido del repositorio (por un solo integrante) y activar el AVA individual con nombre, apellido, número de equipo y nombre de la aplicación.
