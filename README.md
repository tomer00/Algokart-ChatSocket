# 🗨️ Simple Socket Chat Server — Java

## 🎯 Features

| Feature                      | Description                                         |
|------------------------------|-----------------------------------------------------|
| 🔌 **TCP Server**            | Listens on port `4000` (default) using Java sockets |
| 👥 **Multi-Client Support**  | Handles multiple users simultaneously (threads)     |
| 🔑 **Login System**          | Prevents duplicate usernames                        |
| 💬 **Broadcast Messaging**   | Sends messages to all connected users               |
| 💬 **Private Messages (DM)** | `DM <username> <message>` sends private text        |
| 🧾 **Active User List**      | `WHO` command lists all logged-in users             |
| 🩺 **Heartbeat**             | `PING` → server replies `PONG`                      |
| 🔚 **Graceful Disconnect**   | Notifies others when a user leaves                  |

---

## ⚙️ Requirements

- **Java 17 or higher**
- **Netcat (nc)** or any TCP client for testing

---

## 🚀 Running the Server

### 1️⃣ Get Code

Download zip or pull this repository.

```bash
git clone https://github.com/tomer00/Algokart-ChatSocket.git
```

### 2️⃣ Compile

```bash
cd src && javac ChatServer.java ChatClient.java
```

### 3️⃣ Run on a custom port or default (4000)

```bash
java ChatServer
java ChatServer 5000
```

---

## 💻 Connect with Netcat or Telnet

### Open two or more terminals:

**Client 1:**

```bash
nc localhost 4000
```

```
LOGIN Himanshu
OK
MSG Hello everyone!
```

**Client 2:**

```bash
telnet localhost 4000
```

```
LOGIN NAMAN
OK
MSG Hi Himanshu!
```

---

## 💬 Supported Commands

| Command               | Description                   | Example                 |
|-----------------------|-------------------------------|-------------------------|
| `LOGIN <username>`    | Log in with a unique name     | `LOGIN Himanshu`        |
| `MSG <text>`          | Broadcast message to everyone | `MSG Hello world!`      |
| `DM <username> <msg>` | Send private message          | `DM Himanshu hi there!` |
| `WHO`                 | List all connected users      | `WHO`                   |
| `PING`                | Server responds with `PONG`   | `PING` → `PONG`         |
| `EXIT`                | Close the connection          | `EXIT`                  |

---

## 📜 Example Chat Log

**Client 1 (nc terminal):**

```
LOGIN Naman
OK
MSG hi everyone!
MSG how are you?
```

**Client 2 (nc terminal):**

```
LOGIN Himanshu
OK
MSG hello Naman!
```

**Client 1 output:**

```
INFO Himanshu joined the chat
MSG Yudi hello Naman!
```

**Client 2 output:**

```
MSG Naman hi everyone!
MSG Naman how are you?
```

When Client 1 disconnects:

```
INFO Naman disconnected
```

---

## 📹 Demo Recording

All deliverables all uploaded to this folder <br>
[AlgoKart Chat Socket Demo Files](https://drive.google.com/drive/folders/1sw5Ku_sEb_jy3vjzVeGqz6Jp2mf1JofR?usp=sharing)

---

## 🧑‍💻 Author

**Himanshu Tomer**  
MCA Student | Java & Spring Boot Developer