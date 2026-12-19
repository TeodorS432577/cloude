package pl.pvphud.compat;

import java.nio.file.Path;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents.Last;
import net.minecraft.class_1132;
import net.minecraft.class_1937;
import net.minecraft.class_243;
import net.minecraft.class_2561;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_3675;
import net.minecraft.class_5218;
import net.minecraft.class_2902.class_2903;
import net.minecraft.class_3675.class_306;
import net.minecraft.class_3675.class_307;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import pl.pvphud.Projection;

public final class Compat {
   private Compat() {
   }

   public static class_304 registerKey(String translationKey, int glfwKey, String category) {
      return KeyBindingHelper.registerKeyBinding(new class_304(translationKey, class_307.field_1668, glfwKey, category));
   }

   public static void registerHud(Consumer<pl.pvphud.compat.Gfx> renderer) {
      HudRenderCallback.EVENT.register((HudRenderCallback)(ctx, tickCounter) -> renderer.accept(new pl.pvphud.compat.Gfx(ctx)));
   }

   public static void registerWorldRender() {
      WorldRenderEvents.LAST.register((Last)ctx -> {
         class_243 cam = ctx.camera().method_19326();
         Projection.update(new Matrix4f(ctx.projectionMatrix()), new Matrix4f(ctx.positionMatrix()), cam.field_1352, cam.field_1351, cam.field_1350);
      });
   }

   public static void updateProjectionFromCamera() {
   }

   public static boolean isHeld(class_304 binding) {
      class_306 key = KeyBindingHelper.getBoundKeyOf(binding);
      if (key.equals(class_3675.field_16237)) {
         return false;
      } else {
         long window = class_310.method_1551().method_22683().method_4490();
         return key.method_1442() == class_307.field_1672
            ? GLFW.glfwGetMouseButton(window, key.method_1444()) == 1
            : class_3675.method_15987(window, key.method_1444());
      }
   }

   public static boolean matches(class_304 binding, int keyCode) {
      class_306 key = KeyBindingHelper.getBoundKeyOf(binding);
      return key.method_1442() == class_307.field_1668 && key.method_1444() == keyCode;
   }

   public static void actionBar(class_2561 text) {
      class_310.method_1551().field_1705.method_1758(text, false);
   }

   public static int topY(class_1937 world, int x, int z) {
      return world.method_8624(class_2903.field_13202, x, z);
   }

   public static String singleplayerWorld() {
      class_1132 server = class_310.method_1551().method_1576();
      if (server == null) {
         return null;
      } else {
         Path root = server.method_27050(class_5218.field_24188).normalize();
         return root.getFileName() != null ? root.getFileName().toString() : server.method_27728().method_150();
      }
   }
}
