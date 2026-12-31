package tntalert;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.item.PrimedTnt;

public class TntAlert implements ClientModInitializer {
    private static final double RANGE = 16;     // blocks
    private static final int SOUND_GAP = 30;    // ticks (20 = 1 second)
    private static final SoundEvent ALERT = SoundEvent.createVariableRangeEvent(
            Identifier.fromNamespaceAndPath("tntalert", "alert"));

    private int wait = 0;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null || client.isPaused()) return;
            if (wait > 0) wait--;

            int count = client.level.getEntitiesOfClass(
                    PrimedTnt.class,
                    client.player.getBoundingBox().inflate(RANGE),
                    tnt -> tnt.distanceToSqr(client.player) <= RANGE * RANGE).size();

            if (count == 0) {
                wait = 0;
                return;
            }
            client.player.displayClientMessage(
                    Component.literal("TNT nearby: " + count).withStyle(ChatFormatting.RED), true);
            if (wait == 0) {
                client.getSoundManager().play(SimpleSoundInstance.forUI(ALERT, 1.0F));
                wait = SOUND_GAP;
            }
        });
    }
}
