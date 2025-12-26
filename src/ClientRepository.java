import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ClientRepository {

    private final List<Client> clientState;

    public ClientRepository() {
	this.clientState = Collections.synchronizedList(new ArrayList<>());
    }

    public boolean usernameExists(String username) {
	synchronized (clientState) {
	    return clientState.contains(new Client(username, "x", "x", 0));
	}
    }

    public Client findByUsername(String username) {
	synchronized (clientState) {
	    for (Client c : clientState) {
		if (c.getUsername().equals(username))
		    return c;
	    }
	    return null;
	}
    }

    public boolean authenticate(String username, String password) {
	Client c = findByUsername(username);
	return c != null && c.getPassword().equals(password);
    }

    public void addClient(Client client) throws IOException {
	synchronized (clientState) {
	    clientState.add(client);
	    // כל 3 לקוחות: גיבוי
	    if (clientState.size() % 3 == 0) {
		writeBackupCsv();
	    }
	}
    }

    public int size() {
	synchronized (clientState) {
	    return clientState.size();
	}
    }

    private void writeBackupCsv() throws IOException {
	String date = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm"));
	String fileName = "backup_" + date + ".csv";

	try (FileWriter fw = new FileWriter(fileName)) {
	    fw.write("username,password,academicStatus,yearsAtRuppin\n");
	    for (Client c : clientState) {
		fw.write(c.toCsvLine());
		fw.write("\n");
	    }
	}
    }
}
