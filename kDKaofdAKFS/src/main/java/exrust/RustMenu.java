package exrust;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.MultiplayerScreen;
import net.minecraft.client.gui.screen.OptionsScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.util.text.StringTextComponent;

public class RustMenu extends Screen {
    public RustMenu() { super(new StringTextComponent("eXrust")); }

    @Override
    protected void init() {
        add(0, "ИГРАТЬ НА СЕРВЕРЕ", b -> minecraft.setScreen(new MultiplayerScreen(this)));
        add(1, "НАСТРОЙКИ", b -> minecraft.setScreen(new OptionsScreen(this, minecraft.options)));
        add(2, "ВЫЙТИ", b -> minecraft.stop());
    }

    private void add(int i, String text, Button.IPressable action) {
        addButton(new Button(30, height / 2 - 20 + i * 26, 160, 22, new StringTextComponent(text), action));
    }

    @Override
    public void render(MatrixStack ms, int mx, int my, float pt) {
        fillGradient(ms, 0, 0, width, height, 0xFF4A4038, 0xFF17130F);
        fill(ms, 0, 0, 220, height, 0xAA000000);
        fill(ms, 30, height / 2 - 32, 190, height / 2 - 30, 0xFFCE422B);
        ms.pushPose();
        ms.scale(3, 3, 1);
        font.drawShadow(ms, "eXrust", 10, height / 6f - 26, 0xFFE2D9C8);
        ms.popPose();
        super.render(ms, mx, my, pt);
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
