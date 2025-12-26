import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {

    private final Socket clientSocket;

    public ClientHandler(Socket clientSocket) {
	this.clientSocket = clientSocket;
    }

    @Override
    public void run() {
	KnockKnockProtocol kkp = new KnockKnockProtocol();
	try (PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);
		BufferedReader in = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()))) {
	    String inputLine;
	    String outputLine;

	    outputLine = kkp.processInput(null);
	    out.println(outputLine);

	    while ((inputLine = in.readLine()) != null) {
		if (inputLine.equalsIgnoreCase("q"))
		    break;

		outputLine = kkp.processInput(inputLine);
		out.println(outputLine);

		if ("Bye.".equals(outputLine))
		    break;
	    }

	} catch (IOException e) {
	    System.err.println("Client handler error: " + clientSocket.getRemoteSocketAddress());
	} finally {
	    try {
		clientSocket.close();
	    } catch (IOException ignored) {
	    }
	    System.out.println("Client disconnected: " + clientSocket.getRemoteSocketAddress());
	}
    }
}
