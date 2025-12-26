import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class RuppinRegistrationServer {

    private static final int PORT = 4445;

    public static void main(String[] args) {
	ClientRepository repo = new ClientRepository();

	try (ServerSocket serverSocket = new ServerSocket(PORT)) {
	    System.out.println("RuppinRegistrationServer is running on port " + PORT + "...");

	    while (true) {
		Socket clientSocket = serverSocket.accept();
		System.out.println("New client connected: " + clientSocket.getRemoteSocketAddress());

		RuppinClientHandler handler = new RuppinClientHandler(clientSocket, repo);
		new Thread(handler).start();
	    }

	} catch (IOException e) {
	    System.err.println("Could not listen on port: " + PORT);
	    e.printStackTrace();
	}
    }
}
