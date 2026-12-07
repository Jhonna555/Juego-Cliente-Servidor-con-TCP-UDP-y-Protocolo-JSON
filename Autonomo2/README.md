# Movie Quiz – Adivina el personaje

![Java](https://img.shields.io/badge/Java-21%2B-orange)
![Gradle](https://img.shields.io/badge/Gradle-8.14.7-02303A)
![Protocolos](https://img.shields.io/badge/Protocolos-TCP%20%7C%20UDP-blue)
![JSON](https://img.shields.io/badge/Formato-JSON-lightgrey)

## 1. Información académica

| Campo | Información |
|---|---|
| Universidad | Universidad Internacional del Ecuador (UIDE) |
| Asignatura | Principios de Sistemas de Software Distribuido |
| Actividad | Trabajo Autónomo 2 – Unidades 2 y 3 |
| Estudiante | Jhonnatan Salazar |
| Semestre | Quinto semestre |
| Proyecto | Juego cliente-servidor con TCP/UDP y protocolo JSON |

## 2. Descripción del proyecto

Movie Quiz es una aplicación distribuida desarrollada en Java que permite identificar personajes de películas mediante imágenes y frases. El proyecto contiene dos implementaciones independientes: una versión completa mediante TCP y una versión reducida mediante UDP.

En TCP, el servidor administra los personajes, las pistas, el temporizador, la validación de respuestas y el marcador persistente. El cliente presenta estos elementos mediante una interfaz gráfica Java Swing. En UDP, el cliente envía su nombre y el servidor responde con un saludo personalizado y una imagen.

Ambos módulos utilizan un protocolo personalizado basado en JSON y transmiten las imágenes codificadas en Base64. Se realizaron pruebas locales en Windows 11 y pruebas distribuidas con los servidores en Debian 13, mediante VirtualBox.

## 3. Objetivos

- Implementar aplicaciones cliente-servidor utilizando sockets TCP y UDP.
- Diseñar un protocolo de comunicación personalizado basado en JSON.
- Integrar la comunicación de red con interfaces gráficas Java Swing.
- Gestionar sesiones, tiempos de espera, errores y desconexiones.
- Implementar un sistema de puntuación y un marcador persistente.
- Demostrar la comunicación entre Windows y Debian mediante una red virtual.

## 4. Checklist de requisitos

| Requisito | Estado |
|---|---|
| Implementación independiente en `tcp/` y `udp/` | Implementado y probado |
| Cliente y servidor TCP | Implementado y probado |
| Cliente y servidor UDP | Implementado y probado |
| Ejecución mediante Gradle Wrapper | Implementado y probado |
| Host `localhost` y puerto `8080` predeterminados | Implementado y probado |
| Host y puerto configurables | Implementado y probado |
| Protocolo JSON con tipos y payload | Implementado y probado |
| Cinco personajes con cuatro frases e imagen por personaje | Carga validada |
| Comandos `guess`, `more` y `next` | Implementado y probado |
| Temporizador de 60 segundos | Implementado y probado |
| Victoria al conseguir tres aciertos distintos | Implementado y probado |
| Imágenes de victoria y derrota | Implementado y probado |
| Continuación o cierre de la conexión | Implementado y probado |
| Servidor disponible para nuevas conexiones | Implementado y probado |
| Interfaz gráfica TCP y UDP | Implementado y probado |
| Sistema de puntuación según intentos | Implementado y probado |
| Leaderboard al inicio y al final | Implementado y probado |
| Persistencia del leaderboard en JSON (requisito adicional) | Guardado y recuperación tras reinicio validados |
| Conservación de intentos y pistas al volver a un personaje | Implementado; prueba específica pendiente |
| Manejo de comandos inválidos y JSON incorrecto | Implementado y probado en TCP |
| Manejo de servidor UDP no disponible | Implementado y probado |
| Intercambio UDP de nombre e imagen | Implementado y probado |
| Comunicación distribuida Windows–Debian | Validada en TCP y UDP |
| Diagrama UML | Elaborado; guardar en `docs/` |
| Documentación del protocolo y ejecución | Incluida en este README |
| Video demostrativo | Pendiente de grabación o enlace definitivo |

## 5. Tecnologías utilizadas

| Tecnología | Aplicación |
|---|---|
| Java 21 | Versión objetivo de compilación |
| JDK 24.0.1 | Entorno de desarrollo Windows |
| OpenJDK 21.0.13 | Entorno de ejecución Debian |
| Gradle 8.14.7 | Compilación y ejecución de los módulos |
| Gson 2.11.0 | Serialización y validación de JSON |
| Java Swing | Interfaces gráficas |
| Java Networking | Sockets TCP y UDP |
| Base64 | Representación textual de imágenes binarias |
| JSON | Protocolo y persistencia del marcador |
| VirtualBox | Virtualización de Debian 13 |
| SSH / SCP | Transferencia del proyecto |
| Git | Control de versiones |
| PlantUML | Representación editable del diagrama UML |

## 6. Arquitectura del sistema

El servidor TCP es la autoridad sobre el estado de cada partida. El cliente envía comandos y presenta las respuestas. El servidor UDP procesa solicitudes independientes, sin mantener sesiones de juego.

```mermaid
flowchart LR
    subgraph W[Windows 11 - 10.15.20.1]
        CT[Cliente TCP - Swing]
        CU[Cliente UDP - Swing]
    end
    subgraph D[Debian 13 - 10.15.20.3]
        ST[Servidor TCP]
        SU[Servidor UDP]
        GS[GameSession]
        CR[CharacterRepository]
        LB[Leaderboard]
        CJ[(characters.json)]
        LJ[(leaderboard.json)]
        IMG[(Imágenes)]
        ST --> GS
        ST --> CR
        ST --> LB
        CR --> CJ
        LB --> LJ
        ST --> IMG
        SU --> IMG
    end
    CT <-->|TCP 8080 - JSON| ST
    CU <-->|UDP 8080 - JSON| SU
```

La comunicación distribuida se realizó mediante una red Host-Only de VirtualBox.

| Elemento | Configuración utilizada |
|---|---|
| Red Host-Only | `10.15.20.0/29` |
| Windows 11 | `10.15.20.1` |
| Debian 13 | `10.15.20.3` |
| Adaptador NAT de Debian | `10.0.2.15/24` |
| Puerto del juego TCP | `8080/TCP` |
| Puerto del intercambio UDP | `8080/UDP` |
| Puerto SSH utilizado para transferencia | `22/TCP` |

TCP y UDP pueden utilizar simultáneamente el puerto 8080 porque pertenecen a protocolos de transporte diferentes.

## 7. Estructura del proyecto

```text
Autonomo2/
├── data/
│   ├── characters.json
│   └── leaderboard.json
├── docs/
│   ├── UML.puml
│   ├── UML.png
│   ├── UML.svg
│   └── evidencias/
├── img/
│   ├── batman.jpg
│   ├── darth_vader.jpg
│   ├── gandalf.jpg
│   ├── jack_sparrow.jpg
│   ├── terminator.jpg
│   ├── victory.png
│   ├── defeat.png
│   └── udp_image.jpg
├── tcp/
│   ├── gradle/wrapper/
│   │   ├── gradle-wrapper.jar
│   │   └── gradle-wrapper.properties
│   ├── src/main/java/
│   │   ├── CharacterRepository.java
│   │   ├── ClientGui.java
│   │   ├── GameSession.java
│   │   ├── JsonProtocol.java
│   │   ├── Leaderboard.java
│   │   ├── MovieCharacter.java
│   │   ├── OutputPanel.java
│   │   ├── PicturePanel.java
│   │   ├── TcpClient.java
│   │   └── TcpServer.java
│   ├── build.gradle
│   ├── settings.gradle
│   ├── gradlew
│   └── gradlew.bat
├── udp/
│   ├── gradle/wrapper/
│   │   ├── gradle-wrapper.jar
│   │   └── gradle-wrapper.properties
│   ├── src/main/java/
│   │   ├── JsonProtocol.java
│   │   ├── UdpClient.java
│   │   ├── UdpClientGui.java
│   │   └── UdpServer.java
│   ├── build.gradle
│   ├── settings.gradle
│   ├── gradlew
│   └── gradlew.bat
├── .gitignore
└── README.md
```

## 8. Diagrama UML principal

![Diagrama UML de clases de Movie Quiz](docs/UML.png)

- [Código fuente PlantUML](docs/UML.puml)
- [Versión vectorial SVG](docs/UML.svg)

### 8.1. Clases principales TCP

| Clase | Responsabilidad |
|---|---|
| `TcpServer` | Aceptar conexiones, gestionar sesiones y procesar mensajes. |
| `TcpClient` | Establecer conexiones, enviar comandos y recibir respuestas. |
| `ClientGui` | Presentar la interfaz gráfica del juego. |
| `PicturePanel` | Decodificar y mostrar imágenes. |
| `OutputPanel` | Mostrar eventos y mensajes. |
| `GameSession` | Administrar tiempo, pistas, intentos, aciertos y puntuación. |
| `MovieCharacter` | Representar un personaje y validar sus respuestas alternativas. |
| `CharacterRepository` | Cargar y validar el catálogo de personajes. |
| `Leaderboard` | Guardar, recuperar y ordenar resultados. |
| `JsonProtocol` | Construir e interpretar mensajes JSON. |

### 8.2. Clases principales UDP

| Clase | Responsabilidad |
|---|---|
| `UdpServer` | Recibir datagramas, validar solicitudes y enviar imágenes. |
| `UdpClient` | Enviar el nombre y recibir la respuesta. |
| `UdpClientGui` | Mostrar la imagen, el saludo y el estado de comunicación. |
| `JsonProtocol` | Gestionar el formato JSON del módulo UDP. |

Cada módulo mantiene su propia copia de `JsonProtocol`, lo que permite compilarlos y ejecutarlos independientemente.

## 9. Requisitos previos y ejecución

### 9.1. Requisitos previos

- JDK 21 o una versión compatible con Gradle 8.14.7 (se probó también JDK 24).
- Conexión a Internet para la primera descarga de Gradle y Gson.
- Entorno gráfico para ejecutar los clientes Swing.
- Puerto 8080 disponible en el servidor para cada protocolo.
- Para la demostración distribuida, conectividad IP entre cliente y servidor.

No es necesario instalar Gradle globalmente: cada módulo incluye su Gradle Wrapper. Los siguientes comandos se ejecutan desde la raíz del proyecto, salvo que se indique lo contrario.

### 9.2. Windows – TCP

**Terminal 1: servidor TCP**

```powershell
cd tcp
.\gradlew.bat compileJava --console=plain
.\gradlew.bat runServer --console=plain
```

**Terminal 2: cliente gráfico TCP** (abrir desde la raíz del proyecto)

```powershell
cd tcp
.\gradlew.bat runGui --console=plain
```

**Cliente TCP de consola** (desde `tcp/`)

```powershell
.\gradlew.bat runClient --console=plain
```

El cliente de consola acepta `hello Nombre`, `start`, `guess Personaje`, `more`, `next`, `yes`, `no`, `raw Mensaje` y `exit`.

### 9.3. Windows – UDP

**Terminal 1: servidor UDP**

```powershell
cd udp
.\gradlew.bat compileJava --console=plain
.\gradlew.bat runServer --console=plain
```

**Terminal 2: cliente gráfico UDP** (desde la raíz del proyecto)

```powershell
cd udp
.\gradlew.bat runClient --console=plain
```

### 9.4. Linux / Debian – servidores

Desde la raíz del proyecto:

```bash
chmod +x tcp/gradlew udp/gradlew
```

**Terminal 1: TCP**

```bash
cd ~/Autonomo2/tcp
./gradlew --version
./gradlew compileJava --console=plain
./gradlew runServer --console=plain
```

**Terminal 2: UDP**

```bash
cd ~/Autonomo2/udp
./gradlew compileJava --console=plain
./gradlew runServer --console=plain
```

Para ejecutar clientes en Linux con un entorno gráfico, utilizar `./gradlew runGui` en `tcp/` y `./gradlew runClient` en `udp/`.

### 9.5. Ejecución distribuida Windows–Debian

Mantener los dos servidores activos en Debian y ejecutar los clientes desde Windows.

**Verificar conectividad TCP:**

```powershell
Test-NetConnection 10.15.20.3 -Port 8080
```

**Cliente TCP remoto** (desde `tcp/`):

```powershell
.\gradlew.bat runGui "-Phost=10.15.20.3" "-Pport=8080" --console=plain
```

**Cliente UDP remoto** (desde `udp/`):

```powershell
.\gradlew.bat runClient "-Phost=10.15.20.3" "-Pport=8080" --console=plain
```

Los parámetros se colocan entre comillas en PowerShell para evitar la interpretación incorrecta de la dirección IP. Sustituir la IP por la del servidor cuando se utilice otra red.

**Verificar ambos puertos en Debian:**

```bash
sudo ss -tulnp | grep :8080
```

TCP debe aparecer como `LISTEN` y UDP normalmente como `UNCONN`. La comprobación TCP con `Test-NetConnection` no verifica el transporte UDP; este se valida mediante el intercambio real de datagramas.

### 9.6. Parámetros configurables

| Parámetro Gradle | Predeterminado | Aplicación |
|---|---|---|
| `-Phost` | `localhost` | Dirección del servidor utilizada por el cliente |
| `-Pport` | `8080` | Puerto del servidor o del cliente |

Ejemplo de servidor TCP en otro puerto (desde `tcp/`):

```powershell
.\gradlew.bat runServer "-Pport=9090"
```

El cliente deberá utilizar el mismo puerto. Para detener un servidor, presionar `Ctrl+C` en su terminal.

## 10. Mecánica del juego TCP

El catálogo contiene cinco personajes: Darth Vader, Jack Sparrow, Terminator, Gandalf y Batman. Cada personaje dispone de cuatro frases, una imagen y nombres alternativos aceptados como respuesta.

1. El jugador se conecta e introduce su nombre.
2. El servidor responde con la bienvenida y el marcador.
3. Al iniciar, el servidor selecciona un orden aleatorio de personajes y activa el temporizador de 60 segundos.
4. El cliente muestra una frase y una imagen recibidas desde el servidor.
5. El jugador puede adivinar, solicitar otra pista o cambiar de personaje.
6. Si consigue identificar tres personajes distintos dentro del tiempo, gana. Esta regla garantiza tres frases distintas acertadas.
7. Si el tiempo termina antes de conseguir los tres aciertos, pierde.
8. El servidor transmite la imagen correspondiente al resultado, guarda la puntuación y envía el marcador actualizado.
9. El jugador decide si desea continuar; si responde negativamente, se cierra su conexión y el servidor sigue disponible.

| Acción gráfica | Comando | Función |
|---|---|---|
| Conectar | `hello` | Identificar al jugador |
| Iniciar partida | `start` | Comenzar el juego |
| Adivinar | `guess` | Validar el nombre del personaje |
| Otra pista | `more` | Mostrar otra frase del mismo personaje |
| Siguiente | `next` | Pasar a otro personaje no resuelto |
| Sí / No | `continue` | Reiniciar la partida o cerrar la conexión |

## 11. Protocolo de comunicación JSON

### 11.1. Estructura general

Todos los mensajes utilizan UTF-8 y la siguiente estructura:

```json
{
  "type": "tipo_de_mensaje",
  "payload": {}
}
```

| Campo | Tipo | Descripción |
|---|---|---|
| `type` | string | Identificador de la operación, obligatorio y no vacío |
| `payload` | object | Contenido de la operación, obligatorio; puede estar vacío |

En TCP, cada mensaje JSON ocupa una línea terminada en salto de línea. Esto delimita los mensajes dentro del flujo de bytes. En UDP, cada datagrama contiene un mensaje JSON completo, sin requerir un delimitador adicional.

Las imágenes se representan como cadenas Base64 que contienen los bytes reales del archivo. El cliente las decodifica mediante Base64 e ImageIO; no necesita acceder a las imágenes originales del servidor.

### 11.2. Mensajes TCP del cliente al servidor

| Tipo | Campos de `payload` | Descripción |
|---|---|---|
| `hello` | `name`: string | Identifica al jugador (1–40 caracteres). |
| `start` | `{}` | Inicia la primera partida. |
| `guess` | `answer`: string | Envía una respuesta no vacía. |
| `more` | `{}` | Solicita la siguiente pista del personaje actual. |
| `next` | `{}` | Solicita otro personaje no resuelto. |
| `continue` | `again`: boolean | `true` inicia otra partida; `false` cierra la conexión. |

### 11.3. Mensajes TCP del servidor al cliente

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

### 11.4. Ejemplos de mensajes TCP

**Identificación del jugador:**

```json
{"type":"hello","payload":{"name":"Jugador"}}
```

**Bienvenida:**

```json
{"type":"welcome","payload":{"name":"Jugador","message":"Bienvenido a Movie Quiz, Jugador","duration":60,"requiredCorrect":3}}
```

**Inicio:**

```json
{"type":"start","payload":{}}
```

**Pregunta:**

```json
{
  "type": "question",
  "payload": {
    "quote": "No puedes pasar.",
    "hintNumber": 1,
    "totalHints": 4,
    "score": 0,
    "correctAnswers": 0,
    "remainingSeconds": 60,
    "image": "<imagen codificada en Base64>"
  }
}
```

**Intento de respuesta:**

```json
{"type":"guess","payload":{"answer":"Gandalf"}}
```

**Respuesta correcta al segundo intento:**

```json
{"type":"result","payload":{"correct":true,"score":75,"attempts":2,"correctAnswers":1,"message":"Respuesta correcta"}}
```

**Respuesta incorrecta:**

```json
{"type":"result","payload":{"correct":false,"score":0,"attempts":1,"correctAnswers":0,"message":"Respuesta incorrecta"}}
```

**Solicitar otra pista y cambiar de personaje (mensajes independientes):**

```json
{"type":"more","payload":{}}
```

```json
{"type":"next","payload":{}}
```

**Actualización del tiempo:**

```json
{"type":"time","payload":{"remainingSeconds":45}}
```

**Victoria:**

```json
{"type":"game_over","payload":{"won":true,"score":275,"correctAnswers":3,"message":"Felicitaciones! Has ganado.","image":"<imagen Base64>"}}
```

**Derrota:**

```json
{"type":"game_over","payload":{"won":false,"score":0,"correctAnswers":0,"message":"Tiempo agotado. Has perdido.","image":"<imagen Base64>"}}
```

**Marcador:**

```json
{
  "type": "leaderboard",
  "payload": {
    "entries": [
      {
        "name": "jhonna",
        "score": 275,
        "correctAnswers": 3,
        "won": true,
        "date": "2026-12-07T11:32:02.147994058Z"
      }
    ]
  }
}
```

**Continuación y cierre:**

```json
{"type":"play_again","payload":{"message":"Deseas jugar otra partida?"}}
```

```json
{"type":"continue","payload":{"again":false}}
```

```json
{"type":"bye","payload":{"message":"Gracias por jugar"}}
```

Para continuar jugando se envía `again: true`.

> Los valores `<imagen Base64>` son abreviaturas documentales, no datos de imagen válidos. En la comunicación real se transmiten cadenas Base64 completas. Los ejemplos individuales no representan necesariamente una única partida consecutiva.

### 11.5. Secuencia TCP

```mermaid
sequenceDiagram
    actor J as Jugador
    participant C as Cliente TCP
    participant S as Servidor TCP
    participant L as Leaderboard JSON
    J->>C: Conectar
    C->>S: hello
    S-->>C: welcome + leaderboard
    J->>C: Iniciar partida
    C->>S: start
    S-->>C: question
    loop Mientras la partida esté activa
        S-->>C: time
        J->>C: Adivinar / Otra pista / Siguiente
        C->>S: guess / more / next
        S-->>C: result / question / error
    end
    S->>L: Guardar resultado
    S-->>C: game_over
    S-->>C: leaderboard
    S-->>C: play_again
    alt Continuar
        C->>S: continue (true)
        S-->>C: question
    else Finalizar
        C->>S: continue (false)
        S-->>C: bye
        Note over S: Disponible para otros clientes
    end
```

### 11.6. Protocolo UDP

La implementación reducida no requiere temporizador ni puntuación. Cada solicitud contiene el nombre del jugador y cada respuesta contiene un saludo y una imagen JPEG.

| Tipo | Dirección | Campos de `payload` |
|---|---|---|
| `hello` | Cliente → Servidor | `name`: string |
| `image` | Servidor → Cliente | `name`: string, `message`: string, `format`: string, `image`: string |
| `error` | Servidor → Cliente | `code`: string, `message`: string |

**Solicitud:**

```json
{"type":"hello","payload":{"name":"jhonna"}}
```

**Respuesta:**

```json
{
  "type": "image",
  "payload": {
    "name": "jhonna",
    "message": "Bienvenido a Movie Quiz UDP, jhonna",
    "format": "jpg",
    "image": "<imagen Base64>"
  }
}
```

**Secuencia UDP:**

```mermaid
sequenceDiagram
    participant C as Cliente UDP
    participant S as Servidor UDP
    C->>S: Datagram hello (nombre)
    Note over S: Validar JSON y preparar imagen
    S-->>C: Datagram image (saludo + Base64)
    Note over C: Decodificar y visualizar imagen
```

Se utiliza una imagen JPEG reducida de 4.996 bytes, equivalente a 6.664 caracteres Base64. El servidor limita la respuesta a 16.384 bytes y el cliente utiliza un búfer de recepción del mismo tamaño. Esta solución es adecuada para la demostración local, aunque los datagramas pueden fragmentarse a nivel IP y UDP no garantiza su entrega.

## 12. Manejo de errores y robustez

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

**Ejemplo de comando inválido:**

```json
{"type":"error","payload":{"code":"INVALID_COMMAND","message":"Comando no reconocido: hola"}}
```

**Ejemplo de JSON incorrecto en UDP:**

```json
{"type":"error","payload":{"code":"INVALID_MESSAGE","message":"Mensaje JSON invalido"}}
```

En TCP el detalle de `INVALID_MESSAGE` puede incluir el mensaje técnico de Gson.

### 12.1. Estrategias de robustez

- Validación de estructura JSON mediante Gson en modo estricto.
- Validación de campos obligatorios y estados de la sesión.
- Hilos virtuales Java para atender clientes TCP de forma independiente.
- Hilo receptor en el cliente TCP y actualización de Swing mediante `SwingUtilities.invokeLater`.
- `SwingWorker` para establecer la conexión TCP y realizar solicitudes UDP sin bloquear la interfaz.
- Tiempo de espera de conexión TCP de cinco segundos.
- Tiempo de espera de lectura TCP del servidor de 250 ms para revisar periódicamente el temporizador.
- Tiempo de espera UDP de cinco segundos y mensajes descriptivos ante servidor no disponible.
- Medición del tiempo transcurrido mediante `System.nanoTime()`.
- Cierre de sockets mediante `try-with-resources` o cierre explícito.
- Métodos sincronizados y escritura mediante archivo temporal para el marcador.

La aplicación es un prototipo académico para redes controladas: no incorpora autenticación de jugadores, cifrado del protocolo del juego ni retransmisión automática de datagramas UDP.

## 13. Sistema de puntuación y marcador persistente

La puntuación de cada personaje acertado depende de la cantidad de intentos realizados:

```text
Puntos = max(10, 100 - 25 × (intentos - 1))
```

| Intentos | Puntos obtenidos |
|---:|---:|
| 1 | 100 |
| 2 | 75 |
| 3 | 50 |
| 4 | 25 |
| 5 o más | 10 |

Solo se asignan puntos al acertar. Solicitar pistas no reduce directamente la puntuación. Los intentos y la pista alcanzada se conservan por personaje durante la partida mediante estructuras `HashMap`. Cada personaje se contabiliza una sola vez y la puntuación máxima de una partida es de 300 puntos.

El marcador se guarda en `data/leaderboard.json` en el equipo que ejecuta el servidor TCP. Registra el nombre, puntuación, aciertos, resultado y fecha de cada partida finalizada. Los resultados se ordenan de mayor a menor puntuación, utilizando los aciertos como segundo criterio, y se envían hasta diez resultados al cliente.

Ejemplo de registro obtenido durante la prueba remota:

```json
{
  "name": "jhonna",
  "score": 275,
  "correctAnswers": 3,
  "won": true,
  "date": "2026-12-07T11:32:02.147994058Z"
}
```

El servidor recuperó seis resultados después de reiniciarse en Debian, demostrando la persistencia del archivo. El cliente no modifica el marcador local: cuando se utiliza el servidor remoto, los nuevos resultados se guardan en Debian.

## 14. Pruebas realizadas

### 14.1. Pruebas independientes

Desde `tcp/` en Windows:

```powershell
.\gradlew.bat testCharacters --console=plain
.\gradlew.bat testLeaderboard --console=plain
```

En Linux se utiliza `./gradlew` en lugar de `gradlew.bat`.

La primera tarea valida la carga de cinco personajes, sus cuatro frases y las rutas de imágenes. La segunda prueba registra tres resultados en un archivo temporal, comprueba su orden y recupera los datos mediante una nueva instancia del marcador.

### 14.2. Resultados funcionales

| Prueba | Resultado observado |
|---|---|
| Compilación TCP y UDP en Windows | `BUILD SUCCESSFUL` |
| Compilación TCP y UDP en Debian | `BUILD SUCCESSFUL` |
| Carga de personajes | 5 personajes, 20 frases y rutas de imágenes disponibles |
| Victoria local TCP | 300 puntos, 3/3 aciertos |
| Derrota local TCP | Tiempo agotado y mensaje de derrota |
| Comandos TCP inválidos | `INVALID_COMMAND` e `INVALID_MESSAGE` |
| Comando `more` | Cambio de frase del mismo personaje |
| Comando `next` | Cambio de personaje |
| Victoria remota TCP | 275 puntos, 3/3 aciertos, 14 segundos restantes mostrados |
| Penalización de puntos | 75 + 100 + 100 = 275 puntos |
| Intercambio remoto UDP | Solicitud de 44 bytes y respuesta de 6.792 bytes |
| Reconstrucción de imagen UDP | 4.996 bytes y visualización correcta |
| Servidor UDP detenido | Mensaje descriptivo y ventana operativa |
| Persistencia en Debian | 6 partidas recuperadas tras reiniciar el servidor |
| Integridad de transferencia SCP | SHA-256 coincidente en Windows y Debian |

La prueba específica de conservación de intentos al regresar a un personaje queda pendiente de registrar como evidencia independiente.

### 14.3. Evidencias

Las capturas de pantalla del desarrollo y las pruebas se organizan en `docs/evidencias/`. Entre ellas se incluyen la compilación con Gradle, las interfaces gráficas, los mensajes JSON, la comunicación distribuida y el marcador persistente.

## 15. Comparación TCP y UDP

| Característica | TCP | UDP |
|---|---|---|
| Modelo | Orientado a conexión | Datagramas sin conexión persistente |
| Entrega | Flujo confiable y ordenado mientras la conexión funciona | No garantiza entrega ni orden |
| Clases Java | `Socket`, `ServerSocket` | `DatagramSocket`, `DatagramPacket` |
| Alcance | Juego completo | Intercambio nombre–imagen |
| Formato | JSON + Base64 | JSON + Base64 |
| Estado de partida | Gestionado por el servidor | No requerido |
| Imágenes | Transmitidas en el flujo TCP | Imagen reducida en un datagrama |
| Puerto predeterminado | 8080 | 8080 |

## 16. Video demostrativo

**Enlace:** pendiente de incorporar después de grabar y publicar el video.

La demostración debe mostrar:

1. Servidores TCP y UDP ejecutándose en Debian 13.
2. Clientes gráficos ejecutándose en Windows 11 y conectándose a `10.15.20.3`.
3. Inicio de partida, comandos `guess`, `more` y `next`, temporizador y resultado final.
4. Puntuación y marcador persistente.
5. Envío del nombre y recepción de la imagen mediante UDP.
6. Manejo de errores y disponibilidad del servidor después de finalizar una sesión.

## 17. Conclusiones

- Implementé un sistema cliente-servidor que integra sockets TCP y UDP, un protocolo JSON personalizado e interfaces gráficas Java Swing.
- Comprobé las diferencias entre ambos protocolos mediante un juego completo en TCP y un intercambio reducido de nombre e imagen en UDP.
- Validé la portabilidad y comunicación distribuida del proyecto mediante Windows y Debian, incluyendo la conservación del marcador tras reiniciar el servidor.

## 18. Consideraciones sobre los recursos gráficos

Las imágenes y frases de personajes se utilizan como recursos del ejercicio académico. Las frases del catálogo incluyen adaptaciones y pueden variar según el doblaje; no constituyen una transcripción cinematográfica verificada. Los derechos de los personajes e imágenes corresponden a sus respectivos titulares. Antes de publicar el repositorio, se debe verificar el permiso de uso de los recursos gráficos o sustituirlos por recursos autorizados.

---

**Trabajo Autónomo 2 – Principios de Sistemas de Software Distribuido**  
**Universidad Internacional del Ecuador – UIDE**
