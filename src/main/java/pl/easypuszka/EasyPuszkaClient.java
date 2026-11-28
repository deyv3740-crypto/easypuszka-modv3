package pl.easypuszka;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.event.player.UseItemCallback;

public class EasyPuszkaClient implements ClientModInitializer {
    public static final String MOD_ID = "easypuszka";

    // GUI otwieramy w następnym ticku, bo czat zamykający się po komendzie nadpisałby ekran
    private static boolean openRequested = false;

    @Override
    public void onInitializeClient() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("puszka").executes(context -> {
                    openRequested = true;
                    return 1;
                })));

        UseItemCallback.EVENT.register(GhostActions::onUse);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (openRequested) {
                openRequested = false;
                client.setScreen(new PuszkaScreen());
            }
            GhostActions.tick(client);
            GhostDrops.tick(client);
        });
    }
}
