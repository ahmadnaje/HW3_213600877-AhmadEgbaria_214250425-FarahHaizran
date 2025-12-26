import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class RuppinClientHandler implements Runnable {

    private final Socket clientSocket;
    private final ClientRepository repo;

    public RuppinClientHandler(Socket clientSocket, ClientRepository repo) {
	this.clientSocket = clientSocket;
	this.repo = repo;
    }

    @Override
    public void run() {
	RuppinRegistrationProtocol protocol = new RuppinRegistrationProtocol(repo);

	try (PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
		BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {
	    String inputLine;
	    String outputLine;

	    outputLine = protocol.processInput(null);
	    out.println(outputLine);

	    while ((inputLine = in.readLine()) != null) {
		outputLine = protocol.processInput(inputLine);
		out.println(outputLine);

		if (protocol.shouldCloseConnection()) {
		    break;
		}
	    }

	} catch (IOException e) {
	    System.err.println("Handler error: " + clientSocket.getRemoteSocketAddress());
	} finally {
	    try {
		clientSocket.close();
	    } catch (IOException ignored) {
	    }
	    System.out.println("Client disconnected: " + clientSocket.getRemoteSocketAddress());
	}
    }
}
