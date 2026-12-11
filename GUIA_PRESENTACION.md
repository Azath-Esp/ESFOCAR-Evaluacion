# Guía de presentación — ESFOCAR (DSY1105)

Duración sugerida: 8–10 min + preguntas.

## 0. Antes de presentar (checklist)
- [ ] Microservicios arriba con Neon: `cd backend` y `powershell -ExecutionPolicy Bypass -File .\iniciar-neon.ps1` (abre 2 ventanas: puertos 8081 y 8082).
- [ ] Probar en el navegador: `http://localhost:8081/api/rubricas` y `http://localhost:8082/api/evaluaciones` devuelven JSON.
- [ ] Emulador abierto o teléfono con el APK `release/esfocar-release.apk` (en teléfono físico, la IP de `ServidorConfig.kt` debe ser la del PC en el WiFi).
- [ ] En el emulador se puede escribir con el teclado del PC (`hw.keyboard=yes` en la configuración del AVD); Enter envía el formulario y Tab pasa al siguiente campo.
- [ ] Entrar a la consola de Neon (neon.tech) en una pestaña para mostrar las tablas.
- [ ] Cuentas: `admin@esfocar.cl` / `admin123`, `docente@esfocar.cl` / `docente123`, `instructor@esfocar.cl` / `instructor123` y `alumno@esfocar.cl` / `alumno123`.
- [ ] Plan B: si falla la red, la app funciona en "Modo Terreno" — úsalo como demo, no como fallo.

## 1. Apertura (1 min)
- Problema: los docentes evalúan prácticas en terreno (patios, tiro, procedimientos) sin buena conexión y con papel.
- Solución: app Android nativa para registrar evaluaciones estandarizadas, que **nunca pierde datos** (Offline-First).
- Stack en una frase: Jetpack Compose + MVVM + Room en el teléfono, microservicios Spring Boot, PostgreSQL en Neon.

## 2. Arquitectura (2 min) — dibujar/mostrar
```
App Android (Compose + MVVM + Room)
  |-- Retrofit --> ms-rubricas      (8081) --> PostgreSQL Neon
  |-- Retrofit --> ms-evaluaciones  (8082) --> PostgreSQL Neon
  `-- Retrofit --> API externa Open-Meteo -> clima en terreno de la sede
```
Puntos a decir:
- Dos microservicios, cada uno con sus tablas, misma base `neondb` en la nube.
- Sin `neon.env` caen automáticamente a H2 local (respaldo); las pruebas usan H2 en memoria.
- Las credenciales de Neon están en `neon.env`, que **no se sube al repositorio**.
- Estado desacoplado: `RubricasViewModel` y `ClimaViewModel` exponen `StateFlow`; la pantalla solo observa y dibuja.
- Roles con `sealed class Rol`: cada rol (Administrador, Docente, Instructor, Estudiante) hereda de `Rol` y sobrescribe sus permisos (herencia y polimorfismo).

## 3. Demo en vivo (5 min) — orden recomendado
1. **Registro**: mostrar los 4 roles con RadioButton y el selector de sede (Santiago, Valparaíso, Concepción, Temuco, Antofagasta).
2. **Recuperar contraseña**: "¿Olvidaste tu contraseña?" → correo + nueva contraseña + confirmación (valida formato, largo y que coincidan).
3. **Login como Administrador** (`admin@esfocar.cl`).
4. **Rúbricas (CRUD contra el microservicio)**: "Nueva rúbrica" → nombre, materia y criterios con porcentajes. Si no suman 100 % aparece el error en rojo. Guardar → aparece en la lista y en la tabla `rubricas` de Neon. Luego editarla y eliminarla.
5. **Evaluar**: elegir rúbrica, nivel de logro por criterio, ver la nota 1.00–7.00 con truncamiento, retroalimentación y foto de evidencia.
6. **Offline-First** (lo más fuerte): activar modo avión → la barra pasa a "Modo Terreno" y la evaluación queda pendiente (guardada local). Desactivar modo avión → "Sincronizar ahora" → pasa a "Sincronizado con servidor".
7. **Prueba en Neon**: refrescar la tabla `evaluaciones` en la consola y mostrar el registro nuevo. Editar y eliminar desde la app.
8. **Clima (API externa)**: pestaña "Clima" con temperatura, lluvia y viento de la sede, más la recomendación para evaluar al aire libre. Con modo avión muestra "Sin conexión a internet" (IOException) y el botón para reintentar.
9. **Perfil**: "Editar perfil" → cambiar nombre y sede (se guarda en Room y el clima cambia de ciudad). El rol se ve, pero no se puede cambiar.
10. **Permisos por rol**: entrar como Instructor (evalúa, pero no elimina ni sube documentos) y como Estudiante (solo ve sus propias notas, sin botón de evaluar).

## 4. Calidad y entrega (1 min)
- 115 pruebas unitarias (JUnit) en la app: validadores, ViewModels, repositorios, roles, clima y manejo de errores. Cobertura: ViewModel 89 %, Repository 97 %.
- 26 pruebas instrumentadas (Room y pantallas Compose) y 30 pruebas de los microservicios.
- Manejo de errores específico: `IOException` (sin conexión) y `HttpException` (error del servidor), cada uno con su mensaje en pantalla.
- APK firmado con llave propia (`esfocar-release.jks`, alias `esfocar`); verificación en `release/verificacion-firma.txt`.
- Contraseñas cifradas con SHA-256 y sal (`CifradoContrasena.kt`).

## 5. Cierre (30 s)
Resumir: evaluaciones estandarizadas + funciona sin red + sincroniza a la nube + 4 roles con permisos + clima en terreno. Mejoras futuras: autenticación en el servidor, reportes por curso, exportar PDF.

## 6. Preguntas probables y respuestas cortas
| Pregunta | Respuesta |
|---|---|
| ¿Por qué Offline-First? | En terreno no hay internet estable; se guarda en Room y se sincroniza después. |
| ¿Por qué dos microservicios? | Separar responsabilidades: rúbricas (pautas) y evaluaciones (resultados); cada uno escala y se prueba por separado. |
| ¿Por qué Neon? | PostgreSQL gestionado en la nube, gratis para el proyecto; se configura por variables de entorno. |
| ¿Cómo se calcula la nota? | Suma ponderada de criterios (pesos suman 100 %), escala 1.0–7.0, truncada a 2 decimales (`CalculadoraNotas.kt`). |
| ¿Dónde está la herencia y el polimorfismo? | `sealed class Rol`: cada rol sobrescribe permisos como `puedeGestionarRubricas` y `descripcion()`; la app pregunta `rol.puedeEvaluar` sin saber qué rol es. |
| ¿Por qué StateFlow? | La pantalla no llama a Retrofit: el ViewModel carga los datos, guarda el estado (cargando, éxito, error) y la pantalla lo observa. |
| ¿Qué API externa usan y por qué? | Open-Meteo: pública, sin clave, y útil para decidir si la práctica se hace al aire libre. |
| ¿Qué pasa si falla el servidor? | La app sigue en Modo Terreno y deja las evaluaciones pendientes; un error HTTP muestra el mensaje del servidor. |
| ¿Cómo evitan perder datos? | Primero se guarda local; solo se marca sincronizada tras respuesta exitosa del servidor. |
| ¿Dónde se guardan las claves? | `neon.env` (fuera del repo) y llave de firma en `app/esfocar-release.jks`. |

## 7. Orden sugerido
1. Apertura + arquitectura + Neon/backend.
2. Demo de la app (registro, recuperación, rúbricas, evaluar, offline, clima, perfil, roles).
3. Pruebas, APK firmado, cierre y preguntas.
