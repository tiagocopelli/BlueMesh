<p align="center">
  <img src="app/src/main/res/drawable/logo_bluemesh.png" width="144" alt="BlueMesh" />
</p>

# BlueMesh

Aplicativo experimental de mensagens por Bluetooth Low Energy (BLE), baseado no [BitChat para Android](https://github.com/permissionlesstech/bitchat-android). O objetivo é estudar a comunicação local entre dispositivos próximos e a integração de um ESP32 à rede de mensagens.

A comunicação local por BLE pode ser experimentada sem acesso à internet. O código também inclui recursos de rede herdados do projeto original. O funcionamento offline de todas as funcionalidades não foi validado.

## O que foi adaptado

- Identidade visual do BlueMesh, com logotipo e interface em azul.
- Migração dos pacotes Kotlin para `com.bluemesh` e simplificação dos controles exibidos no celular.
- Ajustes experimentais de compatibilidade com ESP32 na camada de comunicação.

A base de mensagens, os protocolos e o cliente de relógio vêm do BitChat. A integração experimental com ESP32 alterou verificações da implementação original. Use dados fictícios nos ensaios e evite conversas confidenciais nesta versão.

## O que está disponível

| Componente | Conteúdo |
| --- | --- |
| [Android](app/) | Cliente Kotlin com Jetpack Compose. Requer Android 8.0 ou superior e BLE. |
| [Wear OS](wear/) | Cliente para relógios a partir da API 33. Compartilha parte do código do celular por meio do Gradle. |
| [Documentação](docs/) | Especificações técnicas e roteiros de teste da base original. |
| [Ferramentas](tools/) | Scripts de compilação, verificação e preparação de versões. |

O firmware do ESP32 e o aplicativo desktop em Python não estão incluídos nesta versão do repositório. É possível começar o teste com dois celulares Android.

## Compilação

Use JDK 21 e Android SDK com a plataforma 37 e Build Tools 37.0.0. As versões estão no [catálogo do Gradle](gradle/libs.versions.toml). Abra a raiz do projeto no Android Studio ou execute os comandos abaixo na raiz do clone.

### Windows · PowerShell

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :wear:assembleDebug
```

### Linux e macOS

```sh
./gradlew :app:assembleDebug
./gradlew :wear:assembleDebug
```

O APK de depuração do celular fica em `app/build/outputs/apk/debug/app-debug.apk`. O módulo do relógio é opcional para o teste entre celulares.

## Primeiro teste entre celulares

1. Instale o APK de depuração em dois aparelhos de teste com BLE.
2. Ative o Bluetooth, abra o aplicativo e conceda as permissões de descoberta e conexão solicitadas pelo Android.
3. Escolha apelidos fictícios diferentes. Mantenha os aparelhos próximos e os aplicativos em primeiro plano.
4. Desative o Wi-Fi e os dados móveis, mantendo o Bluetooth ligado. Envie uma mensagem curta de um aparelho e responda no outro.
5. Confira se cada mensagem aparece uma vez no destinatário. Se falhar, revise as permissões e repita o teste com os aplicativos abertos.

Esse teste verifica a comunicação direta. Para demonstrar encaminhamento em múltiplos saltos é preciso incluir um intermediário e isolar o enlace direto entre as pontas.

## Verificação do projeto

```sh
./gradlew testDebugUnitTest lintDebug
```

No Windows, substitua `./gradlew` por `.\gradlew.bat`. Os testes automatizados complementam os ensaios com dispositivos físicos.

[Interface de conversa](app/src/main/java/com/bluemesh/android/ui/ChatScreen.kt) · [Serviço BLE](app/src/main/java/com/bluemesh/android/mesh/BluetoothMeshService.kt) · [Matriz de testes](docs/device-transport-test-matrix.md) · [Integração contínua](.github/workflows/android-build.yml)

## Origem e licença

Adaptação do BitChat Android. Consulte a [licença GNU GPL v3](LICENSE.md) incluída no projeto.
