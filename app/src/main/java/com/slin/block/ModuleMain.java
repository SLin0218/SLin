package com.slin.block;

import androidx.annotation.NonNull;

import io.github.libxposed.api.XposedModule;

import android.util.Log;

import com.slin.block.hook.HookFactory;
import com.slin.block.hook.AbstractHook;

public class ModuleMain extends XposedModule {

    @Override
    public void onPackageReady(@NonNull PackageReadyParam param) {
        try {
            String packageName = param.getPackageName();
            AbstractHook abstractHook = HookFactory.getInstance(packageName, this, param.getClassLoader());
            if (abstractHook != null) {
                abstractHook.hook();
            }
        } catch (Throwable t) {
            log(Log.ERROR, "ModuleMain", "Error in onPackageReady for " + param.getPackageName(), t);
        }
    }

}