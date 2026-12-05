package cz.maxtechnik.mtcl;

import net.neoforged.neoforge.common.ModConfigSpec;
public class MtclModClientConfig{
	private static final ModConfigSpec.Builder BUILDER=new ModConfigSpec.Builder();
	public static final ModConfigSpec SPEC;
	public static final ModConfigSpec.BooleanValue
			DEBUG, DARKUP_CHAT_FILTER,DARKUP_MODE;
	public static final ModConfigSpec.ConfigValue<String>
			DARKUP_LOGIN;
	static{
		DEBUG=BUILDER.define("debug",false);
		BUILDER.push("Darkup");
		DARKUP_MODE=BUILDER.define("darkup_mode",false);
		DARKUP_CHAT_FILTER=BUILDER.define("darkup_chat_filter",false);
		DARKUP_LOGIN=BUILDER.define("darkup_login","");
		BUILDER.pop();
		SPEC=BUILDER.build();
	}
}
