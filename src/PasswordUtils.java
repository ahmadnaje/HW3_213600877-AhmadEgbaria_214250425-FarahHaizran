public class PasswordUtils {

    public static boolean isStrongPassword(String password) {
	if (password == null || password.length() < 9)
	    return false;

	boolean hasUpper = false, hasLower = false, hasDigit = false;

	for (char ch : password.toCharArray()) {
	    if (Character.isUpperCase(ch))
		hasUpper = true;
	    else if (Character.isLowerCase(ch))
		hasLower = true;
	    else if (Character.isDigit(ch))
		hasDigit = true;
	}

	return hasUpper && hasLower && hasDigit;
    }
}
