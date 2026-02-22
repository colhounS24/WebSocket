# WebSocket

A real-time group chat application built with Java WebSockets and JavaFX. A Tyrus WebSocket server broadcasts messages to all connected clients, while a JavaFX desktop GUI provides the user interface.

## Demo

```
Server: ws://localhost:8080/chat

[Client A connects] → broadcasts: "A new user joined the chat!"
[Client A types]    → broadcasts to all connected clients
[Client B connects] → broadcasts: "A new user joined the chat!"
[Client A leaves]   → broadcasts: "A user left the chat!"
```

## Architecture

```
┌─────────────────────────────────┐
│        ChatServer (main)        │
│   Tyrus Server :8080/chat       │
│                                 │
│   ChatServerEndpoint            │
│   ┌─────────────────────────┐   │
│   │  Set<Session> clients   │   │
│   │  @OnOpen  → broadcast   │   │
│   │  @OnMessage → broadcast │   │
│   │  @OnClose → broadcast   │   │
│   └─────────────────────────┘   │
└────────────┬────────────────────┘
             │  ws://localhost:8080/chat
    ┌────────┴────────┐
    │                 │
┌───▼───┐         ┌───▼───┐
│Client │         │Client │   (JavaFX GUI, any number of instances)
└───────┘         └───────┘
```

## Project Structure

```
WebSocket/
├── src/
│   └── main/
│       └── java/
│           └── com/chatapp/
│               ├── server/
│               │   ├── ChatServer.java          # Entry point — starts Tyrus server on :8080
│               │   └── ChatServerEndpoint.java  # WebSocket endpoint, manages sessions & broadcast
│               └── client/
│                   └── ChatClient.java          # JavaFX GUI client
└── pom.xml
```

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Language | Java 11+ |
| WebSocket server | [Tyrus](https://tyrus-project.github.io/) (`org.glassfish.tyrus`) |
| WebSocket API | Jakarta WebSocket (`jakarta.websocket`) |
| Desktop GUI | JavaFX |
| Build tool | Maven |

## Getting Started

### Prerequisites

- Java 11+
- Maven 3.6+
- JavaFX SDK (bundled if using a full JDK, otherwise [download separately](https://openjfx.io/))

### Installation

```bash
git clone https://github.com/colhounS24/WebSocket.git
cd WebSocket
mvn install
```

### Running the Server

```bash
mvn exec:java -Dexec.mainClass="com.chatapp.server.ChatServer"
```

You should see:
```
Server started at ws://localhost:8080/chat
```

The server blocks and runs until interrupted (`Ctrl+C`).

### Running the Client

Open a new terminal (keep the server running) and launch a client instance:

```bash
mvn exec:java -Dexec.mainClass="com.chatapp.client.ChatClient"
```

Launch multiple instances to simulate multiple chat participants — each client runs as an independent JavaFX window.

## How It Works

### Server — `ChatServerEndpoint.java`

The endpoint manages a thread-safe `Set<Session>` of all connected clients. Every lifecycle event triggers a broadcast to the entire set:

| Annotation | Trigger | Broadcast |
|------------|---------|-----------|
| `@OnOpen` | Client connects | `"A new user joined the chat!"` |
| `@OnMessage` | Client sends a message | The message text, to all clients |
| `@OnClose` | Client disconnects | `"A user left the chat!"` |

Broadcast iterates over all sessions inside a `synchronized` block and calls `session.getBasicRemote().sendText()` on each, preventing concurrent modification of the session set.

### Client — `ChatClient.java`

The JavaFX client opens a WebSocket connection on startup via `ContainerProvider.getWebSocketContainer()`. Incoming messages are appended to a read-only `TextArea`. The user types in a `TextField` and presses Enter to send — the input is dispatched via `session.getBasicRemote().sendText()` and the field is cleared.

## Dependencies (`pom.xml`)

```xml
<!-- Tyrus WebSocket server -->
<dependency>
    <groupId>org.glassfish.tyrus.bundles</groupId>
    <artifactId>tyrus-standalone-client</artifactId>
    <version>2.1.x</version>
</dependency>

<!-- Jakarta WebSocket API -->
<dependency>
    <groupId>jakarta.websocket</groupId>
    <artifactId>jakarta.websocket-api</artifactId>
    <version>2.1.x</version>
</dependency>

<!-- JavaFX (if not bundled with JDK) -->
<dependency>
    <groupId>org.openjfx</groupId>
    <artifactId>javafx-controls</artifactId>
    <version>21</version>
</dependency>
```

## Known Limitations

- **No usernames** — clients are anonymous; messages arrive with no sender label
- **No message history** — clients joining mid-session see no prior messages
- **localhost only** — the server binds to `localhost:8080`; change the host string in `ChatServer.java` to expose it on a network interface
- **No TLS** — uses `ws://` (unencrypted); production use should switch to `wss://`

## Possible Improvements

- [ ] Username prompt on connect, prepended to each broadcast (`"Alice: hello"`)
- [ ] Timestamps on each message
- [ ] Private messaging between specific sessions
- [ ] Configurable host/port via CLI arguments or a config file
- [ ] Reconnection logic in the client on dropped connections
- [ ] `wss://` support with TLS for encrypted transport
