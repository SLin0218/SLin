package com.slin.block.hook;

import io.github.libxposed.api.XposedModule;

public class HookAutoMap extends AbstractHook {

    public HookAutoMap(XposedModule xposedModule, ClassLoader classLoader, String packageName) {
        super(xposedModule, classLoader, packageName);
    }

    @Override
    public void hook() throws ClassNotFoundException, NoSuchMethodException {
        hook(m("com.autonavi.minimap.impl.SplashScreenServiceImpl", "tryShowSplashView", int.class, String.class))
                .intercept(chain -> {
                    logI("拦截开屏广告");
                    return null;
                });

    }

}
