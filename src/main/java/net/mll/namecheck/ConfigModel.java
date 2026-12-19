package net.mll.namecheck;

import io.wispforest.owo.config.annotation.*;
import net.mll.namecheck.display.LookupType;
import net.mll.namecheck.service.APIService;

import java.util.ArrayList;
import java.util.List;

import static net.mll.namecheck.NameCheck.MOD_ID;

@Modmenu(modId = MOD_ID)
@Config(name = "namecheck-config", wrapperName = "NameCheckConfig")
public class ConfigModel {
	public ActivationType activationType = ActivationType.TAB;
	public enum ActivationType {
		MESSAGE,
		TAB,
		NEVER
	}

	@Hook
	public List<String> activationMessages = new ArrayList<>(List.of("%r%p joined the game%*"));
	public boolean manualActivations = true;

	public ActivationAction actionOnActivation = ActivationAction.NONE;
	public enum ActivationAction {
		UUID,
		HISTORY,
		NONE
	}

	@Nest
	public Output outputConfigs = new Output();

	public static class Output {
		public String uuidHeaderFormat = "&fUUID for &l%n";
		public String nameHeaderFormat = "&fName for &l%u";
		public String historyHeaderFormat = "&fName History for &l%n";

		@Hook
		public String timeFormat  = "yyyy-MM-dd HH:mm"; // remember to document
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
