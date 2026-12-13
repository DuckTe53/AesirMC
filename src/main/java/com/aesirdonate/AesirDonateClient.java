package com.aesirdonate;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.util.Identifier;

public class AesirDonateClient implements ClientModInitializer {

    private static final Identifier HUD_ID = Identifier.of("aesirdonate", "donation");

    @Override
    public void onInitializeClient() {
        // Sohbet mesajlarını dinle
        ClientReceiveMessageEvents.GAME.register((message, overlay) -> {
            Donation donation = DonationParser.parse(message.getString());
            if (donation != null) {
                DonationAnimation.play(donation);
            }
        });

        // Ekrana çiz (sohbetin altına)
        HudElementRegistry.attachElementBefore(
                VanillaHudElements.CHAT,
                HUD_ID,
                DonationRenderer::render
        );
    }
}
