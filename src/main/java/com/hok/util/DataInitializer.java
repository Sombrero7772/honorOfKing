package com.hok.util;

import com.hok.service.GameDataManager;

public final class DataInitializer {
    private DataInitializer() {
    }

    public static GameDataManager createDefaultData() {
        GameDataManager dataManager = new GameDataManager();
        return dataManager;
    }
}
