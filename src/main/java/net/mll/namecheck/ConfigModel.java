package net.mll.namecheck;

import io.wispforest.owo.config.annotation.Config;
import io.wispforest.owo.config.annotation.Modmenu;
import io.wispforest.owo.config.annotation.Nest;
import io.wispforest.owo.config.annotation.RangeConstraint;
import net.mll.namecheck.service.APIService;

import static net.mll.namecheck.NameCheck.MOD_ID;

@Modmenu(modId = MOD_ID)
@Config(name = "namecheck-config", wrapperName = "NameCheckConfig")
public class ConfigModel {
	public ActivationType activationType = ActivationType.TAB;
	public String activationMessage = "%p joined the game"; // TODO: change to list?

	public enum ActivationType {
		MESSAGE,
		TAB,
		NEVER
	}

	@Nest
	public Output outputConfigs = new Output();

	public static class Output {
		public String uuidHeaderFormat = "&fUUID for &l%n";
		public String nameHeaderFormat = "&fName for &l%u";
		public String historyHeaderFormat = "&fName History for &l%n";
		public String outputFormat = "&7> &f%o &7(%t)";
		public OutputType outputType = OutputType.CHAT;

		@RangeConstraint(min = 0, max = 60)
		public int fadeout = 10;

		public enum OutputType {
			CHAT,
			HUD,
			NONE
		}
	}

	@Nest
	public API nestedAPIConfigs = new API();

	public static class API {
		public APIService apiService = APIService.AUTO;

		@RangeConstraint(min = 1, max = 60)
		public int timeout = 10;

		public String labyToken = "";
		public String craftyToken = "";
	}
}
