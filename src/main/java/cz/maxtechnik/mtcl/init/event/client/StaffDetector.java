package cz.maxtechnik.mtcl.init.event.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.scores.PlayerTeam;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.*;
@EventBusSubscriber(Dist.CLIENT)
public class StaffDetector{
	private static final List<String> STAFF_ROLES=List.of(
			"majitel",
			"admin",
			"leader",
			"manažer",
			"organizátor",
			"technik",
			"helper",
			"builder",
			"eventer",
			"komunita"
	);
	private static final Set<UUID> ONLINE_STAFF=new HashSet<>();
	@SubscribeEvent
	public static void onClientLogout(ClientPlayerNetworkEvent.LoggingOut event){
		ONLINE_STAFF.clear();
	}
	@SubscribeEvent
	public static void onClientTick(ClientTickEvent.Post event){
		Minecraft mc=Minecraft.getInstance();
		ClientPacketListener connection=mc.getConnection();
		if(mc.player==null||connection==null) return;
		UUID selfId=mc.player.getUUID();
		Set<UUID> currentlyPresent=new HashSet<>();
		for(PlayerInfo info: connection.getOnlinePlayers()){
			UUID uuid=info.getProfile().getId();
			if(uuid.equals(selfId)) continue;
			Component tabComponent=getTabComponent(info);
			String cleanTabName=tabComponent.getString().replaceAll("(?i)§[0-9a-fk-orx]","").trim();
			if(findStaffRole(info,cleanTabName)!=null){
				currentlyPresent.add(uuid);
				if(ONLINE_STAFF.add(uuid)){
					mc.player.displayClientMessage(Component.literal("§7[§2Server§7] §eAdmin online: §r").append(tabComponent),false);
					mc.player.playSound(SoundEvents.NOTE_BLOCK_PLING.value(),0.8F,1.5F);
				}
			}
		}
		ONLINE_STAFF.retainAll(currentlyPresent);
	}
	private static Component getTabComponent(PlayerInfo info){
		return info.getTabListDisplayName()!=null
				?info.getTabListDisplayName()
				:PlayerTeam.formatNameForTeam(info.getTeam(),Component.literal(info.getProfile().getName()));
	}
	private static String findStaffRole(PlayerInfo info,String cleanTabName){
		String lower=cleanTabName.toLowerCase(Locale.ROOT);
		String playerName=info.getProfile().getName().toLowerCase(Locale.ROOT);
		String rankPart=lower.replace(playerName,"");
		for(String role: STAFF_ROLES) if(rankPart.contains(role)) return role;
		return null;
	}
}