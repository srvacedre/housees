Sube la carpeta house-radio-android tal cual a GitHub.
El workflow ya está incluido en .github/workflows/android.yml

Antes de compilar:
- Si quieres programación online, cambia TU_ID en app/src/main/java/com/houseradio/app/ScheduleRepository.kt
- Si no, usará la programación de ejemplo.

Luego en GitHub:
- Push al repo
- Entra en Actions
- Espera a que termine Build Android APK
- Descarga el artefacto house-radio-debug-apk
