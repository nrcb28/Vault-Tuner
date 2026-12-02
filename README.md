# Vault Tuner

Editor local no oficial de partidas propias de Fallout Shelter para Android 10+. Alfa 0.1.

Edita chapas, Nuka-Cola Quantum, electricidad, agua, comida, estimulantes, RadAway, cajas de almuerzo, Mr. Handy, transportadoras de mascotas y packs iniciales. Sin conexión ni permisos de Internet. Importa una copia de Vault1.sav, Vault2.sav o Vault3.sav, modifica cantidades, exporta y conserva la copia original. Cierra el juego antes de reemplazar el guardado. Android 11+ limita el acceso a Android/data/com.bethsoft.falloutshelter/files; puede requerir un ordenador o acceso autorizado. No compatible necesariamente con todas las versiones ni con la nube.

## Compilación
JDK 17, SDK 35, Gradle 8.9, Android Gradle Plugin 8.7.3. Ejecuta `gradle :app:assembleDebug` o utiliza Actions > Build Android APK. El artefacto Vault-Tuner-Android contiene el APK debug firmado y SHA256SUMS.txt. Pruebas: `node test.cjs`.

No afiliado a Bethesda. Pruebas con datos ficticios; no validado todavía en una partida real. No se incluyen datos personales ni guardados.
