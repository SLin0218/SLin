package com.slin.block.hook;

import android.view.View;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import io.github.libxposed.api.XposedModule;

public class HookColorosQuickSearchBox extends AbstractHook {

    private final Set<Integer> targetIds = new HashSet<>();
    private boolean idsInitialized = false;

    public HookColorosQuickSearchBox(XposedModule xposedModule, ClassLoader classLoader, String packageName) {
        super(xposedModule, classLoader, packageName);
    }

    private synchronized void ensureIdsInitialized(View view) {
        if (idsInitialized) return;
        List<String> idNames = List.of("rl_empty_content");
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
        // 修改 tab 默认值为 local
        hook(m("com.heytap.quicksearchbox.ui.fragment.SearchResultFragment", "T", String.class, String.class))
                .intercept(chain -> {
                    Object result = chain.proceed();
                    if (result == null || "general".equals(result)) {
                        logI("替换tab: " + result + " -> local");
                        return "local";
                    }
                    return result;
                });

        // 根据元素id 隐藏元素 - 使用优化后的缓存ID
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
    }

}
