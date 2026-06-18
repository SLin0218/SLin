package com.slin.block.hook;

import java.util.HashMap;
import java.util.Map;

import io.github.libxposed.api.XposedModule;

public class HookFactory {

    @FunctionalInterface
    public interface HookCreator {
        AbstractHook create(XposedModule module, ClassLoader loader, String packageName);
    }

    private final static Map<String, HookCreator> hookRegistry = new HashMap<>();
    private final static Map<String, AbstractHook> hookCache = new HashMap<>();

    static {
        register("com.tencent.qqmusic", HookTencentQQMusic::new);
        register("com.tencent.qt.qtl", HookTencentQtQtl::new);
        register("com.coloros.assistantscreen", HookColorosAssistantScreen::new);
        register("com.heytap.quicksearchbox", HookColorosQuickSearchBox::new);
        register("com.autonavi.minimap", HookAutoMap::new);
    }

    private static void register(String packageName, HookCreator factory) {
        hookRegistry.put(packageName, factory);
    }

    public static AbstractHook getInstance(String packageName, XposedModule xposedModule, ClassLoader classLoader) {
        if (hookCache.containsKey(packageName)) {
            return hookCache.get(packageName);
        }

        HookCreator creator = hookRegistry.get(packageName);
        if (creator != null) {
            AbstractHook hook = creator.create(xposedModule, classLoader, packageName);
            hookCache.put(packageName, hook);
            return hook;
        }

        return null;
    }
}
