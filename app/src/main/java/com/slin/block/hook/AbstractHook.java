package com.slin.block.hook;

import android.util.Log;

import java.lang.reflect.Executable;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;

public abstract class AbstractHook {
    protected final XposedModule xposedModule;
    protected final ClassLoader classLoader;
    protected final String packageName;

    private final Map<String, Class<?>> classCache = new HashMap<>();
    private final Map<String, Executable> executableCache = new HashMap<>();

    public AbstractHook(XposedModule xposedModule, ClassLoader classLoader, String packageName) {
        this.xposedModule = xposedModule;
        this.classLoader = classLoader;
        this.packageName = packageName;
    }

    protected XposedInterface.HookBuilder hook(Executable origin) {
        return this.xposedModule.hook(origin);
    }

    public Class<?> c(String className) throws ClassNotFoundException {
        Class<?> clazz = classCache.get(className);
        if (clazz == null) {
            clazz = Class.forName(className, true, classLoader);
            classCache.put(className, clazz);
        }
        return clazz;
    }

    public Method m(String className, String methodName, Class<?>... parameterTypes) throws ClassNotFoundException, NoSuchMethodException {
        String key = className + "#" + methodName + parametersToString(parameterTypes);
        Executable executable = executableCache.get(key);
        if (executable == null) {
            executable = c(className).getDeclaredMethod(methodName, parameterTypes);
            executableCache.put(key, executable);
        }
        return (Method) executable;
    }

    private String parametersToString(Class<?>[] parameterTypes) {
        if (parameterTypes == null || parameterTypes.length == 0) return "()";
        StringBuilder sb = new StringBuilder("(");
        for (Class<?> type : parameterTypes) {
            sb.append(type.getName()).append(",");
        }
        sb.append(")");
        return sb.toString();
    }

    public abstract void hook() throws ClassNotFoundException, NoSuchMethodException;

    private void log(int priority, String message) {
        xposedModule.log(priority, this.packageName, message);
    }

    private void log(String message, Throwable throwable) {
        xposedModule.log(Log.ERROR, this.packageName, message, throwable);
    }

    protected final void logI(String message) {
        log(Log.INFO, message);
    }

    protected final void logD(String message) {
        log(Log.DEBUG, message);
    }

    protected final void logE(String message) {
        log(Log.ERROR, message);
    }

    protected final void logE(String message, Throwable t) {
        log(message, t);
    }
}
