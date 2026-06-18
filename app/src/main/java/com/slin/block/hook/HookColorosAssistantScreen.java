package com.slin.block.hook;

import android.view.View;
import android.view.ViewGroup;

import io.github.libxposed.api.XposedModule;

public class HookColorosAssistantScreen extends AbstractHook {

    public HookColorosAssistantScreen(XposedModule xposedModule, ClassLoader classLoader, String packageName) {
        super(xposedModule, classLoader, packageName);
    }

    @Override
    public void hook() throws ClassNotFoundException, NoSuchMethodException {

        hook(m("com.oplus.card.ui.AssistantScreenContainer", "T"))
                .intercept(chain -> {
                    chain.proceed();
                    View container = (View) chain.getThisObject();

                    // 使用缓存的 Method 对象进行反射调用
                    View headView = (View) m("com.oplus.card.ui.AssistantScreenContainer", "getAssistantHeadView")
                            .invoke(container);
                    if (headView != null) {
                        headView.setVisibility(View.GONE);
                    }
                    return null;
                });

        hook(m("com.oplus.card.ui.AssistantScreenContainer", "b0", boolean.class, boolean.class))
                .intercept(chain -> null);
                
        hook(m("cz.e", "onCreateViewHolder", ViewGroup.class, int.class))
                .intercept(chain -> {
                    Object result = chain.proceed();
                    int viewType = (int) chain.getArg(1);
                    // 5 对应的是 "我的服务" 标题行的 viewType
                    if (viewType == 5) {
                        if (result != null) {
                            View view = (View) result.getClass().getField("itemView").get(result);
                            if (view != null) {
                                view.setVisibility(View.GONE);
                                view.setLayoutParams(new ViewGroup.LayoutParams(0, 0));
                            }
                        }
                    }
                    return result;
                });
    }

}
