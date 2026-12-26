package exrust;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.vertex.IVertexBuilder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.MainMenuScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public class Client {
    static final KeyBinding INSPECT = new KeyBinding("Осмотреть камень", 86 /* V */, "eXrust");
    static final ResourceLocation WHITE = new ResourceLocation("exrust", "textures/white.png");
    static int inspect;

    @Mod.EventBusSubscriber(modid = "exrust", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
    public static class Setup {
        @SubscribeEvent
        public static void setup(FMLClientSetupEvent e) { ClientRegistry.registerKeyBinding(INSPECT); }
    }

    @Mod.EventBusSubscriber(modid = "exrust", value = Dist.CLIENT)
    public static class Game {
        @SubscribeEvent
        public static void menu(GuiOpenEvent e) {
            if (e.getGui() instanceof MainMenuScreen) e.setGui(new RustMenu());
        }

        @SubscribeEvent
        public static void tick(TickEvent.ClientTickEvent e) {
            if (e.phase != TickEvent.Phase.END) return;
            if (inspect > 0) inspect--;
            while (INSPECT.consumeClick()) inspect = 60;
        }

        @SubscribeEvent
        public static void hand(RenderHandEvent e) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player.getMainHandItem().getItem() != ExRust.ROCK.get()) return;
            e.setCanceled(true);
            if (e.getHand() != Hand.MAIN_HAND) return;

            float pt = e.getPartialTicks();
            float swing = MathHelper.sin(MathHelper.sqrt(e.getSwingProgress()) * (float) Math.PI);
            float run = mc.player.isSprinting() ? 1 : 0;
            float step = MathHelper.lerp(pt, mc.player.walkDistO, mc.player.walkDist) * (float) Math.PI;
            float look = inspect > 0 ? MathHelper.sin((60 - inspect + pt) / 60 * (float) Math.PI) : 0;

            MatrixStack ms = e.getMatrixStack();
            ms.pushPose();
            // бег: покачивание, удар: выпад вперёд и вниз, осмотр: к центру экрана
            ms.translate(0.28 + MathHelper.sin(step) * 0.07 * run - swing * 0.25 - look * 0.22,
                -0.42 - Math.abs(MathHelper.cos(step)) * 0.08 * run - e.getEquipProgress() * 0.6
                    - swing * 0.12 + look * 0.16,
                -0.75 - swing * 0.3);
            ms.mulPose(Vector3f.XP.rotationDegrees(-swing * 70 + run * 14));

            IVertexBuilder vb = e.getBuffers().getBuffer(RenderType.entitySolid(WHITE));
            int light = e.getLight();

            ms.pushPose();
            ms.mulPose(Vector3f.YP.rotationDegrees(look * 300));
            ms.mulPose(Vector3f.ZP.rotationDegrees(look * 35));
            blob(ms, vb, light, 0, 0.05f, 0, 0.14f, 0.13f, 0.14f, 1f, 0.12f, 120, 115, 105);
            ms.popPose();

            // пальцы, ладонь и предплечье: скруглённые "кубики"
            for (int i = 0; i < 3; i++)
                blob(ms, vb, light, -0.12f, 0.08f - i * 0.06f, 0.03f, 0.05f, 0.027f, 0.04f, 0.5f, 0, 190, 140, 110);
            blob(ms, vb, light, 0.11f, -0.04f, 0.04f, 0.065f, 0.1f, 0.075f, 0.45f, 0, 190, 140, 110);
            ms.translate(0.2, -0.2, 0.18);
            ms.mulPose(Vector3f.ZP.rotationDegrees(45));
            ms.mulPose(Vector3f.XP.rotationDegrees(35));
            blob(ms, vb, light, 0, 0, 0, 0.075f, 0.22f, 0.075f, 0.35f, 0, 175, 127, 100);
            ms.popPose();
        }
    }

    // суперэллипсоид: round=1 даёт шар, round<1 даёт мягкий куб; bump делает камень неровным
    static void blob(MatrixStack ms, IVertexBuilder vb, int light, float x, float y, float z,
                     float rx, float ry, float rz, float round, float bump, int r, int g, int b) {
        int rows = 12, cols = 18;
        for (int i = 0; i < rows; i++)
            for (int j = 0; j < cols; j++) {
                int[][] quad = {{i, j}, {i + 1, j}, {i + 1, j + 1}, {i, j + 1}};
                for (int[] q : quad) {
                    double lat = Math.PI * q[0] / rows - Math.PI / 2, lon = 2 * Math.PI * (q[1] % cols) / cols;
                    float nx = pow(Math.cos(lat) * Math.cos(lon), round);
                    float ny = pow(Math.sin(lat), round);
                    float nz = pow(Math.cos(lat) * Math.sin(lon), round);
                    float k = 1 + bump * (float) (Math.sin(lon * 3 + lat * 5) * Math.cos(lat));
                    int shade = (int) (bump * 140 * Math.sin(lon * 5) * Math.sin(lat * 7));
                    vb.vertex(ms.last().pose(), x + nx * rx * k, y + ny * ry * k, z + nz * rz * k)
                      .color(r + shade, g + shade, b + shade, 255).uv(0, 0)
                      .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                      .normal(ms.last().normal(), nx, ny, nz).endVertex();
                }
            }
    }

    static float pow(double v, float p) { return (float) (Math.signum(v) * Math.pow(Math.abs(v), p)); }
}
