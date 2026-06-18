package com.slin.block.hook;

import android.app.Activity;

import io.github.libxposed.api.XposedModule;

/**
 * 掌上英雄联盟
 */
public class HookTencentQtQtl extends AbstractHook {

    public HookTencentQtQtl(XposedModule xposedModule, ClassLoader classLoader, String packageName) {
        super(xposedModule, classLoader, packageName);
    }

    @Override
    public void hook() throws ClassNotFoundException, NoSuchMethodException {
        hook(m("com.tencent.mlol.adverts.impl.a", "showSplashDialog", Activity.class))
                .intercept(chain -> {
                    logI("禁用广告服务入口 (强制返回 null，阻止 Dialog 弹出)");
                    return null;
                });
        logI("禁用广告管理器逻辑 (告诉系统没有广告素材)");
        hook(m("com.tencent.mlol.adverts.impl.c", "m")).intercept(chain -> false);
        hook(m("com.tencent.mlol.adverts.impl.c", "n")).intercept(chain -> false);
        hook(m("com.tencent.mlol.adverts.impl.c", "p")).intercept(chain -> false);
    }

}
