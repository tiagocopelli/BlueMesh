# 🌐 BlueMesh — Rede de Comunicação Descentralizada e Offline sobre BLE

[![Android](https://img.shields.io/badge/Android-8.0%2B-green.svg?style=flat&logo=android)](https://developer.android.com)
[![ESP32](https://img.shields.io/badge/ESP32-Arduino--Core-red.svg?style=flat&logo=espressif)](https://www.espressif.com)
[![Python](https://img.shields.io/badge/Desktop-Python%203.12%2B%20%7C%20Flet-blue.svg?style=flat&logo=python)](https://flet.dev)
[![License](https://img.shields.io/badge/License-GPL%20v3-blue.svg)](LICENSE.md)

O **BlueMesh** é um ecossistema de comunicação P2P (Peer-to-Peer) totalmente descentralizado e offline, desenvolvido para permitir a troca segura de mensagens, arquivos e comandos de automação entre **smartphones Android**, **dispositivos embarcados ESP32** e **computadores (PC)** por meio de **Bluetooth Low Energy (BLE)** — sem depender de Internet, servidores centrais, roteadores ou operadoras de celular.

---

## 🚀 Principais Recursos

- 📡 **Comunicação 100% Offline (P2P Mesh):** Mensagens enviadas diretamente de rádio para rádio via Bluetooth Low Energy (BLE).
- 🔁 **Roteamento Multi-Hop (Inundação e Source Routing V2):** Cada dispositivo atua como um repetidor na malha, permitindo que a mensagem salte entre dispositivos por até **7 saltos** de distância.
- 🔐 **Criptografia e Identidade de Ponta a Ponta:**
  - **Identidade e Assinatura Digital:** Ed25519 (256 bits).
  - **Chat Privado E2EE:** *Noise Protocol Framework* (troca de chaves X25519 + cifragem ChaCha20-Poly1305).
  - **Canais Protegidos por Senha:** Derivação de chaves via Argon2id e cifragem AES-256-GCM.
- 💡 **Integração com Hardware e Automação (ESP32):** Módulos ESP32 integrados à malha podem acionar LEDs, relés e motores a partir de comandos de chat (ex: `@notebook nitro v on/off`).
- 🖥️ **Aplicação Desktop Multiplataforma (PC):** Aplicação em Python e Flet que utiliza um ESP32 conectado via USB como interface de rádio Bluetooth (Serial).
- 🔄 **Sincronização Gossip por Filtros GCS:** Recuperação automática de mensagens públicas perdidas usando filtros compactos Golomb-Coded Sets (`REQUEST_SYNC`).
- 📦 **Fragmentação de Arquivos e Mídias:** Envio de imagens, notas de áudio e arquivos divididos automaticamente respeitando o MTU do BLE.

---

## 📐 Arquitetura do Ecossistema

O ecossistema é dividido em 3 ambientes integrados:

```text
               ┌──────────────────────────────┐
               │    Aplicativo Android        │
               │  (Kotlin + Jetpack Compose)  │
               └──────────────┬───────────────┘
                              │
                      BLE Mesh (Sem Fio)
                              │
               ┌──────────────┴───────────────┐
               │        Módulo ESP32          │
               │  (C++ Firmware / Automação)  │
               └──────────────┬───────────────┘
                              │
                       Conexão Serial USB
                              │
               ┌──────────────┴───────────────┐
               │     Aplicação Desktop PC     │
               │      (Python 3 + Flet)       │
               └──────────────────────────────┘
```

### 1. Aplicativo Android (`/app`)
* **Linguagem:** Kotlin com interface declarativa em **Jetpack Compose (Material 3)**.
* **Funções:** Gerenciamento do ciclo de vida BLE (GATT Server/Client), serviço em segundo plano (`MeshForegroundService`), criptografia Noise, geohash e envio de mídias.

### 2. Firmware Embarcado ESP32 (`/ESP32`)
* **Plataforma:** Arduino IDE 2.x com biblioteca `esp32-sodium`.
* **Funções:** Atua como nó autônomo da malha, responde a anúncios de presença, executa rotinas de sincronização temporal (NTP) e aciona pinos de GPIO (automação).

### 3. Aplicação Desktop PC (`/tools` / Python)
* **Tecnologia:** Python 3.12+, Flet UI, PySerial e PyNaCl.
* **Funções:** Utiliza o ESP32 conectado via USB como modem de rádio Bluetooth, permitindo que computadores Windows/Linux participem da malha mesh.

---

## 🔒 Camada de Segurança e Protocolo

| Função | Algoritmo / Especificação |
| :--- | :--- |
| **Identidade do Dispositivo** | Chave Pública Ed25519 (32 bytes) com ID derivado (SHA-256) |
| **Assinatura do Pacote** | Ed25519 (64 bytes) com normalização de TTL |
| **Criptografia Privada (E2EE)** | Noise Protocol Framework (X25519 + ChaCha20-Poly1305) |
| **Canais com Senha** | Argon2id + AES-256-GCM |
| **Proteção contra Replay** | Timestamp UTC + Cache de Deduplicação de Mensagens (10.000 itens) |
| **Estrutura de Cabeçalho** | Pacote Binário Fixo (14 bytes V1 / 16 bytes V2) |

---

## 🛠️ Como Compilar e Executar

### 📱 1. Aplicativo Android
**Requisitos:** Android Studio (API 26+ / Android 8.0+), JDK 21.

```bash
# Clonar o repositório
git clone https://github.com/tiagocopelli/BlueMesh.git
cd BlueMesh

# Compilar o projeto Android
./gradlew :app:assembleDebug
```

Instale o APK no dispositivo conectado:
```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

---

### ⚡ 2. Firmware ESP32
**Requisitos:** Arduino IDE 2.x.
1. Instale a placa **ESP32 por Espressif Systems** no Gerenciador de Placas.
2. Selecione a placa: **ESP32 Dev Module**.
3. Eschema de Partição: **Huge APP (3MB No OTA)** *(necessário devido às bibliotecas de criptografia)*.
4. Abra o projeto `.ino` na pasta `ESP32/`, ajuste as credenciais do seu Wi-Fi e grave na placa.

---

### 💻 3. Aplicação Desktop (PC)
**Requisitos:** Python 3.10+, cabo USB conectado ao ESP32.

```bash
# Entrar na pasta da aplicação desktop
cd "BlueMesh PC"

# Criar e ativar o ambiente virtual
python -m venv venv
.\venv\Scripts\activate

# Instalar dependências
pip install flet pyserial pynacl certifi

# Executar a aplicação
python BlueMesh_PC.py
```

#### Para gerar o executável (.exe):
```bash
pip install pyinstaller
pyinstaller --onedir --noconsole --collect-all nacl --collect-all cffi --collect-all certifi --icon=logo.ico --add-data "assets;assets" BlueMesh_PC.py
```
*O executável pronto ficará dentro da pasta `dist/BlueMesh_PC/BlueMesh_PC.exe`.*

---

## 📑 Documentação Técnica

Para ver a documentação técnica detalhada, especificações do protocolo binário, diagrama do ciclo de vida das conexões GATT e o sistema de roteamento em malha, leia a [Documentação Técnica Completa](docs/DOCUMENTACAO_TECNICA.md).

---

## 📄 Licença

Este projeto é disponibilizado sob a licença [GPL v3](LICENSE.md). Sinta-se à vontade para contribuir, modificar e redistribuir mantendo a licença aberta.
