package ru.ultraoutline;

import net.fabricmc.api.ClientModInitializer;

public class UltraOutline implements ClientModInitializer {

    public static final String MOD_ID = "ultraoutline";

    @Override
    public void onInitializeClient() {
        System.out.println("[UltraOutline] Successfully initialized!");
    }
}
