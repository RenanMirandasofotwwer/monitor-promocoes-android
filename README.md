# Monitor de Promoções — Android

Este computador não possui o **Android Studio / Android SDK** instalado, então não foi possível compilar o `.apk` automaticamente aqui. Por isso, você tem **duas opções prontas**:

## Opção 1 — Instalar agora no Android sem precisar de APK (PWA)
1. Execute `MonitorPromocoes.exe` no Windows.
2. Clique no botão **📱 Android** no topo do painel (ou no ícone da bandeja do Windows).
3. Com o celular no **mesmo Wi-Fi**, abra o endereço exibido (ex.: `http://192.168.x.x:8080`) no **Google Chrome**.
4. Toque no menu **⋮** → **Instalar aplicativo** (ou **Adicionar à tela inicial**).

> Ele fica instalado com ícone próprio e tela cheia como um app Android.

## Opção 2 — Gerar o arquivo `.apk` nativo no Android Studio
1. Instale o **Android Studio** (inclui o Android SDK e o Gradle automaticamente).
2. Abra esta pasta: `C:\Users\Renan\IdeaProjects\monitor-promocoes-android`.
3. Aguarde a sincronização do Gradle.
4. No menu superior, clique em **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
5. O arquivo gerado estará em:
   `app\build\outputs\apk\debug\app-debug.apk`
6. Transfira para o celular e instale (na primeira vez, digite o endereço do Wi-Fi mostrado no `MonitorPromocoes.exe`).
