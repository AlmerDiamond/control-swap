package net.almer.control_swap.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.almer.control_swap.util.InputManager;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerSkin;
import net.minecraft.world.phys.Vec3;

public final class FaceNametagRenderer {

    private static final float SCALE = 0.08F;
    private static final float FACE_SIZE = 8.0F;

    private static final double HEIGHT_OFFSET = 1.0D;
    private static final double MAX_DISTANCE = 64.0D;

    private static final int FULL_BRIGHT = 0x00F000F0;

    private FaceNametagRenderer() {
    }

    public static void collect(LevelRenderContext context) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        PoseStack poseStack = context.poseStack();
        SubmitNodeCollector collector = context.submitNodeCollector();
        if (poseStack == null || collector == null) {
            return;
        }
        if(!InputManager.isControlled(minecraft.player.getUUID())){
            return;
        }
        CameraRenderState cameraState = context.levelState().cameraRenderState;
        Vec3 cameraPos = cameraState.pos;
        float partialTick = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        for (Player player : minecraft.level.players()) {
            if (!(player instanceof AbstractClientPlayer clientPlayer)) {
                continue;
            }
            if (player == minecraft.player) {
                continue;
            }
            if (player.isInvisibleTo(minecraft.player)) {
                continue;
            }
            Vec3 playerPos = player.getPosition(partialTick);
            double dx = playerPos.x - cameraPos.x;
            double dy = playerPos.y - cameraPos.y;
            double dz = playerPos.z - cameraPos.z;
            if (dx * dx + dy * dy + dz * dz > MAX_DISTANCE * MAX_DISTANCE) {
                continue;
            }
            if(InputManager.targetToControl.get(player.getUUID()) == null){
                continue;
            }
            if(minecraft.level.getPlayerByUUID(InputManager.targetToControl.get(player.getUUID())) == null){
                continue;
            }
            PlayerSkin skin = ((AbstractClientPlayer)minecraft.level.getPlayerByUUID(InputManager.targetToControl.get(player.getUUID()))).getSkin();
            if (skin == null) {
                continue;
            }
            Identifier skinTexture = skin.body().texturePath();
            poseStack.pushPose();
            poseStack.translate(dx, dy + player.getBbHeight() + HEIGHT_OFFSET, dz);
            poseStack.mulPose(cameraState.orientation);
            poseStack.scale(-SCALE, SCALE, SCALE);
            RenderType renderType = RenderTypes.text(skinTexture);
            collector.submitCustomGeometry(poseStack, renderType, FaceNametagRenderer::drawFace);
            poseStack.popPose();
        }
    }
    private static void drawQuad(PoseStack.Pose pose, VertexConsumer buffer, float u0, float v0, float u1, float v1, float z, boolean isSecondLayer) {
        float halfSize = isSecondLayer ? FACE_SIZE / 1.85F : FACE_SIZE / 2.0F;
        buffer.addVertex(pose, -halfSize, -halfSize, z).setColor(255, 255, 255, 255).setUv(u0, v1).setLight(FULL_BRIGHT);
        buffer.addVertex(pose, -halfSize, halfSize, z).setColor(255, 255, 255, 255).setUv(u0, v0).setLight(FULL_BRIGHT);
        buffer.addVertex(pose, halfSize, halfSize, z).setColor(255, 255, 255, 255).setUv(u1, v0).setLight(FULL_BRIGHT);
        buffer.addVertex(pose, halfSize, -halfSize, z).setColor(255, 255, 255, 255).setUv(u1, v1).setLight(FULL_BRIGHT);
    }
    private static void drawFace(PoseStack.Pose pose, VertexConsumer buffer) {
        drawQuad(pose, buffer, 8f / 64f, 8f / 64f, 16f / 64f, 16f / 64f, 0.0f, false);
        drawQuad(pose, buffer, 40f / 64f, 8f / 64f, 48f / 64f, 16f / 64f, 0.01f, true);
    }
}
