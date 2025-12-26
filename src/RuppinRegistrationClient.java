import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class RuppinRegistrationClient {

    public static void main(String[] args) throws IOException {

	try (Socket socket = new Socket("127.0.0.1", 4445);
		PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
		BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
		BufferedReader stdIn = new BufferedReader(new InputStreamReader(System.in))) {
	    String fromServer;
	    String fromUser;

	    while ((fromServer = in.readLine()) != null) {
		System.out.println("Server: " + fromServer);

		if (fromServer.equals("Registration complete.") || fromServer.equals("Bye.")
			|| fromServer.contains("Thanks. Your information has been updated.")) {
		    break;
		}

		fromUser = stdIn.readLine();
		if (fromUser != null) {
		    System.out.println("Client: " + fromUser);
		    out.println(fromUser);
		}
	    }
	}
    }
}
