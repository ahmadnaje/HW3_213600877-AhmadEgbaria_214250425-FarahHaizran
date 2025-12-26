public class InputUtils {

    public static boolean isYes(String s) {
	return s != null && s.trim().equalsIgnoreCase("yes");
    }

    public static boolean isNo(String s) {
	return s != null && s.trim().equalsIgnoreCase("no");
    }

    public static boolean isValidStatus(String s) {
	if (s == null)
	    return false;
	String x = s.trim().toLowerCase();
	return x.equals("student") || x.equals("teacher") || x.equals("other");
    }

    public static Integer tryParseInt(String s) {
	try {
	    return Integer.parseInt(s.trim());
	} catch (Exception e) {
	    return null;
	}
    }
}
