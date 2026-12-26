package exrust;

import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod("exrust")
public class ExRust {
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "exrust");
    static final RegistryObject<Item> ROCK = ITEMS.register("rock",
        () -> new Item(new Item.Properties().stacksTo(1).tab(ItemGroup.TAB_TOOLS)));

    public ExRust() {
        ITEMS.register(FMLJavaModLoadingContext.get().getModEventBus());
    }
}
