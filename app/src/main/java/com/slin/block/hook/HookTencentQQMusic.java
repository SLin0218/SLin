package com.slin.block.hook;

import android.content.Context;
import android.util.AttributeSet;
import android.view.View;

import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.libxposed.api.XposedModule;

public class HookTencentQQMusic extends AbstractHook {

    private final Set<Integer> targetIds = new HashSet<>();
    private boolean idsInitialized = false;

    public HookTencentQQMusic(XposedModule xposedModule, ClassLoader classLoader, String packageName) {
        super(xposedModule, classLoader, packageName);
    }

    private synchronized void ensureIdsInitialized(View view) {
        if (idsInitialized) return;
        List<String> idNames = List.of("j9w", "lie", "lix", "mgi", "mgf", "mg8", "mgo");
        for (String name : idNames) {
            int id = view.getResources().getIdentifier(name, "id", packageName);
            if (id != 0) {
                targetIds.add(id);
                logD("Cached ID for " + name + ": " + id);
            }
        }
        idsInitialized = true;
    }

    @Override
    public void hook() throws ClassNotFoundException, NoSuchMethodException {
        // 拦截启动广告
        Arrays.stream(c("com.tencent.qqmusic.business.ad.splash.h").getDeclaredMethods())
                .filter(it -> "a".equals(it.getName()) && it.getParameters().length == 1)
                .forEach(it -> {
                    hook(it).intercept(chain -> {
                        logI("拦截启动广告: " + chain.getArg(0));
                        return true;
                    });
                });

        // 根据元素id 隐藏元素 - 优化性能，使用缓存ID
        hook(m("android.view.View", "setVisibility", int.class)).intercept(chain -> {
            View thisObject = (View) chain.getThisObject();
            ensureIdsInitialized(thisObject);
            
            if (targetIds.contains(thisObject.getId())) {
                int visibility = (int) chain.getArg(0);
                if (visibility != View.GONE) {
                    logI("隐藏元素 (ID matches): " + thisObject.getId());
                    chain.proceed(new Object[]{View.GONE});
                    return null;
                }
            }
            return chain.proceed();
        });

        // 免费模式倒计时
        hook(c("com.tencent.qqmusic.business.ad.freemode.view.FreeModeTimeView")
                .getDeclaredConstructor(Context.class))
                .intercept(chain -> {
                    chain.proceed();
                    ((View) chain.getThisObject()).setVisibility(View.GONE);
                    return null;
                });

        // 免费模式倒计时 重载方法
        hook(c("com.tencent.qqmusic.business.ad.freemode.view.FreeModeTimeView")
                .getDeclaredConstructor(Context.class, AttributeSet.class))
                .intercept(chain -> {
                    chain.proceed();
                    ((View) chain.getThisObject()).setVisibility(View.GONE);
                    return null;
                });
    }

}
