# Car Launcher Minimal (`v1.0`)

Launcher Android automotivo minimalista inspirado em centrais multimídia de montadora (*OEM Clean*), desenvolvido em **Kotlin + Jetpack Compose + Material 3**.

## Principais Recursos (v1.0)
- **Painel Principal (*landscape* 58%/42%):**
  - **Navegação & Veículo:** rotas ativas do Google Maps e Waze (com fallback), foto PNG sem fundo do veículo (com remoção automática de fundo sólido), velocímetro GPS com histerese (`-- km/h` em perda de sinal) e atalhos `Casa`, `Trabalho` e `Abrir Mapa` com busca de local atual.
  - **Mídia & Rádio FM (3 camadas):** `MediaSession` (Spotify, YT Music, etc.), fallback via notificação para players nativos e receiver de broadcasts de Rádio FM de centrais Android. Inclui iluminação dinâmica no card inteiro e capa padrão minimalista (ou imagem própria).
  - **Layout flexível & Relógio:** inverter lados (`Esq ↔ Dir`), escolher Velocímetro GPS no Card Superior, Mini-player no Card Inferior e personalizar o relógio (`24h`/`12h`, alinhamento e tamanho).
- **Apps Favoritos (Página 1):** grade `4×2` (7 favoritos com menu *long press* + `Gaveta de Apps` fixa), data e indicadores de Wi-Fi, Bluetooth e GPS.
- **Gaveta de Apps:** grade alfabética `5×3` paginada horizontalmente, com menu `⋮` para **esconder apps**, **organizar apps** (arrastar ou tocar em 2 para trocar + restaurar A–Z) e **tamanho do ícone**.
- **Configurações & Temas:** `Aparência`, `Temas` (com sub-tela do tema **OEM Clean**: `Escuro` / `Claro` / `Automático` e modos tela cheia `Somente Música`, `Somente GPS`, `Somente Hora`, `Somente Velocidade`), `Navegação e Veículo`, `Música` e `Permissões` (oculta automaticamente quando concedidas).
- **Onboarding guiado** e **Diagnóstico de Notificações e Rádio** embutido.

## Stack Técnica
- Kotlin `2.0.21` • Jetpack Compose (Material 3) • MVVM + `StateFlow`
- `minSdk 26` (Android 8.0) • `targetSdk / compileSdk 35` (Android 15)
- Preferences DataStore • Palette KTX • Coil • `NotificationListenerService` • `MediaSessionManager`
- Build otimizado com R8 + `isShrinkResources` (`~1.98 MB` no APK release)

## Como Compilar e Testar
```powershell
# Testes unitários e APK de debug
.\gradlew.bat testDebugUnitTest assembleDebug

# Testes unitários e APK Release otimizado (R8)
.\gradlew.bat testReleaseUnitTest assembleRelease
```

O APK otimizado é gerado em: `app/build/outputs/apk/release/app-release.apk`.
