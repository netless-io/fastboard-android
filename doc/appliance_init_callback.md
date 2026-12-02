# 教具初始化回调

Fastboard 复用 Whiteboard Android 的 `CommonCallback` 和 `ApplianceInitLoadingChangeEvent`，无需另外定义 Fastboard 事件类型。当前源码通过 `FastRoom.setCommonCallback` 转发事件并保留内部错误处理；旧 Fastboard 1.8.1 未提供这个入口，需升级到包含该转发的版本或回补源码。

在主线程创建 FastRoom 后、`join()` 前注册：

```java
fastRoom.setCommonCallback(new CommonCallback() {
    @Override
    public void onApplianceInitLoadingChange(ApplianceInitLoadingChangeEvent event) {
        // Fastboard 将此回调切到主线程。
        if (!event.loading && "ready".equals(event.phase)) {
            if ("error".equals(event.status)) {
                // 显示初始化失败，提供业务侧重新打开白板入口。
            } else if ("success".equals(event.status)) {
                // 初始化完成，收起业务初始化提示。
            }
        }
    }
});
fastRoom.join();
```

以上类型来自 `com.herewhite.sdk.CommonCallback` 与 `com.herewhite.sdk.domain.ApplianceInitLoadingChangeEvent`。`setCommonCallback(null)` 仅移除业务观察者。

`RoomPhase.connected` 表示网络连接成功，教具渲染可能尚未 ready。`timeout` 是过程状态，不应当作最终 `error`；插件自动恢复耗尽后的主 View 错误为 `loading=false, phase="ready", status="error"`。`maxAttempts=0` 也先执行首次初始化，首次失败后才通知该错误。事件只含 name/loading/phase/status，没有错误码、viewId 或重试次数。

直接使用 Whiteboard SDK 时，将同一个 `CommonCallback` 传入 `WhiteSdk` 即可。通过 Fastboard 使用时，请使用上面的组合入口；直接调用 `fastRoom.getWhiteSdk().setCommonCallbacks(...)` 会替换 Fastboard 内部回调。

“保留内部错误处理”指同一个 `sdkSetupFail` 事件先执行 Fastboard 自己的失败状态更新、等待清理和错误监听通知，再通知业务 CommonCallback；不是将整个 Native 回调替换为业务对象。教具的 `status="error"` 是另一类事件，本次仅透传给 App，未新增默认错误弹窗或自动重入房。

此前的 Android 真机验证覆盖真实 WebView → DSBridge → Native 事件解析 → Fastboard → 主线程业务回调；状态在 Web/Native 边界受控注入。插件真实超时与重试另由 appliance-plugin example E2E 验证。
