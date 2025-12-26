public class RuppinRegistrationProtocol {

    private final ClientRepository repo;
    private boolean closeConnection = false;

    private enum State {
	INIT, ASK_REGISTER,

	// new user
	NEW_USERNAME, NEW_PASSWORD, NEW_STATUS, NEW_YEARS,

	// existing user
	EXIST_USERNAME, EXIST_PASSWORD, ASK_UPDATE, ASK_CHANGE_USERNAME, CHANGE_USERNAME, ASK_CHANGE_PASSWORD,
	CHANGE_PASSWORD, ASK_CHANGE_YEARS, CHANGE_YEARS,

	FINISH
    }

    private State state = State.INIT;

    private String tempUsername;
    private String tempPassword;
    private String tempStatus;
    private Integer tempYears;

    private Client currentClient;

    public RuppinRegistrationProtocol(ClientRepository repo) {
	this.repo = repo;
    }

    public boolean shouldCloseConnection() {
	return closeConnection;
    }

    public String processInput(String input) {

	if (state == State.INIT) {
	    state = State.ASK_REGISTER;
	    return "Do you want to register? (yes/no)";
	}

	input = (input == null) ? "" : input.trim();

	// ---------------- ASK REGISTER ----------------
	if (state == State.ASK_REGISTER) {
	    if (InputUtils.isYes(input)) {
		state = State.NEW_USERNAME;
		return "Enter a username:";
	    } else if (InputUtils.isNo(input)) {
		state = State.EXIST_USERNAME;
		return "Username:";
	    } else {
		return "Please answer yes or no.";
	    }
	}

	// ---------------- NEW USER ----------------
	if (state == State.NEW_USERNAME) {
	    if (input.isEmpty()) {
		return "Username cannot be empty. Enter a username:";
	    }
	    if (repo.usernameExists(input)) {
		return "Name not OK. Username exists. Choose a different name:";
	    }
	    tempUsername = input;
	    state = State.NEW_PASSWORD;
	    return "OK. Enter a strong password:";
	}

	if (state == State.NEW_PASSWORD) {
	    if (!PasswordUtils.isStrongPassword(input)) {
		return "Password not strong enough. Enter a strong password:";
	    }
	    tempPassword = input;
	    state = State.NEW_STATUS;
	    return "What is your academic status? (student/teacher/other)";
	}

	if (state == State.NEW_STATUS) {
	    if (!InputUtils.isValidStatus(input)) {
		return "Invalid status. Enter student, teacher, or other:";
	    }
	    tempStatus = input.toLowerCase();
	    state = State.NEW_YEARS;
	    return "How many years have you been at Ruppin?";
	}

	if (state == State.NEW_YEARS) {
	    Integer years = InputUtils.tryParseInt(input);
	    if (years == null || years < 0) {
		return "Invalid number. Enter number of years:";
	    }
	    tempYears = years;

	    try {
		repo.addClient(new Client(tempUsername, tempPassword, tempStatus, tempYears));
	    } catch (Exception ignored) {
	    }

	    state = State.FINISH;
	    closeConnection = true;
	    return "Registration complete.";
	}

	// ---------------- EXISTING USER ----------------
	if (state == State.EXIST_USERNAME) {
	    if (input.isEmpty()) {
		return "Username cannot be empty. Username:";
	    }
	    tempUsername = input;
	    state = State.EXIST_PASSWORD;
	    return "Password:";
	}

	if (state == State.EXIST_PASSWORD) {
	    if (!repo.authenticate(tempUsername, input)) {
		state = State.EXIST_USERNAME;
		return "Invalid credentials. Username:";
	    }

	    currentClient = repo.findByUsername(tempUsername);
	    state = State.ASK_UPDATE;

	    return "Welcome back, " + currentClient.getUsername() + ".";
	}

	if (state == State.ASK_UPDATE) {
	    if (InputUtils.isNo(input)) {
		state = State.FINISH;
		closeConnection = true;
		return "Bye.";
	    } else if (InputUtils.isYes(input)) {
		state = State.ASK_CHANGE_USERNAME;
		return "Do you want to change your username? (yes/no)";
	    } else {
		return "Please answer yes or no.";
	    }
	}

	// ---------------- UPDATE USER ----------------
	if (state == State.ASK_CHANGE_USERNAME) {
	    if (InputUtils.isYes(input)) {
		state = State.CHANGE_USERNAME;
		return "Enter new username:";
	    } else {
		state = State.ASK_CHANGE_PASSWORD;
		return "Do you want to change your password? (yes/no)";
	    }
	}

	if (state == State.CHANGE_USERNAME) {
	    if (!input.equals(currentClient.getUsername()) && repo.usernameExists(input)) {
		return "Name not OK. Username exists. Choose a different name:";
	    }
	    currentClient.setUsername(input);
	    state = State.ASK_CHANGE_PASSWORD;
	    return "Username updated successfully.";
	}

	if (state == State.ASK_CHANGE_PASSWORD) {
	    if (InputUtils.isYes(input)) {
		state = State.CHANGE_PASSWORD;
		return "Enter new password:";
	    } else {
		state = State.ASK_CHANGE_YEARS;
		return "Do you want to update your years of study? (yes/no)";
	    }
	}

	if (state == State.CHANGE_PASSWORD) {
	    if (!PasswordUtils.isStrongPassword(input)) {
		return "Password not strong enough. Enter new password:";
	    }
	    currentClient.setPassword(input);
	    state = State.ASK_CHANGE_YEARS;
	    return "Password updated successfully.";
	}

	if (state == State.ASK_CHANGE_YEARS) {
	    if (InputUtils.isYes(input)) {
		state = State.CHANGE_YEARS;
		return "Enter number of years:";
	    } else {
		state = State.FINISH;
		closeConnection = true;
		return "Thanks. Your information has been updated.";
	    }
	}

	if (state == State.CHANGE_YEARS) {
	    Integer years = InputUtils.tryParseInt(input);
	    if (years == null || years < 0) {
		return "Invalid number. Enter number of years:";
	    }
	    currentClient.setYearsAtRuppin(years);
	    state = State.FINISH;
	    closeConnection = true;
	    return "Years of study updated successfully.";
	}

	closeConnection = true;
	return "Bye.";
    }
}
