package net.mll.namecheck.Service;

public class Laby {
	private static final String apiPrefix = "https://laby.net/api/v3/user";

	public static String get_api(RequestType requestType) {
		return switch (requestType) {
			case UUID -> apiPrefix + "/<input>/uuid";
			case NAME -> apiPrefix + "/<input>/name";
			case HISTORY -> apiPrefix + "/<input>/history";
		};
	}
}
