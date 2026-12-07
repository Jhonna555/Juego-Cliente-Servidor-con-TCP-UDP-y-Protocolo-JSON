# 🎬 Movie Quiz — Adivina el personaje

![Java](https://img.shields.io/badge/Java-21%2B-orange?logo=openjdk) ![Gradle](https://img.shields.io/badge/Gradle-8.14.7-02303A?logo=gradle) ![TCP/UDP](https://img.shields.io/badge/Red-TCP%20%7C%20UDP-blue) ![JSON](https://img.shields.io/badge/Protocolo-JSON-lightgrey)

**¿Puedes identificar tres personajes de cine en solo 60 segundos?**

Movie Quiz es un juego de escritorio desarrollado en Java Swing con arquitectura cliente-servidor. Explora dos formas de comunicación distribuida: un juego completo por TCP y un intercambio de nombre e imagen por UDP. Ambos utilizan JSON y Base64.

[Cómo ejecutar](#-inicio-rápido) · [Arquitectura](#-arquitectura) · [Protocolo](#-protocolo-json) · [Pruebas](#-pruebas-y-resultados) · [Video](#-video-demostrativo)

## ✨ Características

- [x] Juego TCP con cinco personajes, veinte frases y sus imágenes.
- [x] Comandos `guess`, `more` y `next` desde la interfaz gráfica.
- [x] Temporizador de 60 segundos, victoria con tres aciertos distintos y derrota automática.
- [x] Puntuación por intentos, marcador Top 10 y persistencia en JSON.
- [x] Continuación de partida o cierre del cliente sin detener el servidor.
- [x] Versión UDP: envío de nombre y recepción de imagen.
- [x] Mensajes JSON personalizados, validación de errores y tiempos de espera.
- [x] Módulos independientes, Gradle Wrapper y host/puerto configurables (`localhost:8080`).
- [x] Pruebas locales y distribuidas entre Windows 11 y Debian 13.
- [x] Diagrama UML y documentación del protocolo.
- [ ] Evidencia específica de conservación de intentos al volver a un personaje (funcionalidad implementada).
- [ ] Enlace al video demostrativo.

## 🕹️ Cómo se juega

Conéctate con tu nombre, inicia una partida y adivina quién dijo la frase. Puedes pedir otra pista o pasar al siguiente personaje. Ganas al identificar tres personajes diferentes antes de que termine el tiempo.

| Intentos para acertar | 1 | 2 | 3 | 4 | 5 o más |
|---|---:|---:|---:|---:|---:|
| Puntos | 100 | 75 | 50 | 25 | 10 |

**Máximo: 300 puntos.** Pedir pistas no resta puntos directamente. El servidor guarda las partidas en `data/leaderboard.json` y muestra los diez mejores resultados al inicio y al final.

## 🚀 Inicio rápido

Necesitas JDK 21 o 24, conexión a Internet para la primera descarga de dependencias y un entorno gráfico para los clientes. No necesitas instalar Gradle globalmente.

Abre dos terminales desde la raíz del repositorio. Mantén el servidor activo mientras ejecutas el cliente.

### Windows (PowerShell)

| Modo | Terminal 1: servidor | Terminal 2: cliente |
|---|---|---|
| TCP | `cd tcp` | `cd tcp` |
| | `.\gradlew.bat runServer` | `.\gradlew.bat runGui` |
| UDP | `cd udp` | `cd udp` |
| | `.\gradlew.bat runServer` | `.\gradlew.bat runClient` |

Para compilar sin ejecutar: `.\gradlew.bat compileJava --console=plain` desde cada módulo. El cliente TCP de consola se ejecuta con `.\gradlew.bat runClient` desde `tcp/`.

### Linux / Debian

Desde la raíz del repositorio:

```bash
chmod +x tcp/gradlew udp/gradlew
```

| Modo | Terminal 1: servidor | Terminal 2: cliente gráfico |
|---|---|---|
| TCP | `cd tcp` | `cd tcp` |
| | `./gradlew runServer` | `./gradlew runGui` |
| UDP | `cd udp` | `cd udp` |
| | `./gradlew runServer` | `./gradlew runClient` |

Para compilar sin ejecutar: `./gradlew compileJava --console=plain` desde cada módulo.

### 🌐 Conexión a un servidor remoto

En nuestras pruebas, Debian ejecutó los servidores en `10.15.20.3` y Windows los clientes en `10.15.20.1`, mediante la red Host-Only `10.15.20.0/29` de VirtualBox.

```powershell
# Desde tcp/ en Windows
.\gradlew.bat runGui "-Phost=10.15.20.3" "-Pport=8080" --console=plain

# Desde udp/ en Windows
.\gradlew.bat runClient "-Phost=10.15.20.3" "-Pport=8080" --console=plain
```

Cambia la IP por la de tu servidor. Puedes modificar el puerto con `-Pport=9090` tanto en el servidor como en el cliente. Conserva las comillas en PowerShell. TCP y UDP pueden usar el mismo puerto simultáneamente.

## 🧩 Arquitectura

```mermaid
flowchart LR
    subgraph W[Windows - clientes]
        CT[Cliente TCP Swing]
        CU[Cliente UDP Swing]
    end
    subgraph D[Debian - servidores]
        ST[Servidor TCP]
        SU[Servidor UDP]
        ST --> GS[GameSession]
        ST --> LB[(Leaderboard JSON)]
        ST --> CR[Catálogo e imágenes]
        SU --> IMG[Imagen JPEG]
    end
    CT <-->|TCP 8080 / JSON| ST
    CU <-->|UDP 8080 / JSON| SU
```

**Tecnologías:** Java 21, Gradle 8.14.7, Gson 2.11.0, Swing, sockets Java, Base64 y VirtualBox.

### Estructura

```text
Autonomo2/
├── tcp/       # Juego completo: servidor, cliente y GUI
├── udp/       # Intercambio de nombre e imagen
├── data/      # Catálogo y marcador JSON
├── img/       # Imágenes del juego
├── docs/      # UML y evidencias
└── README.md
```

### Diagrama UML

![Diagrama UML de clases](docs/UML.png)

[PlantUML editable](docs/UML.puml) · [Versión SVG](docs/UML.svg)

## 📡 Protocolo JSON

Cada mensaje utiliza UTF-8, un encabezado `type` y un objeto `payload`. TCP delimita los mensajes con saltos de línea; UDP utiliza un mensaje por datagrama. Las imágenes se transmiten como cadenas Base64.

```json
{"type":"guess","payload":{"answer":"Batman"}}
```

### TCP: cliente → servidor

| Tipo | Campos de `payload` | Descripción |
|---|---|---|
| `hello` | `name`: string | Identifica al jugador (1–40 caracteres). |
| `start` | `{}` | Inicia la primera partida. |
| `guess` | `answer`: string | Envía una respuesta no vacía. |
| `more` | `{}` | Solicita la siguiente pista del personaje actual. |
| `next` | `{}` | Solicita otro personaje no resuelto. |
| `continue` | `again`: boolean | `true` inicia otra partida; `false` cierra la conexión. |

### TCP: servidor → cliente

| Tipo | Campos de `payload` | Descripción |
|---|---|---|
| `welcome` | `name`: string, `message`: string, `duration`: int, `requiredCorrect`: int | Bienvenida y reglas. |
| `question` | `quote`: string, `hintNumber`: int, `totalHints`: int, `score`: int, `correctAnswers`: int, `remainingSeconds`: int, `image`: string | Frase, imagen y estado de la partida. |
| `result` | `correct`: boolean, `score`: int, `attempts`: int, `correctAnswers`: int, `message`: string | Resultado del intento. |
| `time` | `remainingSeconds`: int | Actualización del temporizador. |
| `game_over` | `won`: boolean, `score`: int, `correctAnswers`: int, `message`: string, `image`: string | Resultado final e imagen de victoria o derrota. |
| `leaderboard` | `entries`: array de objetos | Diez mejores resultados, como máximo. |
| `play_again` | `message`: string | Pregunta si desea continuar. |
| `bye` | `message`: string | Confirma el cierre de la conexión. |
| `error` | `code`: string, `message`: string | Informa de un error. |

Cada objeto de `entries` contiene `name` (string), `score` (int), `correctAnswers` (int), `won` (boolean) y `date` (string ISO 8601 en UTC).

### UDP: nombre e imagen

| Tipo | Dirección | Campos de `payload` |
|---|---|---|
| `hello` | Cliente → servidor | `name`: string |
| `image` | Servidor → cliente | `name`, `message`, `format`, `image`: string |
| `error` | Servidor → cliente | `code`, `message`: string |

```json
{"type":"hello","payload":{"name":"Jugador"}}
```

```json
{"type":"image","payload":{"name":"Jugador","message":"Bienvenido a Movie Quiz UDP, Jugador","format":"jpg","image":"<Base64>"}}
```

`<Base64>` es un marcador ilustrativo para los bytes codificados de la imagen.

<details>
<summary>Ver todos los códigos de error y detalles de robustez</summary>

### Códigos de error

| Código | Módulo | Descripción |
|---|---|---|
| `INVALID_COMMAND` | TCP / UDP | Comando no reconocido. |
| `INVALID_MESSAGE` | TCP / UDP | JSON mal formado o estructura inválida. En TCP también se aplica a campos obligatorios incorrectos. |
| `INVALID_NAME` | UDP | Nombre vacío, incorrecto o demasiado largo. |
| `NOT_IDENTIFIED` | TCP | El jugador aún no se ha identificado. |
| `INVALID_STATE` | TCP | Operación incompatible con el estado de la sesión. |
| `NO_ACTIVE_GAME` | TCP | No existe una partida activa. |
| `ALREADY_SOLVED` | TCP | El personaje actual ya fue acertado. |
| `NO_MORE_HINTS` | TCP | No quedan pistas disponibles para el personaje. |
| `NO_MORE_CHARACTERS` | TCP | No existe otro personaje elegible. |
| `MESSAGE_TOO_LARGE` | TCP | Solicitud superior al límite de 8.192 caracteres. |
| `STORAGE_ERROR` | TCP | No se pudo guardar el marcador. |
| `IMAGE_TOO_LARGE` | UDP | Respuesta superior al límite establecido. |

```json
{"type":"error","payload":{"code":"INVALID_COMMAND","message":"Comando no reconocido: hola"}}
```

```json
{"type":"error","payload":{"code":"INVALID_MESSAGE","message":"Mensaje JSON invalido"}}
```

El servidor TCP utiliza hilos virtuales y revisa el temporizador incluso si el jugador no envía comandos. El cliente UDP tiene un tiempo de espera de cinco segundos. La imagen UDP ocupa 4.996 bytes; la respuesta está limitada a 16.384 bytes, por lo que puede existir fragmentación IP. El prototipo no incluye autenticación, cifrado del juego ni retransmisión automática UDP.

</details>

## 🧪 Pruebas y resultados

| Prueba | Resultado observado |
|---|---|
| Compilación Windows / Debian | `BUILD SUCCESSFUL` en ambos módulos |
| Victoria TCP local | 300 puntos, 3/3 aciertos |
| Victoria TCP remota | 275 puntos, 3/3 aciertos, 14 s restantes mostrados |
| Derrota TCP | Tiempo agotado e imagen de derrota |
| Pistas y cambio de personaje | Comandos `more` y `next` validados |
| UDP remoto | 44 bytes enviados, 6.792 recibidos |
| Imagen UDP | 4.996 bytes reconstruidos y visualizados |
| Errores | JSON inválido, comando desconocido y servidor UDP no disponible |
| Persistencia | 6 partidas recuperadas al reiniciar Debian |

Para ejecutar las pruebas independientes desde `tcp/`:

```powershell
.\gradlew.bat testCharacters --console=plain
.\gradlew.bat testLeaderboard --console=plain
```

En Linux sustituye `.\gradlew.bat` por `./gradlew`. Las evidencias se organizan en `docs/evidencias/`.

## 🎥 Video demostrativo

_Pendiente de incorporar el enlace al video de ejecución del juego TCP y UDP entre Windows y Debian._

## 👨‍💻 Autor

**Jhonnatan Salazar** · Universidad Internacional del Ecuador (UIDE)  
Principios de Sistemas de Software Distribuido · Trabajo Autónomo 2 · Quinto semestre.

Proyecto académico. Las frases incluyen adaptaciones y las imágenes pertenecen a sus respectivos titulares. Verificar los permisos de uso de los recursos gráficos antes de publicar el repositorio.
