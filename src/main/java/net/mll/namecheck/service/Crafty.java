package net.mll.namecheck.service;

public class Crafty {
	private static final String apiPrefix = "https://api.crafty.gg/api/v2";

	public static String get_api(RequestType requestType) {
		return switch (requestType) {
			case UUID, NAME -> apiPrefix + "/<input>/uuid";
			case HISTORY -> apiPrefix + "/<input>/name-history";
		};
	}
}
