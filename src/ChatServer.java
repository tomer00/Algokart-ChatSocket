import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {
    private static final int DEFAULT_PORT = 4000;
    public static final Map<ChatClient, String> openedClients = new ConcurrentHashMap<>();
    public static final Map<String, ChatClient> loggedClients = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        int port = DEFAULT_PORT;
        // Parse command line arguments if any for port number
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (Exception ignored) {
            }
        } else {
            //Fallback to use Environment variable
            String envPort = System.getenv("SERVER_PORT");
            if (envPort != null) {
                try {
                    port = Integer.parseInt(envPort);
                } catch (Exception ignored) {
                }
            }
        }

        System.out.println("Server started on port " + port);

        //Check and remove unresponsive clients
        var thread = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                    long currentTime = System.currentTimeMillis();
                    openedClients.keySet()
                            .forEach(client -> {
                                try {
                                    if (client.validTill < currentTime) {
                                        openedClients.remove(client);
                                        client.sendMsg("ERR timeout");
                                        client.socket.close();
                                    }
                                } catch (Exception e) {

                                }
                            });
                    loggedClients.values()
                            .forEach(client -> {
                                try {
                                    if (client.validTill < currentTime) {
                                        loggedClients.remove(client.username);
                                        client.sendMsg("ERR timeout");
                                        client.socket.close();
                                    }
                                } catch (Exception e) {

                                }
                            });
                } catch (Exception e) {

                }
            }
        });
        thread.setDaemon(true);
        thread.start();


        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                try {
                    Socket socket = serverSocket.accept();
                    System.out.println("New client connected: " + socket.getInetAddress() + ":" + socket.getPort());
                    var client = new ChatClient(socket);
                    openedClients.put(client, "");
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
