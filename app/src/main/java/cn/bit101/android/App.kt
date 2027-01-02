package cn.bit101.android

import android.app.Application
import android.os.Build
import cn.bit101.android.features.notify.NotifyAppStartup
import cn.bit101.android.features.seat.SeatAppStartup
import cn.bit101.android.features.widget.WidgetAppStartup
import com.umeng.commonsdk.UMConfigure
import dagger.hilt.android.HiltAndroidApp
import org.conscrypt.Conscrypt
import java.security.Security

/**
 * @author flwfdd
 * @date 2023/3/16 23:19
 * @description _(:з」∠)_
 */
@HiltAndroidApp
class App : Application() {
    override fun onCreate() {
        super.onCreate()

        // 将打包的 Conscrypt 设为默认安全提供者，使旧系统支持 TLS 1.3。
        // Android 10+ 系统已内置支持 TLS 1.3 的 Conscrypt，且版本比打包的 2.6.1 新；
        // 仅在旧系统（8/9）才需要注册，省掉新机上启动时加载 2.9MB native 库的开销。
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            runCatching { Security.insertProviderAt(Conscrypt.newProvider(), 1) }
        }

        // 友盟初始化
        UMConfigure.preInit(this, "64692214ba6a5259c455c4ed", "BIT101")
        UMConfigure.init(
            this,
            "64692214ba6a5259c455c4ed",
            "BIT101",
            UMConfigure.DEVICE_TYPE_PHONE,
            ""
        )

        // 桌面小组件：把仓库实例交给组件（GlanceAppWidget 由系统实例化，不走注入），
        // 并排入周期刷新任务。内部已做容错，失败不影响 App 主流程。
        WidgetAppStartup.init(this)

        // 座位模块 → 小组件的数据推送。放在 App 启动而非「座」页面：
        // 用户不开座位页时任务仍在后台跑，组件也应能看到进度。
        SeatAppStartup.init(this)

        // 提醒排期：读本地课表/DDL 排未来 7 天的通知，并挂上每日兜底重排。
        // 与其它 Startup 一样：起不来只影响提醒，不影响 App 主流程。
        NotifyAppStartup.init(this)
    }
}
