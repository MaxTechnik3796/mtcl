package cz.maxtechnik.mtcl.init.event.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import cz.maxtechnik.mtcl.MtclMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
@SuppressWarnings("removal")
@EventBusSubscriber(modid="mtcl", bus=EventBusSubscriber.Bus.GAME, value=Dist.CLIENT)
public class ItemHitboxRenderer{
	private static boolean enabled=false;
	public static void toggle(){
		Minecraft mc=Minecraft.getInstance();
		if(mc.player==null) return;
		enabled=!enabled;
		mc.player.displayClientMessage(MtclMod.toggleMessage("item_hitboxes",enabled),true);
	}
	@SubscribeEvent
	public static void onRenderLevelStage(RenderLevelStageEvent event){
		if(!enabled||event.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;
		Minecraft mc=Minecraft.getInstance();
		if(mc.level==null||mc.getEntityRenderDispatcher().shouldRenderHitBoxes()) return;
		PoseStack poseStack=event.getPoseStack();
		Vec3 camPos=event.getCamera().getPosition();
		float partialTick=event.getPartialTick().getGameTimeDeltaPartialTick(false);
		MultiBufferSource.BufferSource bufferSource=mc.renderBuffers().bufferSource();
		VertexConsumer lineConsumer=bufferSource.getBuffer(RenderType.lines());
		boolean renderedAny=false;
		for(Entity entity: mc.level.entitiesForRendering()){
			if(!(entity instanceof ItemEntity)) continue;
			if(!event.getFrustum().isVisible(entity.getBoundingBoxForCulling())) continue;
			Vec3 pos=entity.getPosition(partialTick);
			AABB box=entity.getBoundingBox().move(pos.x-entity.getX(),pos.y-entity.getY(),pos.z-entity.getZ()).move(-camPos.x,-camPos.y,-camPos.z);
			LevelRenderer.renderLineBox(poseStack,lineConsumer,box,1F,1F,1F,1F);
			renderedAny=true;
		}
		if(renderedAny) bufferSource.endBatch(RenderType.lines());
	}
}
