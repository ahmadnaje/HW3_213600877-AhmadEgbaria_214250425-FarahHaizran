import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class KnockKnockServer {

    public static void main(String[] args) {
	ServerSocket serverSocket = null;

	try {
	    serverSocket = new ServerSocket(4444);
	    System.out.println("KnockKnockServer is running on port 4444...");
	} catch (IOException e) {
	    System.err.println("Could not listen on port: 4444.");
	    System.exit(1);
	}

	while (true) {
	    try {
		Socket clientSocket = serverSocket.accept();
		System.out.println("New client connected: " + clientSocket.getRemoteSocketAddress());

		ClientHandler handler = new ClientHandler(clientSocket);
		new Thread(handler).start();

	    } catch (IOException e) {
		System.err.println("Accept failed.");
	    }
	}
    }
}
