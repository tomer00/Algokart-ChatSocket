import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {
    public final Socket socket;
    public String username;
    private BufferedReader in;
    private PrintWriter out;
    public Long validTill;

    public ChatClient(Socket socket) {
        this.socket = socket;
        addHeartBeat();
        new Thread(() -> {
            try {
                in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                out = new PrintWriter(socket.getOutputStream(), true);
                //Send Initial msg
                sendMsg("INFO welcome-to-chat-server");
                sendMsg("INFO login by typing: LOGIN <username>");

                //Read Line
                while (true) {
                    String line = in.readLine();
                    if (line == null) return;
                    line = line.trim();
                    addHeartBeat();
                    if (line.equalsIgnoreCase("PING")) {
                        sendMsg("PONG");
                        continue;
                    }
                    if (line.equalsIgnoreCase("EXIT")) {
                        sendMsg("INFO closing-connection");
                        socket.close();
                        continue;
                    }
                    if (line.startsWith("LOGIN ")) {
                        handleLogin(line);
                        continue;
                    }
                    if (username == null) {
                        sendMsg("ERR please-login-first");
                        continue;
                    }
                    if (line.startsWith("MSG ")) {
                        handleMsg(line);
                    } else if (line.startsWith("DM ")) {
                        handleDM(line);
                    } else if (line.equalsIgnoreCase("WHO")) {
                        handleWho();
                    } else {
                        sendMsg("ERR unknown-command");
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                disconnect();
            }
        }).start();
    }

    public void sendMsg(String msg) {
        out.println(msg);
    }

    private void handleMsg(String input) {
        String msg = input.substring(4).trim();
        broadcast("MSG " + username + " " + msg);
    }

    private void handleWho() {
        ChatServer.loggedClients.values()
                .forEach(client -> {
                            if (client != this)
                                sendMsg("USER " + client.username);
                            else sendMsg("USER " + client.username + " <- (YOU)");
                        }
                );
    }


    private void handleLogin(String input) {
        String name = input.substring(6).trim();
        if (name.isEmpty()) {
            sendMsg("ERR invalid-username");
        } else if (ChatServer.loggedClients.containsKey(name)) {
            sendMsg("ERR username-taken");
        } else {
            username = name;
            ChatServer.loggedClients.put(username, this);
            ChatServer.openedClients.remove(this);
            sendMsg("OK");
            broadcast("INFO " + username + " joined the chat");
        }
    }

    private void addHeartBeat() {
        validTill = System.currentTimeMillis() + 60 * 1000;
    }

    private void handleDM(String input) {
        String[] parts = input.split(" ", 3);
        if (parts.length < 3) {
            sendMsg("ERR usage: DM <username> <message>");
            return;
        }
        String targetUser = parts[1];
        String msg = parts[2];
        var target = ChatServer.loggedClients.get(targetUser);
        if (target != null) {
            target.sendMsg("DM " + username + " " + msg);
            sendMsg("DM " + targetUser + " (sent)");
        } else {
            sendMsg("ERR user-not-found");
        }
    }

    private void broadcast(String message) {
        //Broadcast to all logged in clients except the sender
        ChatServer.loggedClients.values()
                .forEach(client -> {
                            if (client != this)
                                client.sendMsg(message);
                        }
                );
    }

    public void disconnect() {
        try {
            if (username != null) {
                ChatServer.loggedClients.remove(username);
                broadcast("INFO " + username + " disconnected");
                username = null;
            } else {
                ChatServer.openedClients.remove(this);
            }
            socket.close();
            in.close();
            out.close();
            System.out.println("Client disconnected " + username);
        } catch (IOException ignored) {
        }
    }
}
