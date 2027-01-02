# CHANGES

> 版本号怎么加？见 [`docs/versioning.md`](docs/versioning.md)。
> 一句话：`主.次.补丁`，**新增模块/功能区就提「次」**，其余出包只加补丁；
> `versionCode` 是独立自增计数器（在线更新只比它，别去推导）。
>
> **本文是只增不删的历史**（最新在最上，共 100+ 段）。近期版本速览：

| 版本 | 日期 | 一句话 |
|---|---|---|
| `v1.12.7` | 01-03 | 全应用审计后的第一批优化：release 开 R8 压缩/混淆/资源裁剪（mapping.txt 保留）、删死依赖 jsoup/ical4j、友盟版本锁死、App 启动 Conscrypt 仅 Android 8/9 注册、暗色冷启动 Android 12+ 白闪修复（v31/v33 主题补 windowBackground）、底栏切页改单实例+状态保留（不再叠回退栈）、MainApp 控制器/版本号 remember、删 37 个死测试与死资源、ImageDownloader/CAS WebView/AboutPage 协程与资源泄漏修复、座位徽标色收拢唯一来源 |
| `v1.12.6` | 12-28 | 修馆藏找书弹窗点搜索后软键盘偶发不收起（Dialog 独立 windowToken 显式收起 + force clearFocus + 结果区 imePadding，点筛选/单本/返回同样收起）；课表颜色副标题改为从配色族枚举派生（补上跟随外观、北理蓝 12 色） |
| `v1.12.5` | 12-27 | 新增图书馆「馆藏找书」（题名/作者/ISBN/索书号检索 + 各册位置与在架状态，严格区分在架与服务台待取）；卡/馆未登录加「短信验证快速恢复」（用户主动点才触发验证，复用全局输码弹窗） |
| `v1.12.4` | 12-27 | 修座位页「加载校区信息失败：unexpected domain: .bit.edu.cn」——OkHttp 5 拒收带前导点 domain，SeatCookieJar 归一化 + 单条容错；`SsoAwareCookieJar` 补前导点剥除 |
| `v1.12.3` | 12-27 | 卡/馆自愈自检修复：data 302 重试死循环谎报未登录、外域 3xx 误判掉线、弱网续期瞬断污染教务 24h 冷却、`fillMissing` 线程异常兜底 |
| `v1.12.2` | 12-27 | 一卡通 / 图书馆登录稳定性（借鉴鸿蒙）：CAS 桥接建会话 + 失效时静默续期复用 `refreshLogin(false)`（自动路径不发短信）+ WebView cookie 只补缺不覆盖新 cookie + 302 与网络错误严格分流、卡/馆串行共享锁与需交互 5 分钟短路 |
| `v1.12.1` | 12-27 | v1.12.0 后 13 个提交收口（原生成绩页+红头文件口径+CSV、ICS 导出、五档配色等）+ 出包前隐私收口：成绩诊断/ICS 改内部 cacheDir 并清旧外置残留、成绩表缓存与状态文件排除云备份、日志脱敏补短密码/中文密码/username、借阅失败原因脱敏上屏 |
| `v1.12.0（收尾）` | 10-30 | 账号设置补「校园账号 / BIT101 社区」双连接状态、登录页文案统一（BIT101 社区 + OvO/Orz）、release 改 arm64 单架构，包体积 31.6→22.8MiB（对齐官方 1.4.6） |
| `v1.12.0-alpha.24` | 10-26 | 补上 BIT101 降级提示：`bit101Available` + 主界面顶部横幅（服务不可用时提示「社区/成绩受影响，座位/学校正常」；正常时不渲染，零布局影响） |
| `v1.12.0-alpha.23` | 10-26 | 登录与 BIT101 服务解耦：上游 `bit101.flwfdd.xyz` 被 WAF 封 IP / 宕机时，座位/课表等直连学校的功能仍可用，不再误判未登录、不再清座位 JWT 与监控任务；BIT101 账号改为可选能力 |
| `v1.12.0-alpha.22` | 10-22 | 备份隐私收口：乐学日程订阅链接（会话派生的私有链接）从会参与云备份的 `settings` 里迁进加密存储；另经**反编译 release 包**核验 logcat 门控（8 个模块 `BuildConfig` 全 `DEBUG=false`） |
| `v1.12.0-alpha.21` | 10-22 | 桌面组件的座位倒计时改成渲染时现算：暂离「剩余 N 分钟」不再卡住 10 分钟（暂离到点会释放座位并记违约，签到窗口只有 60 分钟） |
| `v1.12.0-alpha.20` | 10-22 | 备份规则落地：学号/密码/会话 cookie/成绩快照/logcat 导出不再随云备份上云；`fake_cookie` 从明文存储迁进加密存储，换机后用户设置（外观/提醒/页序）仍能留住 |
| `v1.12.0-alpha.19` | 10-22 | release 包的 logcat 不再外泄用户内容：评论正文、被复制的文本、整条评论对象、借阅记录、举报正文、URL 全部只在 debug 打 |
| `v1.12.0-alpha.18` | 10-22 | 座位状态口径补齐：状态 4「预约开始提醒」不再漏掉签到倒计时与提醒；加密偏好项从「一次快照」改成真流（登录后学号不再停在旧值）；提醒去重改同步落盘 |
| `v1.12.0-alpha.17` | 10-21 | 「座」页的预约卡片按状态渲染：使用中显示已用时长、暂离显示按规则算出的剩余时间；签到提示与取消按钮按状态收窄 |
| `v1.11.9` | 10-14 | 未验项收口：v1.11.2 的降级渲染上了真机；`CourseWeekdayLogic`（提醒+自习共用的调休判断）补上第一条测试，组件那份重复实现收敛成一份 |
| `v1.11.8` | 10-13 | 认楼对照扩到中关村 20 栋；修正一条写错的豁免理由 |
| `v1.11.7` | 10-13 | 接口那 30 栋真名固化进守卫（搜索没找到 ≠ 不存在）；两处取数健壮性 |
| `v1.11.6` | 10-13 | 「我」页自习卡：切后台回来不再说几分钟前的话（只缓存原始事实，派生现算） |
| `v1.11.5` | 10-13 | 把「坐标表和现实脱节」变成一条会红的测试（OSM 双向覆盖守卫） |
| `v1.11.4` | 10-13 | 自习推荐：认楼别名补全 + 两处「文案与算法不同源」 |
| `v1.11.3` | 10-12 | 空闲态两处口径修正：说清「能待到什么时候」，别按楼名拼音排 |
| `v1.11.2` | 10-12 | 修掉「空闲态取不到空教室时整张卡静默消失」 |
| `v1.11.1` | 10-12 | 自习建议从「一栋楼」精选到「一间教室」，接上真实校园距离 |
| `v1.11.0` | 10-12 | 「现在去哪儿自习」从「一个答案」改成「一排候选」 |
| `v1.10.0` | 10-12 | 组件补第 5 个页签槽位 + 自习页四处「界面说假话」 |
| `v1.9.54` | 10-12 | 「现在去哪儿自习」上线 |

> 更早的段落在下方依次排列（`v1.9.53` → `2026-08-29`）。

## 2027-01-03 v1.12.7：全应用审计第一批优化（包体/启动/健壮性/死代码）

> 全应用只读审计（子代理）结论落地第一批：全部低风险项 + 部分运行时健壮性。
> 明确不做：Rust/NDK 下沉、C++ 重写、自研加密/风控（应用无计算密集核心，耗时在 IO/渲染，收益 <1% 且破坏现有 JVM 单测体系）；换正式签名/新增精确闹钟权限（需用户拍板）。

- **包体/构建**：
  - `app/build.gradle` release 开启 `minifyEnabled true` + `shrinkResources true`（此前 dex 未压缩 62MB / 包 ~24MB）；`app/proguard-rules.pro` 由空模板改为项目保留规则（`cn.bit101.api.**` Retrofit+Gson 模型、@Keep、Room 实体、枚举/Parcelable、友盟 `com.umeng/com.efs/org.repackage`、Conscrypt、Tink 警告抑制）。映射文件 `app/build/outputs/mapping/release/mapping.txt` 归档到 `bit101-audit/evidence-v1.12.1-20261227/`。
  - `api/build.gradle` 删除零引用的 `org.jsoup:jsoup` 与 `org.mnode.ical4j:ical4j`（含传递依赖）。
  - 友盟依赖由 `+` 锁为实际解析版本：common `10.0.2` / asms `1.8.7.2` / apm `2.1.0`。
  - 移除误放 `implementation` 的 `androidx.test:core-ktx` / `ext:junit-ktx`（主代码零引用，仅白占 APK）。
  - `features/seat` 的 okhttp 声明由 4.12.0 对齐为实际解析的 5.3.2。
  - 删未引用资源：`widget/strings.xml` 9 条、`ic_launcher_round` 6 个文件。
- **启动**：`App.onCreate` 的 Conscrypt Provider 仅在 `Build.VERSION.SDK_INT < 29` 注册（Android 10+ 系统已内置更新的 TLS1.3 实现，省掉新机启动加载 2.9MB native 库）。
- **UI/流程**：
  - 修 Android 12+ 深色冷启动白闪：`values-v31/themes.xml`、`values-v33/themes.xml` 重新声明 `Theme.BIT101` 时丢了 `windowBackground`，补齐 `@color/grid_window_background`。
  - 底栏切页改标准单实例 + `saveState/restoreState` + `launchSingleTop`（原先每点一次 tab 压一层，返回键逐个 tab 倒退）；删 IndexScreen 里未接 Pager 的死 `rememberPagerState` 及其 LaunchedEffect。
  - `MainApp`：`MainController` 与 `getAppVersion` 加 `remember`（原先每次重组 new 控制器并做一次 PackageManager IPC）。
  - 座位任务/预约徽标色收拢进 `SeatColors`（原 TaskCards/ReservationCards 各写一份硬编码）。
- **健壮性/资源**：
  - `ImageDownloader`：每次下载新建 ContentValues（原共享实例并发互相覆盖）、`Response.use` + HTTP 码校验、失败清理 MediaStore 半成品条目、去多余 `async{}.await()`、无扩展名 URL 不再把整条 URL 当后缀；复用带 SupervisorJob 的作用域，回调切回主线程。
  - `CasLoginScreen`：AndroidView `onRelease` 销毁 WebView（防空转/泄漏）；两处裸 `CoroutineScope(SupervisorJob()).launch` 改 `viewModelScope.launch(Dispatchers.IO)` + `runCatching`（异常不再崩登录页）。
  - `AboutPage`/`DDLSchedule`：`MainScope()` 改为 `rememberCoroutineScope()`；AboutPage 读开源声明改 `withContext(IO)` 并在 `LaunchedEffect` 内（可取消）。
- **死测试**：删除 36 个零断言 `ExampleUnitTest/ExampleInstrumentedTest` 与整段注释掉的 `DatabaseTest.kt`。

## 2026-12-28 v1.12.6：馆藏找书键盘收起 + 课表颜色副标题补齐

- 馆藏找书弹窗（独立 Dialog window）：原先仅 `clearFocus()` + `keyboardController.hide()` 收不住键盘。现统一走 `hideDialogIme`（`clearFocus(force = true)` + `keyboardController.hide()` + `InputMethodManager.hideSoftInputFromWindow(dialogView.windowToken, 0)`），其中 `LocalView` 必须在 `Dialog` 内容 lambda 内取（在外部取到的是 Activity 的 view，真机踩过一次：对 Activity token 发 hide 后 `mInputShown` 仍为 true）。搜索、重试、切换字段、展开单本、弹窗内返回全部接入；内容区加 `imePadding()`，键盘弹出期间结果也不被遮挡。
- 设置 → 课表 → 课表颜色副标题：由 `CourseColorFamily.allFamilies.filter { it.available }` 动态拼接展示名，补齐原先漏写的「跟随外观」「北理蓝 12 色」，后续新增族也不会漏。

## 2026-12-27 v1.12.5：馆藏找书 + 卡/馆短信验证快速恢复（两个新功能）

### 1. 图书馆「馆藏找书」（`v1.12.5` 新功能区内的首个原生功能，落点在既有「校园服务 → 图书馆借阅」卡片内）
- **接口契约（2026-12-27 实测摸清并固化）**：北理工 LSP 检索后端 `libsearch.bit.edu.cn/find/...` 是公开 REST JSON（无需登录 cookie、绝不触发 CAS/短信、纯只读检索）。⚠️ **请求必须带 `Referer: https://libsearch.bit.edu.cn/`**：实测不带 Referer 时服务端直接返回 `success=false, errCode=9999（系统访问中断）`（App 已统一补 `Origin`/`Referer` 头，并在接口拒绝时透传服务端 `message`）：
  1. `GET /find/unify/getUnifyReruestBody?searchType=<字段码>&keyword=<kw>&matchType=01` → 参数模板（`searchField` 如 `title`，免去前端硬编码字段映射）；
  2. `POST /find/unify/search`（body = 模板 + `groupCode="800305"` + 分页）→ `numFound` 与 `searchResult`（含 `recordId / title / author / publisher / isbn / callNo / physicalCount`）；
  3. `POST /find/physical/groupitems`（body `{recordId, groupCode}`）→ 每册 `processType / locationName / curLocationName / locationId / curLocationId`。
- **数据层**：`LibCatalogLogic`（纯解析 + 模型）+ `DefaultLibCatalogRepo`（用不带 cookie 的 `AppHttpClients.plain`，单册明细会话内缓存）。
- **诚实语义**：`success=false` 或结构不认识 → 报错可重试，绝不显示成「0 本」；`processType=="在架"` 但 `curLocationId != locationId`（书被委托放在总服务台待取）**不算在原书架**，文案明确提示「当前在：××总服务台」。
- **UI**：图书馆卡片「馆藏找书 · 查在架位置」→ 全屏搜索弹窗（`LibCatalogSearchDialog`），支持题名/作者/ISBN/索书号四字段，单本书点开展开才懒加载册次明细（不一次并发打 15 个明细请求）。

### 2. 卡/馆「短信验证快速恢复」（原方案 B 的安全版）
- 一卡通未登录区与图书馆 `LoggedOut` 区新增次级按钮「短信验证快速恢复（卡/馆通用）」。
- **严守「不点不发短信」**：只有用户明确点击才调 `loginRepo.refreshLogin(allowInteractive = true)`（自动后台路径仍是 `allowInteractive=false` 绝不发短信）。若学校校验密码后仍要求二验，由现成的 `SmsCodeRequestHub` + `MainApp` 顶层全局 `SmsCodeDialogHost` 弹出输码框（显示脱敏手机号），用户只输验证码、不重输学号密码；成功则自动刷新卡/馆数据。
- 结果文案纯函数 `userSmsRecoveryHint` / `shouldRefreshAfterUserSms`（区分成功/取消/冷却/网络瞬断/密码失败/忙碌），不等旧刷新结束不并发重刷。

## 2026-12-27 v1.12.4：修复座位页 `unexpected domain: .bit.edu.cn`（真机复现）

现象：座位页「新建预约」报 `加载校区信息失败 / unexpected domain: .bit.edu.cn`，无法选座。

根因：共享 `CookieManager` 中学校 cookie 的 `HttpCookie.domain` 带前导点（如 `.bit.edu.cn`），Java `CookieStore` 按父域规则把它匹配给 `seatlib.bit.edu.cn` 后，`SeatCookieJar.toOkHttpCookie` 原样传给 OkHttp 5 的 `Cookie.Builder.domain()` —— OkHttp 5（实测 5.3.2）不再自动剥前导点，直接抛 `IllegalArgumentException("unexpected domain: ...")`，而 `loadForRequest` 既没剥前导点也没做单条容错，导致整次加载崩溃。

修复：
- `SeatCookieJar.toOkHttpCookie` 对 `domain` 统一 `trimStart('.')`（空则回退当前 host）；`loadForRequest` 改 `mapNotNull` + 单条 `runCatching`，单条脏 cookie 不再拖垮整页。
- `AppHttpClients.SsoAwareCookieJar` 补 CAS cookie 时也统一 `trimStart('.')`（原先 `.domain(school.domain)` 遇前导点抛异常被 `runCatching` 吞掉，静默漏带 CAS 总钥匙）。

测试：`SeatCookieJarTest`（3 项，前导点与单条容错在修复前精确红出同样的 `unexpected domain`）+ `AppHttpClientsTest` 前导点补 cookie 用例（修复前红）。

## 2026-12-27 v1.12.3：卡/馆登录自愈自检修复（4 处边界 bug）

自检 v1.12.2 发现并修复 4 处边界问题（纯补丁，`1033 / 1.12.3`）：

1. **借阅 `data` 接口 302 死循环后谎报「未登录」且从不续期**：旧递归只看 `user-info`——当 `user-info` 仍 `LOGGED_IN` 而 `data` 子会话失效（302）时，递归既不 bootstrap 也不续期，白打 3 次同样请求后返回 `LoggedOut`。
   - 抽出纯状态机 `LibBorrowFetchEngine`（无递归）：硬预算上限（bootstrap ≤ 2、密码续期 ≤ 1、data 恢复重取 ≤ 2）。第 1 次 data 302 主动 bootstrap、第 2 次主动静默续期；仍失败时 `user-info` 已登录则如实报 `Failed` 而非 `LoggedOut`。
2. **任意 3xx 不看 `Location` 一律当掉线**：302 若跳向外域或维护页等非登录地址，旧逻辑会误判掉线甚至触发密码重登。新增 `isPortalSessionRedirect`：仅 CAS 域、学校域内登录路径或无 Location / 相对登录路径判会话失效；外域、`javascript:`、`/maintenance` 等不触发密码续期。
3. **卡/馆弱网瞬断写全局 24h 身份冷却，误伤教务登录**：`LoginRepo.refreshLogin` 新增 `backoffOnTransient`（默认 `true` 保持 401 拦截器与 `checkLogin` 原行为）；卡/馆静默续期传 `false`——网络瞬断不写 24h 冷却，密码错等确定性 `FAILED` 仍照常冷却防撞库。
4. **`WebViewCookieSync.fillMissing` 裸调 `WebCookieManager.getInstance()`**：在 `Dispatchers.IO` 线程未包 `runCatching`，现整体兜底返回 0，不影响 OkHttp 取数主流程。

测试：新增 `LibBorrowFetchEngineTest`（7 项）、`isPortalSessionRedirect` 用例、`backoffOnTransient` 用例，桩下先红（8 条断言失败）后绿。

## 2026-12-27 v1.12.2：一卡通 / 图书馆登录自愈（借鉴鸿蒙会话机制）

对照鸿蒙 `CampusCardService` / `LibBorrowService` / `SsoCookieBroker` / `AutoReloginLogic` 复盘「明明登录过，卡/馆却常掉成未登录」，定位到安卓侧 5 个实证根因并收敛修复（纯既有功能补丁，提补丁位 `1032 / 1.12.2`）：

### 根因与修复
1. **图书馆掉线直接放弃自救**：旧 `DefaultLibBorrowRepo` 在 `user-info` `uid` 为空时直接 `LoggedOut`。现先走 `bootstrapFromSso`（带 CAS 域 cookie 走一次 `LOGIN_URL` 302 链再重判 `user-info`）；仍失效才调一次 `loginRepo.refreshLogin(allowInteractive = false)` 静默续期，成功完整重试一次（`MAX_DEPTH` 硬上限）。一卡通落回 CAS 域时同样调 `refreshLogin(false)` 成功后重走完整首页链一次。
2. **WebView 旧 cookie 顶掉 OkHttp 新会话**：`WebViewCookieSync` 新增 `fillMissing` / `putIfMissing`（不 `remove` 已有 cookie、保留 https `secure` 属性；原 `sync` 语义不动以保 eclass/座位），两个 repo 改用补缺式同步。
3. **302 与网络错误混淆导致误报「门户改版」或误撞密码重登**：`AppHttpClients.school` 增加可选 `followRedirects`（默认 `true` 不影响其它调用方），卡/馆的 `user-info` 与借阅数据接口改 `followRedirects=false`。纯策略 `CampusServiceSessionPolicy.classifyUserInfo`：302 / 200 返回 HTML 登录页 → `LOGGED_OUT`；网络异常 / 5xx → `TRANSIENT_ERROR`（**不触发密码重登**）；非 HTML 未知 JSON → `UNRECOGNIZED`。数据 200 解析失败先复查 `user-info` 会话再决定报未登录还是「门户改版」。一卡通 `CampusCardLogic.parse` 未登录域名判据补 `login.bit.edu.cn`；卡首页非 2xx 报 `failed=true` 而不是「未识别到余额」。
4. **并发改共享 cookie jar + 需交互时重复打密码**：新增 `SchoolServiceSessionLock` 串行化卡/馆会话与取数（并发 `libCurrent`/`libHistory` 第二路直接吃第一路建好的会话）；遇 `NEEDS_INTERACTIVE` 记录时间戳，5 分钟内其它子系统不再重复发起密码登录（`shouldSkipRenewForInteractive`）。
5. **安全红线**：自动续期只调 `refreshLogin(allowInteractive = false)`（null 短信 handler、遇短信/图形验证只回 `NEEDS_INTERACTIVE` 且不加 `identityRetryAt` 冷却）；手动「登录一卡通 / 图书馆」入口保留。

### 测试（先红后绿）
- 新增 `CampusServiceSessionPolicyTest`（5 项）、`WebViewCookieSyncTest`（2 项 JVM CookieStore 测试），扩充 `CampusCardLogicTest`（+1）、`AppHttpClientsTest`（+1）。
- 先红验证：桩实现下 8 条断言红；补 `shouldSkipRenewForInteractive` 测试单独再红一次。全量 `test assembleRelease` **2343 条 0 失败 0 错误**。
- 真机（红魔平板3 Pro `PDNP05J000120402`，覆盖安装 v1.12.1 → v1.12.2）：
  - v1.12.1 实测一卡通「未登录」、图书馆「未登录图书馆」；
  - 装 v1.12.2 后首次进详情页**无需手动 WebView 登录**即恢复：一卡通 `¥235.26`、当前在借 `0 本`、历史借阅 `1 本`；冷启动后「我」页与详情页均直接出余额；连续 2 次手动刷新结果保持一致，未触发短信验证码，登录态/课表/社区数据保留，无崩溃。
  - 注：跨数天自然过期后的表现与 `NEEDS_INTERACTIVE` 弹窗路径（方案 B）未做长期观测。

## 2026-12-27 v1.12.1：未发版 13 提交收口 + 出包前隐私修复

承接 v1.12.0（`76dd44c`）之后的 13 个提交（原生成绩页替换内嵌网页、教务处红头文件绩点口径、CSV 导出、课表 ICS 导出、课表配色五档与单课改色、时间线与设置开关修复、首轮日志脱敏），本版只做**隐私加固与版本收口**，无新增模块/新顶层功能区，按规则提补丁位：`versionCode 1030 → 1031`、`versionName 1.12.0 → 1.12.1`。

### 出包前隐私审查发现与修复
1. **成绩诊断文件外置且 release 也落盘**：`DefaultScoreRepo` 把完整成绩 JSON 写到 `getExternalFilesDir(null)/score_debug*.json`（USB MTP 可见），正常「本学期空、全学年非空」分支也会写且从不清理。
   - 新增纯函数策略 `ScoreDiagnosticPolicy`：仅 `BuildConfig.DEBUG` 写内部 `cacheDir/score_debug/`（白名单文件名）；`load()` 与 `syncAndDiff()`（12h 限频判断之前）都会清理旧版 3 个外部残留文件；非空 `all` 正常兜底分支不再落盘。
   - `ScoreRepo.Load` / `ScoreCheckStore` 的 `detail` 统一经 `ScoreDiagnosticPolicy.cleanDetail`（学号/手机号/URL 参数/Bearer 脱敏 + 300 字限长）。
2. **成绩表缓存与状态漏出云备份排除**：`data_extraction_rules.xml`（cloud-backup / device-transfer）与 `backup_rules.xml` 三处同步新增 `file:score_table_cache.txt`、`file:score_last_check_status` 及 `external:ics` 与旧诊断文件兜底排除。
3. **ICS 导出外置 + 未脱敏堆栈落盘**：`.ics` 与 `last_error.txt` 改存内部 `cacheDir/ics/`，`file_paths.xml` 的 `ics` 改为 `cache-path`；`last_error.txt` 与 `IcsExport.Failed` 消息过 `LogRedact.mask`；每次导出清理旧外部 `ics/` 残留。
4. **脱敏正则漏洞与借阅上屏**：`LogRedact.SENSITIVE_KV` 原先要求值 ≥6 个 `\w` 字符导致短密码（`password=a`）、中文密码漏网，且 `mycode=` 会误伤子串；改为键名前置 lookbehind + 非分隔符整段值 + 新增 `username`；`DefaultLibBorrowRepo` 返回 UI 的 `LibBorrowResult.Failed.reason` 补 `PiiRedact.mask` + 限长（`CampusServiceScreen` 直接展示该字段）。

### 测试与守卫（先红后绿）
- 新增 `ReleasePrivacyGuardTest`（3 项：三处 section 排除集合相等且无顶层 `<exclude>`、必需排除项齐全、`ics` 仅 `cache-path`）、`ScoreDiagnosticPolicyTest`（4 项：release 返回 null、debug 限 cacheDir 白名单、旧外部目标精确不越界、cleanDetail 脱敏限长），扩充 `LogRedactTest`（+2 项短/中文密码/username 与 `nottoken` 不误伤）。
- 先红验证：`ReleasePrivacyGuardTest` 未改前 2 红、`LogRedactTest` 未改前新增 2 红；改后 `:data:test :features:setting:test :app:testDebugUnitTest` 全绿。
- 干净 HEAD（`7d107ad`）全量基线 `test`：`BUILD SUCCESSFUL`，2309 tests / 0 failures / 0 errors。

## 2026-10-30 v1.12.0 收尾：账号双状态 + 登录文案统一 + arm64 体积优化

承接「账号设置页与上游逐字相同、无功能缺失」的盘点结论，本轮做三件收尾（纯 UI + 构建配置，未动 data 层逻辑）：

### 一、账号设置页：补双连接状态（UI）
- 「登录状态」组顶部新增两张只读卡：
  - **校园账号**：绑 `LoginStatus.status`（学校会话），显 `已连接 / 未连接`。
  - **BIT101 社区**：绑 `communityPasswordDigest` 非空 + `bit101Available`，三态：`未连接 / 已连接 / 已连接 · 服务端暂不可用`。
- 「登录状态检查」话术改为与新双 Tab 登录页一致（分别恢复两路连接），去掉旧的「登录分为两步…」文案与按钮上冗余的「已登录」。
- `AccountViewModel` 暴露 `communityDigestFlow`、`bit101AvailableFlow` 两个流。

### 二、登录页文案统一（UI）
- 双 Tab「BIT101」→「BIT101 社区」，标题同步「登录 BIT101 社区」。
- 登录/登出提示平行化并保留全局卖萌调性：`校园账号已连接OvO` / `BIT101 社区已连接OvO` / `…连接失败Orz`。
- `LoginPage` 陈旧默认值（`登录BIT101 / 使用学校统一身份认证账号密码进行登录。`）更新为中性新文案。
- `LogoutPage` 错别字「已经登陆」→「已经登录」、`无法获取sid`→`无法获取学号`。

### 三、包体积优化：release 只打 arm64-v8a
- 归因（对照官方 1.4.6 = 21.4MiB）：**dex 几乎相同**（我们 17.4 vs 官方 16.4），差距 **86% 来自 ABI**——我们打了 4 个架构（含 x86/x86_64 模拟器架构 + armeabi-v7a），官方**只发 arm64-v8a**。
- 改 `app/build.gradle`：release 加 `ndk { abiFilters 'arm64-v8a' }`（debug 保持通用，避免影响 x86_64 模拟器调试）。
- 实测：**31.11 → 22.46 MiB（文件 22.83MiB）**，砍掉约 8.8MB；`libconscrypt_jni.so` 10.22→2.74MiB。真机安装、启动、登录态均正常。
- 产物：`BIT101-S-v1.12.0-arm64-release.apk`（旧包 v1.11.9 / 4-ABI v1.12.0 / alpha.24 已清理）。

## 2026-10-26 v1.12.0-alpha.24（功能线 1025）补上 BIT101 降级横幅

承接 alpha.23 的「登录解耦」，把**界面侧**的降级提示补上：

- `LoginStatus.bit101Available`（运行期 `MutableStateFlow`，默认 true，不持久化）：由 `data` 层维护——
  - `loginBIT101` 成功置 true、失败置 false（`login()` / `refreshLoginLocked()`）；
  - 401 拦截器：2xx 置 true；`IOException`、5xx、刷新非 SUCCESS、重试仍 401 均置 false。
- `IndexScreen` 顶部横幅：`bit101Available == false` 时显示
  「BIT101 服务暂时不可用（社区/成绩受影响）；座位与学校功能可正常使用」。
  **正常时不渲染**（`if (!bit101Available)`）⇒ 对现有布局零影响。
- 未做：离线缓存（只读列表断服时展示上次数据）——范围较大，单列后续。

### 测试
- `DefaultLoginRepoTest` 增补降级标志断言：BIT101 失败 → `false`，成功 → `true`；`:data:test` 全绿。

## 2026-10-26 v1.12.0-alpha.23（功能线 1024）登录与 BIT101 服务解耦

**背景**：学校 WebVPN（深信服 WAF）封了上游 BIT101 服务器 `bit101.flwfdd.xyz` 的 IP ——
该服务代理全站用户的统一身份认证（日 4000~7000 次 CAS），被当成撞库/爆破特征。
服务器端不可改，只能让 App 在服务不可用时尽量正常用。

### 一、病根：登录态被绑在 BIT101 账号上
- `login()`：学校登录成功后再走 `loginBIT101()`（flwfdd `webVpnVerify*`），它一失败就
  `sessionCleanup.clearAll()` 并整体抛错 ⇒ **学校登录成功也登不进**。
- `checkLogin()` = `checkBit101Login() && checkSchoolLogin()` ⇒ flwfdd 一挂就判「未登录」，
  连**直连学校**的课表/空教室/DDL 都报 `check login failed`。
- 401 拦截器对非 SUCCESS 一律 `clearAll()` ⇒ 社区接口 401 会把**座位 JWT + 监控任务**一起清掉。

### 二、改法（`data` 层，未动 UI）
- `LoginStatus.status` 语义 = **学校会话**（座位/课表的权威口径）；BIT101 账号降级为可选能力。
- `login()`：`loginSchool` 成功即 `status=true` 并存学号密码；`loginBIT101` 失败只忽略（不清、不抛）。
- `checkLogin()`：只看学校会话；有效即 true，不再探测 `/user/check`。
- `refreshLoginLocked()`：学校刷新成功即 SUCCESS；`loginBIT101` best-effort，失败不影响结果。
- 401 拦截器：仅 `FAILED`（学校认证确定性失败）才清；`TRANSIENT` / `NEEDS_INTERACTIVE` / 重试仍 401 一律不清。

### 三、测试
- `DefaultLoginRepoTest` 重写/新增 4 条：BIT101 失败仍可登录、`checkLogin` 不被 BIT101 拖累、
  refresh 在学校成功时即 SUCCESS、BUSY 用例改挂学校探测。`:data:test` 全绿。

### 四、暂未做（下一轮，见 `report-b*` 规划）
- 社区/成绩页的「BIT101 服务暂不可用」横幅与离线缓存（涉及主界面横幅与各页文案，需上模拟器看效果再定）。

## 2026-10-22 v1.12.0-alpha.22（功能线 1023）备份隐私收口：乐学日程链接迁进加密存储

**没有新模块、没有新页面** ⇒ 只加补丁位。

### 一、审计发现：`lexue_calendar_url` 躺在会备份的文件里

沿 alpha.19/20 的隐私主线做了一次**全仓审计**（备份规则 + release logcat），
发现一个漏网项：

- **乐学日程订阅链接** `lexue_calendar_url` 存在 `settings` DataStore（`settings.preferences_pb`）。
  这个文件**参与云备份**（外观/提醒/页序要留住），所以它跟着上云了。
- 但它**不是「用户配置」**：它是 **SSO 登录后由 `/calendar/export.php` 现生成的私有链接**
  （会话派生），既不能被用户有意义地编辑/重建，本身又是一个**可重取的缓存**。
- 按 alpha.20 的口径——**凭据/会话材料不上云、含学习状态的缓存要排除**——它不该跟着 `settings` 备份。

**DataStore 是单个 protobuf 文件，无法按 key 排除** ⇒ 只能把它**迁出**（与 `fake_cookie` 同处理）。

### 二、改法：迁进加密存储（已整体排除 + 加密）

| 位置 | 改动 |
|---|---|
| `config/.../SettingDataStore.kt` | `lexueCalendarUrl` 从 `PreferencesDataStoreItem`（DataStore）换成 `EncryptedPreferencesItem`（加密 SP，key 名不变） |
| `config/.../UserDataStore.kt` | 新增 `migrateLegacyLexueCalendarUrl()`（幂等，复用 `valueToMigrate`：搬旧值不覆盖新值、搬完必删旧明文 key）；`init` 里跟 `fake_cookie` 迁移一起跑 |
| `features/common/res/xml/data_extraction_rules.xml` | 「保留」注释更新：注明 `fake_cookie`/`lexue_calendar_url` 已迁出，`settings.preferences_pb` 现为**纯用户设置** |

- **无需新增备份 exclude**：加密存储 `encrypted_store` 本就整体被两份规则文件排除，
  `lexue_calendar_url` 放进去即自动排除。`backup_rules.xml` 与 `data_extraction_rules.xml` 的
  exclude 清单保持完全一致（12 条）。
- DDL 页消费侧（`ddlSettings.url` 的 `SettingItem<String>`）类型不变，无感知。

### 三、同批收口：release logcat 门控经反编译核验

真机 logcat 被 ROM 压制，改走**反编译 alpha.21 release 包**（`dexdump`）核验 alpha.19 的门控：

- 6 处用户内容 log（评论正文/整条 Comment、复制文本、借阅记录、举报正文、URL）源码全 `if (BuildConfig.DEBUG)` 包裹；
- 8 个库模块 `BuildConfig`（data/common/map/poster/web/seat/widget/notify）**全部 `DEBUG=false`**，
  全 APK 105 个 `DEBUG` 字段 **0 个 true**；
- 全项目 `minify off` ⇒ 门控编译成对 false 常量的运行时判断 ⇒ release 里这些 log 永不执行。

⇒ 「release logcat 干净」一项**收口**（静态 ground-truth，不依赖真机 logcat）。

---

## 2026-10-22 v1.12.0-alpha.21（功能线 1022）组件的座位倒计时改成渲染时现算

**没有新模块、没有新页面** ⇒ 只加补丁位。

### 一、问题：组件上的倒计时是「快照里算好的数字」

座位模块每 **10 分钟**才写一次组件快照（`SeatWidgetPublisher.REFRESH_INTERVAL_MS`），
组件只读快照 ⇒ 快照里写死的「剩余 48 分钟」会**一直显示 48**，直到下一次快照。

而这两种场景卡 10 分钟是有**实际后果**的：

- **暂离**：保留期到点会**自动释放座位并记违约 1 次**（累计 5 次停用预约 7 天）
  ⇒ 看错 10 分钟可能白跑一趟，或者干脆违约
- **签到**：窗口只有 60 分钟（当日预约），10 分钟占了 1/6

App 里的座位卡片没这个问题（它每次重组现算）⇒ **组件与 App 的同一个数字会不一样**。

### 二、改法：快照存**截止时刻**，组件**渲染时现算**

| 位置 | 改动 |
|---|---|
| `features/widget/.../WidgetLogic.kt` | `WidgetLine` 新增 `countdownDeadlineAt`（截止时刻）与 `countdownExpiredText`（到期文案）；新增 `WidgetLogic.countdownText()`（**纯逻辑**，可 JVM 单测）；新增两个占位符常量 |
| `features/widget/.../WidgetViews.kt` | 渲染时用 `WidgetLogic.countdownText(line, now)` 取代直接 `line.trail` |
| `features/widget/.../SeatWidgetSnapshot.kt` | 快照序列化/反序列化带上 `countdownDeadlineAt` 与 `countdownExpiredText` |
| `features/seat/.../SeatStatusLogic.kt` | 座位侧算出截止时刻 + 写出**带占位符的模板**（规则全在座位侧） |
| `config/.../common/DurationText.kt` | **新增**：时长格式化的**共用一份**实现 |

### 三、两个占位符（各有各的用武之地）

| 占位符 | 含义 | 谁用 | 效果 |
|---|---|---|---|
| `{m}` | **总分钟数** | 暂离保留期（最多 120 分钟） | 「剩余 48 分钟」 |
| `{d}` | **时长文本**（`42 分钟` / `1 小时 5 分`） | 签到倒计时 | 次日预约显示「剩 12 小时刷卡」而不是「剩 720 分钟刷卡」 |

⚠️ 措辞格式（`1 小时 5 分` vs `1 小时 5 分钟`）**没有统一** ——
仓库里本来就有一处不一致（`TaskListLogic.signInCountdown` 用「分钟」），
改既有文案 = 改用户可见的东西 + 改一批测试，属于单独一轮的事，
不该搭在这轮里顺手做掉。⇒ 但**新写的**这一份放在 `config` 里共用，不再有第三份。

### 四、⚠️ 职责边界：widget 不依赖 seat ⇒ 规则不能放 widget

`features:widget` **不依赖** `features:seat`（座位模块单方面依赖 widget）。
所以组件**不该知道**「暂离保留 60 分钟」「签到窗口 60 分钟」这些规则。

⇒ 座位侧把 trail 写成**带占位符的模板**并算出截止时刻；
widget 侧只做两件机械活：① 按时刻算差值 ② 替换占位符。

### 五、已过期怎么办

快照是陈旧的 ⇒ 组件渲染时截止时刻可能**已经过去**
（组件还没等到下一次刷新）⇒ 算出来是负数 ⇒ **不能显示「剩余 -3 分钟」**。
⇒ `WidgetLine.countdownExpiredText` 单独给到期文案（「保留时间已到」/「签到已超时」），
由组件侧判断 `now >= deadline` 时替换。

### 六、验证

- **全量 `test`：2136 断言 0 失败 / 194 个 XML**（新增 `WidgetCountdownTest` 10 条）
- `SeatStatusLogicTest` 改了 6 条期望值（trail 现在是模板，另加了对 `countdownDeadlineAt` 的断言）
- 踩到一个**编译期才暴露的坑**：Kotlin 字符串模板里 `$VAR` 后面直接跟汉字时，
  汉字会被当成标识符的一部分（`$COUNTDOWN_DURATION_PLACEHOLDER刷卡` ⇒ 找变量
  「COUNTDOWN_DURATION_PLACEHOLDER刷卡」）⇒ **必须写 `${VAR}`**。全仓扫过，只有这一处。

## 2026-10-22 v1.12.0-alpha.20（功能线 1021）备份规则：凭据与状态不再上云

**没有新模块、没有新页面** ⇒ 只加补丁位。功能线号段继续 `1001+`（`docs/versioning.md`）。

### 一、问题：`allowBackup` + 空规则 = 全量上云

`app/src/main/AndroidManifest.xml` 写着 `android:allowBackup="true"`，而
`features/common/src/main/res/xml/backup_rules.xml` 与 `data_extraction_rules.xml`
**都是 IDE 生成的空模板**（里面还留着 `TODO` 注释，一个 include/exclude 都没有）。

⇒ 规则为空 = **什么都不排除** ⇒ 学号、密码、seatlib JWT、学校会话 cookie、
`fake_cookie`、成绩快照、logcat 导出文件、整个数据库，全部会被备份到 Google 云。

外部评审 G5 组（`AUTH-005` + `BUILD-004` + `PRIV-007` 合并）也点了这一条
（判 P2，标注「非 P1，列此备查」）。

### 二、为什么不能只排除加密存储就完事

`fake_cookie` 是**明文**存在 `settings.preferences_pb`（DataStore）里的，
而它和「用户设置」（外观、提醒开关、页序、节次时间表）**挤在同一个文件**。
DataStore 的 preferences 是**一个 protobuf 文件，不能按 key 排除** ⇒ 二选一：

- 排除整个文件 ⇒ 换手机后用户设置全丢（外观是这轮开发的核心卖点）
- 把 `fake_cookie` 挪走 ⇒ 文件变成纯用户设置，可放心备份

⇒ 选后者。`fake_cookie` 本身也该是加密的（它是 BIT101 站点的**活凭据**，
注入 WebView 的 localStorage），这一挪顺带把它从明文升级成了密文。

### 三、改动

| 位置 | 改动 |
|---|---|
| `config/.../UserDataStore.kt` | `fakeCookie` 从 `PreferencesDataStoreItem`（明文 DataStore）改成 `EncryptedPreferencesItem`；新增一次性幂等迁移 |
| `config/.../UserDataStoreMigration.kt` | **新增**：迁移的两条判定规则（纯函数，可单测） |
| `config/src/test/.../UserDataStoreMigrationTest.kt` | **新增** 6 条用例 |
| `features/common/res/xml/data_extraction_rules.xml` | API 31+ 的云备份 / 换机直传规则 |
| `features/common/res/xml/backup_rules.xml` | API 30 及更早的全量备份规则（两份**必须同步**） |

**排除清单**（`domain` / `path`）：

| 域 | 排除 | 为什么 |
|---|---|---|
| sharedpref | `encrypted_store` | 学号 / 密码 / seatlib JWT（加密存储，Keystore 绑定，备份出来也解不开） |
| sharedpref | `cookie` | 学校会话 cookie（**活凭据**，跨设备继承 = 别人的会话） |
| sharedpref | `seat_cancels` | 当天已用掉的取消次数（官方规则每天 2 次）⇒ 换设备后别把次数占住 |
| sharedpref | `notify_sent` / `lib_due_alert` / `netflow_alert` | 提醒去重记录 ⇒ 换设备后同一条提醒要么不再发、要么重复发 |
| sharedpref | `study_spot_snapshot` / `seat_widget_snapshot` | 缓存快照（可重算，且含用户的学习状态） |
| sharedpref | `bit101_nfc_card` | 保存的校园卡号（隐私） |
| file | `score_snapshot.json` | 内容是 `{去重键: 成绩原文}` —— **原始分数**。通知里刻意只放课名不放分数，这里也不能顺手把它传上云 |
| external | `logcat` | logcat 导出文件里可能有学号与请求片段 |
| database | `.`（整个域） | 课表 / DDL / 教学调整等缓存，联网可重建，也含用户的学习数据 |

**保留**（不写 exclude = 会备份）：`file/datastore/settings.preferences_pb`（用户设置）、
`sharedpref/bit101_widget_page`（组件页签选择）、`sharedpref/bit101_nfc_tap`（NFC 贴纸配置）。

### 四、⚠️ 改这类文件必须先读 AOSP，别凭记忆

这一轮踩了两个坑，都是**静默失效**（不报错、不崩、只是规则不生效）：

1. **规则必须写在 `<cloud-backup>` / `<device-transfer>` 里面。**
   AOSP `FullBackup.parseNewBackupSchemeFromXmlLocked` 的循环是
   `if (event != START_TAG || !configSection.equals(parser.getName())) continue;`
   ⇒ 写在 `<data-extraction-rules>` **顶层**的 exclude 会被**静默跳过**。
2. **`<device-transfer>` 这段不能省。**
   AOSP：`if (isSectionPresent) { mIsUsingNewScheme = true; return; }`
   ⇒ 新配置里没有对应 section 时，**设备直传会完全不看 `backup_rules.xml`** ⇒ 全量备份。

另外两条已核实的语义（写进注释了）：`sharedpref` 的 path **写不写 `.xml` 都一样**
（`parseIncludeExcludeTag` 会自动补一条 `.xml` 规则）；`path="."` = 整个域
（`extractCanonicalFile` 直接 `new File(domain, ".")`）。

### 五、一次性迁移（`UserDataStoreMigration`，幂等）

1. **旧明文 `fake_cookie` 搬进加密存储** —— 加密存储里已有值就**不搬**
   （否则一次「老用户升级后恰好登出过」就会用旧值盖掉新签发的凭据）；
   写之前再确认一次加密存储仍为空（期间可能刚登录过）。
2. **删掉旧明文 key** —— 无论搬没搬成都要删：**留着它就等于继续把它备份上云**。
3. **幽灵登录态自愈** —— 换了设备后学号没跟过来（加密存储不参与备份），
   但 `login_status` 会跟着设置文件被恢复成 `true` ⇒ 界面显示「已登录」、
   实际什么都做不了 ⇒ `sid` 为空时把 `login_status` / `login_web_vpn` 重置为 false。
   （只在「确实为 true」时才写，否则每次冷启动都白写一次 DataStore。）

迁移在 `UserDataStore` 构造时于后台协程里跑：幂等、失败也只是「旧明文还在」，
不影响任何功能 ⇒ 不阻塞 App 启动。

### 六、验证

- `:config:test` / `:data:test` 全绿；`UserDataStoreMigrationTest` 6 条；
  `DefaultLoginRepoTest`（用了 `loginStatus.fakeCookie.get()`）不受影响。
- **全量 `test` + `assembleRelease` + `assembleDebug`：BUILD SUCCESSFUL**。
- ⚠️ **未验**：真机上「装包 → 触发备份 → 看备份内容里没有凭据」这一环**没做**
  （需要设备与备份传输；`adb backup` 在 API 31+ 已停用）。
  本轮验证的是**规则写法正确**（照 AOSP 源码逐条核对），不是**端到端效果**。

## 2026-10-22 v1.12.0-alpha.19（功能线 1020）release 包不再把用户内容写进 logcat

**没有新模块、没有新页面** ⇒ 只加补丁位。功能线号段继续 `1001+`（`docs/versioning.md`）。

### 一、问题：release 包的 logcat 里有用户内容

外部评审 R-3 指出「`BuildConfig.DEBUG` 门控的重灾区是 `ApiLog`，草案只改了 3 处」。
核下来**确实还有一批**：`data` / `features` 里有一批 `Log.i` 直接把**用户内容**打了出来，
而 release 包的 logcat 任何有 root 的应用都能读。

逐条列出打的是什么（不是「日志太多」，是**打的是用户的东西**）：

| 位置 | 打的是什么 | 为什么敏感 |
|---|---|---|
| `data/DefaultReactionRepo` | **用户写的评论正文** + 服务器回包 | 评论是用户自己写的内容 |
| `data/DefaultManageRepo` | 举报请求的 errorBody | 举报正文是用户写的 |
| `data/DefaultLibBorrowRepo` | 借阅记录条数 + 异常信息 | 借阅记录是隐私（看了什么书、什么时候还）；异常信息可能含学号 |
| `features/common/MainController.copyText` | **被复制的文本全文** | 复制的可能是评语、成绩、联系方式 |
| `features/poster/CommentUtils` | **整条 Comment 对象**（含昵称与正文） | 同上 |
| `features/web/WebScreen` | 页面 URL | query 里可能带 token / 学号 |
| `data/DefaultAPIManager.androidLogger` | API 模块的**全部**日志 | 底层库可能带 cookie / 响应片段 |
| `features/map/MapViewModel` | 瓦片请求错误 | 噪音 |
| `features/common/.../LikeIconButton`、`AnnotatedText` | 动画尺寸 / 手势 | 纯排障噪音（每次重组都打） |

### 二、改法

统一按 `BuildConfig.DEBUG` 门控（仓库已有先例：`data` / `features:seat` / `features:widget` / `features:notify` 都开了 `buildConfig true`）。
本轮给 `features:common` / `features:poster` / `features:web` / `features:map` **四个模块补开** `buildConfig true`
（AGP 8 起 library 模块默认关闭，不显式开就拿不到 `BuildConfig`）。

`DefaultAPIManager.androidLogger` 四个方法全部加门控 —— **方法签名不变**，
因为 `api` 模块不依赖 Android（`Logger` 是接口，闸门在 `data` 这一侧实现）。

### 三、验证

- `test assembleRelease`：**BUILD SUCCESSFUL**；
- **全量 `test` 2104 条断言 0 失败 / 0 错误**（190 个 XML 实点）—— 与改前一致。

### 四、⚠️ 未验

- **未上真机实测「release 包 logcat 干净」** —— 判据应是：装 release 包 → 操作评论/复制/借阅 →
  `adb logcat` 里不应出现正文。本轮按用户要求不做真机复核。
- 闸门是**编译期常量**（`BuildConfig.DEBUG` 在 release 下是 `false`）⇒
  R8 开启后这些分支会被直接裁掉；但本项目 `minifyEnabled false` ⇒ 保留为运行时判断（代价可忽略）。

## 2026-10-22 v1.12.0-alpha.18（功能线 1019）状态口径补齐 + 偏好项真流 + 提醒去重同步写

**没有新模块、没有新页面** ⇒ 只加补丁位。功能线号段继续 `1001+`（`docs/versioning.md`）。

### 一、座位：状态 `4`（预约开始提醒）被漏掉了

上一版（alpha.17）把卡片按状态渲染时，把 `4` 归进了「有效」那一档，
但**服务端状态 `4` 的状态名是「预约开始提醒」** —— 意思是「已到预约开始时间、**还没刷卡**」。
签到时限正是「开始后 60 分钟」，**恰好在状态变成 `4` 的那一刻开始倒数**。

于是漏了三处：

| 位置 | 原来 | 现在 |
|---|---|---|
| `SeatStatusLogic.Phase` | 没有 `STARTED` 这一档，`4` 落到 `PENDING`（显示「已预约」） | 新增 `Phase.STARTED`，文案沿用服务端状态名，**标 urgent**（超时就记违约） |
| `DefaultSeatReminderSource` | 只认 `status=="2"` ⇒ **预约一开始，签到提醒就消失** | 改用 `record.needsSignIn`（`2` 或 `4`）⇒ 该刷卡时仍在提醒 |
| `ReservationCards` 签到行 | 条件写死 `"2" \|\| "4"`，与逻辑层不同源 | 统一用 `record.needsSignIn` |

⚠️ 漏掉 `4` 的代价是**真实的**：用户人在馆内、没刷卡、App 不提醒 ⇒ 到点记违约 1 次，
**累计 5 次停用预约 7 天**（`docs/seatlib-contract.md` §10）。

### 二、座位：另外三处状态口径收窄

| 位置 | 原来 | 现在 | 为什么 |
|---|---|---|---|
| `SeatMonitorService` | 「该座位是我自己的」判据用 `isActive`（只认 `2`） | 改用 `isCurrent`（`2/3/4/6`） | 我已经刷卡在使用（`3`）或暂离（`6`）时，原判据会把座位当成「别人的预约」⇒ 监控任务一直等一个我根本不会释放的座位 |
| `SeatApi.cancelSeat` | 取记录只按 `isActive` → 任意 | 顺序改为 `isActive` → `isCurrent` → 任意 | 避免挑到「已结束」那条去取消（必然失败，还把真话说没了） |
| `ReservationCards.signInRow` | 截止时刻用 `LocalDateTime.now()`、倒计时用传入的 `now` | 两处统一用同一个传入的 `now` | 两个时钟不一致 ⇒ 跨零点/单测里会自相矛盾（截止时间算今天、倒计时算昨天） |

`ReservationRecord` 相应新增两个判据，并把语义写进注释：

- `isCurrent` = `2/3/4/6`（「这条还是我的预约吗」）——与 `isActive`（只认 `2`，用于「还能取消吗」）**明确区分**；
- `needsSignIn` = `2/4`（「还需要刷卡吗」）。

### 三、`config`：加密偏好项从「一次快照」改成**真流**

`EncryptedPreferencesItem.flow` 原本是 `flowOf(读一次)` ⇒ 拿到的是**创建那一刻的快照**，之后再也不会变。
`toSettingItem()` 又在构造时把这个 flow 捕获下来 ⇒ **登录后学号变了，界面（登录页 / 设置页的「学号」）
还显示旧值**。

改成真流（`config` 模块内新增两个文件）：

- `PreferenceChangeSource`（接口）+ `SharedPreferencesChangeSource`（Android 实现）——把变更通知包成「订阅」；
- `PreferenceValueFlow` —— 三条约定：**订阅时先发一次当前值**、**值没变就不发**、**先注册监听再读当前值**。

⚠️ 顺序很要紧：先读后注册，中间那次变更会被漏掉 ⇒ 界面停在旧值。
⚠️ 已核实（javap 反编译 `androidx.security:security-crypto:1.0.0`）：
`EncryptedSharedPreferences` **支持** `registerOnSharedPreferenceChangeListener`，
`Editor.apply()` 会 `notifyListeners()`，通知里的 key 是**明文 key**（库内部把解出来的 key 放进 `mKeysChanged` 再通知）⇒ 可以按 key 精确过滤。
但 `remove` / `clear` **不通知**（库把 key 从 `mKeysChanged` 里**删掉**而不是加进去）—— 这条写进了注释。
另外加密项**可能读不出来**（数据损坏 / 密钥失效）⇒ 按空串处理，不让流挂掉。

### 四、`notify`：提醒去重记录改同步落盘

`NotifySentStore.mark` 原本用 `apply`（异步写盘）⇒ 进程被 force-stop 时可能还没写进去
⇒ 重启后判「没发过」⇒ **同一件事再发一遍提醒**。改用 `commit()`。
（提醒发送都在 Worker 线程：`NotifyFireWorker` / `NetFeeCheckWorker` ⇒ 主线程不会被同步写阻塞。）

### 五、`api`：教务系统地址改 https

`Options.kt` 的 `PROD_URLS` / `DEV_URLS` 里 `jwmsUrl` 是 `http://jwms.bit.edu.cn`
⇒ Android 9+ 默认禁止明文 http（cleartext not permitted）。
改成 `https://jwms.bit.edu.cn`（实测证书链校验通过、返回 200）。
（这两个 URL 目前只用于构造 `jwmsRetrofit`，尚未被任何 Service 使用 ⇒ 属死配置，改了不改变现有行为，但别再留明文。）

### 六、验证

- `:config:test` 18 条（新增 `PreferenceValueFlowTest` 5 条：订阅即发当前值 / 本 key 变更才发 /
  别的 key 不触发 / 值没变不重复发 / 先注册后读不丢事件）；
- `:features:seat:test` 215 条（新增 `DefaultSeatReminderSourceTest` 4 条，
  `SeatStatusLogicTest` +3 条，`ReservationTest` +2 条）；
- **全量 `test` 2104 条断言 0 失败 / 0 错误**（190 个 XML 实点）。
- ⚠️ **未验**：真机上「预约开始提醒（状态 4）」的实际卡片显示与提醒到达（需一条已到点未刷卡的预约）。

## 2026-10-21 v1.12.0-alpha.17（功能线 1018）「座」页接受使用中/暂离状态

**没有新模块、没有新页面** ⇒ 只加补丁位。功能线号段继续 `1001+`（`docs/versioning.md`）。

### 一、问题：「座」页把「使用中/暂离」当成了「有效」

预约卡片的徽标原本是写死的「有效」，取消预约按钮对所有状态都显示，签到提示只看截止时间。
于是用户在馆内（状态 3）或暂离（状态 6）时，页面会显示「有效」+「取消预约」+「签到已超时」——
三处都在说假话。组件座位页其实早就按状态渲染了（`SeatStatusLogic.phaseOf`），
只有 App 这一处漏了 ⇒ **两处口径不一致**。

顺带发现两个连带问题：座位图的「我的座位」标记只认 `status=2`（用着/暂离的座位不标）；
自习卡的预约白名单也只认 `2/4`（alpha.16 已修）。

### 二、改动（`features/seat`）

| 位置 | 改动 |
|---|---|
| `ui/screen/ReservationCards.kt` | 卡片按阶段渲染：徽标 `2`→有效 / `3`→使用中 / `4`→服务端状态名 / `6`→暂离 / 其他→状态名或「已结束」；使用中加「已用 X」行；暂离加「剩余 X 分钟」行；**签到提示只给 `2/4`**、**取消预约只给 `2`**（与官方 h5 口径一致） |
| `SeatStatusLogic.kt` | 新增 `leaveRemainingText`；`phaseOf` 在状态名为空时按数字兜底（`3`→使用中、`6`→暂离） |
| `model/Reservation.kt` | 新增 `leaveSince`（本地首次观察到的暂离时刻）与 `isCurrent`（`2/3/4/6` 仍有效） |
| `api/SeatReservationRepository.kt` | 刷新时维护 `leaveSince`（进入暂离打点、持续暂离沿用、离开暂离清空） |
| `api/SeatBookingLogic.kt` | 白名单改用 `isCurrent`（与上面同一份口径，去掉重复常量） |
| `SeatViewModel.kt` | 座位图 mine 标记改用 `isCurrent`（`3/4/6` 也算「我的座位」） |

### 三、暂离剩余时间怎么算的（规则出处：`/api/index/booking_rules`）

- 默认保留 **60 分钟**；用餐时段 **11:00-12:00 / 16:00-17:00** 延长至 **120 分钟**；超时未回自动释放并记违约 1 次。
  允许时长按**离开时刻**判定，不是当前时刻。
- ⚠️ **服务端不返回暂离开始时刻，也不返回实际刷卡时刻** ⇒
  剩余时间用「本地首次观察到 `status=6` 的时刻」起算（进程重启会重置、观察晚则偏大），
  使用中「已用 X」也只能按预约时段开始时刻算。
  ⇒ 文案写「剩余 N 分钟」而不是「还剩 N 分钟」，**不承诺精确到分钟**。要精确值只能等接口给字段。

### 四、验证

- `:features:seat:test` 207 条 / `:features:widget:test` 95 条 / **全量 `test` 2078 条断言 0 失败**（186 个 XML 实点）。
- `SeatStatusLogicTest` 新增/改写 4 条：剩余 48 分钟、起算时刻未知时退回「保留 60 分钟」、用餐时段 120 分钟、到点显示「保留时间已到」；另加状态名缺失时按 `3/6` 兜底。
- 产物 `BIT101-S-v1.12.0-alpha.17-release.apk`（33070907 B，md5 `89ccc12f3f69aa84e332b92fc6f13af5`）；真机与模拟器均已装（versionCode=1018）冷启无 crash。
- ⚠️ **未验**：真机上「使用中/暂离」两种状态的实际卡片显示（当时没有对应状态的预约，未能抓图）；组件座位页仍是旧的「保留 N 分钟」文案。

> 报告与证据：`bit101-audit/report-a3-a17-features.md`、`bit101-audit/evidence/2026-10-21-a17-release/`。

## 2026-10-14 v1.11.9 未验项收口：v1.11.2 的降级渲染终于上了真机 + 调休判断补上第一条测试

**没有新模块、没有新页面** ⇒ 只加补丁位。本版还**带上了 `fc2d637`**（那次只改别名表，没出包）。

### 一、✅ 真机验到「取不到空教室时卡片照常出现」（v1.11.2 起一直挂着的那一环）

`v1.11.2` 修的是「空闲态取不到空教室 ⇒ 整张卡静默消失」，但**「候选为空时到底显不显示」
这一环始终没上真机**。`CHANGES` 里已经记过三种造不出前提的办法：
整机断网会让整页变成「加载失败了Orz」、七个校区没有一个 0 栋楼、退出登录要占一次 CAS 额度。

这次找到第四条路：**把「默认校区」设成一个没有教学楼的校区**。
空教室设置里有个校区叫**秦皇岛**，而空教室页的 7 个分组（良乡/中关村/珠海/唐山/西山/
未归类/嘉兴）里**没有它** ⇒ 设成它之后取不到任何候选，而**页面本身加载正常** ——
正是要造的那个前提。取证 `.workbuddy/screenshots/v119-冷启动重试-2026-10-14/`：

| 观察 | 结果 |
|---|---|
| 卡片 | **在**：标题「现在没课」+ 副文案「暂未查到空教室」（不是空白） |
| 同屏一卡通 | `¥214.97` ⇒ 页面级加载成功（不是「加载失败了Orz」） |
| 「看详情」入口 | 在 ⇒ 点进去 headline「现在没课」、兜底「暂未查到空教室」+「打开空教室页」 |
| 空态持续 | t=8s ~ t=194s 稳定不变（重试 2 次后不再试，与 `retryDelayMillis` 一致） |

⚠️ **详情页那一段尤其值得记**：`NO_CANDIDATE_HINT_NOW` 是 v1.11.2 之前就写好的，
但当时「详情页唯一的入口就是这张卡」而卡不显示 ⇒ **那段兜底永远够不着**。
现在够得着了 —— 「本来就有、只是够不着」的代码终于跑到了。

⇒ 把校区改回良乡后卡片立刻变成 `理科教学大楼 501，空到 20:55` / `1/8`
⇒ **空态不是死路**（v1.11.6 的 `planUpdate` 在有数据时确实会替换）。

⚠️ **仍未验**：v1.11.7 那条**空候选自动重试的「成功路径」**（首次空 → 15s 后重试 → 成功）
没造出来 —— 上面这次的重试**执行了但救不回来**（秦皇岛本来就没楼）。
要撞上「重试后成功」，得让首次取数失败、45 秒内又恢复，今晚没有这样的杠杆。
能确认的是：**重试链真的跑了，而且没把界面变差**。

⚠️ **下次动「默认校区」前先知道**：那个入口走 `loginRepo.doOperationRequiresLogin`
（`FreeClassroomViewModel.loadCampusInfos`）—— 会话不够新时会**拉起登录流程，
学校会发短信二次验证**。本次触发过一次（立刻取消、**未输入任何验证码**），
每次重试都会再发一条。⇒ 造这个前提的成本比看上去高，尽量别在深夜做。

### 二、🔴 自检：调休判断「两边各写一份」，而 data 那份**一条单测都没有**

`CourseWeekdayLogic.effectiveWeekday`（「那天到底按哪个星期几上课」）是
**提醒**（`NotifyLogic.effectiveWeekday` 直接转调它）与
**自习推荐**（`DefaultStudySpotRepository.coursesOfDay`：放假⇒那天没课；补课⇒装被指定那天）
的唯一入口，而**桌面组件与课表页各自有一份等价的内联判断**（`WidgetLogic.blocksOf` 的
`when (plan)`）。组件那份有调休用例兜着（`补课日装的是被指定那天的课表` 等），
**data 这份一条都没有** ⇒ 两边各写一份的判断，改了一边另一边不会红（铁律 0.1b）。

**两条动作**（本版唯一的代码改动）：

1. `WidgetLogic.blocksOf` 改成调 `CourseWeekdayLogic.effectiveWeekday(date) { plan }`
   ⇒ **判断只剩一处可改**
2. 新增 `CourseWeekdayLogicTest`（9 条）：三种结果（照常 / 放假 / 补课）、
   `weekOf` 的首日/第 7/8/14 天边界与「判不出返回 -1」、`weeksContains` 的**整段匹配**，
   以及一条防「函数内部自己去拿今天」的属性断言

### 验证

- 单测：`:data` **321 条**（312 + 9）、`features:widget` **83 条**，**0 失败**
- ✅ **已做证伪**（一处改坏、**两侧同时红** —— 这正是收敛要达到的效果）：
  把 `effectiveWeekday` 的「补课」「放假」两支都改成 `date.dayOfWeek.value`
  ⇒ `CourseWeekdayLogicTest` 红 3 条（补课日 / 放假日 / 覆盖只对那一天生效）、
  `WidgetLogicTest` 红 4 条（放假的日子不显示那天的课 / 补课日装的是被指定那天的课表 /
  切到明天时调休照样生效 / 放假当天自习页不说正在上课）。还原后全绿
- ⚠️ **真机未验**：本版代码改动只在纯逻辑层（两边退到同一个函数），真机行为预期不变；
  **组件在真实调休日的渲染**仍只有单测覆盖（组件侧那份判断本来就有用例）

### 三、顺带带上 `fc2d637`（2026-10-13，只改别名表，没出包）

- 按官方资料补两个官方叫法：`融创楼A` ＝ **前沿交叉科学研究院大楼**、`信创楼A`
- **修正一条我自己靠不住的推理**：上一版拿「空教室页展开这栋楼只有 105/119 两间教室」
  当反证，推出「课表的『前沿楼238』不在这栋楼里」—— 那种列表只登记**教学用的教室**，
  研究楼本来就没几间 ⇒ **不能**由「列表里没有 238」推出「238 不在里面」。
  结论不变（**没证据不加「前沿楼」这个别名**），理由改成：官方资料显示
  「前沿交叉科学研究院」是**一组楼（融创楼 A/B/C）** ⇒「前沿楼」三个字本身有歧义
- 单测 :data 312 条 0 失败（当时）

## 2026-10-13 v1.11.8 认楼：对照扩到**中关村 20 栋** + 修正一条我自己写错的豁免理由

**没有新模块、没有新页面** ⇒ 只加补丁位。

用户提示「官网上一般会有最新的地图，站名是**教学运行**什么的」⇒ 找到了
**教学运行与考务中心** `jxzx.bit.edu.cn`。

### 从官网拿到的东西

1. **官方平面图**（《良乡校区教学场馆布局和交通示意平面图》，附图1）：确认了官方简称 ——
   `理教楼`、`综教A`、**`工训楼`**、`体育馆`、`文科教学楼（组团楼：文一~文四楼 /
   文教南北楼 / **圆形教学楼**）`。
   ⚠️ `工训楼` 出现在**官方文件正文**的步行耗时表里 ⇒ 这是「接口叫工训楼、
   OSM 叫工程训练中心」的又一条独立佐证（不只是我上一版那条房间名证据）
2. **校方《良乡校区概况》**：把「**甘棠园**」明确列在**公寓宿舍区**
   （原文「疏桐园、丹枫园、甘棠园」）⇒ 上一版「甘棠A~D 不是教学楼」的判断
   拿到了**独立印证**（原来只有「接口 30 栋里没有它」这一条间接证据）
3. 官网还确认了「前沿交叉科学研究院」是**一组楼**（研究院大楼 6 层/2020 建成、
   B 楼 9 层、C 楼在建）⇒ 「前沿楼」在一组楼里**本身就是有歧义的名字**

### ★ 真机上把**所有校区**的楼名都 dump 了一遍

空教室页各校区默认是折叠的，逐个展开后收全：

| 校区 | 栋数 | 备注 |
|---|---|---|
| 良乡 | 30 | （v1.11.7 已收） |
| **中关村** | **20** | 本次新增对照 |
| 珠海 | 7 | 不在我们范围 |
| 唐山 | 1 | 不在我们范围 |
| 西山 | 1 | ＝西山实验区阻燃实验中心 |
| **未归类** | 1 | ＝**信创楼** |
| 嘉兴 | 3 | 不在我们范围 |

### 🔴 修正一条**我自己写错的**豁免理由

上一版把「信创楼-A」等写成「**不在接口的良乡 30 栋里 ⇒ 无教室**」—— **错的**：
信创楼被接口归在「**未归类**」里（不在良乡名下），但它物理上就在良乡、
**而且有教室**。⇒ ① 判据改成「**在所有校区的楼列表里都找不到**」；
② 信创楼**收进坐标表**（坐标取 OSM 的「信创楼-A」，在校区多边形内）。

### ★ 中关村终于有了接口侧对照（原来它**没有守卫**）

中关村在 OSM 上分不出干净边界（外接框里混着人大 / 北外 / 农科院 / 人教社的楼），
所以它一直只有「地图页看起来落对了」这一层保障。这次把接口的 **20 栋**写进守卫：

- **认得出的 11 栋**：1/3/4/5/七号教学楼、车辆重点实验楼、体育馆（中关村）、
  研究生教学楼、中心教学楼、主楼
- **新收 2 栋**：`6号教学楼`（OSM 有「六号教学楼」，表里原来只有 1/3/4/5/7 号）；
  `信息科学实验楼`（⚠️ 接口写「**科学**」、OSM 与表里写「**科技**」—— 差一个字、
  互不为子串 ⇒ **之前两边都认不出对方**。这种「同一栋两种叫法」正是别名表的活）
- **明确记为缺口的 7 栋**（认不出才是对的）：8号教学楼、车队办公楼东/西、
  机电重点实验室、游泳池北侧管理用房、宇航大楼（OSM 的中关村外接框里没有它们，
  而那个框还混着别人家的楼 ⇒ **宁可不收，也不猜**）；外加两校区的校医院（非教学楼）

### 验证

- 单测 **:data 312 条 0 失败**
- ✅ **已做证伪**（两处一起改坏，守卫逐条点名）：
  `信创楼 → 期望「信创楼」，实际「认不出」`、`信息科学实验楼 → 期望「信息科技实验楼」，实际「认不出」`
- ⚠️ 本轮踩到 **Gradle 缓存整片损坏**（缺 `metadata.bin`，第 10 次）：按既定办法把
  `groovy-dsl` 与 `transforms` **一起**移开 → **联网**重建（8 分钟；实测**沙箱内即可**，
  不必免沙箱）。⚠️ 移开后 `--offline` 是**不够**的（插件标记要联网解析）
- ⚠️ **真机未验**（只改了别名表与守卫，不涉及取数路径）

## 2026-10-13 v1.11.7 认楼：接口那 30 栋真名固化进守卫 + 两处取数健壮性

**没有新模块、没有新页面** ⇒ 只加补丁位。

这是 v1.11.5「机制守护」的收尾。那次只把**能看见的**楼名（15 个）写进了守卫，
剩下的靠 OSM 清单反查；**今晚在真机上把空教室页的良乡 30 栋楼名全 dump 下来了**，
「表里缺哪栋楼」第一次有了**接口侧的完整对照**。

### ★ 30 栋真名进守卫（`接口的 30 栋楼名都能认到对的地点`）

清单来源：真机滚屏 dump（界面自称「30 栋教学楼 · 默认」，**数对得上**），
取证 `.workbuddy/screenshots/v116-验收-2026-10-13/`。

⚠️ 以前这份清单只有 15 条 —— **因为 UI dump 只看得见屏幕上那几行**，而漏掉的
「综合教学楼大楼A/B」正好在折叠之下。⇒ 这次全收，并在测试里写明
「**必须全收，别只抄眼前几行**」。

### 🔴 修掉两处**跨校区错配**（同一个成因）

别名表里「图书馆」「体育馆」是**中关村**那两条的别名，而接口的良乡 30 栋里正好有
`良乡图书馆`、`体育馆（良乡）` ⇒ 它们会命中中关村的楼（距离算不出，还会被当成
「用户自己的楼」判错）。

| 接口真名 | 归宿 | 依据 |
|---|---|---|
| `良乡图书馆` | 新条目（坐标取 OSM「徐特立图书馆」） | 校区内唯一带「图书馆」的建筑；真机展开它看到房间叫「图书馆音乐厅」⇒ 确是真建筑。**同栋关系是推断** |
| `体育馆（良乡）` | 并入表里的「文化体育中心」 | **推断**（OSM 在良乡有「文化体育中心」，而接口那 30 栋里没有它） |

⚠️ **都不加裸的「图书馆」「体育馆」别名** —— 中关村那两条已有该别名，
等长并列时命中顺序不确定。

### 🟠 `工训楼` 是同栋 —— 证据是**当真机取证看过的**，不是「名字像」

接口叫 `工训楼`、OSM 叫 `工程训练中心`，两边**互不为子串**。凭什么说是同一栋：
① 真机展开空教室页的「工训楼」，它名下的房间里**有一间就叫「工程训练中心」**
（另有 `工训楼1003/1004`）；② OSM 在良乡只有这一栋。

### ⚠️ 查了但**故意不收**的（都写进测试，防止以后被当成「漏了」）

- **`前沿交叉大楼` ≠ 课表的「前沿楼」**：真机展开「前沿交叉大楼」看到它名下**只有两间**
  教室（`前沿交叉大楼105/119`；展开是完整的 —— 列表下一项直接是「唐山校区」）⇒
  课表那个「前沿楼238」**不在这栋楼里** ⇒ **没有证据说它们同栋，宁可不收**。
  （新收了 `前沿交叉大楼` 这个接口名，但别名里**没有**「前沿楼」。）
- **`甘棠A~D` / `信创楼-A` / `先进结构技术研究院` / `大学生活动中心` / `工业生态楼二期`**：
  它们**一栋都不在接口的良乡 30 栋里** ⇒ 空教室系统里没有它们的教室 ⇒
  自习推荐用不到它们的坐标。⇒ 把原来「教务叫法未核实」的**猜测**换成了
  **取证过的结论**（不再是「已知缺口」，只是「不归这个功能管」）。

### 🔴 `线上考试2` 曾被显示成「综合教学楼大楼B 2」

`roomParts` 会丢掉开头非字母数字的部分（因为接口**教室名用简称、楼名用全称**），
于是虚拟房 `线上考试2` 的「线上考试」四字被丢掉、只剩 `2` ⇒ 界面上成了
「综合教学楼大楼B 2」，**看着像一间真房间**，还进了推荐列表。

⇒ **房间号至少两位**，否则退回**原教室名**（显示成「综合教学楼大楼B 线上考试2」，
一眼能看出它是什么）。与 `floorOf` 同一个取向：那边也只认 3/4 位数字。

### 🔴 冷启动取到空候选后**不会自动重试**（真机取证）

21:09 的截图里卡片是「暂未查到空教室」，而**同一屏**的一卡通写着
「未登录，进详情页登录」⇒ 根因是**会话还没就绪**（四分钟后两者都正常了）。
而取数只在进组合时发生一次 ⇒ 那张卡会一直空着，直到用户自己去别处逛一圈
（把会话带起来）、或手动刷新、或切后台再回来（v1.11.6 才有的那条路）。

⇒ 空候选就排一次重试：**第 1 次 15 秒、第 2 次 30 秒，之后不再试** ——
空候选也可能是真的（那一节所有教室都有人），无限重试就是拿电池和流量打水漂。
策略抽成纯函数 `StudySpotLogic.retryDelayMillis`（有单测）。

### 🔧 OSM fixture 补上 `relation`

守卫「表里每条坐标都要落在 OSM 某栋建筑 2 格内」把 `良乡图书馆`、`前沿交叉大楼`
判成孤儿 —— 因为 fixture 当初**只查了 `way`**，而这两栋在 OSM 里是 `relation`
（我的坐标正是从 relation 拿的）。⇒ 查询语句改成 `nwr`，重拉成 **69 栋**
（66 way + 3 relation，多出一条用 relation 建模的「食堂」）。
⚠️ 这不是「守卫误报」，是 **fixture 本身不完整**。

### 验证

- 单测 **:data 312 条 0 失败**（+2：`房间号至少两位 不然退回原教室名`、`空候选才重试 且次数有限`）
- ✅ **已做证伪**（三处一起改坏，三条**各自**变红，失败信息都指向被破坏的那条规矩）：
  | 改坏什么 | 哪条红 | 失败信息 |
  |---|---|---|
  | 去掉 `工训楼` 别名 | `接口的 30 栋楼名都能认到对的地点` | `工训楼 → 期望「工程训练中心」，实际「认不出」` |
  | 房间号门槛放回 1 位 | `房间号至少两位 不然退回原教室名` | `expected:<[线上考试]2> but was:<[]2>` |
  | 重试不设上限 | `空候选才重试 且次数有限` | `expected null, but was:<15000>` |
- ⚠️ **真机未验**：这本版改动要装机才能看（尤其冷启动重试 —— 它是**间歇性**的，
  要撞上「会话没就绪」那一次才算验到）

## 2026-10-13 v1.11.6 「我」页自习卡片：切个后台回来，说的还是几分钟前的话

**没有新模块、没有新页面** ⇒ 只加补丁位。

### 🔴 卡片上那句话是「取数那一刻」渲染好的**字符串**

`Plan` 里存的是**文字**：「正在上 X」「空到 20:55」「空闲到明天」—— 全是按取数当时的
节次算好、渲染成串的。而重算只发生在**进组合**时（VM 的 `init`、切底栏来回重新进组合）：

| 路径 | 会重算吗 |
|---|---|
| 切底栏来回 | ✅ 会（重新进组合，`LaunchedEffect(Unit)` 重跑） |
| **切后台一会儿再回来** | ❌ **不会**（没离开组合，`LaunchedEffect(Unit)` 的 key 是 `Unit`，不随 resume 重跑） |

⇒ 第二条路上，卡片会继续说几分钟到几小时前的话（「空到 12:20」而现在已经 14 点）。

⚠️ 同族问题在**桌面组件**上修过（快照里不许存「有时效的断言」）。通律：
**缓存里别放与当前时间/节次相关的东西**。这里做不到零缓存（空教室要逐栋请求），
所以退一步：**在会变的那一刻重算**。

### 修法

1. `CampusServiceViewModel.refreshStudySpot()`：**只重算**自习建议，一卡通 / 校园网 / 借阅都不动。
   ⚠️ **不打网络** —— 10 分钟 TTL 内命中的是「楼 → 原始教室列表」缓存，重算只是读库 + 纯计算；
   过期了才真的逐栋请求（那也正是我们想要的）
2. 「我」页与详情页各自挂一个 `ON_RESUME` 观察者去调它。
   ⚠️ **两处都要挂**：它们是**两个不同的 ViewModel 实例**（详情页注册在外层 NavHost，
   卡片那一节在 `IndexScreen` 内层 NavHost 的 `Mine` 路由里）——
   顺手把详情页那句「与卡片**共用同一份** Plan」的**错注释**改正了
   （真正共享的是单例仓库的**原始教室缓存**）
3. **换不换、要不要把「换一个」的下标收回，判在纯函数 `StudySpotLogic.planUpdate`**
   （有单测）。两条规矩同一个取向：**宁可用略微过期的真话，也不要拿一次失败的取数把界面变差**：
   - **重算拿不到 ⇒ 什么都不动**。`null` 的含义是「连时间表都拿不到」，不是「以前那份错了」；
     把有内容的卡换成空白，正是 v1.11.2 修过的**卡片静默消失**
   - **候选从「有」变「空」⇒ 不动**。「取不到」与「真的没有」长得一模一样
     （网络失败 / 会话没就绪都给空列表）
   - 顺带修一个会硌人的小事：**数据没变就不收回下标** —— 否则用户停在候选第 3 条，
     切个后台回来被弹回第 1 条（数据没变，位置却没了）

### ⚠️ **没有**做「每分钟轮询」

真正的过时点是**节次边界**，而 resume 覆盖了用户能看到的绝大多数情况（停在同一页跨过
一整节是少数）；每分钟读一次库换不来对应的收益。真要做，判据也该是「**节次变了**」
而不是「时间过了」—— 判据要挂在真正被观察的对象上。

### 验证

- 单测 **:data 310 条 0 失败**（+1：`重算的落库规矩`）
- ✅ **已做证伪**：把 `planUpdate` 换成「天真版」（有新的就换、就收回下标）
  ⇒ `重算的落库规矩` **变红**，失败信息正好指向被破坏的那条规矩
  （候选从「有」变「空」却替换了）
- ⚠️ **真机未验**：断网/切后台的时效行为要装机才能看。⚠️ 与 v1.11.5 一起验

## 2026-10-13 v1.11.5 认楼：把「坐标表和现实脱节」变成一条会红的测试

**没有新模块、没有新页面** ⇒ 只加补丁位。

接 v1.11.4 那次自检的**下一环**。上一版修的是「别名表漏了接口真名
`综合教学楼大楼A/B`」这一个洞；这一版回答的是**它为什么会漏，以及怎么让它
不靠运气被发现** —— 因为同样的漏法还有下一批（见下面「已知缺口」）。

### 🔴 ① 「文萃楼圆形报告厅」认得出坐标，但**地点名报错**

`match("文萃楼圆形报告厅")` 命中的是别名「文萃楼」（3 字，是它的子串）⇒ 返回
**「文萃楼」**。它是文萃楼群里**独立的一栋**，不是楼群中心。

⚠️ 为什么一直没人发现：**坐标恰好同格**（两者都落在文萃楼群中心，
差 ≤1 格 = 31 米）⇒ 距离算出来是对的，**只有名字是错的**。
而旧守卫写的是 `assertTrue(names.filter { match(it) == null }.isEmpty())` ——
只查「不为 null」⇒ 这种错配**照样绿**（铁律 0.4：数字对、主语错）。

⇒ 给它单列一条（别名 `文萃楼圆形报告厅 / 圆形报告厅`，**绝不含「文萃楼」**，
否则会把整个文萃楼群吞掉）；守卫升级成**「必须认到对的地点」**：

```kotlin
"文萃楼圆形报告厅" to "文萃楼圆形报告厅"   // 以前只断言「不为 null」
"综合教学楼大楼A"   to "综合教学大楼"
"理科教学大楼"     to "理科教学楼"
```

### 🟠 ② 坐标表现在有**双向**守卫 —— 不再只靠人名记忆

以前只有「接口楼名 → 必须认出坐标」这一个方向，而**「表里缺了哪栋楼」永远发现不了**：
`综合教学楼大楼A/B` 就是这么漏了整个 v1.11.3 的。

这一版把**良乡校区的 OSM 建筑清单固化成 fixture**
（`data/src/test/resources/campus/osm-liangxiang-2026-10-13.json`，
2026-10-13 用 Overpass 按 `relation/12485117 北京理工大学良乡校区` 拉的
**全部 66 栋带名字建筑**，文件里存着**原始查询语句**，重跑即可更新）：

| 方向 | 断言 | 抓什么 |
|---|---|---|
| 一 | 表里每条良乡坐标都落在 OSM 某栋建筑 **2 格**（≈62 米）内 | **手编坐标** |
| 二 | OSM 里**每栋**建筑都在表内，或在 `EXEMPT` 里**写明理由** | **表里少了楼** |
| 三 | 与 OSM 同名的地点，坐标必须一致（**1 格**） | 两边各改一半的**漂移** |

⚠️ 容差是**实测出来的**，不是拍的：表里最差的一条正好是 1.0 格
（「文萃楼」是有意取的群中心、「学生服务中心」在 OSM 里叫「北京理工大学
学生服务中心」）⇒ 方向一留到 2 格避免因无关舍入而红；同名项实测**全是 0 格**，
所以方向三卡死在 1 格。

⚠️ `EXEMPT` 不是「关掉守卫」的开关：**每条都要写明为什么可以不管它**，
写「其他」等于把守卫关了。里面还专门留了**「是教学楼但教务叫法未核实」**一类 ——
那是**已知缺口**，不该被删掉。

**① 为什么固化成文件而不是在测试里手写清单**：手写就等于再抄一遍，抄错一个楼名
这条测试就跟着错（铁律 0.3：核验方法不对 ⇒ 得出假的否定结论）。
**② 为什么不做「表 → OSM」名字对应**：`文萃楼`/`理学楼` 是有意的聚合条目，
OSM 里没有同名建筑，按名字对会假红。

### 🟡 ③ 认不出的楼名现在会**自己冒出来**

`pickBuildings` 对 `CampusLocations.match(buildingName) == null` 的楼名打警告日志。
以前只能靠 UI dump 猜，而 **dump 只能看到屏幕上那十几行** ——
`综合教学楼大楼A/B` 正是「刚好没被 dump 到」的那两条。
⇒ 一次真机运行就能拿到全量未知楼名。

⚠️ 日志放在**提前 `return` 之前**：楼少的时候正是最想看到它的时候，
放后面等于「有数据才打印」。

### ⚠️ 已知缺口（明确记下来，别当成已支持）

OSM 里有、坐标表里**没有**，且**教务叫什么还没核实**的楼（都在 `EXEMPT` 里）：

```
甘棠A 甘棠B 甘棠C 甘棠D   信创楼-A   圆形教学楼   报告厅、演艺厅
大学生活动中心   先进结构技术研究院   工业生态楼二期
```

`甘棠A~D` 尤其可疑：OSM 标成 `building=university` 且 **10 层**。
核实办法就是上面那条日志（真机空教室页看楼列表）。
⇒ **没有凭猜补别名**：补了未必命中，还会让人以为已经支持了（铁律 0.7）。

### ⚠️ 这次**没有**覆盖到的：中关村校区

那份 OSM 清单只覆盖良乡 —— 因为良乡有干净的校区边界
（`relation/12485117`，`area()` 一框就只剩自己的楼）。

**中关村查不了**：代码注释里写的 `way 30748230` 拿去当 `area()` **查不到东西**
（实测 0 结果），只能退回外接框，而外接框里混着人大、北外、农科院、
人民教育出版社的楼（2026-10-13 实测 84 栋里一大半不是我们的）。
那种清单拿来当「必须有归宿」的标准只会逼人写一堆假豁免。
⇒ 中关村那 13 条坐标仍只有「地图页看起来落对了」这一层保障，**没有自动守卫**。

## 2026-10-13 v1.11.4 自习推荐：认楼别名补全 + 两处「文案与算法不同源」

**没有新模块、没有新页面** ⇒ 按 `docs/versioning.md` 只加补丁位。

全部来自 2026-10-13 上午的一次**代码自检**。每条都有真机证据或代码互证，不是猜的。

### 🔴 ① 坐标别名表缺接口真名 `综合教学楼大楼A/B` ⇒ 这栋楼永远算不出距离

真机证据（2026-10-13，良乡「空教室」页楼列表前 15 项）：

```
文萃楼 文萃楼B 文萃楼C 文萃楼E 文萃楼F 文萃楼G 文萃楼H 文萃楼I 文萃楼J 文萃楼L 文萃楼M
文萃楼圆形报告厅   综合教学楼大楼A   综合教学楼大楼B   理科教学大楼
```

`CampusLocations` 那条只收了 `综合教学大楼 / 综教 / 综教楼` —— **一个都不是
「综合教学楼大楼B」的子串**（真名多一个「楼」字）⇒ `match("综合教学楼大楼B")` 是 `null`：

1. `distanceOf` 拿不到坐标 ⇒ 这两栋楼**永远不给距离**（用户就坐在综教B 也一样）
2. `pickBuildings` 认不出「用户自己的楼」⇒ **永远不被优先** ——
   而 v1.11.3 那一版想修的正是这件事，对它**完全失效**

⚠️ **加重情节**：单测断言的却是 `match("综合教学大楼A")` —— 那个写法
**在真实数据里根本不存在**。测试全绿，真机上却一直是错的
（铁律 0.7：期望值按想当然写死，而「降级后看起来完全正常」）。
⚠️ 也说明 v1.11.3 真机验收时看到的「综合教学楼大楼B 排在第 3、4 位」**不代表它被认出来了** ——
那只是 `buildingFreeCount` 排序的结果，它当时一条距离都没有。

⇒ 别名补 `综合教学楼大楼`；单测期望值改成**真机真名**；新增回归守卫
`接口返回的楼名都能认出坐标`（清单就是上面那 15 个，认不出就红）。

### 🟠 ② `buildingOf` 只用前缀匹配，与同文件的注释自相矛盾

`DefaultStudySpotRepository.pickBuildings` 的注释里写着：

> 课表里写的是「理教楼406」，而接口给的楼名是「理科教学大楼」/「理科教学楼」，
> **前缀比对一对都认不出来**

而 `StudySpotLogic.buildingOf`（同一件事的另一处）**正是前缀比对** ⇒
楼级那条路（`rank` 的「同楼加成」）对「理教楼 / 综教」这些楼**从来没生效过**。

⇒ 改成两步：**先**最长前缀（最精确，能区分「文萃楼I」与「文萃楼」），
**认不出再走坐标表的别名**（比对「匹配到的地点名」而不是字符串）。

### 🟠 ③ 详情页副标题「离你多近」在无参考点时是空承诺

夜里（无参考点、又过了最后一节）`score()` **全是 0** ⇒ 排序退化成「这栋楼空几间」，
而副标题还写着「按能待多久、**离你多近**排的」—— 承诺了一个**不在场的依据**（铁律 0.4）。

⇒ 副标题按**是否真有距离**选：有距离说「按能待多久、离你多近排的」，
没有就说「按能待多久、这栋楼空几间排的」。
判据与文案**取自同一个字段**（`SpotOption.distance`），不会再各说各的。

### 🟠 ④ 卡片漏了「今天上完了」那一态，与详情页说法不一致

「正在上今天最后一节课」时（20:10–20:55 那一节）：详情页每行说 `空闲到明天`，
而卡片对**同一间**教室写 `（空到 20:55）` 或干脆不提 —— 同一份数据两种说法（铁律 0.1）。

⇒ 卡片的三态改成与 `SpotOption.title` / 详情页 `untilText` **同优先级**。

### 验证

- 单测 **908 条 0 失败**（+4 条：认楼两种叫法 / 副标题不提距离 / 卡片说空闲到明天 / 接口楼名能认坐标）
- ✅ **做过证伪**：把上述四处改回旧行为 ⇒ **这 4 条全部变红**（说明断言有牙，不是摆设）
- ⚠️ **真机未验**：出这一版时用户正在设备上玩游戏（**没去抢前台**），
  且这两条改动都要特定场景才显形（① 要有参考点才看得到距离；④ 要 20:55 后才看得到）

## 2026-10-12 v1.11.3 空闲态两处口径修正：说清「能待到什么时候」，别再按楼名拼音排

都是 22:29 那次空闲态**真机验证**挖出来的 —— 不是猜的。

### ① 当天课上完了 ⇒ 说「空闲到明天」，不再是含糊的「现在空着」

真机（22:29）看到的：

| 位置 | 写的 |
|---|---|
| 卡片 | `文萃楼B 129` + 副文案 `1 层 · 这栋楼还有 11 间` |
| 详情页每行 | **`现在空着`** |
| **空教室页**（同一间教室） | **`空闲到明天`** |

同一个事实、两个页面两种说法 —— 而且「现在空着」会让人以为**马上就得走**，
其实当天已经没有课了，能一直待下去。**等于把有用的信息白白丢掉。**

根因：过了作息表最后一节时 `sectionFor` 返回 `null` ⇒ `freeUntilTime` 返回 `null`
⇒ 落到「现在空着」。但**「没有当前节次」不等于不知道** —— 恰恰相反，
它意味着**今天不会再有课占用这间教室**，是一个更明确的结论。

⇒ 新增 `isDayOver(table, at)`（`at` 已过最后一节的**结束时刻**），
由 `SpotOption.dayOver` **单独携带** —— 不塞进 `untilAt`（那个字段按约定只放钟点，
「算不出」与「有更强结论」是两件事，塞一起迟早有一个调用方用错）。
文案 `DAY_OVER_TEXT = "空闲到明天"` 与空教室页**保持同一口径**。

三态优先级固定（卡片标题与详情页 `untilText` 一致）：
`今天上完了（空闲到明天）` > `算得出钟点（空到 20:55）` > `现在空着（只说当前状态，不编钟点）`

### ② 并列时按「这栋楼空几间」排，不再落到楼名字典序

真机（22:29）的 8 个候选是 **文萃楼B / C / E / F** —— 按拼音排出来的。
⚠️ **用户课表里的文萃楼I 反而进不了前 8。**

根因：晚上没有参考点（距下课 4.7 小时 > 90 分钟窗口）、又过了最后一节
⇒ `score` 与 `freeSectionsAhead` **全是 0** ⇒ 排序直接落到 `.thenBy { buildingName }`。

⇒ 在楼名之前插一条 `.thenByDescending { buildingFreeCount }`：
**这栋楼空着几间**是真信息（空得多的楼，真走过去更可能有位子）。
有参考点时打分本身就分得开，这条只在**并列**时兜底、不会喧宾夺主（单测钉住了这点）。

⚠️ 顺带确认：楼级那条 `rank`（**组件**用）主排序键本来就是「空教室多的在前」，
**没有**这个退化 ⇒ 不用动，而且两边口径因此是一致的。

### 验证

- 单测 **904 条 0 失败**（900 + 新增 4 条）
- ⚠️ 按铁律 0.⑤ **做了证伪**：把两处改回旧行为，新增 4 条里 **3 条变红**
  （第 4 条「有参考点时仍然是打分高的优先」是守卫测试，两态都绿 —— 符合设计）
- ✅ **② 已在真机验过**（10-13 00:2x，`versionCode 85`）。装包后：
  卡片 `理科教学大楼 501，空到 20:55` / `5 层 · 这栋楼还有 26 间` / `1/8`；
  详情页 8 行按「这栋楼还有 N 间」**严格降序 26 → 15 → 11 → 7**：
  `理科教学大楼 501/502`、`综合教学楼大楼B 2/B203`、`文萃楼C 501b/501d`、`文萃楼H 124/125`。
  ⇒ 不再按楼名拼音排；**排在最前的正是用户课表里的两栋楼**（理教楼 / 综教B）。
  「换一个」本地切换正常（`1/8` → `2/8`，1 秒内）。取证
  `.workbuddy/screenshots/v113-验收-2026-10-13/`
- ⚠️ **① 仍未上真机**：出包那会儿设备 USB 整段掉线（`adb devices` 空、
  `kill-server`/`start-server` 都救不回），后来虽然回来了，但**时间已经过了午夜**。
  ⚠️ `isDayOver` 是**拿时钟比作息表最后一节的结束时刻（20:55）** ⇒
  **过了午夜会自动变回 false**，那时改说「空到 20:55」（新那一天的，也是对的）。
   ⇒ **要看到「空闲到明天」这四个字，必须在当天 20:55 之后、午夜之前** ——
  这次正好卡在窗外（实测 00:2x 是「空到 20:55」，与预期一致，但那验的是**中间那一态**不是 ① ）

### 顺带发现（未处理，都不是阻塞）

- 详情页副标题固定写「按能待多久、**离你多近**排的」，但无参考点时（晚上 / 凌晨）
  距离根本没参与排序 ⇒ 这句承诺了一个不在场的依据（铁律 0.4 那一类问题）
- 候选里出现 `综合教学楼大楼B 2`（房间号被切出成 `2`）—— 服务端给的教室名
  `综合教学楼大楼B2` 本身就是这个写法，按「**原样展示、不做类型推断**」的约定没动

## 2026-10-12 v1.11.2 修掉「空闲态取不到空教室时整张卡静默消失」

### 缺陷：那一块变成空白，而不是一句话

真机抓到的（`空闲态` 验证那一轮，22:29 前后）：

**第一次进「我」页时，「现在去哪儿自习」整张卡不存在** —— 页面看起来完全正常，就是少了一块。
点右上角「刷新」也不恢复；`am force-stop` + 重启进程后才出现。
（`.workbuddy/screenshots/空闲态-2026-10-12/02-我页-卡片缺失.png` 是缺失态，
`03-我页-空闲态卡片.png` 是恢复后。）

三段代码各退一步，合起来就是「什么都不显示」：

| 层 | 代码 | 后果 |
|---|---|---|
| 逻辑 | `Plan.hasContent`：`FREE_ROOM -> options.isNotEmpty()` | 「没有候选」被当成了「不许显示」 |
| ViewModel | `plan ?.takeIf { it.hasContent }` | 变成 `null` |
| 界面 | `if (current == null) { …; return }` | 那一块什么都不画 |

⚠️ **与「有课」时不一致**：有课时哪怕候选取不到，也会显示课程行 + 「下课后暂未查到空教室」；
空闲态却彻底消失 —— 用户**分不清「没查到数据」和「功能坏了」**。

⚠️⚠️ **最讽刺的一点**：详情页其实**早就写好**了空闲态兜底
`NO_CANDIDATE_HINT_NOW = "暂未查到空教室"`，但详情页**唯一的入口就是这张卡**
（`UserScreen.kt` 是全仓唯一一处 `navigate(NavDest.StudySpot)`）⇒ 那段兜底**永远够不着**。
设计本来就要有个可见降级，被上一层的静默 `return` 吃掉了。

### 修法：「能不能显示」与「有没有候选」拆成两件事

- `Plan.hasContent`：空闲态改为**恒为 `true`**（注释里钉死「别改回 `options.isNotEmpty()`」）
- `studySpotCardOf`：无候选时**照样出卡** —— 标题「现在没课」（确知的），
  副文案「暂未查到空教室」（**只声明没查到，不声明没有空教室**：只看了前 `MAX_BUILDINGS` 栋）
- 抽 `FREE_HEADLINE = "现在没课"`，卡片与详情页 headline **共用一份**
  （两处各写一个字面量迟早漂移）

原来那条**把缺陷当成正确行为**的单测（`没有任何候选时不显示卡片`）已改成反向断言。

### 验证

- 单测 **900 条 0 失败**（898 − 1 + 3）
- ⚠️ 按铁律 0.⑤ **做了证伪**：把两处改回旧行为，新增 3 条里**有 2 条变红**
  （第 3 条测的是详情页本来就有、只是够不着的兜底，两态都绿 —— 与根因分析一致）
- 真机（`versionCode 84`，`versionName 1.11.2`）：**正常路径回归通过** —— 联网时卡片照常出候选
  （`文萃楼B 129` / `1/8` / `换一个`）
- ⚠️ **「取不到时候选为空时是否真的显示」这一环没能上真机验，不得当成已验**。
  可信度目前来自：单测 + 证伪 + 「界面渲染那条路一行没改」的代码论证

#### 为什么最后一环难验（记下来，省得下回再走一遍）

要造出「`options` 为空、但页面本身加载成功」这个前提：

| 办法 | 结果 |
|---|---|
| **整机断网**（`svc wifi disable` + `svc data disable`，已实测） | ❌ **隔离不出来**：页面级加载先失败，整页被替换成「加载失败了Orz」，自习区块根本没机会渲染 |
| **切到别的校区**（想让 `getBuildingInfos` 返回空） | ❌ 不可行：7 个校区**没有一个是 0 栋楼**（良乡 30 / 唐山 1 / 中关村 20 / 珠海 7 / 西山 1 / 未归类 1 / 嘉兴 3 栋）。而且切换需要「点校区=展开、点楼=选择」，还原成「良乡 · 默认」没把握 ⇒ 放弃 |
| **退出登录**（会话失效正是 22:25 的真因） | ⛔ 不走：登录占一次 CAS 额度，项目纪律禁止为验证反复登出登入 |

⇒ **22:25 那次的真因是「会话没就绪」，不是网络问题** —— 当时一卡通显示「未登录」，
重启进程后才变成 `¥29.97`；网络一直是通的。所以「断网」天然模拟不了它。

**下次要补这一环，最省事的是：让设备放一阵子等会话自然过期，再进「我」页看一眼。**

## 2026-10-12 v1.11.1 精选到「教室」，并接上真实的校园距离

> ⚠️ **版本号本来是 `1.12.0`，收敛回 `1.11.1`。** 理由：这一版**没新增 Gradle 模块、
> 也没新增用户能看见的页面**（还是同一张卡片 + 同一个详情页，只是把内容做深了），
> 按 [`docs/versioning.md`](docs/versioning.md) 只算**补丁**。
> 用户指出「别每次出一个包就提一次次版本号」——今天已经出过 `1.11.0` 了，
> 同一天连提两次「次」正是这条规则要防的事。
> `versionCode` 保持 `83`（`1.12.0` 从未推过 / 打过 tag，等于不存在），
> 所以计数器读作 `82 → 83` 依然单调。

用户的原话：「是不是最好精选到教室，因为很多情况下学生更看重教室而非某个楼……
还需要展现出教室的性质，比如接下来可用于自习的空闲时长、离当前上课（或下节课）教室的距离、
教室的楼层高低等等」。

### ① 地基：校园坐标表下沉到 data 层

**「距离」原来根本算不了** —— 但坐标一直都在：`features/map/CampusPlaces.kt` 里有
26 栋良乡楼的真实坐标（OSM Overpass 拉的，2026-09-28）。问题是它住在 `features`，
而推荐逻辑住在 `data`，**`data` 不能依赖 `features`**。

⇒ 下沉成 `data/school/CampusLocations.kt`（表 + `normalize`/`match` + 直线距离 + 分档），
`CampusPlaces` 改成**引用**它，只留地图页特有的 `SCALE` 与 `MapCampus` 换算。
**只此一份，不会再出现两张会漂移的表。**

#### ⚠️⚠️ 但距离的精度只到约 31 米一格

存的是六位小数 ⇒ 归一化坐标 1 个最小单位 ≈ 31 米（良乡纬度）。实测：

| | |
|---|---|
| 文萃楼I → 文萃楼H | 31 m |
| 文萃楼I → 文萃楼K | 31 m |
| 文萃楼I → 文萃楼M | 31 m |

这三栋**并不重合**，只是被舍入到同一个格子。⇒ **只给档位、不给米数**：

`同一栋楼` / `紧挨着(≤80m)` / `隔一段路(≤400m)` / `在另一片`（>400m）

⚠️ 「同一栋楼」的阈值取 **40 米**而不是 0：文萃楼H 与 I 算出来就是 31 米，
它们是**同一栋楼的不同翼**，用 0 会判成「不同的楼、紧挨着」。

⚠️ 文案必须带**主语**（「就在**你下节课**那栋楼」）—— 只说「就在隔壁」用户不知道跟哪儿比。
⚠️ 参考点只取两种情况：**正在上/马上要上的课**、**90 分钟内刚下课**。
其余一律不给距离（晚上 9 点在宿舍，算「离上午上课的理教楼多远」毫无意义）。

### ② 精选到教室

| 改动 | 说明 |
|---|---|
| `RoomFree` | 每间教室的真实事实（教室名 / 楼层 / **自己**连续空几节 / 这栋楼还有几间） |
| `rankRooms` | 硬门槛 → 打分 → **同楼限流** |
| `MIN_FREE_SECTIONS = 2` | 空 1 节 = 坐下就该走。⚠️ **只挡「知道它空得短」的**；`0`（算不出来）不挡 |
| `MAX_ROOMS_PER_BUILDING = 2` | 不限的话文萃楼C 一家刷满列表，用户没法比楼之间 |
| 打分 | `min(能空节数, 4) + 同楼2 + 紧挨着1` —— 封顶是因为空 8 节和空 6 节差不多 |
| `roomLabelOf` / `roomKindOf` | 教室名 → 房间号（`501a`，字母是号的一部分）+ 房间名后缀（**原样**，不推断类型） |

卡片标题从「文萃楼C现在有 10 间空教室」变成「**文萃楼C 501a，空到 20:55**」——
「能待多久」终于有了**准确的主语**（楼级只能取各间最大，措辞得绕成「有教室空到…」）。

⚠️ `freeUntilTime` 只返回**钟点**，整句话由调用方按「它在说哪一级」拼 ——
措辞塞进函数里，迟早有一个调用方把主语说错。

### ③ 顺手把「只拉前 8 栋」的缺口补上

⚠️ **这一条是真机证据逼出来的**：2026-10-12 实测，良乡服务端顺序的**前 8 栋恰好全是「文萃楼\*」**
⇒ 综教A/B、理科楼、前沿楼**永远进不了候选**。当天的原话级证据：

- 14:22 用户**正坐在综教B301**，推荐里一条综教都没有
- 15:13 下一节课在**理教楼406**，7 个候选仍然全是文萃楼

⇒ 两条改动：**用户自己课表里出现过的楼排在最前** + 上限 8 → [16]。
并加了一行计时日志（`StudySpot` 标签）——**先能看见耗时，才敢调这个数**。

### ④ 装上真机后又抓出三处

**a. `1/27` —— 同楼限流管不住「楼多」**

放宽到 16 栋之后，候选涨到 27 个：「换一个」要按 27 次，没人会按。
⇒ 再兜一道**总数上限** `MAX_ROOM_CANDIDATES = 8`。

**b. 用户自己正在上课的楼，反而进不了候选**

`pickBuildings` 原本用**字符串前缀**判断「这栋楼是不是用户自己的」：
课表写的是「理教楼406」，而接口给的楼名是「**理科教学大楼**」/「理科教学楼」——
**一对都认不出来**。结果：用户正在理科教学楼里坐着，推荐里一间它的教室都没有。
⇒ 改走**坐标表的别名匹配**（那是唯一认得全两边的地方），
并给 `理科教学楼` 补上 `理科教学大楼`（空教室接口里的写法，真机上排在第 15 位）。

**c. 教室名用简称、楼名用全称 ⇒ 房间号解析不出来、楼名说两遍**

真机卡片上出现了 `去理科教学大楼 理教楼203 … 2 层 · 理教楼203`：
接口的教室名是「理教楼203」（简称），楼名是「理科教学大楼」（全称），
`startsWith(楼名)` 不成立 ⇒ 房间号没切出来，
而且**整串被当成了「房间名后缀」**（详情行里又说一遍）。

⇒ 解析规则补一条：**先丢掉开头不是英文/数字的部分，再取第一段英文/数字**。
`理教楼203` + `理科教学大楼` → 房间号 `203`；`综教B301` + `综合教学大楼` → `B301` ✓

⚠️ 三处**全是真机抓的**，单测一条都抓不到 —— 因为它们都是
「我以为数据长这样，而真机数据长那样」。这就是为什么每改完必须装机看一遍。

### 组件那一侧**一行没改**

`suggest()` 恢复成独立的**楼级**实现（不再绕 `planOf`）。理由写进注释了：
组件 30 分钟才真刷一次，「文萃楼C 501a 空着」比「文萃楼C 有空教室」细得多，
**过期时更容易误导**（用户按它跑到 501a，门开着但里面在上课）。
⇒ App 内给到教室，组件只说哪栋楼。

### 验证

- 单测 **898 条 0 失败**（v1.11.0 基线 883 + 新增 15 条）
- 真机（`PDNP05J000120402`，`versionCode 83`）实测卡片：
  `正在上开源软件开发（理教楼406）` / `17:40 下课后 · 去理科教学大楼 203（空到 20:55）·
  就在你现在上课那栋楼 · 2 层 · 这栋楼还有 19 间` / `1/8`
  —— ③b 与 ③c 两个 bug 的修复都在这一行里得到确认（用户自己的楼排第一、房间号切出来了）
- 详情页实测：8 行教室候选，**用户自己那两间排在最前**，同楼不超过 2 间

### 全是雏形（明确没做的）

- **教室性质**：`ClassroomInfo` 只有「教室名 + 占用节次」两个字段 ⇒
  **座位数 / 插座 / 空调 / 安静度 / 是否可预约全都没有**。能给的只有
  「时间性质（能坐多久）」+「位置性质（在哪、几层、多远）」+ 名字里偶尔出现的房间名后缀
- **步行时间/路线**：没有路网，只有直线距离
- **GPS 定位**：不做（权限 + 隐私），参考点是「上一节/下节课的楼」这个代理

## 2026-10-12 v1.11.0 「现在去哪儿自习」从「一个答案」改成「一排候选」（雏形）

起因：用户说「找空教室的时候可以加一个随机重选，就是换一个空教室位置之类」。
顺着这条线查下去，发现**真正该改的不是随机**，而是「只给唯一最优」这件事本身。

### 为什么不做随机

`StudySpotLogic.suggest` 原本是 `maxByOrNull { freeCount }` —— **确定性**，
所以用户看到的是「每次都同一栋楼」。但**随机换是错的**：
30 栋楼里随机一下多半命中更远的、或只剩 1 间的，点一下「换一个」结果更糟，
这个交互会反噬信任。⇒ 改成**排好序的候选列表**，「换一个」= 顺序切换。

### 改成什么

| 改动 | 说明 |
|---|---|
| `Candidate` + `groupByBuilding` | 服务端给的是**逐层**条目；先聚到**楼**这一级再排序（否则同一栋楼的两层会互相抢位置） |
| `rank` | 空教室数降序 + 「上一节就在这栋楼」加成；并列时按楼名（**保证确定性**，输入来自并发请求） |
| `SAME_BUILDING_BONUS = 3` | 加成**刻意只值 3 间** —— 太大会出现「近但只剩 2 间」压过「远但有 12 间」 |
| `recentClassroomOf` | 位置代理：上一节课的教室。**有 90 分钟窗口**，超了就不做这次推断 |
| `freeSectionsAhead` + `freeUntilText` | 「能待多久」：同一间教室从到达时刻起连续空几节的**最大值** |
| `Plan` / `SpotOption` / `studySpotCardOf` | 文案在取数时**渲染好**，界面只按下标取一条 ⇒「换一个」纯本地，不打网络 |
| App 卡片 | 底部加「N/M + 换一个」；第二行给「上一节在X上课 / 各层分布 / 能待多久」 |

### ⚠️ 三处「差点又说假话」，都在真机上抓的

**① 标题里的名字与数字必须同范围**

聚到楼级后，如果还写「文萃楼I 3 楼现在有 20 间空教室」，那个 20 是**整栋楼**的数。
⇒ 只有一层有空时才点名楼层，多层只说楼名，楼层分布放副文案里。

**② 「能待多久」的主语不能是楼**

这个数的来源是**各间教室里连续空得最久的那个房间**，保证的只是「至少有 1 间能坐到底」。
写成「（这栋楼）至少空到 20:55」就是另一句话（而且多半是假的）。
⇒ 措辞改成「**有教室**空到 20:55」。同一份数据换主语，正确性就变了。

**③ 上课中要按「到达时刻」算，不能按「现在」**

空教室是**按节次**算的，而正在上课的人**到不了** —— 拿「现在这一节」的数说
「下课后去文萃楼F（9 间空）」，那 9 间是**现在**的；12:25 人到了，第 6 节的课已经排上。
⇒ 新增 `arriveAtOf`：上课中传**下课钟点**，其余传当下。标题、数量、时长说的才是同一时刻的事。

### 顺带修掉一个真 bug：缓存跨了节次

原实现缓存的是**已经按当前节次筛好的** `List<BuildingFree>`，TTL 10 分钟。
⇒ 09:55 算出的空闲教室，10:05（已换一节）还是那一份 —— **界面在说上一节课的空闲情况**，
而它看起来完全正常。「现在有没有课」不缓存是同一个道理，当时只想到了那一半。

现改为缓存 `getClassroomInfos` 的**原始返回**（与「现在几点」无关），
**节次筛选每次现算**。既省掉网络，又不会因为跨了课间而说谎；
顺带让「按到达时刻算」变成零成本（不用再打一轮请求）。

### 组件那一侧

`StudySpotSnapshot` 的内容与 `SCHEMA` **都不用动**（仍只存「哪栋楼有空教室」那半句）。
`suggest()` 保留为兼容入口、内部走 `planOf` ⇒ **排序改进对组件自动生效**，
组件那条路一行没改。

### 验证

- 单测 **883 条 0 失败**（v1.10.0 基线 870 + 新增 13 条）
- 真机（`PDNP05J000120402`）实测：卡片显示「正在上操作系统（文萃楼I404） /
  12:20 下课后 · 去文萃楼C（14 间空）· 5 层 6 间 · 8 层 3 间 · 7 层 2 间 / 1/6」；
  点「换一个」**1 秒内**切到 `2/6` 且内容变成文萃楼F —— 确认是本地切换，没有等网络

**④ 取数整体失败会被静默降级成「没有候选」（装机后真机抓的）**

装完 v1.11.0 第一次点进「我」页，卡片只剩两行：

```
正在上计算机系统导论（综教B301）
地点：综教B301
```

看着「正常」，其实**候选池是空的** —— 去「空教室」页一查，**同一栋楼空着 9 间**。
即逐栋拉空教室**全部失败**（装机后立刻拉、会话还没就绪），而这条失败路径
被 `runCatching{}.getOrNull()` 吞掉，结果和「真的全空」长得一模一样。

⇒ 两处修：
1. 副文案**不许把标题里已有的教室再说一遍**；没有候选时明说「下课后暂未查到空教室」——
   只声明「我没查到」，**不声明「没有空教室」**（只看了前 8 栋，我们并不知道）
2. `getClassroomInfos` **返回空列表也算失败**：真实教学楼不会一间教室都没有，
   拿到空列表基本就是会话没就绪。不挡的话会被当成「这栋楼 0 间空闲」**缓存 10 分钟**，
   表现是「整块推荐消失」，而界面看起来完全正常。

⚠️ 这条正是「**降级后看起来也正常 = 假通过**」那条铁律的实例：单测全绿、
界面不报错、数字照样有理有据 —— 只有拿真机原始数据当场对照才发现是假的。

### 加一个详情页（`NavDest.StudySpot`）

卡片上只能显示一条（位置金贵），而「换一个」是顺序切换 —— 想同时比较几处、
想看清「各层空几间 / 能待到几点」，那两行装不下 ⇒ 点卡片进详情页。

- 详情页把**整排候选**摊开：地点 + 空教室数 + 各层分布 + 能待到几点 + 「推荐」标记
- 底部一个动作键 → `打开空教室页` / `打开课表` / `打开座位页`
- ⚠️ **与卡片共用同一份 `Plan`**（`detailOf` 只做渲染，不重算任何数字）——
  两边各算一遍迟早对不上，而「同一个功能两个地方说法不同」是最难解释的 bug
  ⇒ 单测直接断言「行里的地点+数量拼起来 == 卡片标题」
- ⚠️ 跳转实现只有一份（`openStudySpotTarget`）：卡片在「有预约」时也走它
  （那一类没有候选可看，进详情页只是绕路）
- ⚠️⚠️ **详情页底部的动作键不能直接发 `GotoRequest`**：`GotoRequest.route` 的
  **唯一消费方是 `IndexScreen`**，而详情页是**顶层路由** —— 详情页在前台时
  `IndexScreen` 根本没在组合，请求发出去**没人消费**。
  真机实测就是：点「打开课表」**页面纹丝不动**（不报错、不排队，就是没反应）。
  ⇒ 先 `popBackStack()` 退回到有 `IndexScreen` 的那一层再发请求
  （`LaunchedEffect` 以 `pendingGoto` 为 key，两种先后顺序都成立）。
  **这个 bug 单测抓不到，只有真机点一下才看得见。**

### 按我的判断定的几件事

| 问题 | 结论 | 理由 |
|---|---|---|
| 「有教室空到 20:55」留不留 | **留** | 它回答「能坐多久」——两栋楼空教室数差不多时，这就是决定性的那一条 |
| 「12:20 下课后（10 间空）」算得偏保守 | **保持** | 按的是**下课后第一节**的占用；课间其实更多，但自习看的是这一节开始之后 ⇒ 保守值是对的方向 |
| `MAX_BUILDINGS = 8` 放宽 | **本次不动** | 良乡校园内一次要发 9 个请求、约 4 秒；拉到 30 栋大约是 5 轮，按现有耗时推算要 15~20 秒 ⇒ **先实测再动**，不能盲改（详见下） |

### 还是个雏形（明确没做的）

- **`MAX_BUILDINGS = 8`**：良乡 30 栋里只看前 8 栋。放宽要实测服务端压力与耗时，**本次没动**
- **未来时段推荐**（「我 14:00 想去自习，去哪」）：推论会随调休/临时调课失效，且与组件
  「不存有时效断言」的红线冲突 ⇒ 只能放 App 内，且措辞要软。**未做**
- **座位预约分支**仍是 `null`（解析格式在 `features:seat`，data 层拿不到）⇒「有预约」不可达

## 2026-10-12 v1.10.0 组件补上第 5 个页签槽位 + 自习页四处「界面说假话」

用户装上 v1.9.54 后反馈：**桌面组件还是 4 页，没看到「自习」**。

### 根因：加新页要改**三个**地方，我只改了一个

| 位置 | v1.9.54 时 | 说明 |
|---|---|---|
| `PageKind` 枚举 | ✅ 加了 `STUDY` | 页数与顺序 |
| `widget_root.xml` 的 `tab_N` 槽位 | ❌ 只有 4 个 | RemoteViews 的页签是**静态槽位** |
| `WidgetViews.TAB_IDS` | ❌ 只有 4 个 id | 代码按这个数组画页签 |

`renderTabs` 是 `TAB_IDS.forEachIndexed` —— **只画数组里的那几个槽位**，
所以第 5 页在逻辑上存在（单测也过），但**永远没有人去画它**。
⚠️ 三处之间**没有编译期耦合**：只改枚举照样编译得过、单测也全绿。

### 为什么单测没抓住

`build 固定返回五页且顺序为…` 只断言**逻辑层**返回 5 页（确实返回了 5 页），
而漏的是**渲染层**。这正是「命中对了不代表展示对了」。
RemoteViews 不能动态加子 View（`addView` 要 API 31+，minSdk 26 用不了），
页签只能是静态槽位 ⇒ 这个坑会**反复**出现，所以补一条守卫。

### 修法

1. `widget_root.xml` 加 `tab_4`；`WidgetViews.TAB_IDS` 补 `R.id.tab_4`
2. `renderTabs` 顺手处理「槽位多于页数」：多余槽位 `GONE`
   （否则将来某版少出一页，会留下一个**有底色的空页签**）
3. **新增单测 `WidgetTabSlotTest`**：同时数布局里的 `tab_N` 和 `TAB_IDS` 里的 id，
   断言两者**个数都等于 `PageKind.entries.size`**，且**指向同一批 id**
   （只数个数会漏「个数对但两边 id 不同」）
   - ⚠️ 为什么读源码文本而不引用 `R.id`：变化点就在这两处**文本**里；而 id 名写错编译期就报错
     ⇒ 这条补的正是**编译管不到**的那一段
   - ⚠️ **守卫已按铁律证伪**：拿旧内容（4 槽位）跑同一套断言 → **两处都红**；新内容 → 绿

### 版本号：这次按新规则提「次」

`1.10.0` 不是「修个 bug 就跳大版本」—— 是因为「自习」本身就是**新增功能区**，
按 [`docs/versioning.md`](docs/versioning.md) 该提「次」，`1.9.54` 那次是漏了。
本次是新规则第一次生效。

### 顺带揪出来的三个问题（都在同一个页上，一起修）

补完页签后真机逐个点，又发现三处 —— 都属「**界面在说假话**」那一类：

**① 课间会说「正在上 X」**（功能本身就是错的）

`currentCourseOf` 早先用 `sectionFor` 的**节次号**判「正在上」，而 `sectionFor` 在课间
返回的是**下一节**（空教室占用判定需要这个语义）⇒ 9:40-10:00 的课间，
10:00 那节课会被判成「正在上」—— **人还在路上，界面已经在说正在上**。
⇒ 改成按**真实钟点**判：`now` 落在 `[开始, 结束]` 内才算「正在上」；
「马上要上」另按距开课的分钟数判（窗口仍是 10 分钟）。

⚠️ 这个 bug 是**新写的单测抓出来的，而第一版期望值我也写错了** ——
跑红之后才发现错的是代码不是断言。这正是「单测期望值必须对着真实行为核对」。

**② 「正在上什么」不能存快照 —— 会变成几小时后的一句假话**

组件真刷数据靠 **30 分钟**的周期任务（Doze 下会被拖到几小时），重绘只读快照。
而「正在上操作系统」是**有时效的断言** ⇒ 晚上点开会显示上午在上什么。
⇒ 拆开：**「正在上什么」在本地就能算**（课表 + 时间表 + 教学调整），
改为**每次重绘现算**，且取消 `coarseTitle` 上课中那一支（不再把「正在上 X」写进快照）；
快照**只留「哪栋楼有空教室」这一半**（它才需要网络）。
措辞抽成 `StudySpotLogic.courseLine()` **一份实现**，App 内那张卡与组件共用。

**③ 快照没有版本标记 ⇒ 同一句话显示了两遍**

②改了快照内容的**语义**，而快照没换版本 ⇒ 新版把旧版写下的「正在上操作系统（文萃楼I404）」
当成「哪栋楼有空教室」那句显示，**自习页同一句话出现两遍**（真机实测抓到的）。
⇒ 给快照加 `SCHEMA` 版本：**改「存的什么意思」就必须 +1**，对不上就当作「没有」。
同时加**过期不采信**（`FRESH_MS = 45 分钟`，1.5 倍于刷新间隔）——
「XX**现在**有空教室」同样是有时效的断言。

### 验证

- 全量 **870 条 0 失败**（857 → 870：新增守卫 1 + 快照新鲜度/格式 6 + 课间与措辞 5 +
  组件现算与放假 2，并修掉 1 条我自己写错的期望值）
- 真机（v1.10.0，设备端 md5 与本地一致）：
  桌面组件页签 **课程 / DDL / 动态 / 座位 / 自习 / 刷新** 六个都在，
  点「自习」显示 **`正在上操作系统（文萃楼I404）`**（本地现算，只有一行、无重复）
- ⚠️ 守卫已按铁律**证伪**：拿旧内容（4 槽位）跑同一套断言 → 两处都红

## 2026-10-12 v1.9.54 「现在去哪儿自习」

路线图 B4。用户从候选中选了它，并定了两件事：
**位置两个都做、粒度分开** + **App 内要精确到楼层和数量**。

### 它说什么

按顺序判断，越靠前越优先（否则会出现「你正在上课，我却推荐你去空教室」）：

1. 现在 / 10 分钟内有课 → 说上课地点（副文案顺带说下课后哪有空教室）
2. 有进行中或 1 小时内的座位预约 → 说预约位置
3. 否则 → 推荐**当前时段空闲最多**的那个「楼 + 楼层」
4. **取不到数据 → 整张卡不显示**（不给瞎建议，与提醒那套「取不到宁可不发」同一原则）

### 三个不显眼但要紧的判定

- `busyTimeStr` 是**占用节次的逗号列表**（如 `1,2,5,6`），**null / 空 = 全天空闲**
  —— 不是「数据缺失」，这是服务端构造时定好的。
- **课间取「下一节」而不是当空闲**：课间十分钟推荐人去自习，坐下就该上课了。
- **楼层从教室名解析**：去掉楼名后取**第一段连续数字**（3 位取首位、4 位取前两位），
  解析不出来就不给楼层（绝不硬猜）。

### 真机联调揪出来的三个问题（都已修）

**① 楼层从来没显示过 —— 解析规则对真实教室名失效**

真机教室名长这样：`文萃楼H125良乡二号机房`（房间号后面还挂着**房间名**）。
原实现取的是「末尾那串数字」⇒ 末尾是「机房」二字 ⇒ 一律解析成 `null`
⇒ 承诺的「精确到楼层」等于没实现，而界面只是少显示一段字，**看不出是 bug**。
改为取**第一段**数字。样例来自真机空教室页实测，不是猜的。

**② 卡片要十几秒才出现，期间毫无反馈**

空教室必须**逐栋**请求，8 栋**串行** ⇒ 10~15 秒。表现成「进页面什么都不显示，
过一会儿突然冒出一张卡」——用户会以为功能坏了（座位页栽过同一个坑）。
改为**并发拉**（与「空教室」页 `refreshAllClassroomInfo` 的做法一致），
并加一张「正在找空教室…」占位卡，保证**取值期间永远有反馈**。
⚠️ 并发结果用 `awaitAll` 收，**不往共享 list 里写**（并发写顺序与结果都不确定）。

**③ 卡片不能点**

「空教室」不是 `NavDest` 路由，而是课表页里的**子页签** ⇒ 不能走
`mainController.navigate(...)`。改走 `GotoRequest` + `ScheduleTabs` 下标
（＝桌面组件点条目那条路）：`IndexScreen` 消费 route 切底栏页，
`ScheduleScreen` 消费 tab 切子页签。
三种建议各去各的地方：空教室 → 「空教室」子页签；正在上课 → 课表页；有预约 → 座位页。
⚠️ `GotoRequest` 的 route 必须取 `toPageData().value`（`"schedule"`），
**不是** `PageShowOnNav.Schedule.toString()`（那是 NavHost 内部用的另一套）。

### ⚠️ 组件那份刻意不给数字

组件**重绘不打网络**（铁律），所以「12 间空教室」这种数字可能是几小时前的，
写上去就是在骗人 ⇒ 组件只说「文萃楼I现在有空教室」，数字留给 App 内那张卡
（现拉现算）。为此组件侧是**只在真正取数时算一次、结果存快照**，重绘只读快照。

### 顺带：把两处重复逻辑下沉到 data 层

`effectiveWeekday` 与 `weekOf` 此前在 `NotifyLogic` / `WidgetLogic` 各有一份
（后者两份实现还完全一致）。自习建议也要用 ⇒ 下沉为 `CourseWeekdayLogic`，
两边改为委托。**没有顺手改课表页那一份**（收敛是另一件事，已在文档注明）。

### 已知未完成

- **座位预约分支传的是 null**：解析格式在 `features:seat`，`features:user` 与
  data 层都依赖不到（`SeatWidgetSnapshot` 又在 widget 模块内）。分支本身已实现且有单测
  ⇒ 所以「有预约」这条路目前点不出来，要先把预约数据接进来

### 验证

- 新增 15 条单测（自习逻辑 14 + 组件自习页 1），全量 **857 条 0 失败**
- 教室名格式是真机空教室页实测（`文萃楼H125良乡二号机房` / `文萃楼I101`），不是猜的


## 2026-10-11 v1.9.52 一卡通/图书馆/延河课堂：登录一次就该自动可用

用户问：「登录 BIT101 会同时登录所有可登录的部分吗？别让用户多次验证。」

答是**不会**，而且有真机证据：BIT101 已登录、课表正常，但一卡通显示
「未登录，点下方登录一卡通」——用户得手动点按钮，在 App 内 WebView 里再走一遍。

### 根因：两套带 cookie 的方式，其中一套不好使

- **课表能成功**，是因为 `DefaultCoursesRepo` 把 cookie **当参数显式传**
  （`schoolCookies()` → `schoolJxzxehall`），**不受域名匹配影响**。
- **一卡通 / 图书馆 / 延河课堂**走的是 OkHttp 的 cookie jar，**按域名匹配**：
  请求 `dkykt.info.bit.edu.cn` 时带不上 CAS 会话 cookie，被 302 到
  `sso.bit.edu.cn` 就停住了。判据很硬 —— `CampusCardLogic.parse` 只看最终 URL
  是不是 CAS 域，真机上它判成未登录，说明确实停在了 CAS。

子系统会话此前之所以能用，靠的是「你之前在 WebView 里打开过一次」留下的
子系统 cookie；它一旦过期就断，且**没有自愈路径**（v1.9.49 一卡通还是 ¥76.97，
v1.9.51 就变成未登录）。

### 改法：`SsoAwareCookieJar`

CAS 跳转链的**目标域**是 CAS 域，只有那一步需要 CAS 会话 cookie。所以：

- 只在**请求 CAS 域时**，把 CAS 会话 cookie 补进去（按 name 去重，已有的不覆盖）
- 其余请求完全走原逻辑 —— **绝不把 CAS 会话 cookie 滥发给任意子系统域**
- 单条 cookie 构造失败只跳过它自己（与 `WebViewCookieSync` 同一原则）

域判据统一加在 `SchoolDomains.isSsoDomain`（`sso.bit.edu.cn` / `login.bit.edu.cn`），
cookie 出口加在 `SchoolCookieStore.ssoSnapshot`。

⚠️ 这样改完，子系统会话**过期后也能自愈**：CAS 会话还在时，请求会自动重走跳转链
把子系统 cookie 换回来，不需要用户再点一次。

### 验证

- 新增 5 条单测（`AppHttpClientsTest`），其中「请求子系统域时不带 CAS cookie」是
  **安全边界**。已按铁律**故意拆掉守卫验证它会红**（拆后 2 条变红）才恢复
- ⚠️ 改动生效的前提是「CAS 会话还在」—— 若 CAS 也过期了，仍需重新登录（属正常）

## 2026-10-11 v1.9.51 别再无来由地发短信验证码了；要发就必须立刻能输入

用户反馈：「有些情况会静默发一个验证码到我手机上，也不显示是干嘛的，好像也没有必要。
假如不得不发验证码，需要立刻弹窗验证。」

### 根因：能发短信的路径，恰好是「没人输」的那些

风控触发的短信是**学校服务端直接发出去的**，客户端撤不回来。而发起 CAS 登录的入口有四条，
其中三条是**自动**的，且**没有任何验证码输入界面**：

| 入口 | 有界面吗 |
|---|---|
| 进座位页的自动续期 | ❌ 只有门禁上的转圈 |
| token 失效后的自动续期 | ❌ |
| 业务请求 401 后的重试（`SeatApi.authed`） | ❌ —— ⚠️ **而且这条被前台服务调用，锁屏时也会走** |
| 点「授权座位系统」/ 点预约 | ✅ |

验证码输入框 `SmsCodeDialog` 原本只写在 **CAS 登录页的「账号密码直登」表单里**——
从上面三条路径发出的短信，**没有任何地方能输入**。更糟的是 `SeatAutoLogin` 有个 **25s 固定超时**：
时间一到就 `cancelSmsChallenge()` 把整次登录作废，短信白发了。

⇒ 用户收到一条来路不明的验证码，然后什么也没发生。

### 修法

1. **给「打不打 SSO」加显式开关**：`SeatAutoLogin.renew(allowCredentials)`，**参数必填**
   （不设默认值 ⇒ 编译器强制每个调用点表态）。
   - 三条自动路径（自动续期 ×2、`SeatApi` 的 401 重试）→ **false，只走 cookie 静默认证**
   - 用户发起（点授权 / 点预约）→ true
   ⚠️ cookie 那一步只打 seatlib，**永不发短信**，所以它不受凭据路径的限流约束、随时可以先试。
2. **验证码框提到 `SeatScreen` 顶层**（`showCasLogin` 早返回**之前**）—— 全校唯一入口，
   任何路径发出的验证码都会**立刻弹窗**。
3. **去掉 25s 总超时**：用户掏手机看验证码本来就要一会儿，固定超时会在他输完前把登录取消、
   验证码作废。「等验证码」的限时改由 `SeatSmsChallengeHub` 管（5 分钟，界面可手动取消）；
   网络段由各 HTTP 客户端超时兜底。

### 测试（并按铁律做了「证伪」）

新增 `SeatAutoLoginPolicyTest`（4 条）：自动路径**一次都不许**打 SSO、cookie 有效时两条路径
都不打 SSO、用户发起时**确实**会用凭据、没凭据时两条路径都只能回落人工。

⚠️ **写的时候真踩了一回**：第一版测试里 mock 的凭据是空的，于是「没打 SSO」只是因为
「没凭据可打」（`sid.isBlank()` 早退）—— **把守卫拆掉测试照样绿**。
按铁律「每条断言都要能被证伪」故意拆掉守卫跑了一次才试出来，现已把凭据桩成非空，
再拆守卫立刻变红（已验证）。这条也写进了 `docs/seatlib-contract.md` 6.2。

### 顺带订正

`docs/seatlib-contract.md` 原写「CAS 直登**不需要**短信验证码」——与 6.1 自己记录的风控行为矛盾，
已改为「平时不需要，风控时会」，并新增 6.2 记下这条 App 侧策略。

### 验证

- 全仓单测 **837 条 0 失败**（+4）
- ⚠️ 座位页仍未真机验证（同 v1.9.50：验它要有 seatlib 会话，触发登录会占 CAS 额度）

## 2026-10-11 v1.9.50 座位页「授权好了界面却不动」+ 授权没有反馈

用户反馈两点：①「座那一页为什么非要手动摁授权，不能自行申请吗？」
②「点完之后不加一个反馈（转圈加载），明明加载好了，切换一下页面再切换回来就正常了，
但待在原网页就是始终不动」。

②是一个**真 bug，症状完全对得上**：

### 根因：`isLoggedIn` 是独立变量，却被 4 处并发写入

`SeatViewModel` 里 `isLoggedIn` 原本是一个自己的 `MutableStateFlow`，写入点有 4 个 ——
`restoreToken()` 的结果、静默认证成功、BIT101 登录态变化、token 变空。
而冷启动时「恢复持久化 token」与「静默续期」是**两条并行协程**：

```
静默认证先成功           → isLoggedIn = true
恢复才读完旧值（空串）   → isLoggedIn = false   ← 把刚置的 true 覆盖掉
```

于是 **token 明明已经拿到、界面却卡在「尚未授权」一动不动**。
切走再回来之所以正常：那时持久化里已是新 token，恢复读到的就是非空。

⇒ **改为从 `SeatApi.tokenFlow` 派生**（`token 非空 = 已授权`）。这一条本来就是 VM 里
写的判据（注释原文：「判据是 seatlib 会话是否存在」），只是当年实现成了另一个可写变量。
单一数据源后，「状态与 token 不一致」在结构上不再可能发生。删掉全部 4 处手工写入。

### 另外两处同类问题（一并修）

- **进入座位页的自动续期没有等 init 跑完**：`SeatScreen` 用 `LaunchedEffect(Unit)`
  立刻触发续期，与 init 的「恢复 → 静默认证」并发读写同一份会话状态。
  改为 **key 用 `seatlibReady`**，等 init 收手再动。
- **「座位树已加载」用 `rememberSaveable` 记日期**：guard 能活过进程重建，
  而座位树（VM 状态）不能 —— 重建后 guard 说「今天已加载过」、数据却是空的，
  加载被跳过，界面就停着不动。⇒ guard 移到 ViewModel（**与它保护的数据同生命周期**），
  加载态也从「列表为空」改成显式的 `seatTreeLoading`（否则「跳过加载」会伪装成永久转圈）。

### ①的答案 + 反馈

**能不能全自动**：App 已经在自动做（cookie 静默认证 → 用加密持久化的学号密码重走 CAS）。
只有**两条静默路都断了**（phpCAS 会话过期 + 本机没存凭据，例如只用网页登过）才需要人工 ——
这种情况下界面必须弹给用户，无法全自动。

**为什么感觉「非要手点」**：因为自动尝试**全程没有任何可见反馈**。现在：
- 门禁上加了「正在恢复座位系统授权…」+ 转圈（`authorizing` 状态，`SeatViewModel.authorize()` 统一维护），
  自动恢复期间就显示它，不再是「一个需要手点的死按钮」
- 按钮点下去立刻转圈、并禁用（防重复点）；链路最长 25s（CAS 凭据直登），必须有反馈

### 顺手消掉的重复

「授权门禁」原本在 `NewTaskScreen` 与 `SeatMapScreen` 里**逐字抄了两份**（含按钮与文案）——
抽成 `ui/component/SeatAuthGate.kt`。列表页那份版式不同（带图标 + 标题），保留其外观，
但按钮同样接上 `authorize()` 与进行中反馈。

### 验证

- 全仓单测 **833 条 0 失败**（本次未新增/改动测试；改动集中在 UI 状态接线）
- ⚠️ **未真机验证**：座位页要验就得有 seatlib 会话，而触发登录会**占用一次 CAS 额度**
  （短时间多次会触发风控 / 短信二次验证 / 冷却约 8h）——参照 `docs/session-map.md` 的红线，
  **不在真机上反复点登录试探**。等用户在已有会话的机器上走一次

## 2026-10-11 v1.9.49 认证盘点 + 两处真重复的收敛

用户问「登录认证是不是写得比较分散，能复用吗」。盘完发现**比想象的干净**，
真正该做的只有两件。完整结论写进 **`docs/session-map.md`**（含「故意不做什么」，免得下次再来统一一遍）。

### 盘点结论：一套凭据 → 3 个会话产物

```
学号+密码 ─┬─ BIT101 站点会话（fakeCookie）
           ├─ 学校 CAS cookie（CookieManager，全局唯一一份）→ 课表/成绩/空教室/一卡通/图书馆/eclass/座位
           └─ seatlib JWT（用 CAS cookie 换）
```

- **`LoginStatus` 与上游 `BIT101-Android` 逐字一致**（`diff` 为空）⇒ 这层没跑偏，是资产
- **真正的 CAS 登录只有一处**：`cn.bit101.bitlogin.sso` + App 内 WebView。
  座位侧早期手写过一份「取 salt → AES → POST」，**已废弃**
  ⇒ CAS 表单加密只有一份（`AESUtils`）

### 一、`AppHttpClients`：客户端工厂

此前 4 个 repo 各建一份 `OkHttpClient`，连 `cookieJar(JavaNetCookieJar(...))` 都抄了两遍。
抄出来的差异**看不出来**（每一种都「能跑」），代价在某个站点变慢时才付：
表现是「这个页面特别容易失败」，而查的人会先怀疑解析、怀疑登录态，最后才想到超时不一致。

⇒ `AppHttpClients.school(cookieManager)` / `AppHttpClients.plain(connectSec, readSec)`。

⚠️ **只做「消除重复」，没改行为**：各 repo 的超时是各自调过的（学校门户 15/20、
内网接口 5/5），**原样保留**。统一超时是另一件事 —— 顺手做会把「内网秒回」
和「门户要等 20 秒」这两种真实差异抹掉。

### 二、`SessionCleanup`：登出清理解耦

此前 `DefaultLoginStatus.clear()` 顺手清了 seatlib 的 token 与任务。
**方向对**（学校会话失效 ⇒ phpCAS 会话也失效），但**位置错**：
`config` 是配置层，不该知道「座位有哪些数据、存在哪个键里」——
于是配置层反向依赖了座位的存储键，以后座位再多存一样东西就得回来改这里。

⇒ `LoginStatus.clear()` 只清自己；`data/net/SessionCleanup.clearAll()` 负责「一起清」。
4 个调用点（APIManager ×2 / LoginRepo ×4）全部改走它。

⚠️ **补了一条锁**：`登出同时清掉 BIT101 与座位两侧`（`DefaultLoginRepoTest`）——
解耦之后最容易漏的就是某一侧忘了清，而漏了的表现很隐蔽：
BIT101 显示已登出、座位还拿过期 JWT 打接口，两边看起来都「没问题」。

### 故意**没做**的（已在 session-map 里写明理由）
- 把 seatlib JWT 并进 `LoginStatus` —— 两套独立会话，「只登了一边」是真实状态
- 把学校 SSO 抽成接口 —— 本质就是「WebView 登一次、cookie 共享」，加接口只是多一层
- **「登录判据统一入口」—— 已经是单一源**（`loginStatus.status` 一个 SettingItem，5 处读同一个 Flow）
- **集中 cookie 同步 URL 列表 —— 实现已经只有一份**（`WebViewCookieSync`），
  各 URL 常量归属各自的 `*Logic` 是对的

### 验证
- 全仓单测 **833 条 0 失败**（+1）
- 包 `BIT101-S-v1.9.49-release.apk`，真机装后走查见下

---

## 2026-10-10 v1.9.48 C3：一卡通余额趋势上「我」页卡片

路线图里 C3 的原话是「详情页已有，卡片才是天天看的地方」。现在做完：

```
一卡通              →    一卡通
¥142.05                  ¥142.05
点开详情                 今日 -¥4.20 · 近 7 天 -¥23.50
```

两个刻意的选择：

1. **用 `trendText`（算不出返回 null）而不是详情页那个 `trendRowText`（算不出返回
   「记录中（攒够历史后显示变化）」）**。卡片上一行字很金贵，
   「记录中…」这种占位放在天天看的地方是噪音 —— 解释留给详情页。
2. ⚠️ **余额没动时不显示**：`trendText` 在余额一直没变时会给出
   「今日 无变化 · 近 7 天 无变化」，占着那一行却什么都没说。
   ⇒ 新增 `CampusCardBalanceLogic.hasChange()` 挡一层，
   **没有实质变化就把那一行让回「点开详情」**（浮点残差同样不算「变了」）。

顺带：C2 **GPA 趋势**已按用户决定从路线图划掉（不做）。

---

## 2026-10-10 v1.9.47 自检发现：上课提醒根本没看教学调整

### 一个根因、两个方向（都比「少发一条」严重）

改完桌面组件那处「只按当天星期几取课」之后回头自检，发现**上课提醒有同一个毛病**：

| 那天 | 改前的表现 | 为什么糟 |
|---|---|---|
| **补课日**（10/10 周六，按周四课表上课） | **一条上课提醒都没有** | 那天恰恰是要上课的，用户按平时课表出门就缺课 |
| **放假**（10/5~10/8） | **照发上课提醒** | 课根本不上，却弹出「10 分钟后上课」—— **这是错的提醒，比不发更糟**（白跑一趟教室） |

根因：`NotifyLogic.classReminders` 只做 `course.weekday == date.dayOfWeek.value`，
完全不看 `TeachingAdjustment`。

### 修法

新增 `NotifyLogic.effectiveWeekday(date, planOf)`（**全 App 唯一一份**）：

- 补课 ⇒ 返回**被指定那天**的星期几
- 放假 ⇒ 返回 **null = 那天没有课**（不排）
- 没覆盖 ⇒ 当天自己的星期几

⚠️⚠️ **两处必须同时改，缺一个就会静默丢**：
1. `classReminders`（排期）
2. `NotifyRepository.classRefreshed`（到点的二次校验）——
   它原本用 `date.dayOfWeek.value` 查「那天还有课吗」，补课日查周四的课 ⇒ 查不到
   ⇒ **排出来的提醒会在到点被自己判成「没课」而丢掉**。
   （这正是「抄一份逻辑会漏分支」的又一次实证：改了排期不改校验，等于没改。）
   同理，放假那天它返回 null ⇒ 到点也不补发，方向是对的。

⚠️ 顺带修一处取数条件：`NotifyRepository.plan()` 原来只在 `adjustmentEnabled` 时
才取教学调整 —— 现在**上课提醒也要用**，改成 `adjustmentEnabled || classEnabled`。

### 真机验证（今天正好就是 10/10 补课日，01:35）

用 `dumpsys jobscheduler` 做**改前/改后对照**（同一台机、相邻 4 分钟）：

| | 今天（10/10）的上课提醒 |
|---|---|
| 改前（v1.9.46） | **0 条**（最近的排期是 +17h55m 和 2 天后） |
| 改后（v1.9.47） | **3 条：09:45 / 14:00 / 18:20** |

对照该用户**周四**的课表逐节对上：09:55 计算机系统导论 / 14:10 值班 / 18:30 移动互联系统分析与设计
（各提前 10 分钟）。其余 15 条排期一条未动。

单测：全仓 **829 条 0 失败**（+3：补课日排上课提醒 / 放假不排 / 放假只影响那一天）。

⚠️ 写这三条测试时我又把期望值算错了两次（忘了 7 天窗口边界、忘了窗口里还有个正常周四）
—— 跟铁律 0.1 是同一类：**期望值要对着实测/手算核对，别凭印象**。

---

## 2026-10-10 v1.9.46 三处真机走查出来的小毛病

### 一、空教室里那个叫 `null` 的校区

真机走查时发现校区列表里有一个名字就叫 `null` 的校区（1 栋教学楼）。

根因：学校接口把「没有校区」原样返回成**字符串 `"null"`**（不是空串、也不是 JSON null），
而 `CampusGrouping` 只用 `ifBlank` 兜底 —— 它既不是空也不 blank，看起来跟真校区名一模一样。

顺带把另一个「内部标识漏到界面上」的地方一起修了：楼连校区信息都没有时，
显示的是分组键 `__unknown__`（那串下划线只是为了不和真实代码撞上才这么写的）。
⇒ 现在显示「**未归类**」，分组键与展示名彻底分开（`UNKNOWN_CODE` / `UNKNOWN_NAME`）。

### 二、桌面组件跟上调休（放假 / 补课）

以前组件只按「当天星期几」取课 ⇒ **10/10（周六）按周四课表上课那天，组件显示「今日无课」**。
用户会拿组件当出门依据，这比不显示更糟。现在：

| | 组件上的表现 |
|---|---|
| 补课日 | 装**被指定那天**的课表；列表首行 + 页尾后缀都写「按周四课表上课」 |
| 放假 | 那天的课不作数（只剩一整段空闲），首行 + 页尾写「放假」 |
| 没调整 | 一切照旧，不多出行也不改页尾 |

⚠️ **组件重绘不打网络**（与「动态」页同一原则）：平时只读
`TeachingAdjustmentStore` 的本机缓存 —— 那份缓存与课表页那条提示条同源，
由 App 启动 / 课表页 / 提醒排期顺带刷新；只有**显式刷新**（用户点刷新键、周期任务）
才走 `TeachingAdjustmentRepo`，取不到就退回缓存。

⚠️ 两处提示（首行 / 页尾）用的是**同一个 `adjustmentNote`** —— 不会各说各的。

### 三、提示条：连续放假合并成一段

以前逐日列举（真实场景是国庆连放 4 天）：

```
10/5（周一）放假，当天的课不上；10/6（周二）放假，当天的课不上；
10/7（周三）放假，当天的课不上；10/8（周四）放假，当天的课不上；10/10（周六）按周四课表上课
```

⇒ 同一句话重复四遍、占满整行。现在合并成段：

```
10/5~10/8 放假，当天的课不上；10/10（周六）按周四课表上课
```

能合并必须**同时**满足两条（缺一不可）：**日期连续**（正好差 1 天）+ **同一种安排**
—— 隔着一天的假是两段假；放假后面接补课不能合并；两天都补课但**补的不是同一天**也不能。

⚠️ 区间后补一个空格（`10/5~10/8 放假`）：数字直接贴汉字会糊成一坨（本项目一贯做法，
如「提前 15 分钟」）。单天结尾是全角括号「（周六）」，本来就贴着汉字，**不**加空格。

---

## 2026-10-09 v1.9.45 课表调整提醒：补课日前一天 20:00 说一句

阶段 3 收尾 —— 教学安排调整的最后一层。阶段 1（数据层+解析）与阶段 2（课表按日覆盖 +
角标 + 提示条 + 配色区分）在 v1.9.30/v1.9.31 已完成，只差「主动告诉用户」。

### 两个产品决定（与用户定）

- **时机 = 补课日「前一天 20:00」固定钟点**，不写「提前 N 小时」。
  20:00 是睡前，用户真在刷手机，看完还能安排第二天带哪本书、要不要早起。
  固定钟点还顺手省掉「提前量进键」那套复杂度 —— 去重键里只剩一个日期。
- **只报补课、不报放假**。缺课是真实损失（点名、进度落下）；放假只是「不用去」，
  而且假期是连续的（国庆 7 天会连发一周）—— 那是打扰，不是提醒。
  设置项里也就只有**一个开关、没有提前量**（`NotifySettings.adjustmentEnabled`）。

### 实现

| 位置 | 内容 |
|---|---|
| `NotifyLogic` | `ReminderKind.ADJUSTMENT`、`adjustmentReminders()`、`adjustmentTitleAtFireTime()`、`adjustmentText()`、`adjustmentKey()` |
| `NotifyCenter` | 渠道 `adjustment_reminder`（HIGH，「课表调整」） |
| `NotifyRepository` | 注入 `TeachingAdjustmentRepo`；`adjustmentRefreshed()` 做二次校验 |
| `SettingDataStore` / `NotifySettings` / VM / 设置页 | `notify_adjustment_enabled`（默认开），设置页新增「课表调整提醒」一组 |
| `TeachingAdjustment.kt` | 抽出 `weekdayCn()` / `dateLabelCn()`（见下） |

**过时不补发**（与考试同向、与座位签到反向）：补课当天才弹「按周四上课」是句废话 ——
人都该出门了。到点时标题按**实际日期**重算（「明天」→「今天」），因为 WorkManager
会被 Doze 拖过零点。

**取不到教学调整数据就不发**（而不是按缓存发）：学校可能已经改了安排，而我们手上没有
权威信息。宁可漏一次，也不要让用户按错的课表出门。
（这与课表页「取不到就静默降级」不是一回事：那边降级的是**展示**，这边会变成**主动发出的错通知**。）

### 把「中文星期/日期」收敛成一份

`notify` 不能依赖 `schedule`（依赖方向），可补课提醒与课表角标都要写「周X / 10/10（周六）」。
抄两遍的结果是「周四」vs「周4」这种**单测各锁各的、谁也不会红**的静默漂移。
⇒ 提到 `data/school/TeachingAdjustment.kt` 的顶层 `weekdayCn()` / `dateLabelCn()`，
`CourseScheduleAdjustmentLogic.badgeText/describe` 也改用它。

### ⚠️ 写测试时抓到一个真 bug（正是上面那条的实证）

第一版标题写成 `"明天按${weekdayCn(4)}课表上课"` → **「明天按四课表上课」**，
而正文是「按**周四**课表上课」、课表角标是「按**周四**」—— 同一条通知里两种说法。
单测一跑就红了（`expected:<明天按[周]四课表上课>`）。
已补一条**「标题与正文写法必须一致」**的断言，专门守这类「两边该一致却各自为政」。

### 真机验证（v1.9.45，开发机 PDNP05J000120402）

- 设置页 → 提醒设置：新增「课表调整提醒 / 补课提醒（补课日前一天 20:00 提醒。
  只提醒补课，不提醒放假）」，开关**默认开**；点一下变关、再点回来，双向都生效。
- **排期确实落到系统里**（可证伪的对照）：今天是 10/09、补课日是 10/10，
  `dumpsys jobscheduler` 里有一条正好落在**今晚 20:00:00**。
  关掉开关 → 该条**消失**（16→15 条，其它一条未动）；打开 → **回来**。
- 课表页提示条文案与配色正常（放假列转灰、补课列「按周四」转第三色）。

⚠️ **仍未验证**：通知**真的弹出来那一刻**（要等今晚 20:00；开发机没保持在 20:00 开机）。

### 顺带清掉的两个「会过时」写法

- 设置首页「提醒设置」副标题从枚举七类改为「各类到点提醒的开关与提前时间」——
  这条已经因为写死具体提醒过时两次了。
- `NotifySettingPage` 的注释写「四组」（实际早已七组）⇒ 改成不写数字。

### 当晚补验（2026-10-09 深夜）

- ✅ **补课提醒真的弹出来了** —— 用户在另一台设备上看到了当天 20:00 那条。
  本机（开发机）的 `dumpsys notification` 也留了痕：
  **`2026-10-09T20:25:47 - intercepted: 0|cn.bit101.android|195107887|... new:!priority`**
  —— **20:25 才发**（Doze 拖了 25 分钟，与已知行为一致），
  本机没看到是因为**手动免打扰开着**（`zen_mode=1`，策略 `reminders=disallow`）
  被系统拦了。⇒ **排期 → 到点触发 → 二次校验 → 发帖 全链路成立**。
- ✅ **`BackToTopFab` 首次真机验证通过**（之前是唯一还有理论风险的部件）：
  话廊页滚过一段 → 右侧竖排出现三枚（↑ 回到顶部 / + 发帖 / ⚙ 设置）→
  点 ↑ → 列表回到第一条 → **按钮自己消失**（`visible` 条件生效）。
- ✅ **NFC / 校园卡两块观感正常**：无 Markdown 星号漏出、无文案截断
  （放大逐字核对过「不会把两张卡的信息拼在一起。」）。
- 🐛 **新发现**：空教室的校区列表里有一个**名字叫 `null` 的校区**（`1 栋教学楼`，
  夹在「西山」与「嘉兴校区」之间）。来源是学校接口的 `campus_name` 字段本身就是
  字符串 `"null"` ⇒ `CampusGrouping` 的 `ifBlank` 兜不住（它不 blank）。
- ⚠️ 空教室的「回到顶部」在当前列表数据下**没触发**（列表不足一屏、
  `firstVisibleItemIndex` 停在 0）—— 用话廊那处已验到组件本身没问题。

### ⚠️ 一处过程事故（已修正）：包比提交旧了一行

副标题（`SettingIndexPage.kt`）是在**出包之后**才改的 ⇒ 手机上的 v1.9.45
比 commit `40a9086` 少这一行。**已重新出包对齐**：
md5 从 `984d997a…` 变为 **`d3de3e377abee6839404a17f5e05d4de`**，并重装核对到新副标题。
⚠️ 新旧包**字节数完全相同**（32873251）—— 又一次印证「判包新旧只能用 md5，不能看大小」。

⚠️ 重出包时依赖解析失败（`com.umeng.umsdk:*:+` 动态版本要联网查元数据，当时网络不通），
**改用 `./gradlew --offline` 一次成功**（依赖 12:00 那次已全部落进缓存）。

## 2026-10-09 v1.9.44 NFC 校园卡：从「只读探测」做到日常能用的功能

`feature/nfc` 这一支从 v1.9.33 起积了 29 个提交。协议层的真卡实测记录全在
`docs/nfc-card-probe.md`，这里只记**结论与决定**。

### 一、读得出来（真机验证 10 次）

北理工校园卡 = **带 MIFARE Classic 兼容层的 CPU 卡**。两件必须先记的事：

- **判类型时 `IsoDep` 必须优先于 `MifareClassic`**。反过来会误判成「要密钥读不了」，
  把唯一能取数的 APDU 路自己掐掉。
- **Classic 层是空的**：默认 KeyA 16 个扇区全过，除 UID 块外全零。别再试别的密钥。

拿到的身份三件套：**姓名「高天翔」、学号 `1120241355`、UID `7775F07B`**，
外加有效期（`0015`，`2028-08-30`）与一条交易记录（`0018`，含 BCD 时间 `2026-03-22 11:08:43`）。

> **整个 NFC 功能的前提在这一条上成立**：学号是卡自己报出来的，
> 「卡号 → 学号」那层只有一卡通中心才有的映射表**不再是拦路虎**。

### 二、认出是谁（不填学号也能认）

`StudentIdScan.guess`：学号不是随机数 —— `1120241355` 的第 3~6 位就是**入学年份 2024**。
于是判据落在格式上（8~12 位、首位非 0、靠前含 2000~2039 的四位数），
分段形式优先（真卡是 `11` + `06` + `202413` + `04` + `55` 这种被控制字节隔开的写法）。

- ⚠️ **判据是格式假设，不是卡里的事实** ⇒ 界面上一律标「疑似学号」，
  并提供「就用它作为我的学号」让用户**认下来**才算确认；名片上两种成色分开存
  （`sidConfirmed`），合并时**核对过的永远赢**。
- ⚠️ BCD 形式**刻意没猜**：BCD 里任何字节都能读成两位十进制，
  一段随机二进制能滑出几十个「像学号」的串，加年份窗口也压不住。真卡存的是 ASCII。
- ⚠️ **「搜索没找到」不等于「不存在」**：学号被两个控制字节分成三段，
  扫描器只做连续字节匹配 ⇒ 必然找不到。前六轮据此推断过「学号可能不在卡里」，
  那个推断建立在搜索能力不足之上，不是事实。

### 三、用得起来（日常形态）

| 功能 | 说明 |
|---|---|
| **我的校园卡** | 读一次卡，姓名/学号/卡号存本机（`SharedPreferences`），设置页顶部常驻，学号框自动回填 |
| **快速读**（默认） | 只碰文件号 `0001`~`001F`，几十条只读命令、一秒内出身份 |
| **深度扫描**（开关，默认关） | SFI 1~30 + 文件号扫到 `00FF` + 目录下钻，400 条左右 |
| **贴卡即用**（开关，默认关） | App 前台时贴自己的卡 → 未登录去登录页、登录了去选定页 |
| **贴纸快捷入口** | 写 NTAG 贴纸，碰一下进指定页（⚠️ 用户无贴纸，**这条从未真机验过**） |

### ⚠️ 协议类代码：每条命令都要能被证伪（本项目栽了五六次的同型坑）

共同根都是「我以为对的编码」与真卡行为不符，而**表现全都长得像「这条路走不通」**：

- **同一份数据走两条路要交叉对照**。靠「同文件 FID 路 `6B00` vs SFI 路 `9000`」
  定位过 offset 编码写错；靠「目录内 `0008` 走 FID 路 48 字节 / 走 SFI 路 32 字节」
  定位过续读策略被一个只有一边设的开关切成了两份。
- **单测期望值必须对着真卡实测核对**。错编码被写成期望值时 bug 过得一干二净。
  更坏的一种：两条路本该一致、单测却各写一条**相反**的断言替它们背书
  （`assertTrue` / `assertFalse` 同一个字段）⇒ 见「两边该一致却各自有断言」处先问是不是 bug，
  并补一条「两边必须一致」的断言。
- **回退的判断对象是「命令的结果」，而命令可能有好几条**（主命令 / 接着读 / 续读），
  **每一条的结果都要单独判一次**。挂在主命令上时，`SFI=2` 回 `6981` 那条一条回退都发不出去。
- **同一套后续动作只能有一份实现**（`NfcController.runStep()`），谁需要谁调 ——
  抄一份逻辑就会漏掉其中的分支。

### ⚠️ 界面上不许写 Markdown

Compose 的 `Text` **不解析** Markdown：文案里写 `**整张替换**`，用户看到的就是两个星号。
这条真机截图里一次中了三处，而**没有那张截图完全看不出来** —— 文案本身「没错」，
错的是它被原样显示了。文案改动单测覆盖不到，只能靠真机走查。

### 安全边界（划死的红线）

- **带 MIFARE Classic 的卡绝对不许写 NDEF**（会重写扇区尾块/存取位，弄坏不可恢复）。
  校园卡就带 Classic ⇒ 快捷入口只能写在我们自己的 NTAG 贴纸上。
- `SFI=4` / `0004` 回 `6982` 是**认证门**，我们**不过认证**（不碰发卡方的密钥体系）。
- **贴卡即用不是安全特性**：卡号是公开值、可复制 ⇒ 它只做「辨认」，不做认证；
  不新增密码副本、不上传 UID；未登录时把人送到登录页，认证仍由登录流程走。
  一句话：**贴卡能省的只有「以后」，省不了「第一次」**。

### 验证

- NFC 模块单测 **146 条全绿**（本轮新增 10 条 `NfcTapLogic`）；
  `features` / `app` 层 `assembleRelease` 通过，真机装过十余个包。
- ⚠️ **仍未验的**：① 贴纸那条路（用户没有 NTAG 贴纸，写与读两段都没跑过）；
  ② 「贴卡即用」「我的校园卡」两块 UI 的观感只验过一版截图；
  ③ 贴卡即用的**实际耗电**没有测过（理论上只在 App 前台监听，但「理论上」不是数据）。

## 2026-09-30 v1.9.33 重复代码审计（第二批）：文本缓存骨架 + 页面 FAB 样式

v1.9.32 审计完 SSO 之后用户追问「还有没有类似情况」，于是扫了全仓。
做法：写 `dupscan.py`（`.workbuddy/archive/tools/`）机械找**逐字相同**的连续代码块，
再人工筛掉框架样板（import 头、Dialog 按钮、`}` 括号组）——
工具报了 25 组，最后真正值得动的只有两处。

### ① 文本文件缓存骨架：5 处 → 1 处

新增 `data/common/TextFileCache.kt`：`read`（**失败返回 null**）、
`write`（**失败静默**）、`sanitizeField`（`|` / 换行净化）。

替换：`TeachingAdjustmentStore` / `ScoreCheckStore` / `CampusCardBalanceStore` /
`CampusNetTrafficStore` / `SeatViolationStore`。

要紧的不是行数，是**这三个约定以前各写一遍**：读失败该不该抛、写失败要不要上报、
字段里的 `|` 怎么处理 —— 抄 5 遍就会各自演化。

- ⚠️ **落盘格式一个字没动**（仍是 `|` 分隔的纯文本，`adb shell cat files/…` 能看）
  ⇒ 磁盘上的旧缓存照常能读
- ⚠️ 净化**不能改成"转义"**（如 `\|`）：解析侧是 `split('|')`，且磁盘上已有旧数据
- ⚠️ `SeatViolationStore.initialized` 的判据从「文件存在」改为「能读到」——
  读不出来算**没建过基线**：代价是漏一次通知，好过把一批历史违约当新增连发一串

### ② 页面 FAB 样式：14 处 → 1 处

新增 `features/common/component/PageFab.kt`（`PageFab` + `BackToTopFab`）。

替换：课表 5 / 话廊 3 / DDL 3 / 空教室 2 / 动态 1 = **14 个 FAB**。

这套样式（`42dp` + `primaryContainer` 八成透明 + `primary` 前景 + 零海拔）
此前**逐字重复 5 遍**，而且已经走样：动态页那份是直接 `size(42.dp)`，
没走页内的 `fabSize` 变量 —— 想调样式得改 5 个文件，很容易漏掉它。

- ⚠️ **地图页**（50dp 实心校区切换钮，还有选中态）与**课程编辑页**（Material3 默认外观）
  **刻意不动** —— 它们本来就不是这套样式，硬统一会改变观感
- ⚠️ `BackToTopFab` 的 `onClick` 放在**最后一个参数**：Kotlin 尾随 lambda 只认最后一个参数，
  放中间就写不出 `BackToTopFab(visible = show) { … }`（这个顺序踩过一次编译错误）
- ⚠️ 「回到顶部」的出现判据**不统一**（话廊 `> 1`、空教室 `> 0`）：两个列表首屏高矮不同

### ⚠️ 一处「说到没做到」（如实记下）

原计划是抽「可拖动 FAB 竖排（5 处 → 1 处）」。读代码后发现**拖动只有课表那一处有**，
其余 4 处的定位方式与条件显示逻辑各不相同 —— 硬抽容器会改变布局。
真正重复的只是按钮样式，所以改抽 `PageFab`，收益一样而风险低得多。

### 验证

- `data` / `seat` / `schedule` / `gallery` / `common` 五个模块单测全绿、编译通过
- ⚠️ **本轮没构建 APK、没做真机走查**：工作区里的 `features/nfc` 尚在开发中
  （`NfcController` 引用未定义的 `readShortcut`、`NfcSettingPage` 缺 import、
  `features/setting` 引用了它）⇒ app 层编译不过。等 NFC 收尾后需补这两步

> **补记（2026-10-09）**：上面那条「app 层编译不过」是**当时**的状态，早已不成立 ——
> NFC 模块后来收尾完毕（`readShortcut` 已定义、import 已补），
> `app` 层反复 `assembleRelease` 成功过十余次，真机也装了十来个包。
> 这条记录留在原处不改写，因为它是那一版的事实；只是别再把它当成现状。

## 2026-09-30 v1.9.32 SSO 认证链路审计：统一共享件，消掉 6 处重复

起因：用户要求「让程序更稳健 —— 先检查所有需要 SSO 认证的部分是否都复用了，
有没有几乎相同的代码写了多次」。

### 审计结论：**核心是复用的**，问题在外围

| 环节 | 现状 |
|---|---|
| CAS 协议实现 | **只有一份** —— BIT-Login 库的 `SsoLogin`。主登录（`SchoolLoginService`）与座位直登（`SeatSession.loginWithCredentials`）共用；早期手写的「取 salt → AES → POST 表单」已删 |
| cookie 存储 | **只有一份** —— `LoginStatus.cookieManager`（定义在 `:config`）。座位 / eclass / 图书馆 / 一卡通 / 空教室 / DDL 全读它 |
| cookie 读写 | `SchoolCookieStore`（5 个 repo 复用）、`WebViewCookieSync`（4 处复用） |

**不存在「各建一套账号体系」的问题。**

### 6 处同款代码写多遍（★ = 真隐患）

| # | 内容 | 原状 | 处置 |
|---|---|---|---|
| **A** ★ | WebView → OkHttp 的 cookie 同步 | 2 份：`WebViewCookieSync`（逐条容错）vs `SeatHttp.syncWebViewCookies`（**无容错**） | 座位侧改为委托共享实现；删 `SeatCookieJar.put/count` |
| **B** | 同名覆盖写单个 cookie | 2 份逐字相同 | 随 A 消掉 |
| **C** ★ | 「是不是学校域名」判断 | **4 处且判据不一致** | 抽出 `SchoolDomains`（:api）+ `InAppWebUrls`（:features:common），4 处调用点全部替换 |
| **D** | OkHttpClient 超时配置 | 2 份逐字相同（图书馆 / 一卡通） | 本轮未动（记入待办） |
| **E** | 一卡通首页地址 | 2 处：UI 与 Repo 各写一遍 | 抽到 `CampusCardLogic.HOME_URL` |
| **F** | `CookieManager` ↔ OkHttp 桥 | `SeatCookieJar`（自写）vs 第三方 `JavaNetCookieJar` | 技术选型不同，保持 |

**为什么 A、C 是「真隐患」而不是「不好看」**：
- A 的那一份**没有逐条容错** —— 只要有一条 cookie 的值含 `HttpCookie` 不接受的字符，
  整次同步就抛异常。表现是「座位突然未登录」，**而且失败得很安静**（调用方只看到「没数据」）。
  其它三个模块用的那份一直是逐条容错的，同一件事不该有两种行为。
- C 的四处判据**互不一致**（有的含根域、有的不含；`WebScreen` 还多含 `bit101.cn` 与校园网门户）。
  漏改一处的后果正是我们记录过的那条：**CAS 链路跳出 App、cookie 不回 App = 白登**。

### 收敛后的落点（以后只改这里）

- `api/.../model/common/SchoolDomains.kt` —— `isSchoolDomain`（含根域）/ `isSchoolSubdomain`（不含根域）。
  **两种语义都保留**，不改各自原有行为。
- `features/common/.../utils/InAppWebUrls.kt` —— `isSchoolHost` / `isInternal` +
  校园网门户 host 与 URL 常量。
- `data/.../net/WebViewCookieSync.kt` —— 全 App 唯一的 WebView→cookie 同步实现。
- `data/.../school/CampusCardLogic.kt` 的 `HOME_URL` / `LibBorrowLogic.LOGIN_URL` —— 登录地址与取数地址同源。

### 一个跨模块的坑（记下来）

`features:seat` **不直接依赖 `:data`**，但它依赖 `:features:common`，而 common 用的是
`api project(':data')` —— 所以 **seat 看得到 `:data` 的 public API**。
A 的复用路径就是靠这个成立的；反过来 `:data` 看不到 seat 的 `internal`，
当初 `WebViewCookieSync` 之所以自己写一份，正是这个不对称造成的。

### 验证

- 全量单测 **660 条全绿**，**条数与重构前完全一致** ⇒ 确认是行为等价的重构，
  没有顺手改掉任何既有行为。
- 真机走查：课表调休配色（v1.9.30/31 之前未目视的项，本次一并确认）、
  座位列表页与会话数据、预约页校区树、「我」页校园服务 —— 均正常。
- ⚠️ **仍未实测**：`syncWebViewCookies()` 只在 CAS 登录流程里被调用，
  要等下次座位会话失效重新登录时才能真机覆盖这条路径。

## 2026-09-29 v1.9.31 调休那天「看得出来」：放假 / 补课的日程换色调

用户反馈：「放假的那一天的课程其实可以变一种颜色以作区分」。

上一版（v1.9.30）在放假列**把学校下发的课程藏掉了**，只留用户自己加的日程。
但藏掉之后那天就是一片空白 —— 用户会以为「这天本来就没课」，连这一周的进度都看不出来。
**要的是「看得见、但一眼知道不作数」，不是「消失」。**

### 改了什么

- **放假列不再隐藏课程**：日程原样保留，整列换成**灰调**（容器色 → `surfaceVariant`、
  文字 → `onSurfaceVariant`），列头的日期也跟着转灰，与「放假」角标、提示条构成三层提示
- **补课列同步换色**：那天装的是**别的星期几**的课（10/10 周六装周四的课），
  用主题第三色（`tertiaryContainer`）标出，与那一条提示条呼应
- **提示条文案**：「放假，无教学安排」→「放假，**当天的课不上**」——
  既然课照常显示，用户需要一个明确的「上不上」的答案
- **配色抽成纯函数**：`ScheduleItemTint` + `ScheduleItemColor.tinted(...)`（进出都是
  `Color`，不碰 `MaterialTheme`）⇒ 以前只能靠肉眼在真机上看的东西，现在能写单测

### ⚠️ 两个坑

1. **`mixColor` 会丢 alpha**：它内部走三参 `Color(r, g, b)` 构造，而边框色本来是
   `secondary.copy(alpha = 0.25f)` —— 一混就变成实线框。所以调色用自写的 `blend()`，
   **保留原 alpha**（有单测钉住）。
2. 靠拢程度（`HOLIDAY_TINT = 0.85` / `MAKEUP_TINT = 0.6`）就是「这个功能看不看得出来」
   的开关，别为了「柔和」随手调小。

### 验证

- 课表模块 **42 条单测全绿**：新增「色调映射」1 条 + 配色 4 条；
  原「放假隐藏学校课程」用例改写为「放假保留全部日程，区分交给配色」

## 2026-09-29 v1.9.30 课表按学校「教学安排调整」修正（放假 / 调休 / 补课）

**修的是「我们的课表会给出错误结论」，不是缺功能。**

学校每学年发 2~4 条《…教学安排调整的通知》，规定节假日放假与调休补课。2026 年这份写明：
国庆 **10/1~10/8 放假**，且 **10/10（星期六）按星期四教学计划上课**。

⚠️ 我们的课表是「**星期几 + 周次**」的循环模板（`CourseScheduleEntity.weekday/weeks`），
**结构上就表达不了「某一天按另一个星期几上课」** ⇒ 10/10 那天会显示「没课」，
10/1~10/8 会显示「有课」。**10/10 缺课是真的损失** —— 而这一天就在 11 天后。

### 做出来的东西

- **列头角标**：放假列标「**放假**」（底色转淡，因为它确实是空的），
  补课列标「**按周四**」；星期几与日期都取自**日期本身**，不再由列下标推断
- **列内容**：放假列隐藏**学校下发的**课程/考试（**保留用户自己的日程**）；
  补课列装**被指定那天的**课程/考试（可直接看教室），并叠加该日自己的自定义日程
- **提示条**：本周确实受调休影响时出现一条（如「10/10（周六）按周四课表上课」），
  右侧「原文」直接在 App 内 WebView 打开学校通知 —— 用户能自己核对，不用只信我们
- **数据层**：抓 `jxzx.bit.edu.cn/jxyx/kctz/`（教学运行 → 课程调整，**免登录**）→
  取最近 3 条「教学安排调整」通知 → 解析 → 缓存 12 小时

### ⚠️ 四条硬约束（单测已锁）

1. **只产出明确写出来的安排，认不出就不产出** —— 没有宽松兜底。
   没有「发布日期」⇒ 整条放弃（无法定年）；「只提上班上课、没写按哪份课表」不算补课。
   宁可少一条，也不要一个静默错误的课表。
2. **年份靠「发布日期」推**：12 月发的通知里写「1月1日」⇒ 次年。
3. **必须去掉「汉字↔汉字」之间的空格**：门户把词拆进不同标签，抽完文本会变成
   `中秋假 期`、`无 教学安排` ⇒ 关键词匹配**静默失败**（原型就这样漏了两天）。
   数字与汉字之间的空格要保留（`共 3 天`）。
4. **取数失败静默降级**：`jxzx.bit.edu.cn` 只确认了校内可达（外网未验证）⇒
   失败就退回旧缓存，再不济返回 null，**绝不抛异常**、绝不因此影响看课表。

### 验证

- 新增 **29 条单测**：解析器 15（3 份**真实通知页面**做 fixture，覆盖表格型与文字型两种正文）、
  缓存编解码 6、课表覆盖 8（含「10/10 装周四的课」「放假保留用户自定义」「不假设第 0 列是周一」）
- 七模块口径 **612 → 641**；其中 `2026 国庆：10月10日周六按周四课表上课` 是本次事故的回归测试

## 2026-09-29 v1.9.29 修：迟到的「10 分钟后上课」（下课后才弹出来）

**现象**（用户截图实证）：15:46 收到一条通知，标题「10 分钟后上课」，
内容「13:20-14:55 · 智能无人系统自主导航技术 · 理教楼402」——
**课早在 14:55 就结束了**，通知却在下课后 38 分钟才弹出来，而且标题还是「10 分钟后上课」。

**根因（两层，都在同一处）**

1. **没有拦「课已经开始」**：`NotifyRepository` 的二次校验只拦了「换了一天」
   （`now.toLocalDate().isAfter(date)`），**从不检查这节课是否已经上完**。
   ⚠️ WorkManager 会被 Doze / 省电策略大幅延后 —— 那天下午设备休眠，
   13:10 该发的任务拖到 **15:33** 才跑，于是原样发出了排期时写好的标题。
   ⚠️ 对照同类实现：**DDL 有 `time.isAfter(now)`、考试有 `examStartAt().isAfter(now)`，
   只有上课提醒漏了这一条** —— 而 `NotifyLogic` 的注释里明明写着「上课提醒过了时刻就不补发」，
   **意图有，实现没落地**。
2. **标题用的是相对时间**：正文早就是绝对时间（`classText` 的注释明确写了
   「相对时间会变成假话」），**但标题不是** —— 排期时写死「10 分钟后上课」，
   系统一延后就成假话。

**改法**

- 纯逻辑抽进 `NotifyLogic`（可单测）：`classLeadAtFireTime` / `seatLeadAtFireTime` /
  `examLeadAtFireTime`，**三类方向按各自的语义区别对待**：
  - **上课**：课已开始 → 返回 null（**不补发**），否则按**实际剩余分钟**重算标题
  - **座位签到**：过了截止**照样发**（铁律：发现得晚也必须立刻补发，错过记违约），
    但标题换成实话（「签到即将截止」）
  - **考试**：已开考 → 返回 null（**与座位相反**，迟到说「马上开考」只会让人更慌）
- 仓库层 `refreshed()` 取代 `stillValid()`：**校验 + 校正标题**一起做，
  Worker 改为投递校正后的提醒。
- 顺手修一个**同类隐患**：`classStillValid` 用 `split(":")[2]` 取日期 ——
  键的第二段是「课程号或课名」，**课名是自由文本**，带一个半角冒号就会整段错位
  → 判成「那天没课」→ **该发的提醒被静默丢掉**。改为按格式取（`dateOfKey`，
  与既有的 `examDateOfKey` 合并）。座位键取截止时刻同理（截止时刻自身含冒号，
  不能 split）。
- 单测 **56 → 68**（提醒模块），七模块口径 600 → 612；本次事故写成回归测试。

## 未发布（随下次发版并入）

### 清理死代码 —— 删约 420 行，**无行为变化**

用 `.workbuddy/archive/tools/deadscan.py` 扫出「声明了但全仓零引用」的符号，逐个复核后删除。
单测 **614 条 0 失败**，与清理前完全一致。

| 位置 | 删掉的东西 |
|---|---|
| `features/theme/Type.kt` | **整文件**（34 行）：Android Studio 新建 Compose 项目的模板残留，定义了 `Typography`，但 `MaterialTheme` 只传了 `colorScheme`、从未传 `typography` —— 等于没接上 |
| `features/theme/Theme.kt` | 4 个从未使用的对比度配色方案 + `ColorFamily` + `unspecified_scheme`（166 行），320 → 154 行 |
| `features/theme/Color.kt` | Medium/HighContrast 四组共 140 行，221 → 76 行 |
| `SeatViewModel` | `clearAuthNotice` / `openSeatMapForReserve` |
| `MainController` | `currentDestConfigAsState` / `startDestId` |
| `WidgetLogic` | `DDL_HORIZON_DAYS` —— 自己就写着 `@Deprecated`「保留只为兼容旧引用」，而**一个旧引用都没有** |
| 其余 | `MotionConstants` 两个淡入淡出常量、`Arguments.NavBarHeight`、`LibBorrowResult.confidentCount`、`CourseEditLogic.overlayToForm`、`MaterialSharedAxis.rememberSlideDistance`、`GotoRequest.clearFocus` |

**刻意保留**（扫描会报，但**不是**死代码，别再删）：

- `ScheduleTabs.FREE_CLASSROOM` / `TRANSPORT` —— 组件跳转的**下标契约**，KDoc 明说「改 tab 顺序必须同步改这里」
- `MaterialSharedAxis` 的 Y 轴变体 —— 与 X/Z 成组的工具 API，砍一半反而是折腾
- `api/` 下与上游**逐字节相同**的文件（`Orders.kt`、`Object.kt`、`Fliters.kt`）—— 保持与上游一致，还要提 PR
- 数据模型里未用的字段 —— 供序列化/解析，删掉等于丢掉 API 形状文档
- 所有 `*Preview` 组合函数与 `src/test` 下的测试类

## 2026-09-29 v1.9.28 修：课表页签被挤成省略号「…」（字显示不全）

- 现象：课表顶部五个页签（课表 / DDL / 动态 / 空教室 / 交通）**全部显示成 `…`**
  —— 用户报「上面的字显示不全」
- 根因：Material3 的 `Tab` 会在标签左右各留约 **16dp** 内边距，且社区多次反馈**无法去掉**；
  再叠加我们自己的 5dp，五个页签分下来每个只剩不到 50dp。用户机器 fontScale ≈ 1.3，
  「空教室」这种三字标签就被省略号整个吃掉（`DDL` → `D…` 正是这个特征）
- 改法：**换成自己排的等宽页签行**（`ScheduleTabRow`）—— 横向内边距只留 2dp，
  指示器位置自己算（等宽格子 × 下标，弹性动画保留）；再加一层
  「放不下就自动降一档字号」的兜底（**单向**降档，不会来回抖）
- ⚠️ 同样的 `TabRow` 还在「话」页与消息页，但它们只有 2~3 个页签、每格宽度翻倍，
  目前不触发；**以后若加到 4 个以上页签，要一并改**
- 顺带：Gradle 缓存第 4 次整片损坏（`groovy-dsl` + `transforms`），按既定处置整体移开重建

## 2026-09-28 v1.9.27 接入**图书馆借阅**（到期提醒）—— 学校 CAS 直接复用

- 数据源找到并打通：`lib.bit.edu.cn` / `mylib.bit.edu.cn` 是**超星智慧门户**
  （不是汇文那类 OPAC），**登录就是学校统一身份认证**，不需要新账号体系
- 「我的借阅」页 `page/330841` → 数据在 `/application/{1715437|1697337}/data`；
  响应是 **JSON 套 HTML**，行数据内嵌在 `<script>` 的 `checkHasData([...])` 里
- `LibBorrowLogic`（纯逻辑，**23 条单测**）：按**字段名**取值、不依赖列顺序；
  ⚠️ **`checkHasData([])` = 真 0 条**、**锚点缺失 = 门户改版必须报失败** ——
  绝不让「取不到」冒充「你没有借书」
- 「校园服务」页新增**图书馆借阅**卡片：当前在借 / 最近应还（含逾期天数）/ 历史借阅数；
  未登录时给「登录图书馆」入口（App 内 WebView，CAS 全程在 `*.bit.edu.cn` 域内）
- 新通知渠道「图书馆借阅」：应还日前 3 天起、以及逾期后各提醒一次；
  ⚠️ **正文不含书名**（通知在锁屏可见；与「出分通知只有课名」同一条边界，单测锁死）
- 单测 **577 → 600**（七模块口径），全量 614 条 0 失败

## 2026-09-28 v1.9.26 研讨间区块改为**常显**（用户反馈「我没看到研讨室」）

v1.9.24 把研讨间区块写成「有预约才渲染」⇒ **从没约过的人根本不知道 App 里有研讨间**。
这与「列表」页空态是**同一个教训**（v1.9.22 刚修过一次：没有数据就把整块藏掉）。
⇒ 已写进 `MEMORY.md` 铁律：**新加的区块不要用「有数据才渲染」当空态策略**。

- 区块改成**常显**：标题 + 独立的刷新入口；空的时候给一张说明卡
- 说明卡讲清两件事：
  1. 这里**能看、能取消**研讨间预约；
  2. **App 内还不能发起预约** —— 研讨间要按「整间 + 时段 + 参与成员 + 申请理由」
     提交申请，与座位「点一下座位就订」完全不是一回事；
     想约就去官方页面（`按钮「去图书馆网页预约」`，走 **App 内 WebView**，不是踢到外部浏览器）。
     约完回本页下拉刷新即可看到并取消。
- 新增常量 `SeatHttp.H5_SEMINAR_BOOKING`（`…/h5/index.html#/bigSeminarRoom`，
  路由名从 h5 主包的路由表里读出来的）
- ⚠️ **刻意不做「假按钮」**：原生化没做之前，给一条**真的能用**的路，
  比给一个点了没反应/跳错地方的「去预约」负责。

### 验证

- 座位单测 173 全绿；APK 已装到 NP05J（versionCode 58 / 1.9.26）

## 2026-09-28 v1.9.25 自检修复：首次安装时会把**历史违约**当成「新增」发通知

自检本轮 6 个提交（v1.9.19~v1.9.24）时发现的**真 bug**。

### 1. 新增检测缺「首次基线」（会发假通知）

`SeatViolationTracker.observe()` 用「本地没见过的 key」判断新增。但**首次安装**时
本地一条 key 都没有 → 服务端列表里**已有的历史违约被整批当成新增**，
用户一开 App 就收到「被记了违约」的通知 —— 而他根本没做错任何事。

更糟的是座位（`type=1`）与研讨室（`type=2`）**共用同一个 key 文件**：
座位那批写进去之后，研讨室第一次拉回来的条目**又**会被整批当成新增。

修法：
- 每类**各存一个基线文件** `seat_renege_keys_<type>`，互相不串味
- 用「**文件是否存在**」区分首次见面（空文件也是有效基线）→ 首次**只建基线、一条都不通知**
- `noticeTitle` 加类别参数：不再把研讨室违约写成「座位违约」
  （通知用户一件的事必须是真的）

### 2. 清掉本轮自己引入的死代码

| 位置 | 问题 | 处理 |
|---|---|---|
| `CampusPlaces.campusOf(place)` | 没有任何调用方 | 改成 `campusOf(campusName)` 并在 `MapViewModel` 里**真正用上**（那里原本手写了一遍同样的查找） |
| `SeatViolationStore.readRaw()` | 没有调用方 | 删 |
| `SeatViolationTracker.reset()` | 没有调用方 | 删 |

### 3. 把「我的推论」从 UI 文案里撤掉

v1.9.24 我在研讨间区块写了「与座位共用每天 2 次取消额度」——**服务端没这么说过**，
那是从「取消走同一个 `/api/Space/cancel`」推出来的。已改成只陈述确定的事
（同属图书馆空间预约、同一后端），推论留在代码注释里。

### 验证

- 全量单测 **591 条 0 失败**（7 个主模块 577，其中座位 173）；无新增编译警告
- 工作区治理：`.workbuddy/screenshots` 133 MB → 4.3 MB，一次性产物统一移入
  `trash-2026-09-28/`（**未删除，等确认**）；新增 `.workbuddy/README.md` 说明目录约定

## 2026-09-28 v1.9.24 接入图书馆**研讨间**（我的预约 + 取消 + 研讨室违约）

用户要求「研究一下研讨间，把这个也接上」。规划里的 B3。

### 研究结论：研讨间不是另一套系统

从 h5 的**静态分包**（不用登录，机械地把 53 个 chunk 全下下来再逐个抠导入关系）确认：
`/api/Seminar/*` 与 `/api/Seat/*` **一一对应**，取消**共用** `/api/Space/cancel`。

| 座位 | 研讨间 | body |
|---|---|---|
| `/api/Seat/date` | `/api/Seminar/date` | `{build_id: <房间id>}` → 日期数组 |
| `/api/Seat/seat` | `/api/Seminar/seminar` | `{room, area, day}` → 时段信息 |
| `/api/Seat/confirm` | `/api/Seminar/confirm` | **表单申请**（主题/内容/手机号/成员） |
| `/api/Member/seat` | `/api/Member/seminar` | 「我的研讨间预约」 |
| 取消 `/api/Space/cancel` | **同一个** | `{id: <预约记录id>}` |

研讨间专属：`/api/Room/list`（区域）、`/api/Room/detail`（月历空闲，标注全天/半天已约）、
`/api/Seminar/detail`（区域详情/设备/`upload`）、`/api/Seminar/group`（按学工号查成员）。
完整契约见 `docs/seatlib-contract.md` 第 8.2 节。

### 本次做了什么

- `SeatApi.getMySeminarReservations()` + `model/Seminar.kt`（含解析单测）
- 仓库新增 `seminars` / `seminarReneges` 两个流；「座 → 列表」页新增
  **「我的研讨间预约」**区块：房间名 + `2026-09-29 14:00-16:00` + 取消按钮
- ⚠️ **取消按钮只在服务端 `status == "2"` 时出现**（h5 也只对 `"2"` 特判），
  其余状态直接显示服务端 `statusname` —— 不给点了会失败的按钮
- ⚠️ **研讨室违约与座位违约分开计**（`reneges` 的 `type=2`）：h5 就是两个页签各算各的，
  规则原文只说「各类违约累计 5 次」，**合并出来的总数没有依据**。
  违约卡多一行「另有研讨室违约 N 次」，明细弹窗分两节
- ⚠️ **违约查询加了 30 分钟自节流**：`refresh()` 在后台最快每 5 分钟被调一次（提醒源），
  再叠两个请求等于每小时多打 24 次
- 研讨间列表**不进** `refresh()`（纯界面数据，由页面按需拉）

### ⚠️ 刻意没做的那一半：发起新预约

`/api/Seminar/confirm` 是**表单申请**（主题/内容/手机号/参与成员/人数上下限），
而且 `/api/Seminar/detail` 收的 `id` 到底是**区域**还是**房间**，从压缩过的 JS 里
**读不出确定结论**。
⇒ **猜错会真的下单成功**（还要占用用户的取消额度），所以这一半留到能探一次真实返回再做。
先把「看 + 取消」做实，比给一个可能下错单的「去预约」按钮负责。

### 验证

- 单测 **576 全绿**（座位 172：+7 条研讨间解析/判据）
- APK 已装到 NP05J（versionCode 56 / 1.9.24）

## 2026-09-28 v1.9.23 违约改用图书馆**权威数据**（推翻 v1.9.19 的本地推算）+ 修下拉刷新残留半圆

### 1. ★ 违约接口找到了 —— 之前的「本地推算」是错的，已整块删除

用户给出 h5 页面 `seatlib.bit.edu.cn/h5/index.html#/my/contract`（我的中心 → 我的违约）。
顺着它的**静态分包**（`assets/contract.*.js` + `assets/my.*.js`，不需要登录就能下）读出：

**`POST /api/Member/reneges` body `{"type":1}` → `{"code":1,"data":[…]}`**
（1 = 座位违约、2 = 研讨室违约；条目字段 `nameMerge/name/time/status/statusname`）

⚠️⚠️ **v1.9.19 判断「服务端没有违约次数接口」是错的**。错因值得记住：
**未登录时它和其他 seatlib 接口完全一样 —— `HTTP 200 + code 10001`**，
所以用假凭据/无 token 盲探时，很容易把「要登录」误读成「没有这个功能」。
⇒ **以后判断「服务端有没有某功能」，先去 h5 分包里找函数名，别只靠未认证探测。**

**改法（以服务端为准）**：

- 新增 `getRenegeRecords()` + `model/RenegeRecord.kt`（含解析单测）；
  `SeatReservationRepository` 增加 `reneges: StateFlow<List<RenegeRecord>?>`
  （**`null` = 还没拉到 ≠ 0 条**，UI 必须区分，否则把「不知道」显示成「没有违约」）
- 「列表」页的违约卡改为显示图书馆数据 + **「明细」**弹窗（每条场馆/座位/时间/状态）+ 「刷新」
- **删掉**：`Watch`/`detect`/`upsert`/手动补记/撤销/清空 —— 数字以服务端为准，
  本地改它没有意义（保留反而制造第二个真相）
- **新增违约通知**保留，但判据换成「服务端列表里出现了本地没见过的 key」
  （接口不给 id，用 `nameMerge|name|time` 合成）；挂在 `refresh()` 里，
  所以**组件后台刷新也会顺带检查**，不开 App 也能收到提醒
- 取消预约不再需要在本地打标记（原来是为了防「主动取消被判违约」，现在没有推算就没有误判）

### 2. 修：不下拉时页签下面露出**半个灰圆**

material3 1.2.0-rc01 的 `PullToRefreshContainer` **不刷新时不会把自己完全藏起来**
（只上移约半个高度，而父 Box 默认不裁剪）→ 卷的「动态」页与座的「列表」页都能看到半圆。

- 改为 `if (state.progress > 0f || state.isRefreshing) { PullToRefreshContainer(...) }`：
  手指一拉就出现，回弹到 0 自动移出组合，不影响下拉手感。

### 验证

- 单测 **569 全绿**（座位 165：删掉 11 条推算用例、新增 6 条解析 + 14 条新逻辑）
- 真机（NP05J）：动态页 / 列表页已无残留半圆；违约卡显示图书馆数据
- 契约文档补上第 8.1 节（含上面那条方法论教训）；探针
  `.workbuddy/archive/tools/renege_probe.py`

## 2026-09-28 v1.9.22 列表页空态改成概览 + 补「理教楼」别名（真机走查发现）

### 1. 「列表」页空态不再是一堵墙（用户反馈）

用户反馈：「没有预约的时候上面只显示暂无预约，其实还可以显示很多东西」。

根因是这一页有**「空态提前 return」**：只要没有预约、没有任务，整页就只剩一句
「暂无预约」并直接返回，把**违约计数、规则、取消次数、去预约入口**全挡掉了
（v1.9.21 只是让「有违约记录时不进空态」，治标；这次把空态本身去掉）。

- **删掉空态提前 return**，让列表永远渲染；空态降级成列表里的**一个卡片**：
  「还没有座位预约」+ 每天 6:00 起可约 / 开放 08:00-22:30 + **「去预约座位」按钮**
  （切回同一页的「预约」页签）+ **「查看完整预约规则」** + 今天还剩几次取消。
- 于是没有预约时这一页会显示三块：**引导卡 → 违约计数卡 → 完整规则入口**，
  而不是一句干巴巴的空话。
- 「去预约座位」的跳转带 `popUpTo`，反复点不会把回退栈越堆越深。
- 空态时**不再重复**放页面底部那个「查看座位预约规则」入口（引导卡里已有一个）。

### 2. 补「理教楼」别名 —— 真机课表里实际出现的写法

在 NP05J 上抓课表时看到 **`理教楼406`**，而地点表只有 `理科教学楼` / `理科楼` 两个别名
→ **匹配不上、按钮不会出现**。查证：理科教学楼就是良乡南校区的日常教学主楼
（校内文件里叫「数字化基础教学楼 1 号楼」，校内报道亦称其为同学日常上课的
「理科教学楼」），学生与教务简称 **理教**；**与南邻的「理学楼」是三栋不同的楼**。
补上别名 `理教楼` / `理教`，并把真机抓到的教室串写成回归测试。

⚠️ 同批次还看到 **`前沿楼 238`**：那是 **前沿交叉科学研究院 A/B/C 楼**（2024~2025 新建，
C 楼 2025-06-30 才竣工）—— **OSM 上还没有这几栋**，拿不到可信坐标，
**所以没有收录、不会出现按钮**（宁可没有，也不指错）。需要的话给个坐标就能补。

### 3. 真机走查记录（v1.9.22，NP05J / Android 16）

- **座位「列表」页空态**：`还没有座位预约` + 每天 6:00 起可约 / 08:00-22:30 +
  「去预约座位」+「查看完整预约规则」+ 今天还可取消 2 次 → 下面接 **`违约 0/5`** 卡
  （0 次时只显示「补记」，撤销/清空按设计隐藏）。✅ 与预期一致
- **教室 → 地图**：课表点「操作系统」（文萃楼I404）→ 详情里出现「上课地点：文萃楼I404」
  与 **「在地图上查看」** → 点击后跳到「图」页，提示条 **「已定位到文萃楼I」**，
  地图正落在那栋楼上。✅ 端到端通过
- 截图：`.workbuddy/screenshots/v1.9.22-seatlist-empty.png`、`v1.9.22-map-locate.png`

## 2026-09-28 v1.9.21 修：有违约记录但没有预约时，违约卡片被「暂无预约」空态吞掉

v1.9.19 的违约卡片写在「列表」页的 `LazyColumn` 里，而这一页**在没有任何预约/任务时
会直接进空态并提前 return** —— 于是「已有违约、但当前没有有效预约」这一**最常见的情形**
（没签到 → 座位被释放 → 列表就空了）恰恰看不到违约次数。

- 空态条件补上 `violations.isEmpty()`：有违约记录时走正常列表，卡片照常显示在最上面。
- 无违约、无预约时仍是原来的「暂无预约」空态（不拿一个空卡片占位）。

单测不变（573 全绿）；本条是纯 UI 可见性修复。

## 2026-09-28 v1.9.20 课表教室 / 考场 → 地图定位

规划第十九节 C4。地图与课表两个模块早就都有了，**缺的只是把它们接起来**。

### 做了什么

- 新增 `features/map/CampusPlaces.kt`：**41 个地点**（良乡 28 / 中关村 13）
  + 归一化 + 最长别名匹配 + 跨模块跳转的中转 `MapTargetHolder`。
- 课程详情与考试详情里，只要教室**匹配得到坐标**就多一个「在地图上查看」按钮 →
  跳到「图」页并**直接落在那栋楼**（z18，比校区级更近），定位后弹「已定位到文萃楼 I」。
- 匹配规则：按**命中的最长别名**优先 ——
  `文萃楼I404` 一定落到文萃楼 I，而不是折到楼群中心；
  不带区号的 `文萃楼404` 才退回楼群中心（A~M 各分区坐标的几何中心）。
  全角 / 空格 / 小写字母都先归一化（教务数据里真有 `Ｉ４０４` 这种）。

### ⚠️ 坐标不是猜的，但也不是全的

- **全部来自 OpenStreetMap**（Overpass API 2026-09-28 拉取）：良乡与中关村在 OSM 上
  都有**带名字的建筑多边形**（`文萃楼A`…`理学楼C`、`综合教学大楼`、中关村 `主楼`/`中心教学楼`…），
  直接取 `center` 即可。中关村的楼还用校区多边形（`amenity=university` way 30748230）
  筛过一遍 —— 那一片紧挨着人大与农科院，**不筛会把别人的楼当成我们的**。
- **良乡只收主校区**（约 39.722°N 以北）：OSM 在 39.715~39.720 还有一片
  「图书馆 / 经济学院 / 计算机楼」，但那不属于北理工（良乡高教园区里有别的学校）
  —— **宁可不收，也不把人指到别的学校去**。
- **珠海 / 嘉兴暂不收录**：那两片 OSM 数据太稀，没有可信的建筑坐标。
  ⇒ 匹配不到时**明说「暂未收录」**，而不是退回「跳到校区中心」糊弄过去 —— 指错楼比不指更糟。

### 验证

- 单测 **+12**（`CampusPlacesTest`），合计 573 全绿：锁住带区号匹配、简写、
  全角/空格归一化、`null` 兜底、别名不重复、校区名与 `MapCampus.ALL` 对得上。
- ⚠️ **真机 UI 未验证**（本次未连机）；地点表是静态数据，风险主要在
  「教务的教室写法有没有被别名表覆盖」——真机上看到没按钮的教室，补别名即可。

## 2026-09-28 v1.9.19 座位违约计数（本地台账 + 提醒 + 可手动修正）

规划第十九节 B2。

### 为什么需要它

规则是「**各类违约累计 5 次 → 暂停预约权 7 天**」（`docs/seatlib-contract.md` 第 10 节）。
这是整套 App 里**后果最重**的一条，而座位系统**不提供任何违约次数接口**、
官方前端也从不提示 —— 用户往往在「已经被停用」的那一刻才知道自己攒满了 5 次。

我们原来只有「签到时限提醒」（**事前**），缺的是「已经违约几次」（**事后**）。

### 做了什么

- 新增 `features/seat/SeatViolationLogic`（纯逻辑）+ `SeatViolationStore`（`filesDir/seat_violations`）
  + `SeatViolationTracker`（执行者），构成一份**本地违约台账**。
- **「先登记、后判定」**：见到一次预约就记进跟踪表（含签到截止时刻），
  过了「截止 + 30 分钟宽限」仍未见签到才落账并通知。
  ⚠️ **不能只按「这次还在不在列表里」判** —— 违约的预约会被服务端**释放**并从有效列表消失，
  那样会把最常见的一路**系统性漏记**。
- 通知（新渠道「座位违约」，HIGH）正文带**累计次数与剩余次数**：
  `座位 018 签到已超时 · 已记 1 次违约，累计 2 次，再 3 次将暂停预约 7 天`
  —— 单次违约本身没感觉，「离 5 次还有多远」才是这条通知的价值。
- 「我的预约」页顶部新增**违约卡片**（`违约 2/5` + 摘要 + 最近一次），
  剩 1 次到上限时转警示色；提供 **补记 / 撤销 / 清空** 三个手动入口。
- 主动取消预约会把它从候选里划掉（`markCancelled`）——
  否则过了截止就被判违约，那是对**正确行为的误罚**。

### ⚠️ 三个刻意的取舍

1. **它是推算，不是权威数据**。服务端不返回签到时刻，判据只能是
   「截止已过 + 从未观察到使用中/暂离」。用户在网页端取消、或服务端提前释放记录，
   都可能让我们**多记或漏记** ⇒ UI 明确写明「按本地记录推算」，并给手动修正入口。
2. **宽限 30 分钟**：给服务端状态更新与「卡点刷卡」留余地。宁可晚判，不要误报。
3. **违约时刻记「截止 + 宽限」而不是「打开 App 的时刻」** ——
   App 三天没打开也不会把违约时间写成打开那天，台账才能与人对得上。

### 验证

- 单测：**25 条新增**（`SeatViolationLogicTest`），锁住宽限期内不判、已签到/已取消不记、
  同一条只记一次、违约时刻确定性、编解码往返（含 `|` 转义与坏行跳过）。
- ⚠️ **真机 UI 未验证**（本次未连机）；判定路径需「预约 → 不签到 → 等过截止」才能触发，
  现实中得等真有一次违约才能看到。

## 2026-09-28 v1.9.18 校园网流量趋势 + 月末超标预测

规划第十九节 C1。

### 为什么需要它

校园网只给一个「本月已用 366 GB」的累计值 —— 它回答不了用户真正想知道的：
**这个月会不会用超**（300 GB 后限速）。

### 做了什么

- 新增 `data/.../school/CampusNetTrafficLogic.kt` + `CampusNetTrafficStore`：
  每次成功取到校园网数据就本地记一条 `(时刻, 累计字节)`，据此算出
  **今日用量 / 近 N 天日均 / 按当前速度推到月末的总用量**。
- 详情页新增两行：**「今日用量」** 与 **「日均与预测」**
  （`日均 15.0 GB（近 2 天） · 月末约 250.0 GB`，越过阈值时补「按此速度会超限速阈值」）。
- ⚠️ **与一卡通余额趋势最大的不同：计费周期会重置** —— 接口 `[6]` 是**按计费周期累计**的，
  换周期就归零。采样**必须检测重置**（新值 < 上一条 ⇒ 旧采样全部作废），
  否则会算出「负的增量」这种荒谬结果 —— 这条有专门单测锁住。
- ⚠️ **算不出就空着**：今天只采到一次 → 今日用量显示「—」；采样跨不满一个自然日 →
  「数据积累中（还需攒 1 天才能算日均）」。**绝不显示 0**（0 会让人以为今天没用流量）
  或编一个预测。
- ⚠️ 月末预测**假设计费周期 = 自然月**（学校门户就是显示成「本月」）→ 这是**估算**，UI 已说明。

### 验证

- 单测 **536 全绿**（本轮新增 20）
- ⚠️ **真机 UI 未验证**：手机处于锁屏（凌晨），不去猜密码。
  且趋势本就需要**攒满一个自然日**才能算出日均 —— 首次进入显示「数据积累中」
  是**正确行为**而非故障，隔天再看即会出现「日均 + 月末预测」。

## 2026-09-27 v1.9.17 新增「交通」页：良乡摆渡车「下一班」

### 1. 课表页新增第 5 个页签「交通」

- 课表页早就不只是课表了（课表 / DDL / 动态 / 空教室），本质是**校园学习生活工具的聚合**；
  空教室是「去哪儿自习」，交通是「怎么出去」，同类。
  ⚠️ 页签**只能追加在最后** —— `ScheduleTabs` 的下标是组件跳转与 `WidgetPageStore` 依赖的
  （插在中间会让「点 DDL 行跳 DDL」串页），所以新页是 `TRANSPORT = 4`，0–3 一个没动。
- 页面内容：**站点切换**（地铁站 / 徐特立图书馆）+ **时刻表版本**（自动（按星期）/ 工作日 /
  周末及节假日）+ **「下一班 HH:mm · 还有 N 分钟 · 今天还剩 N 班」** +
  今日班次按小时分组（**已发车的分钟显示为浅色**）+ 数据来源与提醒。
- 「现在」每 20 秒自刷新（倒计时跟着走）；页面不在前台时不刷新（由 `active` 控制）。

### 2. 时刻表数据：站点站牌实拍（详见 `docs/campus-bus.md`）

- 站牌上就是**两套完整表**：工作日 39 班 / 周末及节假日 50 班，两个站点各一套（共 178 条）。
- 数据固化在 `data/.../data/bus/ShuttleLogic.kt`，`ShuttleLogicTest` **15 条**锁住
  条数（对应站牌班次编号 1–39 / 1–50）/ 严格递增 / 首末班 / **工作日午间与下午的空档确实存在**。
- ⚠️ **本页不联网**：摆渡车没有实时到站数据，所以只做「按表推算」，**不假装实时**。
- ⚠️ **法定节假日与调休判断不了**（App 只能按星期）→ 给「自动」+ 手动切换；
  寒暑假是第三套表、我们没有数据 → 页面上直接提示**以 i北理 为准**。

### 3. 与最初计划的两处调整（都是调研后收的）

- **不做班车**：班车要在 i北理 **购票预约**（学生最多提前 1 小时），**发车提醒没有意义**；
  且时刻表数据互相矛盾（官方图 21:10 vs 第三方 22:50，差 1 小时 40 分）→
  **宁可少做，也不给可能错的时间**。
- **暂不做发车提醒**：摆渡车 16 分钟一班、错过等下一班即可，"提醒"的价值远不如"看一眼下一班"。

### 验证

- 单测 **516 全绿**（本轮新增 15）
- 真机截图：周日打开 → 自动选中「周末及节假日 · 共 50 班」，
  **下一班 17:46 · 20 分钟后 · 今天还剩 18 班 · 这是第 33 班**（对照站牌，第 33 班正是 17:46 ✓），
  已发车的分钟为浅色 ✓

## 2026-09-27 v1.9.16 补上 OSM 署名（合规欠账）

- 地图瓦片来自 **OpenStreetMap**（`map.bit101.flwfdd.xyz` 只是一层反代，响应头
  `x-tilerender: azure-02.openstreetmap.org` 可证）。OSM 数据是 **ODbL 授权、
  明确要求署名** —— 这是**许可条件**而不是可选项；而从上游原版到我们，一直都没有署名。
- 做法：地图页**右下角**一行 `© OpenStreetMap contributors`（半透明底、可点击跳
  `openstreetmap.org/copyright`）。
  位置是挑过的：左上角是 FAB 列、底部中间是设置栏（弹出时占用），只剩右下是空的 ——
  设置栏弹出期间会临时盖住它，关掉即露出，可接受。
- 点击跳转用 `runCatching` 包住：打不开就算了，**署名本身已经显示出来**，
  不为了跳转把体验搞脆。
- ⚠️ 这件事在 v1.9.13 的文档里就记下了（`docs/next-round-plan.md` 第十四节「合规缺口」），
  一直挂在待做；本次收掉。

验证：单测 **501 全绿**（本次无逻辑改动，只加了一行 UI）；真机截图确认位置与样式。

## 2026-09-27 v1.9.15 修出分检查的失败归类：把「学校拒绝登录」和「网络失败」分开

起因：真机设置页显示「最近检查：09-27 14:52 · **获取失败，稍后重试**」。

### 怎么查的

用**假凭据**直接打认证主机的成绩接口（零风险 —— 端点存在性探测，不会碰到真实账号），
结果发现**服务端把原因写在响应里，而 App 根本没读**：

```
POST https://login.bit101.flwfdd.xyz/api/jwb/bit101/score  →  HTTP 202
{"detail":{"challenge_id":"…","status":"failed","ready_services":[],
           "error":"用户名或密码错误 [status=401, redirects=0, risk=ustc-token, flow=replaced]"}}
```

轮询接口（`GET /api/auth/{id}`）也带同样的 `status` + `error`。

### 查出来的三个缺陷

1. **归类错（最要紧）**：`query()` 只拦了 `waiting_sms`，**没拦 `failed`**；
   `failed` 一路落到 `Err(FAILED)` → 文案「获取失败，稍后重试」。
   但 `failed` 的典型原因是学号或密码不对 —— **重试永远不会成功**，用户会一直等下去。
   → 新增 `Code.AUTH_FAILED`，文案写「学校未通过本次登录：<服务端原话>（重试无效，请先确认学号与密码）」。
2. **白轮询**：`start` 已经 `failed` 了还进轮询循环 → **25 次 × 400ms = 10 秒空转、
   25 个无用请求**，每 12 小时来一次。→ 现在起挑战阶段就终结的直接返回。
3. **原因被丢掉**：`Challenge` / `Status` 模型里根本没有 `error` 字段。
   → 补上并存进状态文件（`ScoreCheckStore.Status.detail`）；设置页只展示 `[` 之前的人话
   （方括号里是 `status=401, risk=…` 这类技术细节，摆在界面上只会淹没真正的原因）。

### 顺带修的

- **`expired` 与 `failed` 分开**：前者是"这次没赶上"（下次还有机会），后者是"被拒"（要去改密码）。
  原来 `isTerminal` 把两者混在一起，文案只能取最模糊的那个。
- **考试提醒的键解析不再依赖位置**：`NotifyLogic.examDateOfKey` 改为**按格式认**日期段。
  键里的第二段是「课程号或课名」，课名是自由文本 —— 万一含一个半角冒号，按位置取
  就会整段错位 → worker 二次校验判成「这场考试不存在」→ **该发的提醒被静默丢掉**。
- `ScoreLogic` 头部注释还在写「`/scores` 形状未经验证、App 此前从未调用过它」—— 早已过时
  （数据源已换成认证主机的挑战流程）。

### 验证

- 单测 **501 全绿**（本轮新增 8 条：带原因的编解码往返、老格式兼容、分隔符净化、
  认证被拒文案、被拒与过期分开、键解析不依赖位置）
- **真机实测**（设置 → 提醒 → 立即检查一次）：`最近检查：09-27 15:51 · 已同步 50 门课` ✅
  → 健康路径完全正常，**出分链路是通的**；此前「没提醒」只是因为**没有新出分**
  （50 门课已进快照基线）。
- ⚠️ **诚实说明**：这条实测结果同时说明 **14:52 那次失败不是密码错**（密码是对的），
  更像学校侧或网络的一次性故障 —— 也就是说「稍后重试」在当时**恰好是准确的**。
  这次修复的价值在于：下次真出问题能看清服务端给的原因，且不再白轮询 25 次。
- 错误路径（`failed`）在真机上构造不出来（密码是对的），由单测锁定。

## 2026-09-27 v1.9.14 考试安排：列表入口 + 考前一天/考前双提醒

上轮审视后选定的 B1（数据早就在本地躺在，缺的是入口与提醒）。

### 1. 课表页新增「考试安排」列表

- 课表页右下角 FAB 组新增一颗日历图标 → 打开**本学期全部考试**：
  **正在进行**的排最前（errorContainer 红）、未开始按时间升序、考过的垫底，
  每条显示 `课名 + 还有 N 天` / `明天 08:00 - 10:00` / `考场 · 座位号`。
- 点条目进原有的考试详情弹窗（可「添加到系统日历」）。
- 空态给出**两条**可能原因（本学期还没排考 / 本地没同步过）+ 一个「从学校同步」按钮
  —— 课表页的「获取课程表」只在课表为空时出现，设置里的入口又藏在三级菜单，
  这里给一个**手边**的。
- 排序与倒计时文案抽进纯逻辑 `ExamListLogic`（**17 条单测**）。
  边界口径：**刚好到开始时刻算「进行中」**（不是未开始）、**刚好到结束时刻算「已结束」**
  —— 第二句正是 `!endAt.isAfter(now)` 而不是 `endAt.isBefore(now)` 的原因。

### 2. 新增第六类提醒：考试

- **两个窗口**：考前一天（固定提前 24 小时）+ 考前 N 分钟（默认 60，选项 30/60/90/120）。
  下限比上课提醒大得多：考试要提前到场找座位，提前 5/10 分钟才动身来不及。
- ⚠️ **与座位签到方向相反：过了时刻不补发** —— 「1 小时后开考」迟发就是假话，
  都开考了才弹提醒只会添乱。这与「签到发现得晚也必须立刻补发」正好对立，
  两边都写进了代码注释与 `docs/notify.md`。
- 通知正文 `08:00-10:00 · 高等数学 · 文萃楼I404 · 座位 012` ——
  **座位号是考试独有的**（上课提醒没有这个概念）。
- 渠道 `exam_reminder` 给 **HIGH**：考试只有一次机会，错过无法补救。
- 去重键 `exam:{课程号或课名}:{日期}:{窗口}`：⚠️ **刻意不带具体时刻** ——
  服务端把 08:00 微调成 08:30 时，带时刻会把「已提醒过」作废 → 重复打扰。
- 设置页新增「考试提醒」组（总开关 / 提前一天 / 提前时间）。

### 3. 顺带

- `ExamScheduleEntity` 增加 `startAt` / `endAt` 扩展属性（data 层）：
  **提醒排期**（`features:notify`）与**考试列表**（`features:schedule`）共用同一份换算，
  而这两个模块互不依赖 —— 各写一遍迟早会在跨天这种边界上走偏。
  扩展属性无 backing field，不影响 Room 建表。
- 设置页「提醒设置」副标题从「上课与作业截止提醒」（早已过时）改为
  「上课 / 作业 / 座位 / 考试 / 出分 / 网费」。

### 验证

- 单测 **493 全绿**（data 154 / seat 145 / widget 69 / notify 54 / setting 36 /
  schedule 29 / map 6），本轮新增 **31 条**（考试提醒 14 + 考试列表 17）。
- 真机：课表页 FAB 组出现日历图标 → 对话框打开、空态与「从学校同步」按钮正常 →
  点同步**成功但返回 0 场**（本学期确实还没排考，所以列表为空是**正确**的，不是拉取失败）→
  设置 → 提醒设置里「考试提醒」三档齐全。
  ⚠️ **有数据时的列表渲染未在真机验证**（本学期无考试数据）。排序 / 状态 / 文案由 17 条单测锁定，
  渲染用的是项目内既有的组件模式。

## 2026-09-27 v1.9.13 地图页补上嘉兴校区（附「查不到坐标时怎么办」的可复现方法）

- **地图页新增第四颗按钮「嘉」= 嘉兴校区**，与乡/村/珠 一致：点击定位 + 弹「已切换到嘉兴校区」+ 按钮高亮。
  坐标 `120.7399°E, 30.8326°N`（→ `x=0.835389, y=0.409893`）。
- **坐标取的是「院区中心」，不是那个 POI 点**（这点踩过）：
  百度 POI「北京理工大学长三角研究院」标在**院区东侧边缘**，直接用会偏出约 240 m；
  院区一期 500 亩、建筑群实测跨度约 570 m，最终坐标是在百度**卫星图**上量出建筑群
  范围后取的中心。核对到的第三方信息：官方地址**东方北路 1940 号**（教育部批文，与
  百科一致）、院区在**银杏天鹅湖**畔、一期南区块已投用、紧邻杭州师范大学附属油车港中学西侧，
  并且配套「改造提升马厍老街」。
  ⚠️ **这套底图其实是 OpenStreetMap 官方瓦片**（响应头 `x-tilerender:
  azure-02.openstreetmap.org` 可证，`map.bit101.flwfdd.xyz` 只是反代）。OSM 是**社区众包的
  实时数据**，**没有「截止到某年」的快照**；院区那片 OSM 上只有 15 个要素、
  **最后编辑 2024-10-05**，既无 `amenity=university` 面也无校名，只有 5 栋无名建筑
  —— 所以地图页跳过去看着像农田，**是社区数据缺口，不是底图旧**。
  ⚠️ 另外 OSM 是 ODbL 授权、**要求署名**，地图页目前没有署名（合规缺口）。
- **这个坐标来得不容易，过程值得记下来**（嘉兴是新校区，网上只有文字地址）：
  - 招生章程/新闻只给地址「浙江省嘉兴市秀洲区油车港镇东方北路 1940 号」——**没有任何坐标**
  - OSM / Overpass / Nominatim 里**没有这所学校**（嘉兴其他高校都在，唯独它没有），
    连「北理工长三角研究院」公交站都没收录
  - 高德 `ditu.amap.com` 的 POI 接口是阿里反爬（punish 页，带 Cookie/Referer 也不行）；
    百度 `map.baidu.com/?qt=s` 要验证码，`qt=inf` 也是
  - 瓦片底图上**校园还没画出来**（2025 年才投用，底图数据早于建成），扫遍油车港镇/塘汇/王江泾
    一带十余张拼接图，只有村庄、鱼塘、莲泗荡、南官荡
- **最后走通的路：借百度地图 POI 的「分享链接」让百度自己把坐标说出来**
  1. 手机百度地图搜到该地点 → 分享 → 复制链接，形如
     `https://map.baidu.com/?newmap=1&s=inf%26uid%3D<uid>&sharecallbackflag=poiDetailPage`
  2. 用无头 Chromium 打开它，等 SPA 渲染完，**读 `location.href`** —— 百度会把自己算好的坐标
     写进地址栏：`.../poi/北京理工大学长三角研究院/@13442229.78,3589392.66,19z?uid=...`；
     页面自身的 `qt=detailConInfo` 响应里也有 `"geo":"1|13442329.28"` / `"x"/"y"`
  3. 该值是 **BD09-MC**，依次 BD09-MC → BD09 → GCJ02 → **WGS84**（瓦片用的是 WGS84，
     直接把 BD09 当 WGS84 用会**偏出约 1 km**）
- ⚠️ **两个坑**（都踩过，写进 `MapCampus` 注释了）：
  - `s=inf&wd=<名称>`（按名称查）会**静默回落到北京视角**，看着像成功、其实给的是默认坐标；
    **只有带 `uid` 的分享链接可靠**
  - 在页面内 `fetch('?qt=inf&uid=...')` 会**挂住**（页面自己的请求被反爬参数保护），
    别走那条路，读地址栏即可
- **真机验收**：图页出现 乡/村/珠/**嘉** 四颗按钮，默认高亮「乡」落在良乡校区；点「嘉」→
  顶部弹「已切换到嘉兴校区」、按钮高亮，地图落在**油车港镇西侧**——图上可见
  **「孔家港」「罗家甸」「荡西」「吴家湾」「油车港镇实验小学」**与那条主干道（油黎公路）。
  其中「孔家港」正是用户截图里 POI 上方的同一地名，方位一致 ✓
- 单测：`MapCampusTest` 的期望表与城市范围表各补一条（共 **462 条全绿**，map 模块 6 条）。
  ⚠️ 另更正一处旧记录：v1.9.12 的 `versionCode` 是 **44**（不是 43）。

## 2026-09-26 v1.9.12 地图页：所有校区一键切换 + 切换提示

- **地图页不再只有「乡 / 村」两颗硬编码按钮**，改成按校区表自动生成，新增**珠海校区**：
  - `MapCampus`（新文件）集中放校区表：校名 / 按钮单字 / 归一化坐标 / 缩放倍率，
    顺序 = 按钮顺序，第一个是进页面的默认定位（仍是良乡）
  - 切换后弹提示 **「已切换到 XX 校区」**，并且**当前校区按钮高亮**——
    地图本身能拖，「点了没动」和「跳走了」在眼里是一样的，必须有反馈
  - `MapScreen` 从无参改成收 `MainController`（只为弹提示），`IndexScreen` 相应传参
- **坐标是怎么定的（可复现）**：瓦片服务是**全球墨卡托**、只提供 z15~z18，
  于是写成换算 `x=(lon+180)/360`、`y=0.5-ln(tan(45°+lat/2))/2π`，
  拿现存的 `0.823083/0.37873` 回代验证（= `116.3099°E,39.9584°N`，与中关村南大街 5 号差 ~80 m），
  再去瓦片上**逐个按图索骥**确认落点有校区：
  - 良乡 `116.1666°E, 39.7290°N`、中关村 `116.3099°E, 39.9584°N`（沿用原常量）
  - 珠海 `113.5370°E, 22.3708°N` —— 图上就是「北京理工大学（珠海）」校区正中
    （周围是外国语/商学院/航空学院等学院楼、文体中心、读书岛、学生宿舍 25–40 栋）
  - ⚠️ **西山实验区未收录**：它是国防实验区，公开地图不给校区多边形（在瓦片上查过
    冷泉东路一带，只有居民区/公交首末站），加了只会跳到一片普通居民区
- 探测用的工具落在 `.workbuddy/archive/tools/map_tile_probe.py`（拼接瓦片 + 画十字标记 + 经纬度反查）
- 单测：新增 `MapCampusTest` 5 条 —— 把每个校区**反算回经纬度**断言落在期望城市、
  与标注值差 < 500 m，另加往返自洽与「按钮单字唯一」。这类常量抄错一位就会把地图带到几十公里外，
  而纯 UI 行为单测覆盖不到，所以专门锁一道
- 单测合计 **462 全绿**（新增 map 6）

## 2026-09-26 v1.9.11 空教室三级折叠 + 一卡通余额趋势 + 两处小修

- **空教室改成「校区 → 教学楼 → 教室」三级折叠**（用户要求）
  - 原来只列**当前校区**的教学楼。现在一次拉全部校区的楼（`getBuildingInfos()` 不带
    `campusCode` 时 SDK 不加校区过滤参数），客户端按 `XXXQDM` / `XXXQDM_DISPLAY` 分组
    （纯逻辑 `CampusGrouping`，6 条单测）
  - 设置里的「当前校区」改名 **「默认校区」**：它现在只决定「哪个校区排最前 + 进来自动展开」
  - ⚠️ 拉全部失败/返回空时**自动退回「只取默认校区」**（= 改版前的老行为），不会比原来更差
  - 布局不新增主题色：校区层用中性 `surfaceContainerHigh`，避免与右下角 FAB、
    教室卡片糊在一起（那是原实现踩过的坑）
- **一卡通余额趋势**（用户要求，「用余额差替代拿不到的流水」）
  - 每次成功取到余额就往 `filesDir/campus_card_balance_history` 记一笔采样
    （纯文本 `时刻|金额`，可直接 `adb shell cat` 看）
  - 详情页显示 **`今日 -¥5.95 · 近 7 天 -¥25.95`**；正数是充值、负数是消费
  - 口径诚实优先：今天只采到一次就说不出「今日变化」（不给错数）；历史不足 7 天时
    如实写「近 3 天」而不是硬说 7 天；窗口内没有采样就只报今日
  - 同一天、金额没变的连续采样**合并**（保留最早那条），文件不会被无效重复撑大
  - 一条历史都没有时显示「记录中（攒够历史后显示变化）」而不是整行消失
  - 纯逻辑 `CampusCardBalanceLogic`（18 条单测）
- **修：桌面组件点课表条目没跳到课表 tab**
  - `WidgetLine.openTab` 为 null 时，`GotoRequest.Focus(tab=null, key=null)` 会被 `takeIf`
    判成「无附加信息」丢掉 → `TabPager` 拿到 `requestedPage = null` 就不切页。
    App 已经停在课表页的 DDL / 动态 tab 上时，点课程行就会「毫无反应」
  - 现在课程行与**空闲行**都显式带 `openTab = ScheduleTabs.COURSE`（空闲行也一并变可点：
    整页语义都是「进 App 看课表」，只有课程行能点会让人觉得空档处坏了）
- **修：一卡通详情页余额少了 `¥`**（服务端给的是裸数字 `34.05`）
- 单测：`data` 154（+18）/ `features:schedule` 12（+6）/ `features:widget` 69 / 合计 **456 全绿**

## 2026-09-26 v1.9.10 详情页字段补全 + 工程卫生清理

- **一卡通详情页**：遍历展示服务端下发的**全部条目**（余额 / 过渡余额 / 芯片余额…）——
  原来只显示第一条，会把「过渡余额」这类对账信息漏掉
- **校园网详情页**：「本月已用流量」改为 **`366.4 GB / 300 GB（已超限速阈值）`**，
  一眼看到离限速还有多远（`CampusNetLogic.trafficStatusText`，纯函数 + 单测）
- **限额常量单一来源**：`LIMIT_BYTES` / `WARN_BYTES` 从 `features/notify` 移到
  `data/school/CampusNetLogic`，提醒侧（`NetFlowChecker` / `NotifyCenter`）反向引用
  —— 原来两处各写一份 300 / 270 GB
- 卫生清理：
  - 删 3 个从未使用的权限（READ_PHONE_STATE / ACCESS_WIFI_STATE / ACCESS_NETWORK_STATE）
  - 删死常量 `PaperUrl` / `CourseUrl` / `MessageUrl`（`ScoreUrl` 保留：v1.9.8 起在用）
  - 删零调用函数 `NotifyAppStartup.resetAndReschedule()` / `cancelAll()`
  - `nowEpochSeconds` 注释写明用途（界面不展示，用于数据新鲜度校验 / 单测）
- 评估后**决定不做**：网络超时统一 —— OkHttp 默认 read 超时 10s 已能防挂死，
  且没有超时投诉；统一改动反而可能影响 webvpn 慢链路
- 单测：`CampusNetLogicTest` 9（新增本月流量文案）、`NotifyLogicTest` 36、`NetFlowLogicTest` 4

## 2026-09-26 v1.9.9 出分提醒复活：成绩接口迁移到异步挑战流程（真机已通）

**背景**：v1.9.8 查明旧的 `GET /scores` 恒 404 —— 出分提醒**从未触发过**（不是解析问题）。
本轮从 BIT101 网页版逆向出新契约并接上，真机实测**已同步 50 门课**，链路复活。

- **新的成绩链路**（`ScoreQueryApiService`，挂在认证主机 `login.bit101.flwfdd.xyz`）：
  `POST /api/jwb/bit101/score {username,password}` → `202` challenge_id + access_token
  → `GET /api/auth/{id}`（头 `X-Challenge-Token`）轮询到 `ready_services` 含 `jwb`
  → 带 `Authorization: Bearer` 再请求原路径，`data` 是「第 0 行表头」的二维数组
- ⚠️ **加了 12h 限频**（`ScoreQueryLogic.CHECK_INTERVAL_MS`）：新流程每次检查都要用账密
  走一遍**学校统一身份认证**，而检查触发点是「App 启动 + 每日任务」——不限频等于每次开
  App 登录一次，必撞学校风控（2026-09-26 实测：短时间多次登录 → `waiting_sms`）
- ⚠️ **修掉一个真 bug（课程列定位）**：真实表头 `['序号','开课学期','课程编号','课程名称','成绩',…]`
  里 `课程编号` 在 `课程名称` **之前**，而原实现 `contains("课程")` 取第一个 → 会拿课程编号
  （`09000410`）当课名。改成**关键词优先级 + 排除词**，并用真实表头锁进单测
- **状态可见**（`ScoreCheckStore` + 设置页）：成绩检查受学校风控影响且是后台静默跑的，
  设置 → 提醒 里显示「最近检查：MM-dd HH:mm · 已同步 N 门课 / 学校要求短信验证，已暂停 /
  获取失败 / 未登录」，并新增**「立即检查一次」**按钮（跳过限频，用户手动确认用）
- 跳过限频时**不覆盖已有状态**（原来启动时会被调用两次，第二次把真实结果盖成「刚检查过」）
- 顺手：出分提醒开关的副标题改为「点开通知直接进成绩页」（v1.9.8 已改深链）
- 单测：`ScoreLogicTest` 16（含真实表头）、`ScoreQueryLogicTest` 3、`ScoreCheckStoreTest` 3
- 真机验证：设置 → 提醒 → 立即检查一次 → 「已同步 50 门课」（**未触发短信验证**）

## 2026-09-26 v1.9.8 成绩页深链修复 + 查明成绩接口已迁移（出分提醒当前不可用）

- **出分通知不再跳到 Web 首页**：新增**无参**顶层路由 `score`（`AppRoutes.SCORE`，
  单一来源放 `:config`——`features:notify` 够不着 `:features`，与组件跳登录同一个套路），
  `NavDestConfig.Score` + `composableScore` + `MainApp` 注册，通知 route 由
  `PageShowOnNav.BIT101Web` 改为 `AppRoutes.SCORE`。
  ⚠️ 必须无参：`MainApp` 的顶层兜底是**精确匹配**（`it.route == route`），`web/{url}` 那类
  参数化路由匹配不上，兜底根本不触发（这就是原来跳错页的原因）
  - 验证：`adb shell am start -n cn.bit101.android/.features.MainActivity --es bit101_goto "score"`
- ⛔ **查明：出分提醒当前不可能触发**（不是解析问题，是接口没了）
  - `GET /scores` 实测恒返回 **404**（`/scores/report` 同样是死接口；上游 BIT101-Android 亦然）
  - 真实契约已从网页版逆向出来：成绩改由**异步挑战流程**提供 ——
    `POST login.bit101.flwfdd.xyz/api/jwb/bit101/score {username,password}` → `202`
    `{challenge_id, access_token}` → `GET /api/auth/{challenge_id}`（头 `X-Challenge-Token`）
    轮询到 `ready_services` 含 `jwb` → 再带 `Authorization: Bearer` 请求原路径，
    返回 `data.data` 二维数组（第 0 行是表头，**与现有 `ScoreLogic` 的表头定位设计一致**）
  - 阻因：实测轮询返回 `status = waiting_sms` —— 学校 SSO 触发**短信二次验证**，
    而后台定时检查没有交互通道（再叠加 CAS 风控）。契约已写进 `ScoreApiService` 顶部注释
- 临时诊断已撤（曾把 `/scores` 响应形状写到外部目录，查清后删除）

## 2026-09-26 v1.9.7 校园网流量阈值提醒（270G / 300G 各一次）+ 口径修正为本月

- **新增流量提醒**（用户明确要求）：本月用量到 **270 GB 提醒一次**、到 **300 GB（限速阈值）
  提醒一次**，之后不再打扰；跨计费周期（用量归零）**自动复位**，下个月才会再提醒。
  阈值硬编码 —— 套餐不变就不动（`NetFlowChecker`，纯逻辑 `decide()` 有 4 条单测）
- **口径修正**（用户确认官方门户就是按月显示）：
  - 详情页「已用流量」→「**本月已用流量**」
  - 详情页「累计在线时长」→「**本月在线时长**」（计时**按设备**，多设备会各记一份，
    所以可能超过一个月）
- 站内：`NetFeeCheckWorker` 取**一次**数据给余额与流量两个检查共用；删掉已无调用者的
  `NetFeeChecker.checkAndNotify`；新渠道 `netflow_reminder`（与「网费不足」分开，名字才说得清）
- ⚠️ 实测截图：用户本月已用 **366.4 GB**，**已超 300 GB** → 功能上线即触发，正好验证整条链路

## 2026-09-25 v1.9.6 校园服务「失败 / 未登录 / 未认证」三种状态分开

- 校园网返回 `CampusNetResult`（Online / NotOnline / Failed）替代可空值：原来三种情况
  塌成一个 `null`，UI 一律说「需连接校园网」—— 用户明明在校内也会被这么告知
  （接口无在线会话时返回 `not_online`），完全无从下手
- 详情页未认证时给「**去认证**」按钮（`isInternalUrl` 放行 `10.0.0.55`，留在 App 内 WebView）
- 一卡通同类问题一并修：请求失败原来被当成「未登录」（误导用户白登一次）→
  `CampusCardSnapshot.failed` 区分，失败时给「重试」文案且不显示登录按钮
- 单测 +3（共 163 条）

## 2026-09-26 v1.9.5 网费提醒真正可用 + WebView 主线程卡顿修复

- **网费提醒以前等于没做**：深澜接口只有校园网可达，而每日周期任务的触发时刻是固定的
  （约等于首次启动 App 的时刻）—— 那个点人在校外就会被**永远跳过**。
  现在补上「拿到数据就立刻判」这条路径：App 前台取到校园网数据 = 人在校内，
  是唯一可靠的判断时机（`NetFeeChecker.check(info)`，仍按天去重，不会刷屏）。
  另外给 Worker 补了 `NotifySentStore.init`（去重表未初始化时读写会失败）
- **WebView 每次导航都主线程卡一下**：`doUpdateVisitedHistory`（主线程回调）原来**无条件**
  `runBlocking` 读两次 DataStore 的学号/密码（磁盘 IO）→ 改为先按 URL 短路，再放进协程读
- 两处均由只读代码复核独立发现（`WebScreen.kt:153-159`、`NetFeeCheckWorker` 可用性）

## 2026-09-25 v1.9.4 修「一卡通登录后无法刷新」+ DDL 变动即时排提醒 + 工程整理

- **详情页终于能刷新**：v1.9.2 加的「登录一卡通」按钮点完回来，页面**没有任何刷新入口**
  （无下拉、无按钮），余额永远停在「未登录」—— 注释承诺的「下拉刷新」根本不存在。
  现在：顶栏加刷新按钮 + 从 WebView 返回时自动重刷（首次进入被 `_loading` 守卫挡掉，不重复请求）
- **文案**：「点开流水」→「点开详情」（流水功能并不存在，别承诺）；详情页内的未登录文案
  改「未登录，点下方「登录一卡通」」（原来复用卡片的「进详情页登录」，人在详情页里很怪）
- **校园网详情**补「本次收发 ↓/↑」（`bytesIn`/`bytesOut` 早就解析了但没展示）
- **DDL / 作业变动立刻重排提醒**：`NotifyAppStartup.reschedule()` 注释写着「课表同步完成、
  DDL 增删改后调用」，实际只在座位预约和设置开关处调过 —— 新加的 DDL 要等下次冷启动或
  每日周期任务才排上，几小时内到期的会漏提醒。现已在 DDL 增/删/改/勾选、延河课堂同步
  （DDL 页与 DDL 设置页两条路径）全部接上
- **工程**：调试探针从 `api` 主源码集迁到独立源码集 `src/probe`（release 的
  `minifyEnabled=false`，探针会连 `main()` 一起打进发布包）；`:api` 主源码集不再依赖
  coroutines（那是探针带进来的）；`api/sms.txt` 进 .gitignore；
  `WebScreen.isInternalUrl` 加固（域名大小写、URI 解析异常兜底、外跳 startActivity 包 runCatching）
- `settings.gradle` 依赖源前置阿里云镜像（直连大 jar 实测 ~14KB/s 会卡死构建，镜像 ~1.8MB/s）

## 2026-09-25 v1.9.3 修「学校登录页被踢到外部浏览器」（一卡通登录白登）

- `features/web` 的 `shouldOverrideUrlLoading` 只认 bit101.cn，**任何**非本校
  App 域名都被丢给系统浏览器 → 一卡通 CAS 登录在 App 外完成，cookie 从不落到
  App 的 CookieManager，卡片永远显示未登录
- 修复：**学校域名（`*.bit.edu.cn`）一律留在 App 内 WebView**（与座位/eclass
  登录同一条规矩）；外部站点仍交系统浏览器
- 影响面：一卡通登录、DDL 页的延河课堂登录、动态页设置里的乐学入口都受益

## 2026-09-25 v1.9.2 一卡通补登录入口（修「点开登录后显示」无路可走）

- 详情页一卡通区块新增「登录一卡通」按钮（仅在未登录时显示）：CAS 登录只能在
  WebView 完成，**App 内打开**（不跳外部浏览器），登录后回详情页下拉刷新即出余额
- 卡片文案改为「未登录，进详情页登录」——原来写「点开登录后显示」但详情页没有
  登录入口，属于文案与实际能力不符
- 一卡通流水：本轮深挖结论为**Web 端不可得**（详见下）
  - `/myaccount/openMyAccount` 302 到卡务系统（cardpay）的**充值**登录页
  - 该页只有「学工号 + 确认学工号 + 金额 + 支付方式」，无查询入口；
    其 JS 只调充值/绑定订单接口（`temporaryUserBind` 等，涉及真实付款，不碰）
  - 尝试过的其它路径（openCardLogin/cardLogin/openCardQuery/openMyAccountList 等）全部 302 errorPage
  - 流水在 i北理 里走钉钉免登，Web 端无等价入口；待用户提供卡务查询密码或抓包

## 2026-09-25 v1.9.1 代码质量重构（重复合并 / 简化 / 注释精简，无行为变化）

- **合并两个完全相同的 VM**：`CampusCardViewModel` 与 `CampusServiceViewModel`
  → 统一为 `CampusServiceViewModel`（我页卡片与详情页共用）；顺带删掉详情页
  多余的 `LaunchedEffect { refresh() }`（VM init 已刷新）
- **设置页去重**：新增 `EclassSessionViewModel` 基类（DDL / 动态设置页共用会话检查）；
  `eclassSessionText` 收敛为一份
- **NotifyCenter 抽 helper**：5 段渠道创建 → `ensureChannel(...)`；
  3 段 PendingIntent 构造 → `gotoPendingIntent(...)`（约省 46 行）
- **简化**：`fold`→`getOrElse`、`if/else`→`||`、DDL `remainTime` 单表达式、
  流量格式化统一一位小数；余额文案抽 `CampusCardLogic.balanceText`（卡片/详情共用，含单测）
- **注释精简**：删 `WidgetRefreshWorker` 重复块、合并 `WidgetLogic` 双 KDoc、
  跨文件重复讲解（eclass 会话判定 / 同步渲染）收敛到唯一出处、
  删 `LexueUrls`「谁在用」套话、v1.7.x 迁移史压成一行
- 五模块 270 条单测全过；行为无变化

## 2026-09-24 v1.9.0 校园网原生数据 + 校园服务详情页 + 网费不足提醒

- **校园网（深澜 Srun）免登录接口接入**：`10.0.0.55/cgi-bin/rad_user_info`
  实测免登录返回在线数据（仅校园网环境可达，校外静默降级提示）；
  字段映射经两样本对照锁定（账号/上线时间/收发字节/累计流量/累计时长/IP/余额）
- 「校园服务」详情页（原生，不再跳网页）：一卡通余额 + 校园网
  账号/已用流量/累计时长/本次上线/IP/余额；我页两张卡常显摘要、点开进详情
- **网费不足提醒**：每日 Worker 检查，余额 <10 元发通知（新渠道
  `netfee_reminder`，按天去重，跳「我」页；不在校内静默跳过）
- 一卡通**流水页暂缓**：`/myaccount` 重定向到独立 cardpay 登录（非 CAS），
  等摸清免登通道（或用户提供查询密码）再接入
- 协议说明：上游为 **AGPL-3.0**（非 MIT），fork 已同协议开源

## 2026-09-24 v1.8.1 修「一卡通登录后仍显示未登录」+ 校园网直达登录页

- 🐛 **一卡通卡片永远显示「点开登录后显示」**：登录判定原来按 HTML 关键词
  （页面含「统一身份认证」等就当登录页），而一卡通首页正文/菜单里就有这类文案
  → 已登录也被误判。改为**看重定向之后的最终 URL**（未登录时服务端 302 到
  CAS，最终主机是 sso.bit.edu.cn）—— 唯一可靠的信号；解析抽成纯函数
  `CampusCardLogic`（6 条单测，含该 bug 的回归用例）
- **校园网卡直达登录页**（`/client/signIn`）：校园网是深澜（Srun）缴费系统，
  SPA 有独立的账号登录页；之前开的 `entry=dingtalk` 是 i北理（钉钉壳）免登入口，
  在普通 WebView 里渲染成空壳（就是「没什么用」的原因）
- ⚠️ Gradle 缓存被环境反复损坏（`transforms/*/metadata.bin` 被外部进程删除），
  已全量重建；并在 `~/.gradle/gradle.properties` 配置了 Clash 代理
  （github.com 直连超时，kotlin-compiler 等依赖需要走代理）

## 2026-09-24 v1.8.0 「校园服务」卡片（我页）：一卡通余额摘要 + 校园网入口

- 「我」页顶部新增两张卡片（仅本人页显示）：
  - **一卡通**：余额摘要（启发式解析首页 HTML）+ 点开 App 内 WebView 看流水。
    一卡通走学校统一身份认证（USTC CAS，与座位系统同构）——在 App 内 WebView
    登录一次，cookie 与快照请求共享
  - **校园网**（`netpay.bit.edu.cn:8091`）：接口形态未确认（i北理里疑似只认
    钉钉免登），首版只给 WebView 入口，抓包确认后升级原生
- 数据层：`CampusCardRepo`（首页快照 + 启发式余额解析 + 调试日志）。
  余额解析依赖首页真实形态，**首次真机使用请在 logcat 看 `CampusCardRepo` 标签**，
  据此写精确解析（v1.8.x）

## 2026-09-23 v1.7.8 修「动态页误报未登录」+ 动态页下拉刷新 + DDL/动态设置页补动作项

- 🐛 **动态页有时显示「未登录」、设置页却显示已登录**：`isSessionAlive()` 是一次
  真实网络请求，超时/5xx/校园网抖动都会让它失败，而失败被当成「未登录」缓存住、
  不再复查，重启才恢复。修复：① 检查前先把 WebView cookie 同步过来（此前只有
  取数路径做同步，检查路径不做，两处判据不一致）；② 失败重试一次，两次都失败才报未登录
- 「动态」页支持**下拉刷新**（与座位页任务列表同一套 material3 1.2 组合）
- 「动态设置」页新增「数据设置 → 重新拉取动态」：经跨页刷新总线（`EclassRefreshBus`）
  通知活着的动态页立即重新取数，并顺手复查会话状态
- 「DDL 设置」页新增「延河课堂」组：**重新拉取延河课堂作业**（已完成状态保留）+
  会话状态 / 打开登录页 —— 新旧两个来源的动作项并列
- 延河课堂作业同步逻辑抽成单例 `EclassDdlSyncer`：DDL 页与 DDL 设置页共用同一份
  「不存在插入 / 存在更新且保留 done」的合并规则，不再各写一份

## 2026-09-23 v1.7.7 手动修改课程表（覆盖层，同步不冲掉）

设置 → 「课程编辑」：对教务拉来的课表做**编辑 / 隐藏 / 新增**，改动存独立
`course_overlay` 表（数据库 v2→v3 自动迁移），**不改原表**——重新同步教务
课表时覆盖层原样保留，用户的手工修正不会被冲掉。

- 三种覆盖：EDIT（改课名/教师/教室/周次/时间）、HIDE（藏起来）、ADD（本地补课）；
  课表渲染时合并（`CourseOverlayLogic.merge`，纯函数 17 单测）
- ⚠️ **锚点模型**：EDIT 的匹配键（学期+课程号+星期+开始节次）既是键又是显示值，
  「改上课时间」必须把**锚点**（指向教务原课）与**显示值**分开——
  锚点在数据层锁死（`normalizeAnchors`：更新时沿用 existing、ADD 自锚），
  UI 二次编辑传漂移锚点也伤不到数据。这是本轮最重要的设计修正
- 编辑/隐藏/恢复/新增界面（`CourseEditPage` + `CourseEditViewModel`，35 单测）
- 兼容：`getCoursesFromLocal` 三个重载全部走合并后的结果，所有消费方
  （桌面组件课程页、DDL、提醒）自动生效

## 2026-09-23 v1.7.6 DDL/动态页大改：点条目跳进 App 并定位、页序调整、动态页设置

用户提的 6 项一次做完（W1–W5；W6 的乐学入口在设置页里）。

### 1. 「学士帽」改成弹窗二选一（W1）

以前点它直接开延河课堂首页。乐学其实还能用，所以现在**弹窗问一句**：
**延河课堂**（2026 年起的作业与资料来源）/ **乐学**（旧平台，可能要求重新登录）。

- 新增 `data/.../school/LexueUrls.kt`：乐学主页地址按「校内 / 校外 WebVPN」**两套表**选
  （照 SDK 的做法走 `Config.Urls`），取不到才回退静态配置；纯逻辑回退链有 4 条单测
- ⚠️ 乐学**没有会话检查接口**，所以跳过去可能先落到登录页 —— 弹窗文案里如实说了

### 2. 动态页新增「设置」（W2）

仿 DDL 页右下角 FAB → 新设置页（路由 `activity`）：
- **只看作业**（默认**关**，即默认显示资料/公告）、**条数上限**（30/60/100，默认 60）、
  **显示已过期条目**（默认开）
- 动作项：**延河课堂**（会话状态 + 打开登录页）、**乐学**（打开主页）
- 改设置**即时生效**（ViewModel 用 combine 订阅），改上限会重取

⚠️ 顺带修了两个真问题：①取数与过滤的顺序 —— 以前按混合列表先截断再过滤，
开「只看作业」会「吃不饱」（现在按 `fetchLimit` 放大取数、过滤后再截断，
并新增「打开只看作业时重取一次」）②最后一条被 FAB 压住（底部留白 24 → 88dp）

### 3. 页序：DDL 与动态挨着（W3）

- **组件**：课程 / DDL / **动态** / 座位（动态上移到 DDL 后面）
- **App 课表页**：课表 / DDL / **动态** / 空教室

⚠️ 组件页号原先存的是**索引**，直接换位会让老用户「组件自己跳页」且毫无报错。
所以改成**存页名**（`PageKind.name`），读到旧 int 时按**旧顺序**
（课程/DDL/座位/动态）还原语义并写回 —— **幂等**；页签点击的 extra 也换成页名，
连升级瞬间的陈旧点击都兼容（Provider 同时接受 int 与页名）。
**模拟器实测**：把老格式 `<int value="2"/>` 写进 prefs → 组件停在**座位**页
（不是新序的「动态」），且 prefs 被改写成 `<string>SEAT</string>`。

### 4. 点条目 → 跳进 App 对应 tab（W4）

- 组件 DDL 行、动态行点一下 = **打开 App 并停在对的 tab**（DDL / 动态），
  以前 DDL 行是"就地勾选"、动态行只到课表第一个 tab
- **删掉 DDL 页的「打开 DDL」动作键**（条目本身就能进 App 了，重复）
- 组件里**不再提供勾选**：一个 collection 只能挂一个点击模板，没法「整行跳转 +
  小图标勾选」按视图分流。勾选所需的数据（`toggleDdlUid`）与模板
  （`ddlToggleTemplate`）都**保留**着，将来做「勾选模式」（点动作键把整页切成勾选语义）
  可以直接接上 —— 顺带说明：**RemoteViews 没有长按 API**，所以「长按勾选」做不出来
- 实现：`GotoRequest` 扩成「route + tab + 定位键」，并**下沉到 `features:common`**
  （`features:schedule` 不能反向依赖 `:features`）；`TabPager` 支持外部指定 tab
  （冷启动用 `initialPage`、已在前台走副作用）

### 5. 精确定位到那一条（W5）

- 条目带**自描述定位键**：`ddl:<uid>` / `activity:<id>` —— 两个列表在同一个 Pager 里
  都活着，键不带归属会互相消费（DDL 页把动态的请求吃掉）
- App 侧：DDL / 动态列表提升 `LazyListState`，按定位键滚过去再消费掉
- ⚠️ DDL 列表是**分区**的（两个标题行占下标），下标换算抽成 `DdlListOrder` + 5 条单测
  —— 这是最容易「滚到隔壁那条」的地方

### 验证

- 单测：widget **64**、schedule `DdlListOrderTest` **5**、data `EclassActivityLogicTest` **28**
  / `EclassDdlLogicTest` **20**、`EclassActivityCacheTest` **5**、`LexueUrlsTest` **4**
- **模拟器实测**：页序与页签 ✓、老页号迁移 ✓（上面 3 的实测）、DDL 页无「打开 DDL」键 ✓、
  点条目打开 App 且**数据库 `done` 不再被改动** ✓（语义确实从勾选变成跳转）
- ⚠️ 未能在设备上验证的部分：App 侧「停在对的 tab / 滚到那一条 / 学士帽弹窗 / 动态设置页」
  —— 模拟器没登录 BIT101 与延河课堂，课表页停在登录门禁，看不到这些界面

## 2026-09-23 v1.7.5 自检修 bug：桌面组件的点击一个都不生效 + DDL 被登录态挡住

一轮系统自检（跑全量单测 + 逐文件读代码 + **模拟器实测**）逮到 3 个真 bug，全部修好并验证。

### 1. 🐛🐛 **桌面组件上点任何条目都没反应**（最严重）

列表条目的点击模板用了 `PendingIntent.FLAG_IMMUTABLE`，而 RemoteViews collection 的
fill-in 机制要求模板**可变**：宿主（桌面进程）拿到模板后调
`send(context, code, fillInIntent)` 合并 extras，Android 12 起对不可变 PendingIntent
这样做会抛 `IllegalArgumentException`，**异常被宿主吞掉、没有任何日志**。

后果：点 DDL 条目不会勾选、点课程/座位条目不会打开 App —— v1.7.3 做的
「点 DDL 勾选」和更早的「点课程行打开课表」**一直是死的**。

- 两个模板（打开 App / 切换完成状态）改 `FLAG_MUTABLE`；页签 / 刷新 / 动作键
  这些不带 fill-in 的仍保持不可变
- ⚠️ 换 mutability 时连 `data` 一起换（`…/list` → `…/list2`）：同一 key 不允许
  既有可变又有不可变的记录共存，否则抛
  "Cannot create both immutable and mutable PendingIntents with the same key"

**模拟器实测**：点 DDL 行 → 数据库 `done` 0→1 且组件就地重绘成「已完成」；
`bit101_goto=seat` 的跳转把 App 停在了「座」页。

### 2. 🐛 **「App 里有 DDL、桌面组件不显示」的真因**

之前以为是「只看未来 14 天 + 隐藏已完成」（v1.7.3 已修），但模拟器一测就暴露了另一条：
组件把 DDL 页**整体挂在 BIT101 登录态上**，未登录就整页换成「未登录 BIT101」。
而 DDL 的数据自 v1.7.0 起来自**延河课堂 + 用户手动添加**，全在本地库，
App 里的 DDL 页从不问登录态 —— 两边行为不一致，正好是用户的原话。

- DDL 页不再看登录态（登录引导只留给**数据确实依赖该会话**的页：
  课程页→BIT101、动态页→延河课堂、座位页→seatlib）
- 单测加了回归用例（未登录 BIT101 时 DDL 页照常显示本地条目）

### 3. 🐛 **组件每次重绘都在打网络**

动态页的数据是网络请求（1 次课程列表 + 每门课 1 次），而它挂在 `WidgetRepository.load()` 里 ——
于是**点一次页签、勾一次 DDL** 都要等一轮完整请求，网络差时像卡死，还白耗流量。

- 新增 `EclassActivityCache`（纯逻辑 + 5 条单测）：10 分钟 TTL 内复用，
  只有显式刷新（刷新键 / 周期任务）才 `forceEclass` 真拉
- 顺带修：刷新键**注释说拉「我的预约」但代码里只装了桥、没真拉**，现在真的拉了

### 4. 其他

- `WebViewCookieSync` 逐条容错：单条坏 cookie 不再让整次同步（也就是整个延河课堂会话）失败
- `BIT101WidgetProvider` 类注释仍是「三页」→ 改四页；补上安全边界说明
  （receiver 是 `exported="false"`，**实测** `adb shell am broadcast` 打不进来）
- `docs/widget.md` 增补上面 3 条坑；`docs/ddl-source-contract.md` 记录 `Course.url` 值未实测

### 验证

- `WidgetLogicTest` 60 → **61**、`EclassActivityCacheTest` **5**、座位 145、通知 36 全过
- 模拟器（debug 包，`run-as` 灌真实数据）：DDL 分栏渲染 ✓、点条目勾选 ✓、
  页签切换 ✓、4 页签齐全 ✓、跳转路由 ✓
- release 包装到真机并核对 `versionName=1.7.5`

## 2026-09-23 v1.7.4 「动态」点条目 → 直接落到**那门课**的页面

承接 v1.7.3：当时动态点开只能到延河课堂**首页**。用户要的是"点了能跳过去看"，
所以这次把目标改精确。

单条活动**自身**的 URL 服务端没给过（抓包时 activities 里没有可用地址），
于是改用**课程列表里的 `url` 字段**——动态本来就发生在课程里，落到课程页更近一层。

- `EclassActivity` 新增 `targetUrl`，由纯逻辑 `openUrlOf()` 算好，**保证非空可用**
- 取数链路（`DefaultEclassRepo`）把 `course.url` 一并带进来；App 动态页点击直接用它
- ⚠️ **只接受 `http(s)://` 开头的完整地址**：`url` 的真实取值没被印证过
  （抓包响应前 400 字符就截断了，`url` 在后面），万一是相对路径，直接丢给 WebView
  只会白屏 —— 这种情形一律回退首页。**宁可少走一步，也不要白屏**
- 单测 `EclassActivityLogicTest` 14 → **18**（新增 4：课程页优先 / 非法值回退 /
  映射后每条都带目标 / 老调用点不传参也不崩）；`WidgetLogicTest` 60 条保持全过

## 2026-09-23 v1.7.3 DDL 不再限时 + 分两栏可勾选 + 新增「动态」（桌面组件也到 4 页）

依用户反馈：
> 课程中心改成延河课堂吧，然后是乐学其实还在使用，我现在里面有两个 DDL，
> 但是没在桌面上显示出来。之后是延河课堂其实会有一些动态，你可以在里面显示一下，
> 点击之后可以跳转。

### 1. 改名：课程中心 → **延河课堂**

来源标签（`DdlSource.displayName`）、DDL 页入口按钮、设置页副标题统一改名。

### 2. 🐛 修「App 里有 DDL、桌面组件不显示」

两个原因叠加，都修了：

| 原因 | 处理 |
|---|---|
| 组件只看**未来 14 天**（外加往回 7 天），而用户那两条是 **16 天**和 **41 天**后 | 改为**取全部 DDL，不再限时**（新增 `DDLScheduleRepo.getAllDDL()`） |
| 已完成的条目**完全不显示**（那两条被勾上了） | 改为**分两栏**显示：未完成在上、已完成在下 |

> 教训记一笔：组件比 App 更严格地筛数据，用户看到的就是「同步坏了」。
> 两处口径不一致时，宁可让组件多显示（可滚动），也不要静默丢掉。

### 3. DDL 分区 + 点条目切换完成状态

- 列表顶部加栏目标题行「未完成 · 3」「已完成 · 2」（组件与 App 一致）
- **组件里点一条 DDL = 勾选/取消**：走广播回 `BIT101WidgetProvider`
  （`ACTION_ITEM_TAP`），**不打开 App** —— 在桌面勾一下不该把人拽进 App
  - ⚠️ 一个列表只能挂一个点击模板，所以模板**按页切换**：DDL 页用广播模板，
    其余页保持「打开 App」。顺带给 DDL 页加了「打开 DDL」动作键作为进 App 的入口
  - ⚠️ 没有用「广播里再 `startActivity`」的写法：Android 10 起后台启动 Activity
    会被系统拦掉，而 `PendingIntent.getActivity` 由系统代发不受限
- 已完成的条目弱化显示、不写剩余时间、不标紧急

### 4. 新增「动态」（延河课堂的课程动态）

- **App**：课表页（卷）从 3 个 tab 变 4 个 —— 课表 / DDL / 空教室 / **动态**
- **桌面组件**：从 3 页变 4 页 —— 课程 / DDL / 座位 / **动态**
  （⚠️ 动态页**追加在最后**：页号按索引持久化，插队会让既有用户跳页）
- 数据：`EclassRepo.fetchActivities()` —— 与 DDL 共用一次取数
  （`fetchRawActivities`），只是不筛作业、按时间倒序
- `EclassActivityLogic`（纯逻辑，**14 条单测**）：分类（作业/资料/公告/动态）、
  该用哪个时间（作业看截止、资料看发布时间）、倒序排序、相对时间文案
- 点一条动态 → App 内 WebView 打开延河课堂
  ⚠️ 目前只能落到首页：抓包时没拿到单条活动的稳定 URL（课程对象里的 `url`
  就是首页地址），等确认规则后再精确跳转

### 5. 验证

- 单测：`WidgetLogicTest` **60 条**（新增 11 条：分栏/栏目行不可点/切换 uid/
  已完成弱化/远期不限时/动态页/四页顺序/动作键）、`EclassActivityLogicTest`
  **14 条**、`NotifyLogicTest` 36 条 —— 全绿
- 编译：data / schedule / widget / notify / app 全通


## 2026-09-23 v1.7.2 出分提醒（通知里不含分数）

成绩数据其实早就有：BIT101 的 `GET /scores` 一直在 api 模块里注册着，
但**全仓零调用** —— 本版把它接上，做出分提醒。

### 1. 行为

- 检查时机：**App 启动** + **每日周期任务**（出分没有确定的未来时刻，
  不适合排期，属于「某天突然多了几行」的事件）
- 有新课出分 → 弹一条汇总通知（固定 id，多次出分只更新同一条）：
  - 一门：`出分了 / 「操作系统」成绩已发布`
  - 多门：`出分了 / 操作系统、数据结构 等 3 门课成绩已发布`
- 点通知 → 跳「网」页（成绩页在 bit101.cn/score/，那里自动填学号密码）

### 2. ⚠️ 隐私边界（用户明确要求）

**通知里只有课名、没有分数** —— 由 `ScoreLogic.summaryText` 生成，
单测锁死（`文案绝不包含分数`）。想看分数必须点进 App。

### 3. 防御式解析（真实形状未验证）

`/scores` 的响应形状自相矛盾（注释说二维表、字段却是 `ArrayList<String>`），
且从未被调用过。所以：

- 模型改为通用 `JsonElement`，解析在 `ScoreLogic`（纯逻辑，**14 条单测**）：
  表头按关键词定位（课程/成绩/学期列），**找不到表头就返回空、绝不猜列含义**
- 兼容两种行形状（数组的行 / 字符串的行按空白切列）
- ⚠️ 已知局限：字符串行的英文课名（含空格）会被切错列 —— 但错误方向安全：
  多半解析不出 → 不提醒，而不是误报

### 4. 快照与差分

- 快照存 `filesDir/score_snapshot.json`（`{课程|学期: 分数}`），单写者、整文件读写
- **首次运行只建基线、不发通知** —— 否则第一次打开就把历史成绩全报一遍
- 只认「快照里没有的键」；改分不重新提醒（那要展示分数差才有意义，
  会突破隐私边界）
- 拉不到 / 解析失败 / 未登录 → 返回空、快照保持原样：绝不因一次失败清掉基线

### 5. 验证

- `ScoreLogicTest` **14/14**（解析/列序/字符串行/无表头/空表/差分/首建基线/
  改分/快照回读/文案与隐私）
- 编译 data / notify / setting / app 全通
- 模拟器实测：`score_reminder` 渠道已创建 ✓；未登录时无基线文件 = 不误报 ✓
- ⚠️ 端到端未验证（需要 BIT101 登录 + 真实出分）

### 6. 已知限制

- 通知点击只到「网」页而非成绩页 —— `GotoRequest` 只认底栏页路由，
  Web 路由带 url 参数走不了这条通道
- 解析的列映射靠表头关键词，若服务端表头用词不同则静默不提醒（等真实响应校正）


## 2026-09-23 v1.7.1 座位签到提醒（通知中心的第三条源）

预约了座位却忘了刷卡 → 记一次违约 → 累计 5 次暂停 7 天。这是整套 App 里后果最重、
又最容易忘的一件事，本版把它接进提醒中心。

### 1. 新增座位签到提醒

- `ReminderKind.SEAT_SIGN_IN`：独立于 DDL 单独成类 —— 后果不同（违约 vs 扣分），
  渠道与优先级也不同
- `SeatReminderSource`（**notify 声明接口**，`DefaultSeatReminderSource` 由座位模块实现）
  → 依赖方向仍是 `seat → notify`，提醒中心不认识 `ReservationRecord`
- 通知渠道 `seat_reminder`（**IMPORTANCE_HIGH**）：错过要记违约，值得在锁屏就能看到
- 默认提前 **15 分钟**，可在设置里选 5 / 15 / 30 / 60 分钟

### 2. ⚠️ 与上课提醒**刻意相反**的一条规则

上课提醒过了时刻**不补发**（「10 分钟后上课」迟发就变成假话）；
座位签到提醒只要**截止还没到就必须发** —— 用户还能走过去刷卡。

所以提前量落在过去时，`at` 被抬到「现在」立刻发，而不是丢弃。
通知正文写**绝对截止时刻**（`请在 11:00 前刷卡`），因此早发晚发都不会说错话。

### 3. 排期时机

签到提醒是在**排期那一刻**按当时的预约算出来的。刚约上的座位在上次排期时还不存在，
不重排就永远等不到提醒。因此在两处主动触发重排：

- `SeatWidgetPublisher.periodicRefresh()`：后台刷新「我的预约」成功后（每 10 分钟节流）
- `SeatViewModel.refreshMyReservations()`：App 内刷新成功后

### 4. 取数细节

- 只取 `status == "2"`（有效未签到）且截止时刻未过的记录
- 读数据前按 **5 分钟**节流刷新（比组件的 10 分钟更短：用稍旧数据算出错误截止时刻的
  代价比多发一次请求大得多）
- 未登录/会话失效 → 返回空列表，**不报错不弹窗**（这条源是「有就更好」）

### 5. 验证

- `NotifyLogicTest` **36/36**（新增 11 条：定时/不补发/立刻发/开关/窗口/多时段/
  去重/改提前量/键解析/文案降级/三源混排）
- 编译：config / notify / seat / setting / widget / app 全通


## 2026-09-23 v1.7.0 DDL 换源：乐学 → 课程中心（eclass）

学校 2026 年起用「课程中心」（延河课堂，`zy-eclass.bit.edu.cn`）替代乐学下发作业与
学习资料。乐学链路失效后 DDL 页实际是空的 —— 本版新增课程中心作为**主数据源**，
乐学源保留（历史数据仍有价值），两者并存。

### 1. 新增 eclass 数据链路

- `EclassApiService`（Retrofit）：`/api/user/recently-visited-courses`（课程列表）
  + `/api/courses/{id}/activities`（课程动态）
  ⚠️ 会话是**纯 cookie**（用户在 WebView 走统一身份认证后拿到），挂在带 cookieJar 的
  `schoolClient` 上即可，不需要额外 token 头
- `EclassDdlLogic`（**纯逻辑，20 条单测**）：作业判定 / 时间解析 / 映射
- `EclassRepo` + `DefaultEclassRepo`：课程列表 → 逐课程并发拉动态 → 映射
- `WebViewCookieSync`：把 WebView 登录后的 cookie 同步到 OkHttp 的 cookie store

### 2. ⚠️ 判定作业的方式：用「字段存在性」，不枚举 type

资料与作业在同一张表里，靠 `type` 与若干字段区分。**刻意不猜 `type` 的枚举值** ——
实测时开学第 4 周课程里只有资料、没有任何作业，**拿不到作业的 type 真实值**；
猜错就是「一个作业都收不到」且极难排查。改判作业特有字段是否存在：

```
带 submit_times / is_review_homework / late_submission_count  →  作业
只有标题和附件、没有截止时间                                   →  资料
```

唯一已知的 `type` 取值是资料的 `"material"`，直接排除。判定**保守**：
宁可漏一条，也不要把资料混进 DDL 列表。

### 3. 接入与 UI

- `DDLScheduleViewModel.updateEclassDdl()`：沿用乐学源的「不存在插入、存在更新」策略，
  **保留 `done`**（用户勾掉的完成状态不被一次同步冲掉）
- `DdlSource`（data 层，App 与组件共用）：`group` → 中文名（课程中心 / 乐学 / 自定义）
  + 可否编辑 —— 同步来的条目改了也会被下次同步覆盖，故只允许编辑自定义项
- DDL 页右下角新增「课程中心」FAB → App 内 WebView 打开登录页
  ⚠️ 必须用 App 内 WebView：只有它与我们共用的 CookieManager 互通，
  用系统浏览器登录的话 App 拿不到会话
- **修组件 bug**：DDL 行首以前直接显示 `group` 原文，组件上会出现「lexue 第三次作业」

### 4. 验证

- 编译：api / data / schedule / widget / app **全通**
- 单测：`EclassDdlLogicTest` **20/20**
  （其中 `没有 endTime 时回落到 visibleEndAt` 逮到实现的真 bug：
  `isHomework` 只看 `endTime`，而 `deadlineOf` 会回落到 `visibleEndAt`，两处口径不一致）
- ⚠️ **真机端到端未验证** —— 需要在 App 里登录课程中心（WebView），
  且当前账号尚无作业，所以只能验证「能拉到课程列表」这一步

### 5. 未做 / 已知限制

- `/api/todos`（个人待办）**当前恒为空**（未布置作业时无数据），故未纳入；
  等有作业时再补
- 课程列表用的是「最近访问的课程」（`/api/courses` 返回 403，`/api/user/courses`
  与 `/api/course-list` 都不存在）。若将来发现漏课，再找更全的入口
- 作业的 `type` 真实值仍未知 —— 等有第一份作业时用 `adb run-as` 读真实响应校正

## 2026-09-22 v1.6.9 提醒设置页 + 清掉 8 个小毛病 + 座位页自动静默重登

### 1. 提醒设置页（v1.6.8 欠的 UI）

`我 → 设置 → 提醒设置`：总开关、上课提醒（开关 + 提前量 5/10/15/20/30 分钟）、
作业截止提醒（开关 + 提前 1 天 / 1 小时）、以及**系统通知权限状态**
（权限被拒时给一键申请 —— 设置里全开着但没权限的话什么都不会弹，必须说清楚）。

⚠️ 每次改动都会**立即重排**：已排的 WorkManager 任务按旧设置定下了时刻，
不重排就「改了提前量却不生效」；关总开关则取消全部已排任务。

### 2. 清掉 8 个小毛病

| # | 问题 | 处理 |
|---|---|---|
| 1 | 未读角标为 0 仍显示「0」 | 角标改为仅 `> 0` 时渲染 |
| 2 | `api` 模块被写死 JDK 25（其余模块 17，换机器/CI 必炸） | 改回 `versions.*`（17）+ `kotlinOptions.jvmTarget` |
| 3 | 作息表默认值两处手写、靠人工同步 | 默认值改由 `FALLBACK_TIME_TABLE` 生成（单一来源） |
| 4 | 消息中心默认停在「系统」Tab | 改为默认「点赞」 |
| 5 | 版本判定命名混乱（`versionNumber` vs 服务端 `versionCode/minVersionCode`） | 统一为 `AppVersion.versionCode`；`4.kt` → `Version4Dialog.kt` 并注明它**不是死代码**（1.2.0 升级用户的一次性重登入口） |
| 6 | 底栏「座」用人像图标 | 换成 `EventSeat` |
| 7 | `docs/widget.md` 里作息表路径已过期 | 更新 |
| 8 | 消息未读计数一次刷新打两个请求 | 只拉「分开计数」，总数由四类求和 |

### 3. 通知权限组件上移到 `features:common`

原先在 `features:seat` 里，现在设置页（提醒）也要用 —— 移到 `features:common/helper/
NotificationPermission.kt`，座位侧两个页面改用新路径。避免 setting 反向依赖 seat。

### 4. 座位页：进入时自动尝试一次静默续期

此前只有点「授权座位系统」才会续期，冷启动进页面不恢复 —— 用户看到「登录已失效」
就以为必须重新授权。现在进座位页会自动试一次（`SeatViewModel.autoRenewSilently()`），
**绝不会弹 WebView**，失败保持原样由用户决定。每次进程只试一次，不反复撞风控。

### 5. 验证

`NotifyLogicTest` 23/23、`WidgetLogicTest` 54/54、`features:seat` 单测全过；
`assembleDebug` / `assembleRelease` 通过；v1.6.9 已装真机。
⚠️ 设置页的**渲染**未在真机确认（截屏时手机处于锁屏），留给用户点一下
`我 → 设置 → 提醒设置` 验证。


## 2026-09-22 v1.6.8 通知与提醒中心（新增 `features/notify`）

在此之前 App 里所有数据都要用户自己想起来看 —— 课表、DDL、座位预约全是「静态的」。
本版把本地数据变成**按时的提醒**。

### 1. 新模块 `features/notify`

- `NotifyLogic`（**纯逻辑，23 条单测**）：算出「此刻该排哪些提醒」——
  提醒时刻、窗口过滤、周次过滤、去重键、过期/已完成过滤，全部可单测
- `NotifyRepository`：读设置 + 读本地数据（**走 data 的公开仓库接口**，
  因为 DAO 是 `internal` 的），组装策略后交给逻辑层
- `NotifyCenter`：通知渠道与发送。渠道分两个 —— `class_reminder`（DEFAULT）、
  `ddl_reminder`（HIGH，作业截止更紧急）；座位侧原有的「预约结果」渠道保持不动
- `NotifyScheduler`：每条提醒一个**一次性 WorkManager 任务**（唯一名 = 去重键），
  另有每天一次的周期性重排兜底（用户一周不开 App 也不会断）
- `NotifySentStore`：已发记录（SharedPreferences，同步读），防重复打扰；
  只保留最近 14 天，避免跑一年攒下几千条
- `NotifyAppStartup`：启动时建渠道 + 重排 + 挂周期任务；`NotifyRepositoryHolder`
  用 EntryPoint 兜底（Worker 不经 Hilt 注入）

### 2. 两类提醒

| 提醒 | 默认 | 文案 |
|---|---|---|
| 上课 | 提前 **10 分钟** | `10 分钟后上课` / `09:55-12:20 · 计算机视觉 · 综教B301` |
| DDL | 提前 **1 天** 与 **1 小时** | `作业即将截止` / `操作系统第三次作业 · 今天 23:59 截止` |

**设计取舍**：

- **不用精确闹钟**（`SCHEDULE_EXACT_ALARM` 要额外权限且耗电）。WorkManager 在 Doze
  下可能晚几分钟，因此通知正文写的是**绝对时间**（「09:55-12:20」），
  而不是「还有 10 分钟」—— 相对时间会因延迟变成假话
- **worker 到点必须二次校验**：排期与执行之间用户可能删课、把 DDL 标成已完成、
  或老师改期。只有仍然成立才发（`NotifyRepository.stillValid`）
- **改提前量视为新提醒**：去重键里带提前量，用户从 10 分钟改成 20 分钟后应按新策略再提醒
- **今天没课不误报**：周次判不出来时**不按周次过滤**（宁可多提醒也不漏），
  但提醒时刻已过去的一律不补发

### 3. 顺带

- 把「节次 ↔ 时刻」的纯逻辑从 `features/widget` 提到 **config 模块**
  （`TimeTableLogic.kt`）—— 组件与提醒共用一份，不写两套；组件的对外 API 保持不变
- `POST_NOTIFICATIONS` 在 notify 模块清单里再声明一次（模块自包含，合并去重）

### 4. 验证

- `NotifyLogicTest` **23/23**
- `assembleDebug` / `assembleRelease` 通过
- **真机实测**：渠道已创建；`dumpsys jobscheduler` 排出 10 条提醒任务，
  延迟换算成钟点为 **09:45 / 13:10 / 15:05 / 18:20**，正好是该用户真实课表
  （09:55 / 13:20 / 15:15 / 18:30）提前 10 分钟；强制触发一条后通知栏出现
  「10 分钟后上课 / 09:55-12:20 · 计算机视觉 · 综教B301」

### 5. 待续

- 设置页 UI（「提醒」分组）—— 数据层已就绪（`NotifySettings` + 6 个 DataStore 键）
- 座位签到时限 / 暂离将到期提醒的座位侧接入（预留 `seat → notify` 方向）

## 2026-09-22 v1.6.7 小组件跨天规则再收窄

用户：`过了最后一个时段即使明天没课也切换`。
`pickDay` 去掉「明天有课才切」的检查 —— 晚于今天最后一个时段就切明天
（明天没课时显示明天的整段空闲，底部日期栏标明「明天」）。今天没课仍停在今天。
单测 54/54。

## 2026-09-22 v1.6.6 小组件：今天没课不切明天 + 点课程打开课表

- **跨天规则收窄**：今天没课不再切明天，停在今天显示整段空闲
- **点课程条目打开课表**：列表挂 `PendingIntentTemplate` + 课程行
  `setOnClickFillInIntent`（RemoteViews collection 的标准做法，只有带 fillInIntent
  的行可点）；空闲/DDL/座位行不可点
  ⚠️ 组件条目**没有双击语义**（一次点击即触发），所以做成了单点打开
- 单测 54/54

## 2026-09-22 v1.6.5 座位页实时状态 + 一键预约 + 规则展示

- **座位页按实时状态显示**（新增 `SeatStatusLogic`，纯逻辑）：
  已预约→`剩 48 分钟刷卡`（复用 `Reservation.signInDeadline` 的当日 60 分钟 /
  次日 9:00 规则）；使用中→`已用 1 小时 32 分`；暂离→`保留 60 分钟`
  （用餐时段 11-12 / 16-17 点按规则延长到 120 分钟）
  ⚠️ **阶段文案以服务端 `statusname` 为准**（官方前端也只特判 `status=="2"`），
  本地只用关键词判断行为，不按数字编造状态
- **组件「一键预约」**：不开 App 直接下单（`SeatWidgetBridge` 反向动作桥 +
  `DefaultSeatWidgetBridge` 实现），结果写进快照 `notice`（60 秒自动消失）；
  选座规则与后台抢座**共用** `SeatStatusLogic.pickTargetSeat`
- **`SeatReservationRepository`**：「我的预约」唯一持有者（此前只在 ViewModel 内存，
  组件拿不到）；Publisher 改为 `combine(tasks, records)` + 10 分钟节流后台刷新
- **修「老要重新授权」的真实缺口**：token 被清空后自动续期永远触发不了
  （此前只在「token 还在但服务端拒绝」路径续期）。现在 token 变空会先静默重登
- App 列表页底部加「查看座位预约规则」入口（`SeatRulesDialog`）
- 单测 **198/198**（seat 145 + widget 53）


## 2026-09-21 v1.6.4 小组件：可上下滑动的全天行程 + 空闲时段 + 跨天切换

真机 v1.6.3 试用后的需求：一天要能看全、空档要标出来、日期要写清楚。

### 1. 固定 3 行 → 可上下滑动的列表

用户要看「一天所有时段」，3 行放不下。RemoteViews **不支持 ScrollView**，
只能用 collection 机制（`ListView` + `RemoteViewsService`）：

- 新增 `WidgetListService`：它的 `RemoteViewsFactory` 提供条目视图
- `widget_root.xml` 的内容区改成 `ListView`（`0dp + weight=1`，写 `wrap_content`
  会让它撑开到全部条目高度、滚动失效）
- `manifest` 加 `<service android:exported="true"
  android:permission="android.permission.BIND_REMOTEVIEWS">` —— 桌面在别的进程，
  必须能跨进程 bind；权限把调用方限制在系统/桌面
- 下发后补 `notifyAppWidgetViewDataChanged()`，否则列表沿用缓存的旧条目

连带**删掉了 `WidgetLogic.rowsForHeight()` 与那套按高度降档的逻辑**：
列表自己滚动，不再需要按高度裁行数（也就不再有「读 MIN 还是 MAX」的坑）。

### 2. 空闲时段：标注 + 自动合并

`WidgetLogic.buildDayBlocks()` 把一天铺成完整时间轴：相邻的空闲小节合并成
**一段**（3 节空档显示成一行「空闲 09:55-12:20」，而不是三行刷屏）。
整天没课给一整段空闲。空闲行用次要色（`WidgetLine.muted`），不与课程抢视觉。

⚠️ 课程节次**超出时间表范围**时（学校新增节次而设置没更新）不被吞掉 ——
扫描范围扩到最后一节，时间显示为空也不漏课。

### 3. 跨天切换 + 底部日期栏

`WidgetLogic.pickDay()`：

| 情况 | 显示 |
|------|------|
| 现在早于今天第一个时段 | 今天，列表从头开始 |
| 现在落在某个时段内 | 今天，**自动滚到那个时段** |
| 现在晚于今天最后一个时段 | 明天 |
| 今天一节课都没有 | 明天 |

⚠️ 只有明天**有课**时才切过去，否则会出现「今晚看明天、明天还是一片空白」。
⚠️ 底部必须标出是哪一天（`今天 · 9月21日 周一 · 第3周` / `明天 · 9月22日 周二`），
不标就会被当成日期 bug。**显示明天时不高亮**任何一节。

### 4. 自动定位到当前时段

`WidgetLogic.scrollIndexOf()` 算出「现在所处的块」的下标，
`rv.setScrollPosition()` 应用。课间会落在空闲块上，同样能定位。

⚠️ 每次重绘都会重新应用 —— 用户手动滑到别处后，任何一次重绘都会把位置拉回
当前时段。这是**有意**的（组件是"扫一眼看现在"的东西）。

### 5. 顺带

- 组件选择器预览图按新排版重画（多了底部日期栏、高亮行带淡色块底）
- 修掉 `styles.xml` 里 XML 注释含 `--` 导致的资源编译失败

### 验证（模拟器，灌入周一 5 门 + 周二 1 门课）

`WidgetLogicTest` **53/53**；列表渲染出「空闲 / 3-5节 操作系统（绿色+`▶`+底块）/
6-7节 / 8-10节 / 11节 / 空闲 / 13节」，可上下滑动，点刷新自动滚回当前时段；
把设备时区推到 20:57（晚于最后一节下课时间）后切到明天，底部标注
「明天 · 9月22日 周二」且不高亮。

---

## 2026-09-21 v1.6.3 小组件登录引导 + 座位会话自动续期 + 课程排版两行式

> ⚠️ 补记：本次变更当时只写了提交信息、漏写本文件（v1.6.4 时补上）。

真机 v1.6.2 试用后的反馈：字体/按钮再好一些、组件要能看出登录状态、
图书馆座位系统仍有问题（取消报错、老要重新授权）。

### 1. 课程行改「两行式」

旧版单行挤 `[节次+课程名] [时间] [教室]`，组件拖窄后课程名被截成「开…」。
改为：第 1 行「标记 + 课程名」独占全宽（可换行到 2 行），
第 2 行「时间 + 地点」靠右。时间与地点都为空时第 2 行整行隐藏。

### 2. 显示窗口：放得下就全天

旧版「从当前那节往后取」导致下午看组件只剩最后一节课（真机 16:26 只显示 1 门）。
改为**默认显示当天全部课程**；课多到放不下时才开窗，且以焦点为中心。

### 3. 组件检测登录态

未登录时整页换成「未登录 BIT101 / 未登录座位系统 + 登录按钮」——
本地库可能是几天前同步的，会话失效时继续展示会让人以为数据是新的。
新增 `AppRoutes.LOGIN` 常量下沉到 `:config`（组件不能依赖 `:features`），
与 `NavDestConfig.Login` 同源。读取登录态失败按**已登录**处理（fail-open）。

### 4. 座位会话自动续期（`SeatAutoLogin`）

「登录一次就别再打扰我」的缺口在这里：cookie 一过期就没救了，只能人工重登，
而**学号密码其实一直加密存在本地**（`DefaultLoginRepo` 每次登录都写）却从没被自动用过。

- 新增 `SeatAutoLogin`：cookie 静默认证 → 失败则用保存的凭据自动重登
- `SeatApi.authed`：认证失效自动续期一次并重试，取消/预约/我的预约全走它
- ⚠️ 凭据登录**限时 25 秒** —— `SsoLogin` 的短信回调会无限期挂起等用户输入，
  后台静默续期撞上二次验证会永久卡死；超时即取消并回退手动登录
- 成功 30 秒 / 失败 5 分钟冷却（反复打 SSO 会触发学校风控）

### 5. 座位错误信息人话化

- 不再把内部常量 `TOKEN_EXPIRED` 当文案弹给用户（真机出现过「取消失败: TOKEN_EXPIRED」）
- 修掉「取消失败: 取消失败:」双重前缀（API 不再自带前缀，UI 只拼一次）
- `cancelSeat` 不再用 `getOrNull()` 吞掉拉列表失败的真实原因
  （此前网络/会话问题全被伪装成「未找到该预约记录」，把排查方向指错）
- 取消路径补 `handleApiError`（此前死 token 一直留着，每次取消都失败）

### 验证

`WidgetLogicTest` 41/41；seat / features / app 全部编译通过；
模拟器实测未登录时课程/座位页分别显示登录引导，点「登录」App 直接落在登录页。

---

## 2026-09-21 v1.6.2 小组件：高度可缩 + 当前课程高亮 + 座位页直达入口

真机 v1.6.1 试用后的四点反馈，除「宽度可调」已满意外逐条实现。

### 1. 高度可缩到约一半（原来拖不小）

`minResizeHeight` 180dp → **110dp（4×2）**，并给内容行数加了三档自适应
（`WidgetLogic.rowsForHeight`）：

| 高度 | 行数 |
|------|------|
| ≥ 140dp（全高 180dp） | 3 行 |
| ≥ 100dp（含最小高度 110dp） | 2 行 |
| 更矮 | 1 行 |

判定做成纯函数并单测覆盖。**数据与布局共用同一个 limit**
（`BIT101WidgetProvider.render()` 算一次，同时传给取数与建视图），
避免「取 3 行只画 2 行」或「画了没取到的行」。

### 2. ⭐ 实时高亮「正在上 / 马上要上」的那节 + 显示上课时间

- 新增时间列：一行结构变为 `[节次] 课程名 | 上课时间 | 教室`，
  `09:55-12:20` 独立成列（塞进课程名会被省略号吃掉）
- 高亮规则（`WidgetLogic.focusOf`）：
  **正在上 → 绿色加粗 + `▶`**；课间 **→ 下一节橙色加粗 + `▶`**；
  今天上完 → 不高亮
- **显示窗口跟着当前时刻走**：14:12 时窗口从第 6-7 节开始，不会停在上午的早课；
  今天上完则停在末尾几节
- 组件很矮只显示 1 行时，那一行仍然是高亮的那节

⚠️ **时间表取的是「课表设置里的时间表」**（`CourseScheduleSettings.timeTable`），
不是硬编码 —— 用户可在 App 里自行编辑，学校改作息也只需改设置；
只有读取失败才退回内置的学校官方默认表。

### 3. 座位页新增「立即预约」

点了打开 App 并**直接落在座位页**。规则是「有空余行位就显示」：
空态时显示（拖矮到 2 行时让位给按钮、隐藏「暂无预约」文字），
1–2 行内容时也显示，占满 3 行时隐藏（否则会被裁掉半截）。

跳转链路：组件 → Intent extra `bit101_goto` → `MainActivity.onCreate` /
`onNewIntent` → `GotoRequest` → `IndexScreen`。**两个时机都要处理**：
只做 `onCreate` 的话，App 在后台时点按钮只会被唤到前台、不跳页。
目标页取值与 `PageShowOnNav` 同源（不硬编码 route 字符串）。

### 4. 顺带清理

- 删掉 Glance 时代的死代码 `dayChanged` / `isClassHours` / `dateSubtitle`
  （只有测试引用、生产路径无人调用）及其测试
- 删掉 `LocalDate.atStartOfDay()` 扩展（stdlib 本就有，且未被使用）
- 类注释里残留的 `provideGlance` / Glance 表述改为 RemoteViews 现状

### 验证

`:features:widget:testDebugUnitTest` **32/32 通过**；`assembleDebug` 通过。
高亮与时间列的判定（含「正在上」「课间下一节」「今天上完」「换成用户自定义
时间表」）都有单测；渲染与交互在模拟器实测。

---

## 2026-09-21 v1.6.1 桌面小组件界面重做（依真机反馈）

真机（NP05J）试用后反馈：字体太小不好看、翻页按钮太小点不中、
**切到后两页就回不去了**、没有刷新入口。逐条处理。

### 0. ⭐ 渲染方案重写：弃用 Glance，改回传统 RemoteViews

**这是本轮最关键的改动**，其它几项都是它的附属。

排查「切过去回不来」时发现：点击回调**执行了**、页号**写入成功了**
（可直接读存储验证），`update()` 也**没抛异常**，但 `provideGlance`
**一次都没被调用** —— 渲染压根没发生，界面停在旧内容上。

读 Glance 源码确认了原因：

```kotlin
// GlanceAppWidget.kt
internal suspend fun update(context, appWidgetId, options) {
    sessionManager.runWithLock {
        if (!isSessionRunning(...)) { startSession(...); return@runWithLock }
        session.updateGlance()          // ← 只是发一个事件
    }
}
// AppWidgetSession.kt
suspend fun updateGlance() { sendEvent(UpdateGlanceState) }
```

`update()` 只负责**驱动 Session**，真正的重绘交给**异步的 Session 事件循环**
（跑在 WorkManager 的 `SessionWorker` 里）。对**已经存在的 Session**，
这条路径不保证重新执行 `provideGlance` —— 日志里 `SessionWorker` 报了 SUCCESS，
画面却没变。

**升级 Glance 1.1.1 无效**；把页号从 Glance state 改存普通 SharedPreferences
也无效（排除「state 被缓存」的猜测）。

于是改为 **`AppWidgetProvider` + `RemoteViews`**：点击回调里读数据 →
构建 RemoteViews → `AppWidgetManager.updateAppWidget()`。
**同步 API，调用即生效**，中间没有任何异步层。

- 新增 `BIT101WidgetProvider`（onUpdate / onReceive / onDeleted）
- 新增 `WidgetViews`（RemoteViews 构建 + PendingIntent）
- 新增 `res/layout/widget_root.xml`、`widget_styles.xml`、页签/卡片背景 drawable
- 删除 `BIT101Widget.kt`（Glance 实现）、移除 glance 依赖
- 附带修正：`WidgetPageStore`（页号，SharedPreferences）、
  `WidgetRepositoryHolder` 独立成文件并支持用 `@EntryPoint` 兜底取仓库

⚠️ **PendingIntent 的 `data` 必须唯一**：唯一性只看 `requestCode` +
`Intent.filterEquals`，而 **filterEquals 不比较 extras** —— 只靠 extras 区分
目标页会让几个页签被判成同一个 PendingIntent 互相覆盖。

### 1. 交互重做：`‹ ›` 小箭头 → 顶部三页签 + 刷新键

旧版的 `‹`/`›` 是 16sp 字符 + 8dp padding，实际触摸区约 **36×20dp**，
远小于 Android 规范的 48dp 最小值，两个箭头还紧挨着 —— 真机上极难点中，
「回不去」就是这么来的。

新布局：`[课程][DDL][座位]  刷新`

| 元素 | 尺寸 | 行为 |
|------|------|------|
| 页签 ×3 | 各 ≈ (宽 − 48dp) / 3，高 36dp | **点哪页去哪页**，不必逐页翻 |
| 刷新 | 48dp × 36dp | 立即重读本地库并重绘 |

每个页签的 `PendingIntent` 用**各自的 `data`**
（`bit101://page/<appWidgetId>/<page>`）来区分 —— 见开头第 0 节的说明。

### 2. 字号整体放大（用户主诉）

| 位置 | 旧 | 新 |
|------|----|----|
| 主行 | 14sp | **16sp** |
| 次行 | 12sp | **14sp** |
| 行首标记 / 行尾 | 10sp | **13sp** |
| 空态文案 | 12sp | **15sp** |

组件尺寸相应从 **4×2 改为 4×3**（minWidth 180→250dp，minHeight 110→180dp），
否则放不下「页签 + 3 行」。

### 3. 新增刷新键

`RefreshAction` → 重读 Room 并重绘。⚠️ **只重读本地库、不联网** ——
组件始终不联网，真正的数据同步由 App 负责。

点击后同步重绘：`WidgetViews.build()` → `AppWidgetManager.updateAppWidget()`。

### 4. 组件不再依赖「App 是否被打开过」

`WidgetRepositoryHolder.ensureRepository()`：取不到仓库时用 Hilt `@EntryPoint`
现取一次。以前必须先手动打开 App 组件才有数据，现在系统拉起组件进程时
（`Application.onCreate` 跑完）就能自己拿到。

### 5. 兼容性加固（为其他 ROM 铺路）

- **`previewImage` 由 vector 改为 PNG 位图** —— 部分 ROM（尤其华为）的组件
  选择器只渲染位图，矢量会显示成空白。新增
  `res/drawable-xxhdpi/widget_preview.png`（750×540，4×3 版式）
- **刷新键不用 `↻` / `⟳` 字符**：部分系统字体缺这两个字形，会渲染成豆腐块
  （生成预览图时已实际撞上），改用中文「刷新」
- `consumer-rules.pro` 里记了一条历史教训：Glance 用
  `Class.forName(className)` 反射实例化回调，**一旦开 R8 混淆点击就静默失效**。
  改 RemoteViews 后不需要 keep 规则（Provider 由 manifest 引用、点击走显式
  Intent），但这段注释留着提醒「别在组件里按类名反射」

### 未做：鸿蒙适配（结论是做不到）

真机反馈「华为鸿蒙 6 添加不了组件」。查证后确认这不是适配问题：
HarmonyOS 5/6 移除 AOSP，桌面卡片是 **ArkTS 服务卡片（Form）**；
APK 只能跑在卓易通/出境易的**兼容容器**里，容器不是鸿蒙桌面，
**没有任何机制**把 `AppWidget` 挂上去（HarmonyOS 7 连容器都会去掉）。

要出卡片只能另做鸿蒙原生应用。完整分析见
[docs/widget.md](docs/widget.md) 的「平台限制」一节。

---

## 2026-09-20 v1.6.0 桌面小组件（新增 `features/widget`）

上游设想第 3/5 项「通过小组件在桌面显示课程日程」。**新功能，不影响既有页面**。

### 显示内容

三页，右上角 `‹ ›` 翻页 + `● ○ ○` 指示点（Glance 没有 Pager，横向滑动也会被
桌面手势吃掉，故改用按钮）：

| 页 | 内容 | 空态 |
|---|------|------|
| 课程 | 今日课程按节次升序（主行 1 条 + 次行 2 条） | 今日无课 |
| DDL | 未完成项按到期升序，**已过期的仍显示**并标红 | 暂无待办 |
| 座位 | 进行中的抢座任务，补已预约记录 | 暂无预约 |

### 架构：单向数据桥，组件不依赖座位模块

`features/widget` **不依赖** `features:seat`；座位侧 `SeatWidgetPublisher`
主动把「要显示的行」写进 `SeatWidgetSnapshot`（SharedPreferences）。
收益：组件进程拉起不会连带初始化座位模块的重依赖；没开座位功能时另两页照常。

「尝试 N 次」这类字段怎么解释只有座位模块知道，故组装逻辑留在座位侧。

### 三路刷新

| 途径 | 触发 | 缺陷 |
|------|------|------|
| `WidgetUpdater.refresh()` | 业务侧显式调用 | 要求 App 前台跑过 |
| `WidgetRefreshWorker`（WorkManager 30min） | 跨零点兜底 | 最小 15min，Doze 下可能几小时 |
| `updatePeriodMillis` | 设为 **0**，不用 | 最小 30min 且不精确 |

### 防住的坑（均有单测）

- 周次按 `[n]` **完整标记**匹配 —— `contains("1")` 会让第 1 周命中 `[11]`/`[21]`
- 教学周未知时**跳过**周次过滤 —— 宁可多显示，不能显示错的空态（用户会以为没同步）
- 已过期 DDL 显示「已过期」而非负数剩余时间

### 工程改动

- 新增模块 `features/widget`（Glance 1.1.0 + work-runtime 2.9.0）
- `app/build.gradle` 显式依赖 `features:widget` 与 `features:seat`
  （`:features` 用 `implementation` 依赖子模块、不向上传递，而 `App.kt` 需要在
  `Application.onCreate` 做启动接线）
- `App.kt` 新增 `WidgetAppStartup.init()` 与 `SeatAppStartup.init()`，均内部容错

### 验证

模拟器实测：provider 注册 → 选择器显示「BIT101 课程日程 4×2」→ 拖到桌面渲染
正常 → `›` 翻页生效（`●○○`→`○●○`）→ 杀进程后页号保持 → WorkManager 任务
SUCCESS → 无崩溃无 ANR。单测 25/25，`assembleDebug` 通过。
详见 [docs/widget.md](docs/widget.md)。

---

## 2026-09-20 预约任务列表页体验优化（用户选 C 档：连结构一起调整）

用户从三个选项中选定：**连结构一起调整** + 显示**尝试次数与最近尝试时间**
+ 终态**折叠进「已结束」分组，可展开**。

### 1. 结构重排（本轮的核心）

「我的预约」与「预约任务」**不是并列关系，而是因果关系** —— 任务抢到座位后会
**变成**上面的一条「我的预约」。因此任务区默认**只显示进行中**的，
已结束的收进可展开的「已结束 N」分组 —— 否则几十条死任务会把真正在跑的那个埋掉。

页面顺序：通知权限横幅 → 我的预约（带更新时间 + 刷新键）→ 预约任务（仅进行中）→ 已结束（折叠）

### 2. 排序规则（`TaskListLogic.sort`）

```
compareByDescending { !status.isTerminal }   // 一级键：进行中必须浮顶
  .thenByDescending { createdAt }            // 组内：新的靠前
  .thenBy { id }                             // 稳定兜底，防同秒创建抖动
```

⚠️ **不能只按 `createdAt` 排**：一个三天前建立、仍在跑的监控任务，会被今天新建的、
已经失败的终态任务压到下面 —— 用户最需要看的反而看不到。所以「是否进行中」必须是一级键。

### 3. 三层「存活证据」（判断后台是否还活着的唯一依据）

后台任务可能被系统杀进程、退避等待或断网而长时间没有结果，光看徽章上的「运行中」
用户无从判断它到底还在不在干活。三项各有独立的呈现规则：

| 信息 | 来源 | 缺失时的处理 |
|---|---|---|
| **已等待 N** | `createdAt` | `<= 0`（老数据）→ 隐藏该段 |
| **尝试 N 次** | `markAttempt` 累加 | **永远显示，含 0** —— 「尝试 0 次」本身就是异常信号 |
| **最近尝试：N 前** | `lastAttemptAt` | `<= 0` → 显示「**尚未尝试**」而非静默省略（同样是异常信号） |

`TaskListLogic.livenessText(createdAt, attempts, lastAttemptAt, now)` 三合一，
**刻意从 Composable 抽到纯逻辑** —— 这段拼接文案原本 inline 在 `TaskCard` 里完全测不到。
⚠️ 老数据缺 `createdAt` **不能连累尝试次数**（次数是唯一能看到的进展信号）。

### 4. 模型 / 仓库层

- `ReservationTask` 新增 `createdAt` / `attempts` / `lastAttemptAt`，JSON 双向序列化。
  老数据用 `optLong`/`optInt` 回落 0 —— 否则会算出「已等待 56 年」这种由 1970 纪元来的鬼时间。
- 新增 `TaskStatus.isActive`（与 `isTerminal` 互为反面，但语义分开更好读）。
- `SeatTaskRepository.markAttempt(id)`：**终态不累加**（与 `updateStatus`/`cancel` 一致的防护，
  否则已结束的卡片上数字一直跳，误导用户以为还在跑）。
- `SeatTaskRepository.clearFinished(): Int`：过滤终态，返回清除条数。
- `SeatTaskRepository.remove(id)`：**刻意不做「只能删终态」的限制** —— 用户就是想扔掉一个
  在跑的任务时也该生效，服务的收集器会发现它消失而终止对应协程。
- `SeatMonitorService` 在 `confirmSeat` **之前**调 `markAttempt` —— 只要真发出了预约请求
  就算一次，无论成败。

### 5. UI 细节

- **下拉刷新**：本项目 material3 是 `1.2.0-rc01`，**没有 `PullToRefreshBox`**（要 1.3.0+），
  只能用旧的 `PullToRefreshContainer` + `rememberPullToRefreshState` + `nestedScroll` 组合。
- **单一 `nowTick` 每秒 tick** 驱动所有相对时间（已等待 / 最近尝试 / 签到倒计时 / 更新时间）——
  各处各自 `LaunchedEffect` 会有多份定时器不同步。
- **签到倒计时**：未超时用 `tertiaryContainer`、超时用 `errorContainer`。
  只写「请在 10:55 前刷卡」用户还得自己换算，紧迫感差很多；**恰好到点即判超时**，
  不能显示「还剩 0 分钟」（两者对用户的行动指引完全不同）。
- 「更新时间」显示在区块标题下 —— 静止的列表既可能「确实没变」也可能「刷新早失败了」，
  用户无从区分。
- 取消确认框改「再想想 / 确认取消」并说明不影响已预约的座位。
- 未登录页文案改「登录后即可管理座位预约」/「开通座位系统权限」。

### 6. 单测 89 → **123 条全过**（新增 34）

- `TaskListLogicTest`（新文件，24 条）：排序不变式与边界（`createdAt=0` 沉底、
  时钟回拨不产生负数、同刻创建稳定序）、`livenessText` 四种组合、倒计时到点即超时。
- `SeatTaskRepositoryTest` +8：`markAttempt` 累加 / 终态忽略 / 未知 id 无操作；
  `clearFinished` 只删终态 / 空列表返回 0；`remove` 不分状态。
- `TaskSerializationTest` +2：存活字段往返、老 JSON 无字段回落 0。

### 7. 验证

- 模拟器实测截图确认：分区结构、「已结束 N」折叠 + 一键清除、
  任务卡的时间段 / 座位 / 模式标签 / 状态徽章 / 删除按钮均正确渲染。
- 登录门禁临时绕过代码**已全部还原**并复测（点「座」标签重新落到登录页）。
- 版本号 1.5.2 → **1.5.3**（versionCode 9 → 10）。
- ⚠️ 未在真机复验：进行中任务卡的存活信息行（用单测覆盖替代 —— 登录会触发学校 SSO 风控冷却）。

## 2026-09-20 座位图第三轮：初始缩放定为 **1.8 倍**（用户实测后选定）

上一节把底图改回「整图可见」（`scale = 1`）后，用户复看截图仍认为「有点奇怪」——
根因是 16:9 横图在竖屏按宽度贴合时**图高只占可视区约 1/3**（模拟器 1080×2400 实测
底图仅 609px 高，可视区约 1850px），图上下各留白近 620px，像一张小图漂在灰底上。

### 三轮演进（全部依用户实测反馈，勿擅自回退）
| 轮次 | 方案 | 结果 |
|---|---|---|
| 一 | `scale=1` 按宽度贴合（初版） | 图只占屏高 1/3，上下大留白，用户：「布局比较奇怪」 |
| 二 | 纵向铺满（约 3 倍） | 留白没了，但横向只剩房间约 1/3 宽，认路要一直拖，**用户否决** |
| 三 | 回到整图可见 | 图太小仍觉得奇怪，**用户仍不满意** |
| **四（定稿）** | **折中 1.8 倍** | 图占屏高约 60%，纵向留白降到 75px，横向各裁图宽 11%，**用户选定** |

### 定稿参数（`INITIAL_SCALE = 1.8f`）
- 模拟器 1080×1244 视口实测：图 **1944×1093.5**，`offsetX = -432`、`offsetY = 75.25`
- 纵向留白 318px → **75px**；横向裁切：左右各 432px（= 图宽 11%、视口宽 40%，**两个分母别混**）
- **双向居中**（`offsetX/offsetY` 均取 `(视口 - 图) / 2`）：图比视口大时该值为负，
  即把图往左上推 —— 左右裁切量相等才不会显得「偏向一边」
- 房间左右两侧本来就是纯色墙，裁掉 11% 不影响主体座位区，认路与看细节兼顾

### 单测同步更新（仍 78 条全过）
- `SeatMapViewportTest` 的 3 条初始视口用例从「整图可见」改写为「折中缩放」：
  锁 `scale == 1.8`、双向居中（左右裁切量必须相等）、纵向留白 < 318px、横向裁切 < 图宽 25%
- ⚠️ 首版断言写错（把「占视口宽的 40%」当成「< 15%」），实际分子分母混淆，
  已修正为「≤ 图宽 25%」并在注释里点明两个分母的区别

## 2026-09-20 座位图体验二轮调整（依用户实测反馈）

上一轮的「纵向铺满、零留白」被用户否决（「有点奇怪」），本轮改回整图可见，并继续压布局。

### 1. 底图初始显示改为**整图完整可见**
- `scale = 1`（按宽度贴合，底图 16:9），水平贴左、垂直居中
- 上一版为「纵向铺满」，把图放大到横向只能看到房间约 79%，认路要一直左右拖，
  且一进门就是放大态、失去整体空间感。整图可见更适合「先看全貌、再放大找座位」的动线
- 代价：竖屏下上下各留白约 318px（`offsetY = (viewH - imageH) / 2`），
  这是 16:9 横图在竖屏的必然结果，不是布局 bug
- ⚠️ **本轮结论已被用户再次否决**，最终定为 1.8 倍折中，见上一节

### 2. 顶栏蓝边进一步变窄：48dp → **40dp**
- 48dp 是 Material 的可点击区下限，但那条栏里只有返回键需要它
- 改为整条 40dp，`IconButton` 自己撑到 40dp（≥36dp 可点下限），标题字号 `titleMedium → titleSmall`
- 同时把顶栏容器改用 `Modifier.size(TOP_BAR_HEIGHT)` 收窄返回键，视觉上蓝边明显变细

### 3. 底部「任务列表」栏贴底 —— 找到真正的空隙来源
- 现象：底部操作条看着仍浮在半空、下面有空隙
- 根因（**不是** 圆角问题，虽然圆角也在加重观感）：本模块嵌在 `IndexScreen` 的
  `Scaffold` 内，而 App 全局底栏（80dp）是用 `Modifier.padding(bottom=)` 给 `NavHost`
  让位的，**并没有消费 window insets** —— 于是内层 `Scaffold` 拿到的 `contentWindowInsets`
  仍带着导航栏高度，`paddingValues` 底部凭空多出约 48dp
- 修正：详情页（座位图）显式传 `contentWindowInsets = WindowInsets(0)`，
  由内层自己（`TopAppBar` / `statusBarsPadding` / `bottomBar`）负责系统栏
- 同时把底部两条工具栏的 `MaterialTheme.shapes.large` 圆角改为 `RectangleShape` 直角，
  并在内容行加 `navigationBarsPadding()`：贴底工具栏用圆角会在两下角露出背景，显得「浮着」

### 4. 「立即预约」在未选座位时点击给出轻提示
- 此前 `enabled = selectedSeat != null`，灰态点击**毫无反馈**，容易被当成卡住
- 改为按钮保持可点，点下去弹 `Snackbar`「请先在图上点选一个座位」（无需确认的轻提示）
- 仍保留 `isBusy` 期间的禁用，避免重复提交

### 5. 视口几何抽为纯函数 + 14 条单测（**补上此前无法验证的缩放逻辑**）
- `initialViewport()` / `applyTransform()` / `ViewportState` 从 `SeatMapCanvas` 内联代码抽出
- 动机：双指缩放**无法用 adb 模拟**（`input swipe` 只能单指），上一轮「以双指中心缩放」
  实际从未被真正测过，只靠读代码保证
- 覆盖的不变式：锚点不漂移（含非中心锚点）、MIN/MAX 截断时按实际倍率重算、
  `zoom == 1` 退化为纯平移、图小于视口时自动居中、放大后拖动不越界
- ⚠️ 测试中确认了一个**刻意的取舍**：边界钳制优先级**高于**锚点不变式 ——
  锚点解算若会把图拉出边界，则宁可让锚点漂移，否则会露出画布底色。已在测试里显式记录
- 参数刻意用散开的 Float 而非 `Offset`，避免纯 JVM 单测把 compose-ui 拖进 test classpath

单测 **78 条全过**（原 64 + 新增 14）。

## 2026-09-20 座位图四项体验修复

### 1. 底图改为**五张状态图叠加**（此前只画了 free 一张）
服务端 `/api/seat/map` 返回五张房间图（free/book/close/leave/use），每张图上**只有对应
状态的座位是亮的**。早期只渲染了 `free`，导致被预约/在用/暂停的座位在图上完全不存在，
看起来「整个房间全是空闲」，丢失了最关键的状态信息。

改为按 `close → free → book → use → leave` 顺序叠加。实测（拉取五张原图逐像素比对）：
**五张图的底部图例区完全一致**（同坐标同像素值），叠加不产生重影，因此**直接使用服务端
自带的图例**，不再自绘（原先自绘的图例位置与随缩放漂移的服务端图例对不上，屏幕上出现两条）。

### 2. 双指缩放改为**以双指中心为锚点**
原先 `detectTransformGestures` 只累加 `pan` 与 `scale`，而变换原点是 `TransformOrigin(0,0)`，
于是无论手指捏在哪里，视觉上都在**以左上角为中心**缩放。

修正：接收 `centroid` 并按锚点不变式重算平移 ——
记 `p = (centroid - offset) / scale`（变换前的视图坐标），则
`新 offset = centroid - p × newScale = centroid - (centroid - offset) × realZoom`。
单指平移时 `realZoom == 1`，退化为纯拖动。另外补上缩放后的平移钳制，避免拖出图外露白。

### 3. 座位图页布局压缩
| 位置 | 改动 |
|---|---|
| 顶栏 | `TopAppBar`（64dp 起）→ 自绘 48dp 栏，省出约 16~20dp |
| 信息条 | 横向滚动（要左右滑动才看得到「空闲」「换区域」）→ `FlowRow` 自动换行，一屏全显 |
| 底部操作条 | 从 `Column` 末尾移到 Scaffold 的 `bottomBar` 槽位，紧贴底边 |
| 座位图区 | `weight(1f)` 撑满可视区；底图初始纵向铺满、零留白（⚠️ 已被用户否决，见上一节改为整图可见） |

### 4. 清理
- 删除 `SeatColors.legendBackdrop`（自绘图例方案的遗留，已不需要）
- `SeatMapCanvas` 的 `imageUrl` 参数改为 `images: SeatMapImages?`（叠图需要整组图）

## 2026-09-19 短信二次验证 + 模拟器端到端复验（M5 收尾）

### 1. 支持学校短信二次验证（复用官方 BIT-Login 库）
- 学校在风控触发时，CAS 返回 **200 + 二次验证页**而不是 302。此前手写的 CAS 流程
  不具备风控与二次验证能力，密码正确也只能报错退出。
- 依赖 `com.github.BIT101-dev.BIT-Login:bit-login:v4.0.2`（App 本就通过 `:api` 依赖，**不增体积**），
  `SeatSession` 删掉手写的「取 salt → AES 加密 → POST 表单 → 手跟 302」，
  改用 `SsoLogin(smsCodeCallback).login(callbackUrl = seatlib CAS)`。
- 新增 `api/SeatSmsChallenge.kt`：用 `CompletableDeferred` 挂起登录流程，`StateFlow` 让界面接管。
- `CasLoginScreen` 加验证码弹窗；**按返回键/点外部不再静默取消登录**。

### 2. 日期默认值按服务端对齐
初始选中日期是设备本地今天，而可约日期来自服务端（北京时间）。设备时区不一致时
（模拟器 UTC 就会落到「昨天」）会用服务端已不接受的日期查座位树 —— 表现为下拉里
只剩个别常年开放的区域。服务端日期就绪后自动拉回第一个可约日期。

### 3. 修复「去座位图选座再返回，表单被整体重置」
`remember` 状态在离开组合时丢失，表现为预约模式回到「单次预约」、校区/楼层/区域全清，
刚选的座位无处安放、任务建不出来。改为 `rememberSaveable`（只存 id，回来用树查回节点），
并让加载副作用**只在日期真正变化时**才清空（否则重新进入页面也会清）。

### 4. 修复导航偶发失效（Compose 经典坑）
`SeatScreen` 在**组合期间**直接调用 `navController.navigate(...)`，跳转时灵时不灵 ——
这就是多次「选座按钮点了没反应」的根因。改为放进 `LaunchedEffect`。

### 5. 监控/优先任务失败时显示服务端原因
只写「预约失败，继续尝试」时用户无从判断：可能是尚未到 6:00 开抢时间、
也可能被别人抢走或当日取消次数用尽，处理方式完全不同。

### 6. 修复「我的预约」时段显示错乱
`endTime.take(11).takeLast(5)` 这种固定切片，对真实格式 `2026-09-19 22:30:00`
会切成 `9-19 `。改为按分隔符解析。

### 7. 模拟器端到端复验（真机/模拟器）
凭据登录（含短信二次验证）→ 座位图 → **真实预约 051 成功** → 「我的预约」显示
签到时限（`今日预约 · 请在 11:55 前刷卡签到`）与取消次数（`今天还剩 2 次`）→
确认取消成功（服务端复核为 0 条）。

## 2026-09-19 UI 优化（M5）：底栏压缩 / 真实座位底图 / 图上选座 / 我的预约

### 1. 底栏压缩（用户反馈：底部两个选项占位太大）
- `SeatScreen` 原先自造了一条 `NavigationBar`（预约/列表两个带图标 item ≈ 80dp），
  叠在 App 全局底栏之上，手机上形成「内容 / 操作条 / 模块栏 / 全局栏」四层
- 改为 **32dp 胶囊分段控件**（纯文字，位于内容顶部），座位图等详情页自动隐藏

### 2. 座位图重做：真实房间底图 + 坐标热区（用户反馈：方格太大、显示不全）
- 接入 `POST /api/seat/map {"id": 区域id}`：返回 `free/book/close/leave/use` 五张
  1920×1080 状态底图（房间轮廓 + 座位编号 + 插座 + 图例 + 标题）
- 用座位自带的 `point_x/point_y/width/height`（**百分比**，55/55 全有值）把座位定位成热区
- 新增 `SeatMapCanvas`：初始自动缩放到座位密集区、双指缩放拖动、
  点按用「坐标换算 + 半径容差」命中（座位视觉方块仅 10dp 量级，做可点元素既点不中又抢事件）
- 无底图的区域回落**密集方格**（56dp）并按**座位号数值**排序（原先是接口乱序）
- 状态映射扩到服务端全部取值（1/2,10,11/6,8,9/7/3,4,5），并区分「他人预约」与「我已预约」
  （服务端不区分归属，用 `/api/index/subscribe` 交叉标记）

### 3. 监控/优先改为图上点选座位（用户反馈：手输座位号不方便）
- 监控：图上**单选**，被占用的座位也能点（那正是要等的目标）
- 优先：图上**多选**并按点选顺序作为优先级；不选 = 不限座位
- 表单不再有座位号输入框，改为「选择目标座位/选择偏好座位」+ 已选展示
- 任务模型新增 `preferredSeats`（有序），服务端轮询时按优先级依次抢

### 4. 「我的预约」+ 签到时限 + 取消失数（规则驱动）
- 列表页新增「我的预约」（`/api/index/subscribe`）：座位、区域、时段，
  以及**签到时限提醒**（当日预约 60 分钟内、次日预约 9:00 前；未签到记违约，累计 5 次停用 7 天）
- 取消改为按**预约记录 id**，取消前提示「每天最多 2 次、今天还剩 N 次」

### 5. 认路与选区域
- 选中楼层后显示官方**楼层平面图**（可放大），各阅览室以绿块标注
- 区域从下拉改为**芯片**：一屏看全，且避开 Compose 下拉在手机上「弹窗渲染在字段上方」的坑

### 6. 修复：失效 token 会打挂「无需认证」的接口
- 实测：带**失效/伪造 token** 请求 `/api/Seat/tree` → **HTTP 500 + 空 body**；
  不带 token 却是 200 + 正常数据。此时拿不到 10001 业务码，原有 `handleApiError` 判定不出来，
  表现为「新建预约」页只报加载失败、UI 仍认为已登录、不给重新授权入口
- 现在加载失败会**主动探一次会话**，失效即清 token，UI 回到授权门禁
  （`SeatViewModel.verifySessionOrLogout`）

### 7. 已知外部限制：学校 CAS 可能要求二次验证
- 短时间多次登录后，CAS 的密码直登会返回 **200 + 二次验证页面**（短信/邮件/扫码）。
  已识别该页面并给出明确提示「学校要求二次验证，当前版本不支持，请稍后再试」，
  不再笼统报「认证失败」

### 验证
- 单测 **64 条全过**（新增座位状态分组、底图选择、坐标解析、我的预约与签到时限）
- 模拟器实测：新表单布局、真实底图渲染、**座位点选命中**（按钮显示「预约 028」）、
  失效 token 自愈回门禁、二次验证提示文案

## 2026-09-18 真机联调：打通预约/取消全链路（凭据直登 + 三处服务端契约修正）

**环境**：真机 NP05J（Android 16，校园网内），App 全程无崩溃。

### 新增：账号密码直登（纯 HTTP CAS）
- 学校 SSO 登录页在 WebView 里不渲染表单（模拟器/真机双端复现：Angular 在跑、页脚渲染，但登录区空白），WebView 路径死结无法在客户端根治
- 照搬 JAVA 侧已验证方案移植进 `SeatSession.loginWithCredentials()`：
  GET 登录页取 salt/execution → AES/ECB/PKCS5 加密密码 → 不跟随重定向 POST 表单 → 两跳 302 从 hash 路由取 phpCAS code → `/api/cas/user` 换 JWT
- **必须用隔离的内存 CookieJar**：共享 jar 里的陈旧 phpCAS 会话会让票据校验走岔（302 到 authserver 登录页）；JAVA 侧可用实现同样是"每次登录清 cookie"
- `CasLoginScreen` 新增原生凭据表单（默认主路径），WebView 降级为"改用网页登录"
- 真机实测：直登成功、短信验证码不需要（BIT101 登录才要，CAS 不要）

### 修正：confirm 的 segment 必须是真实时段 id（此前恒 500）
- `/api/Seat/date` 的 `times[].id` **只在 `build_id=区域id` 时才非空**（实测区域 4 → id=355533；不带/带校区 id 恒 null）
- 旧代码 `resolveSegmentParams` 缓存优先，而缓存来自无 build_id 的调用（id 全空）→ 永远回落 `"1"` → confirm **HTTP 500**（PHP 对不存在的时段 id 直接崩）
- 修复：`resolveSegmentParams` 始终按区域拉新并合并缓存；`confirmSeat` 的 seat_id 转 int

### 修正：取消预约要传预约记录 id，不是座位 id
- 实测：`/api/Space/cancel` 传 seat_id 恒「操作失败」；传 `/api/index/subscribe` 里该预约的 `id` 才成功
- `cancelSeat()` 改为先查 subscribe（按 `space`==座位 id 匹配，优先 status="2"）再取消

### 修正：取消路径在 UI 上不可达
- `SeatGrid` 此前只允许点 AVAILABLE 座位 → 「我已预约」选不中 → 取消按钮永远不出现
- 现在 RESERVED 也可点；选中自己的预约时底部只显示「取消预约」

### 修复：会话失效的自愈闭环
- `reserveSeat` 失败时调用 `handleApiError`：清 token、终止任务、UI 回到授权门禁；
  错误文案改为「登录已失效，请重新授权座位系统」（此前把内部信号 `TOKEN_EXPIRED` 直接显示给用户）
- 真机实测自愈全链路：token 被踢 → 预约报失效 → 门禁出现 → 凭据重授权 → 预约成功

### 真机验证记录（全部通过）
凭据授权 → token 持久化（重启免登录）→ 座位树/座位图真实数据（图例/剩余 45/55）→
**真实预约成功**（004，segment=355533）→ **App 内取消成功**（subscribe 链路）→
**监控任务**（盯 002）：前台服务启动、正确轮询报告「座位被占，继续监控…」、通知渠道
seat_monitor/seat_result 注册 → 取消任务 → 服务自动停止。
另实测 seatlib 为**单会话**（同账号他处登录互踢），探测时勿并行登录。

## 2026-09-18 模拟器联调：修好 CAS 授权链路（部分受阻）

在模拟器上用真实账号把 App 跑起来，把「座」功能一路验证到学校 SSO 登录页。
过程中又发现并修了 **4 个问题**，其中两个解释了项目历史上的悬案。

### 修复 1（悬案告破）：seatlib 的 TLS 证书链不完整

**这就是「模拟器连不上 seatlib」的真实原因**，与学校防火墙无关。

```
openssl s_client -connect seatlib.bit.edu.cn:443
→ 服务器只下发 1 张证书（叶），缺中间证书
→ Verify return code: 21 (unable to verify the first certificate)
```

对照组：同一张证书、同一个签发者，`login.bit.edu.cn` 与 `www.bit.edu.cn`
都正确下发了完整链（叶 → Thawte TLS RSA CA G1 → DigiCert Global Root G2）并验证通过。
**这是 seatlib 服务端单独的配置缺陷**（`ssl_certificate` 漏拼中间证书）。

为什么 Windows 上 curl 一直能通而 Android 不行：Windows 会自动按 AIA 补链，**Android 不会**。
所以这不是模拟器的问题，任何干净的 Android 客户端都过不了 TLS 握手。

**客户端兜底**（正确修法是服务端把中间证书拼进 `ssl_certificate`，建议向学校反馈）：
- 新增 `features/seat/res/raw/thawte_tls_rsa_ca_g1.pem`（中间证书，
  从 `login.bit.edu.cn` 的完整链中取得，**已密码学验证**确为签发 seatlib 叶证书的那张：
  `openssl verify -untrusted intermediate.pem -CAfile root.pem leaf.pem` → OK）
- 新增 `res/xml/network_security_config.xml`：仅对 `seatlib.bit.edu.cn` 追加该信任锚，
  其他域名维持系统策略不变
- seat 模块 manifest 声明 `android:networkSecurityConfig`（app 未设置，合并无冲突）

### 修复 2（高严重度）：CAS 登录页把学校 SSO 踢出 WebView

`CasLoginScreen.shouldOverrideUrlLoading` 原先只放行 `seatlib.bit.edu.cn`，
其余 URL 一律交给外部浏览器。而 phpCAS 登录**必然**要跳到
`login.bit.edu.cn` / `sso.bit.edu.cn` —— 结果是导航被拦截、WebView 停在空白页、
CAS 会话落进外部浏览器而 App 读不到 cookie。**整条「App 内 WebView 完成 CAS」的链路实际是断的。**

实测证据：修好后日志显示完整链路全部留在 WebView 内：
`seatlib/h5 → #/login → /api/cas/cas → login.bit.edu.cn → sso.bit.edu.cn/cas/login`。

修法：学校域名（`*.bit.edu.cn`）一律留在 WebView 内，只有真正的外链才交给浏览器。

### 修复 3：ticket 提取逻辑过于死板

原先用 `Regex("cas=([a-f0-9]{32})")` 硬匹配，phpCAS 的 ticket 形态
（如 `?ticket=ST-...`）一变就永远抓不到。改为按查询参数取
（`cas` 或 `ticket`），不做格式假设。

### 修复 4：WebView 从未真正加载过页面（两个叠加的时序问题）

1. `loadUrl` 写在 `AndroidView` 的 `update` 里 —— **update 只在重组时执行**，
   WebView 布局完成后若没有新的重组，它就再也不会被调用，页面根本不加载
2. WebView 在 Column 里没有尺寸约束，**首次测量高度为 0**，
   `pageFinished` 后的收尾逻辑（见下）也无法按宽高判断

修法：`Modifier.fillMaxWidth().weight(1f)` 给足空间；
用 `addOnLayoutChangeListener` 在「宽高非 0 的首次布局」时加载一次。

**为什么必须等布局完成**：学校 SSO 页面 `<head>` 里有一段内联脚本
`window.innerHeight || documentElement.clientHeight || document.body.clientHeight`，
WebView 未布局时前两个是 0（假值），会去读尚未存在的 `document.body` → 抛 TypeError，
脚本块中断、指纹对象缺失 → 登录表单不渲染。

### 修复 5：`onPageFinished` 只打日志

注释写着 "then sync+auth on finish"，实际只打了日志 —— 即使 phpCAS 会话已在
WebView 里建立，App 也永远不会去同步 cookie、换取 JWT。
现在回到 seatlib 域名且未登录时，会自动 `syncAndExchange(null)`（带 2 秒防抖）。

### 实测进度

| 步骤 | 结果 |
|------|------|
| 安装、启动、无崩溃 | ✅ |
| 外层门禁（BIT101 登录，含短信二次验证） | ✅ 登录成功，获取 8 个 Cookie |
| 内层门禁（识别「学校已登录但座位未授权」+ 正确引导） | ✅ 文案与按钮均按设计出现 |
| 静默认证（TLS 修复后） | ✅ 正确到达业务层判断（`member:[]` → 未登录）|
| CAS WebView 链路留在 App 内 | ✅ 修复后不再跳外部浏览器 |
| 走到学校 SSO 登录表单 | ⚠️ **页面不渲染**（见下） |

### ⚠️ 未解决：学校 SSO 页面在 WebView 中不渲染

`sso.bit.edu.cn/cas/login` 的 Angular 应用正常启动（控制台可见
`UsernamePassword`、「北京理工大学版权所有」等日志），但**画面始终空白**。
页面自身有脚本错误：`generateFingerprintObject is not defined`、
`Cannot read properties of null (reading 'clientHeight')`，另有一条 Mixed Content 拦截。

尝试过桌面 UA（会切换到 `cas-login-new` 资源包），未解决，已撤销。
由于该页面在软件渲染的模拟器里连自身布局脚本都会失败，
**不能排除是模拟器环境问题** —— 需在真机上复测；也可能是学校页面对 WebView 的兼容问题。

**当前的替代验证路径**：真机上完成学校登录后，seatlib 会话即可建立；
或者等学校修复 SSO 页面的脚本错误 / 我们改用无头 CAS 表单登录（工程量较大）。

### 验证

`compileDebugKotlin` BUILD SUCCESSFUL；`testDebugUnitTest` 51/51 通过。

---

## 2026-09-18 首次真实环境验证：修正三处会静默失效的假设

这一轮不再只是编译和单测 —— 直接对 `seatlib.bit.edu.cn` 发真实请求核对契约，
并在模拟器上把 App 跑起来。**结果发现之前三个「逻辑上说得通」的假设都是错的。**

### 环境结论更正

`DEVELOPMENT.md` 里「模拟器被学校防火墙挡在 seatlib 之外」的结论**不成立**（2026-09-18 实测）：
模拟器 `Pixel_6_API_34` 到 `10.0.11.162:443` TCP 建连成功，DNS 也能正确解析域名；
对照组（关闭端口、不可达 IP）均超时，结论可信。

### 修正 1：认证失败不是 401，而是 HTTP 200 + 业务码 10001

实测未认证时：

```
POST /api/Seat/confirm   → HTTP 200  {"code":10001,"message":"您尚未登录"}
POST /api/Space/cancel   → HTTP 200  {"code":10001,"message":"您尚未登录"}
```

而按 401 判定的实现（M2.5 我自己的改动，以及更早的原实现）**永远发现不了 token 失效**：
用户只会看到「预约失败: 您尚未登录」，不会被清理会话、也不会被引导重新登录，
后台监控任务则会一直重试到 2 小时上限。

修法：解析响应体里的业务码，`10001`（以及兜底匹配「尚未登录」文案）映射为 `TOKEN_EXPIRED`；
HTTP 401 判定保留为兜底。

### 修正 2：座位号是补零字符串

实测 `/api/Seat/seat` 返回 `"no":"001"`，而用户习惯输入 `"1"`。
`it.no == task.seatNo` 直接比较**永远匹配不上**，监控任务会一直显示「未找到座位」却不报错。

修法：新增 `seatNumberEquals()`，把补零写法与裸数字视为相同；
排序改用 `SeatNumberComparator`（数值排序，避免 `"10"` 排在 `"9"` 之前的错误顺序）。

### 修正 3：时段字段恒为 null，回落值是正常路径

实测 `/api/Seat/date`（带不带 `build_id` 都一样）：

```json
[{"day":"2026-09-18","times":[{"id":null,"status":1,"start":null,"end":null}]}, ...]
```

`id`/`start`/`end` 全是 null，只有 `day` 有效。也就是说代码里 `"1"` / `08:00` / `22:30`
的回落**不是边界处理，而是必经路径**。当前只返回今天与明天两天。

### 其余实测细节（已写入解析层注释与测试）

| 项 | 实测值 | 影响 |
|---|---|---|
| `type` | JSON 里是**字符串** `"1"` | 依赖隐式强转会让区域选不中；已改为显式转换 |
| `isValid` | 同一响应里既有字符串 `"1"` 也有数字 `1` | 未使用该字段，但说明类型不可假设 |
| 座位 `status` | 字符串 `"1"`=可约 / `"2"`=我已预约 / 其它=占用 | 未知状态按「被占用」处理，宁可漏约不可误约 |
| 座位字段 | 含 `point_x`/`point_y`/`width`/`height` | 真实座位图有坐标，当前 UI 未使用（可做平面图） |
| `/api/Seat/tree` | 徐特立馆 → 三层 → 视听学习空间(3) / 自然科学图书第一阅览室(4) … | 层级为 校区→楼层→区域，区域 `type=1` |

### 为可测试性做的结构调整

- 响应解析抽为顶层纯函数（`api/SeatResponseParser.kt`：`parseSeatTree` / `parseSeatDates` /
  `parseSeats` / `seatAuthFailure` / `intOrZero` / `errorText`），
  使**真实响应体可以直接作为测试输入**
- `seatNumberEquals` / `SeatNumberComparator` 放进 `model/Seat.kt`，同样是为了可测

### 测试：31 → 51 条

新增 3 个测试类共 20 条，**输入取自真实抓取的响应体**（而非手写样例 ——
手写样例只会迎合自己的假设，恰恰掩盖真实响应里的类型不一致）：

- `SeatResponseParserTest`（7）：真实树的字段/层级/区域判定、真实日期（null 时段）、
  真实座位的状态映射、`intOrZero` 的类型混合、`errorText` 的 msg/message 分支
- `SeatAuthFailureTest`（5）：真实未认证响应 → `TOKEN_EXPIRED`；业务错误不被误判为认证失效
- `SeatNumberTest`（8）：补零容错、非数字处理、数值排序

### 模拟器验证进度

已在 `Pixel_6_API_34` 上安装运行：App 启动正常（无崩溃）、底部 6 个 Tab 含「座」、
「座」页正确显示登录门禁。**进一步验证需要本人完成学校账号登录** ——
外层 `WithLoginStatus` 按 BIT101 登录状态门禁，未登录时整个「座」页不可达。

---

## 2026-09-17 M2.5 加固 + M3 工程质量 + M4 体验

### M2.5 401 自动登出加固（真机联调仍待做）

原实现有三个会导致「失效了但看不出来 / 自愈不了」的缝隙：

1. **拦截器只在「本地 token 非空」时才抛 `TOKEN_EXPIRED`**。本地 token 一旦被清空，
   服务端返回的 401 会被当成普通 HTTP 错误，401 自愈链路就断了。改为**所有 401 一律抛**——
   这个 client 只用于座位业务接口，出现 401 必然意味着会话失效。
2. **前台服务清空 token 时 UI 不知道**。`isLoggedIn` 只在 ViewModel 自己改动时更新，
   服务侧遇到 401 清空 token 后，界面仍显示「已登录」。新增 `SeatApi.tokenFlow`，
   ViewModel 订阅它，在「曾有 token → 变空」时同步状态（用「曾有过」做判据，
   避免启动初期误报）。
3. **`isLoggedIn` 的判据是 BIT101 登录状态**，不是 seatlib 会话。这两者是独立会话，
   会出现「UI 显示已登录、token 为空、接口实际无认证」的假象。改为以 seatlib token 为准，
   并新增 `bit101LoggedIn` 供 UI 区分两种引导：
   - 学校账号未登录 → 「登录」→ 跳全局登录页
   - 学校账号已登录但座位未授权 → 「授权座位系统」→ 直接换取会话 / 弹出 CAS WebView

同时新增会话失效提示（`authNotice`），在预约页与任务列表页展示，不再只是静默回到登录按钮。

`SeatApi.TOKEN_EXPIRED` 提为常量，替换散落三处的魔法字符串。

### M3.1 `.gitattributes`

新增，统一行尾：`gradlew` / `*.sh` 强制 LF，`*.bat` / `*.cmd` 强制 CRLF，
源码与配置显式声明 LF，二进制文件标记 `binary`（避免被行尾转换损坏）。

工作区里的 `gradlew` 原本是 CRLF（`core.autocrlf=true` 的检出结果），已修为 LF。

**注意一个环境限制**：本机 Git Bash（PortableGit 1.2.0）**即使行尾正确也无法执行 `./gradlew`** ——
它不会为无扩展名的 `java` 自动补 `.exe`，报 `No such file or directory`（而 `java.exe` 确实存在）。
这与行尾无关，属该 bash 的限制；本环境继续用 `./gradlew.bat`。

### M3.2 proguard 文件

`features/seat/build.gradle` 一直在引用 `proguard-rules.pro` 与 `consumer-rules.pro`，
但两个文件根本不存在。`minifyEnabled false` 时不会报错，一旦开 release 混淆就会踩坑。
已补齐；`consumer-rules.pro` 刻意留空并注明了原因（模块内没有依赖反射的入口）。

### M3.3 调试日志收敛

新增 `SeatLog`：按 `BuildConfig.DEBUG` 开关，并提供接受 lambda 的重载
（release 下连字符串拼接都不会发生）。需要在 `build.gradle` 显式启用 `buildConfig true`——
**AGP 8 起 library 模块默认关闭**，直接用 `BuildConfig.DEBUG` 会解析失败。

44 处 `Log.*` 全部改经此出口，并顺带处理了敏感信息：
- 原先的认证拦截器会把**完整 bearer token** 打进日志，改为不记录 token 本体
- `getSeatTree` / `confirmSeat` 原先打印完整响应体，已移除
- CAS ticket 改用 `SeatLog.mask()` 只留前 6 位与长度

### M3.4 + M3.5 抽取 CookieJar、复用 OkHttpClient

新增两个基础设施类：

- **`SeatCookieJar`**：`okhttp3.CookieJar` ↔ `java.net.CookieManager` 的转换。
  原先在 `SeatApi` / `SeatSession` / `SeatCasLogin` **三处各写一遍**，细节还有分歧
  （`maxAge` 类型、`domain`/`path` 兜底、是否设 `version`），现统一并补齐兜底。
- **`SeatHttp`**：共享客户端。`trySilentAuth()` 原先**每次调用**都新建 `OkHttpClient`，
  连接池与线程池全部白建；现在登录类请求共用 `session`，业务客户端从 `base()` 派生
  再追加认证拦截器。超时、协议、UA 三处原本不一致，现集中在 `base()`。

### 删除 `SeatCasLogin`

重构后它只剩两个纯转发的方法，没有存在价值：
`syncWebViewCookies()` → `SeatHttp`（cookie 桥的自然归属），
`trySilentAuth()` → `SeatSession`（会话管理的自然归属）。
同时移除 `SeatSession.jwtToken` —— 它是 `SeatApi.token` 的冗余副本，从未被读取过。
`SeatSession` 新增 `exchangeTicket()`，把原先内联在 ViewModel 里的 ticket 换取逻辑收敛回来。

### M3.6 单元测试（31 条，全部通过）

```
CasResponseTest           7 条
SeatTaskRepositoryTest   13 条
TaskSerializationTest     8 条
TaskStatusTest            3 条
```

- **任务 JSON 序列化**：往返一致性、未知枚举回落、脏数据不崩溃、字段缺失用默认值
- **任务状态机**：终态保护（SUCCESS 不能被改回 RUNNING）、`stopAll` 只影响在跑任务、
  `loadOnce` 的合并语义与「只执行一次」
- **CAS 响应解析**：回归 `member` 是对象而非数组的历史坑，
  并把「member 是数组时必须返回 null 而不是崩溃」固化下来

为支持测试：`TaskStatus.isTerminal` 从仓储的私有扩展提升到 `model/Task.kt`；
`parseCasUser` 抽为顶层函数。测试依赖显式加了 `org.json:json` ——
Android SDK 里的 `org.json` 在单元测试中是空壳，不替换会让所有解析类测试失效。

### M4.1 多日预约

日期 chip 原先固定为「今天 / 明天」两个，`/api/Seat/date` 返回的多日数据不可达。
改为读取服务端返回的可约日期（横向滚动，今天/明天显示为「今天」「明天」，其余显示日期），
接口未返回时回落到「今天/明天」避免空列表。

### M4.2 座位图信息与配色

- 抽出 **`SeatColors`** 作为配色与文案的**唯一来源**。此前图例与座位格各硬编码一份颜色，
  文案还不一致（图例「空闲」/ 格子「可约」）——图例存在的意义就是解释格子，
  两处独立演化迟早对不上，比没有图例更糟
- 图例补「已选中」（此前选中态的蓝色没有任何说明），改用 `FlowRow` 自动换行
- 加载失败增加「重试」按钮（原先只能退出去重进）
- 标题栏增加「换区域」直达入口（原先必须靠返回键）

### 顺带修复

`NewTaskScreen` 加载座位树时未检查登录态，未登录也会发请求并必然 401，现改为登录后才加载。

**验证**：`:features:seat:compileDebugKotlin` BUILD SUCCESSFUL；
`:features:seat:testDebugUnitTest` 31/31 通过。
**待真机验证**：401 自愈链路、后台保活、退避与结果通知、多日预约。

---

## 2026-09-17 M2.3 收尾：通知权限请求与预约结果通知

### 通知权限的运行时请求

前台服务的常驻通知此前只声明了权限、没有申请。新增 `ui/component/NotificationPermission.kt`：

- `hasNotificationPermission(context)`：Android 13 (API 33) 以下视为已授权（该权限从 33 才需要运行时申请）
- `rememberNotificationPermissionState()`：Compose 侧读取状态并封装申请动作，用 `rememberLauncherForActivityResult(RequestPermission())`，不引入新依赖
- 监听 `ON_RESUME` 重新核对 —— 用户可能去系统设置里手动开启后返回

接入两处：
- `NewTaskScreen`：点「创建任务」时若未授权则发起申请。**先建任务再申请** —— 权限只影响通知是否可见，不影响任务本身，不该因为一次授权拒绝而丢掉用户刚配好的任务
- `TaskListScreen`：存在活跃任务且未授权时，列表顶部显示常驻提示条（`errorContainer` 配色 + 「开启」按钮）。用常驻提示而非一次性 toast，因为这是持续状态

### 预约结果通知

此前只有「正在监控」的常驻通知，任务成功时它静默消失 —— 而抢到座位恰恰是最需要通知用户的时刻。新增独立的结果通知：

- 新渠道 `seat_result`（`IMPORTANCE_DEFAULT`）。与轮询进度分开：进度通知要安静（`IMPORTANCE_LOW`），结果通知要能提醒到人
- `syncJobs` 中在「任务离开执行集合」时触发，且**仅当该任务此前由本实例执行**（即存在于 `jobs`）—— 服务重建后列表里的历史任务不会被误报
- 只对 `SUCCESS` / `FAILED` 通知，`CANCELLED` 不通知（用户刚手动取消，再弹通知是噪音）
- 点击通知通过 `getLaunchIntentForPackage` 回到应用，不依赖具体 Activity 类名

### 修复：任务状态并发写导致丢失更新

`SeatTaskRepository` 原先用 `_tasks.value = _tasks.value.map { … }` 做读-改-写，**不是原子操作**。而 ViewModel（主线程）与服务（`Dispatchers.Default`）会并发写入：服务更新任务 A 状态的同时 ViewModel 新增任务 B，两者各自读到同一份旧列表，后写入的一方会**把另一方的变更整个丢掉**（表现为新任务凭空消失）。

改为 `MutableStateFlow.update {}`（内部 CAS 重试循环），所有变更路径（`add` / `updateStatus` / `cancel` / `stopAll`）统一使用。

同样地，`loadOnce()` 的 `@Volatile loaded` 标志只能防止重复读取，无法让并发调用方**等待**首次载入完成 —— 改为 `Mutex.withLock` 串行化，并把「覆盖」改为「合并」，避免载入期间新增的任务被冲掉。

### 修复：startForegroundService 的崩溃风险

Android 12+ 限制应用在后台启动前台服务，超限抛 `ForegroundServiceStartNotAllowedException`。原实现直接调用，异常会冒泡成崩溃。改为捕获并记日志 —— 任务本身仍在仓储里，用户回到前台时会再次尝试拉起。

**验证**：`:features:seat:compileDebugKotlin` BUILD SUCCESSFUL。
**待真机验证**：授权弹窗时机、拒绝后提示条是否出现、抢到座位时的结果通知、杀进程后自动续跑。

### 已知限制（待真机确认 / 后续处理）

- **Android 15 对 `dataSync` 前台服务有 6 小时/天上限**：单任务最长 2 小时在限内，但连续跑多个任务可能触顶
- 5-10 秒持续轮询 2 小时，电量消耗会比较明显

---

## 2026-09-17 M2.3 前台服务保活

### 为什么不用 WorkManager

原计划是「换 WorkManager」，但 **WorkManager 是为「可延迟任务」设计的** —— Doze / App Standby 会显著推迟执行（可能从 10s 拖到数分钟）。对需要 5-10 秒粒度抢座的应用来说等于功能失效。WorkManager 擅长的是「跨进程存活」，不是「准时执行」。

因此改用**前台服务**：可以持续执行，代价是一条常驻通知（也正好让用户知道正在后台抢座）。

### 架构调整：任务状态改为单一持有者

原先任务状态由 `SeatViewModel` 独享（内存 `_tasks` + 协程 `taskJobs`）。前台服务也要读写任务，两份状态必然分叉。因此：

- 新增 **`SeatTaskRepository`**（`@Singleton`）：任务状态的**唯一持有者**，负责内存缓存 + 落盘（单写入者串行写）。对外暴露只读 `tasks` 与 `add` / `cancel` / `updateStatus` / `stopAll` / `loadOnce`
- 新增 **`SeatMonitorService`**（`@AndroidEntryPoint` 前台服务，`dataSync` 类型）：**由仓储的任务流驱动** —— 收集 `repository.tasks`，为新增的活跃任务启动协程、为已结束的取消协程，无活跃任务时自行 `stopSelf()`
- `SeatViewModel` **不再自己轮询**：`addTask` 只写仓储并拉起服务，`cancelTask` 只改状态（服务的收集器会终止对应协程）。文件由 480 行降至 345 行

### 顺带解决

- **进程被杀后可自动续跑**：服务使用 `START_STICKY`，被系统重建后由 `onCreate` 从仓储恢复任务；ViewModel 冷启动时若发现未完成任务也会拉起服务。这补上了 M2.2 遗留的「恢复的任务只能标记为失败」的缺口
- 轮询、退避、2 小时上限、认证失效终止等逻辑整体迁入服务

### 新增权限与声明

`features/seat/src/main/AndroidManifest.xml`：
- `FOREGROUND_SERVICE` / `FOREGROUND_SERVICE_DATA_SYNC` / `POST_NOTIFICATIONS`
- `<service android:name="...SeatMonitorService" android:foregroundServiceType="dataSync" />`

通知图标使用系统内置 `android.R.drawable.stat_notify_sync`，避免为 seat 模块新增 `res` 目录。

### 修复：loadOnce 会覆盖内存中的新任务

`SeatTaskRepository.loadOnce()` 原先无条件用存储内容覆盖内存列表，而 ViewModel 与服务**都会调用**它 —— 若 UI 刚新增任务、服务随后加载到旧列表，新任务会被覆盖丢失。改为真正只加载一次（`@Volatile loaded` 标志）。

**验证**：`:features:seat:compileDebugKotlin` BUILD SUCCESSFUL。

### 已知限制（待真机确认 / 后续处理）

- ~~尚未申请 `POST_NOTIFICATIONS` 运行时权限~~ → 已在「M2.3 收尾」中补上
- **Android 15 对 `dataSync` 前台服务有 6 小时/天上限**：单任务最长 2 小时在限内，但连续跑多个任务可能触顶
- 5-10 秒持续轮询 2 小时，电量消耗会比较明显

---

## 2026-09-17 M2.2 任务列表持久化 + 三处缺陷修复

### M2.2 任务列表持久化

**背景**：`_tasks` 原先只在内存中，杀进程后任务列表全部丢失。同时 M2.3 的后台保活需要任务定义能在 ViewModel 之外被读写，因此持久化是它的**前置条件**。

**新增**（`config` 模块，新建 `config/seat/` 包）
- `config/seat/base/SeatTaskStore.kt`：公开接口，暴露 `tasks: SettingItem<String>`
- `config/seat/DefaultSeatTaskStore.kt`：`internal` 实现，绑定 `UserDataStore.seatTasks`
- `config/seat/SeatConfigModule.kt`：Hilt 绑定

**修改**
- `UserDataStore`：新增 `seatTasks`（普通 DataStore，任务不属于敏感信息）
- `DefaultLoginStatus.clear()`：登出时一并清除任务
- `model/Task.kt`：新增 `toJson()` / `toReservationTask()` / `serializeTasks()` / `deserializeTasks()`，使用模块已有的 `org.json`，不引入新依赖；枚举值未知时回落到安全默认值，脏数据不会导致崩溃
- `SeatViewModel`：注入 `SeatTaskStore`；启动时恢复任务；`addTask` / `cancelTask` / `updateTaskStatus` 变更后落盘

> ⚠️ 当前恢复的任务若为「运行中 / 等待中」，会被标记为 `FAILED` 并提示「应用已重启，任务未继续运行」—— 因为此刻还没有后台执行能力。**M2.3 完成后应改为续跑。**

### 顺带修复的三处缺陷

1. **持久化可能乱序**：原先每次变更各自 `launch` 一个协程写 DataStore，协程不保证 FIFO，崩溃恢复可能读到比实际更旧的状态。改为**单写入者**：状态变更只更新 `pendingTasksJson`，由唯一收集者经 `distinctUntilChanged` 串行写入。
2. **认证失效后任务无限空转**：`handleApiError` 命中 `TOKEN_EXPIRED` 时只清 token，正在轮询的任务会继续以 5 分钟退避无限重试，而用户看不到「需要重新登录」。新增 `stopRunningTasks()`，认证失效时终止所有在跑任务并置为 `FAILED`。
3. **终态被覆盖的竞态**：`stopRunningTasks` 置为 `FAILED` 后，紧接着的状态更新会把任务改回 `RUNNING`。给 `updateTaskStatus()` / `cancelTask()` 增加终态保护（成功 / 失败 / 已取消不再被覆盖）。

另：`_seatlibReady` / `_isLoggedIn` 由 `var` 改为 `val`。

**验证**：`:features:seat:compileDebugKotlin` BUILD SUCCESSFUL。
**待真机验证**：杀进程重开后任务列表是否还在、登出后是否清空。

---

## 2026-09-17 M2.1 持久化 seatlib JWT，冷启动免重登

**背景**：`SeatApi.token` 原先是纯粹的实例字段（内存），App 一重启就丢失，每次冷启动都要重新走一遍 WebView CAS 登录才能用。

**方案**：沿用项目现有的持久化约定（`SettingItem<T>` + DataStore + Hilt 绑定），新增座位会话专用的 `SeatStatus`。seatlib 的 phpCAS 会话与 BIT101 学校会话是两套独立体系，因此**不并入通用的 `LoginStatus`**，避免把座位概念塞进公共接口。

**新增**（`config` 模块）：
- `config/user/base/SeatLoginStatus.kt`：公开接口，仅暴露 `token: SettingItem<String>`
  （**命名刻意避开 `SeatStatus`** —— 该名字已被座位模块的座位可用状态枚举占用，最初同名导致 KSP 报 `error.NonExistentClass`）
- `config/user/DefaultSeatLoginStatus.kt`：`internal` 实现，绑定到 `UserDataStore.seatToken`

**修改**：
- `UserDataStore`：新增 `seatToken`，使用 **`EncryptedPreferencesItem`**（与学号/密码同级的加密存储，因为它是凭据）
- `UserModule`：新增 `bindSeatLoginStatus` 绑定
- `DefaultLoginStatus.clear()`：登出时**一并清除 seat token**（学校会话失效后 phpCAS 会话也随之失效，避免残留显示「已登录」）
- `SeatViewModel`：
  - 注入 `SeatLoginStatus`
  - 新增 `setSeatToken()` 统一入口，**所有 7 处 token 写入都收敛到这里**并同步持久化，避免以后新增写入点时遗漏
  - `init` 中先恢复持久化 token，再决定 UI 状态，最后尝试静默认证刷新

**行为**：冷启动若存在持久化 token，直接进入可用状态，无需再走 WebView 登录；若 token 已过期，首次 API 调用返回 401 后由已有的 `handleApiError` 清理并回到登录态（自愈）。

**验证**：`:features:seat:compileDebugKotlin` BUILD SUCCESSFUL。
**待真机验证**：杀进程重开是否免登录、登出 BIT101 后座位侧凭据是否被清除。

---

## 2026-09-17 M1.2 统一单次预约 + M2.4 轮询退避与时长上限

### M1.2 统一单次预约实现（保留座位图路径）

此前单次预约存在**两套并行实现**：`SeatMapScreen.reserveSeat()` 直连 `confirmSeat`（实际在用的），以及 `executeSingleReserve()`（`addTask` 那条）。经确认**保留座位图路径**——它可以在座位图上精确挑座，体验更好、代码更少。

- 删除 `executeSingleReserve()`
- `addTask()` 入口拦截 `TaskMode.SINGLE` 并直接返回
- `TaskMode.SINGLE` **保留**，仅用于 `NewTaskScreen` 的模式选择（决定显示「选择座位」还是「创建任务」）

### M2.4 轮询退避与最长运行时长

此前 `executeMonitor` / `executePreferReserve` 是**固定 10s / 5s 的无上限 `while(true)` 轮询**，任务创建后会一直轮询到成功或手动取消，容易触发服务端限流。

- 新增可调常量：`MAX_TASK_DURATION_MS`(2 小时)、`MAX_POLL_INTERVAL_MS`(5 分钟)、`MONITOR_INTERVAL_MS`(10s)、`PREFER_INTERVAL_MS`(5s)
- **指数退避**：连续查询失败时轮询间隔每次翻倍，封顶 5 分钟；查询成功后立即重置为基准间隔
- **时长上限**：单任务运行超过 2 小时自动停止，状态置为 `FAILED` 并提示「已超过最长…时长，任务自动停止」
- 任务消息中显示下次重试倒计时（便于真机观察退避是否生效）
- 顺带抽取 `resolveTaskSegment()`，消除 `executeMonitor`/`executePreferReserve` 中重复的时段解析块；并修掉原代码 `dates.first()` 在时段列表为空时会抛异常的隐患（现返回 null 由调用方置为失败）

**验证**：`:features:seat:compileDebugKotlin` BUILD SUCCESSFUL。
**待真机验证**：监控/优先的实际轮询表现、退避是否按预期生效、2 小时上限。

---

## 2026-09-17 M1 补齐核心功能：接线三种预约模式 + 修两个座位图缺陷

**背景**：`SeatViewModel.addTask()` 此前在全仓库无任何调用点，导致「监控预约 / 优先预约」两种模式点了没反应、任务列表恒为空。实现代码（`executeSingleReserve`/`executeMonitor`/`executePreferReserve`）本身是完整的，只是从未被接线。

### M1.1 接线 `addTask()`

- `NewTaskScreen`：新增座位号输入框与「创建任务」按钮。**监控模式座位号必填**（需要指定目标座位），**优先模式可留空**（表示在所选区域内抢最早空出的座位）；单次模式保持原有「选择座位」→ 座位图路径不变
- `NewTaskScreen`：新增 `onTaskCreated` 回调
- `SeatScreen`：把 `onTaskCreated` 接到 `navController.navigate("tasks")`，创建任务后自动跳到列表页
- `SeatScreen`：修正底部 Tab 高亮的默认路由（原为 `"tasks"`，与 `startDestination = "new_task"` 不一致）

**效果**：三种预约模式均可创建任务，任务列表不再是空态。

### M1.3 修复取消预约后的日期/时段错乱

原实现存在两个缺陷：
1. 取消后重载座位图时**硬编码 `LocalDate.now()`**，导致查看「明天」时取消会跳回「今天」
2. 重载时**丢失时段参数**（回落为 `segmentId="1"`、`08:00-22:30`），可能展示错误时段的座位状态

修法：新增 `SeatQuery` 数据类并挂到 `SeatMapState.query`，加载时记录实际使用的查询参数；`cancelReservation()` 改为 `suspend` 并返回错误信息，成功后按 `query` 原样重载。
`SeatMapScreen` 相应展示真实结果（成功/失败），不再笼统提示「已尝试取消」。

### M1.4 修复座位图时段参数竞态

原实现中 UI 侧根据 `seatDates` 计算 `segId`/`startTime`/`endTime`，但 `LaunchedEffect(areaId, day)` 未把它们纳入 key —— 若 `seatDates` 晚于副作用加载，就会用回落值发出一次错误请求且不会重试。

修法：把时段解析下沉到 ViewModel 的 `openSeatMap(areaId, day)` + `resolveSegmentParams()`，**先确保时段数据就绪（必要时主动拉取）再发座位请求**，参数解析完记录进 `query` 供 UI 读取。同时消除了「从任务列表直接进入座位图」时 `seatDates` 为空的问题。

**验证**：`:features:seat:compileDebugKotlin` BUILD SUCCESSFUL。
**待真机验证**：三种模式的实际预约行为、监控/优先的轮询表现（模拟器无法访问 seatlib）。

---

## 2026-09-17 代码清理：移除被 WebView 方案取代的死代码

**背景**：`features/seat` 自 2026-08-29 集成后经历多轮方案迭代（OkHttp CAS 抓取 → 外部浏览器 → App 内 WebView），遗留大量已废弃实现。本次按全仓库调用点逐一核实后清理。

**移除**（均已确认无任何调用点）：
- `SeatSession`：`login()`（约 200 行 OkHttp CAS 抓取链）、`findFieldValue()`、`AESUtils`、`noRedirectClient`、`parseSalt()`/`parseExecution()`/`findCasField()`。保留仍在使用中的 `authenticateSeatlib()`。文件由 350 行降至 118 行
- `SeatCasLogin`：`openCasLogin(context)`、`hasActiveSession()`
- `SeatViewModel`：`login(username, password)`、`logout()`、`loginResultFlow`；`ensureSeatlibSession(context)` 中未使用的 `context` 参数（同步更新 `SeatMapScreen` 两处调用，移除 `LocalContext` 依赖）
- `SeatModule.kt`：无任何绑定的空 Hilt 模块

**保留说明**：`addTask()` 与 `executeSingleReserve`/`executeMonitor`/`executePreferReserve` 当前虽无 UI 调用点，但属待接线功能的现成骨架，**予以保留**，待后续接通 ModeSelector。

**效果**：`features/seat` 由 2145 行降至 1858 行，净减 287 行。

**文档**：合并 `CHANGES.md` 中两段完全重复的「2026-08-29 登录状态快速响应」记录。

**已知遗留（本次未处理）**：
- 三种预约模式中仅「单次」可用，监控/优先未接线
- `cancelReservation()` 重载座位图硬编码 `LocalDate.now()`，忽略当前查看日期
- `SeatMapScreen` 的 `segId`/`startTime`/`endTime` 未纳入 `LaunchedEffect` key
- JWT token 仅存内存，无持久化
- `features/seat` 缺少 `consumer-rules.pro`/`proguard-rules.pro`（其余 16 个 feature 模块均有）
- 仓库缺 `.gitattributes`，`gradlew` 在 `core.autocrlf=true` 下被检出为 CRLF，Git Bash 中无法执行

---

## 2026-08-30 seatlib phpCAS WebView 登录方案（修复浏览器 cookie 隔离问题）

**问题**：外部浏览器登录后，App 的 OkHttp 无法读取浏览器 cookie（Android 沙箱隔离），导致始终拿不到 JWT token。

**根因**：CAS 流程需要执行 JavaScript 重定向链（JS SPA → phpCAS → seatlib），OkHttp 无法完成；WebView 与 OkHttp 共享同一 `SharedPreferencesCookieStore`，可以桥接。

**方案**：用 Accompanist WebView 替代系统浏览器，在 App 内部完成 CAS 流程
- CAS 登录页面在 WebView 中加载 → SSO 自动认证 → phpCAS 回调带 `cas=TICKET`
- `shouldOverrideUrlLoading` 拦截含 `cas=` 参数的 URL → 提取 ticket → 调 `api/cas/user` 换 JWT
- WebView 与 OkHttp 共享 CookieManager，登录后 token 立即可用

**修改**：
- 新增 `CasLoginScreen.kt`：Accompanist WebView 实现 CAS 登录页面
- `SeatViewModel`：新增 `casLoginFlow`、`openCasLoginScreen()`、`trySeatlibAuth()`、`exchangeTicket(ticket)`
- `SeatScreen`：`casLoginFlow=true` 时显示 WebView 登录页
- `SeatMapScreen`：预约/取消时检测 BIT101 登录状态，未登录则打开 CAS 登录页
- `build.gradle`：seat 模块增加 `accompanist-webview` 依赖

---

## 2026-08-30 seatlib phpCAS 浏览器登录方案（已废弃，见上）

**问题**：OkHttp 无法完成 seatlib 的 phpCAS 认证（CAS 是 JS SPA，返回 HTTP 200 而非 302）。`authenticateSeatlib()` 和 `login()` 均失败。

**根因**：学校防火墙阻止模拟器 TCP 443 → 10.0.0.0/8，seatlib 只能通过真机直连访问。CAS 认证流程需要浏览器执行 JavaScript 重定向链（JS→PHP→CAS→seatlib），OkHttp 无法模拟。

**方案**：改为"按需引导浏览器登录"模式
- `isLoggedIn` 基于 BIT101 登录状态，进入座位页面无闪烁
- 点击"预约"/"取消预约"时调用 `ensureSeatlibSession(context)`：
  - 有 cookie session → 刷新 token，直接操作
  - 无 session → 打开 seatlib 主页（已有 SSO cookie 自动完成 phpCAS 认证）
  - 引导用户："请在弹出的浏览器中完成 seatlib 登录，然后重试"
- 浏览器登录后 phpCAS session 建立，App 后续 API 调用即可正常认证

**修改**：
- 新增 `SeatCasLogin.kt`：`openCasLogin(context)` 打开浏览器；`trySilentAuth()` / `hasActiveSession()` 检查现有 session
- `SeatViewModel`：移除 `tryAutoLogin()`，改为 `ensureSeatlibSession(context)` suspend 函数
- `SeatMapScreen`：预约/取消按钮增加 session 检查，未认证时打开浏览器并提示
- `SeatSession`：增加 CAS SPA HTTP 200 响应处理（检测 cas= 参数并调用 api/cas/user）

---

## 2026-08-29 登录状态快速响应

**问题**：用户已登录 BIT101 后进入"座"页面，会先显示"登录"按钮，约 2 秒后才跳转回正常预约界面。

**根因**：`_isLoggedIn` 初始硬编码为 `false`，需等待异步 seatlib token 获取完成后才变为 `true`。UI 实时收集 `isLoggedIn` StateFlow 时在此期间显示登录按钮。

**修改**：
- `SeatViewModel.kt`：`init` 块内先同步读取 `loginStatus.status.get()` 设置 `_isLoggedIn`，无需等待 seatlib token；异步流程保留用于获取真实 seatlib JWT token
- `updateLoginState()` 直接操作 `_isLoggedIn.value`（移除 helper 函数冗余）
- 所有 token 设置处统一改为 `_isLoggedIn.value = true`

**效果**：BIT101 已登录 → 进入 Seat 页面无闪烁，立即显示预约界面。

---

## 2026-08-29 修复并发登录导致 token 丢失

**问题**：预约座位时返回"该空间当前时段不可预约"（实际可预约），token 为空导致服务端返回"您尚未登录"。

**根因**：`SeatViewModel.init` 块中的 `tryAutoLogin()` 和 `loginStatus.status.flow` 监听器中的 `tryAutoLogin()` 两个协程同时执行 CAS 登录。第一个成功设置 token，但第二个同时失败后覆盖了 token，导致后续请求无认证信息。

**日志证据**：
```
00:20:30 auto-login with stored credentials
00:20:31 authenticateSeatlib failed → tryAutoLogin() (second call)
00:20:32 auto-login failed: ③ CAS fail HTTP 200  ← 覆盖了第一个的成功结果
00:20:33 loadSeatTree: token=  ← token 已被清空
00:20:34 interceptor: auth=NONE, tokenLen=0  ← confirmSeat 无 token
```

**修改**：
- `SeatViewModel.kt`：添加 `@Volatile autoLoginInProgress` 标志，防止并发执行 `tryAutoLogin()`
- `SeatApi.kt`：添加 interceptor 请求/响应日志，便于调试

**效果**：并发登录竞争消除，token 不再被意外覆盖。

---

## 2026-08-29 风格统一：Seat 页登录按钮

**问题**：Seat 三个子页面（NewTask/TaskList/SeatMap）在未登录时显示自定义 AlertDialog，与其他页面（Schedule/Gallery）的居中"登录"按钮风格不一致。

**修改**：
- `SeatScreen.kt`：新增 `mainController` 参数，传递给子页面
- `NewTaskScreen.kt`：未登录时显示居中"登录"按钮，登录后显示预约表单；移除自定义弹窗
- `TaskListScreen.kt`：同上，移除"未登录"文字提示，改为中心化登录按钮
- `SeatMapScreen.kt`：未登录时覆盖整个座位图显示登录按钮；移除自定义弹窗
- `IndexScreen.kt`：SeatScreen 用 `WithLoginStatus` 包裹，传入 `mainController`

**效果**：Seat 页面未登录体验与其他功能页完全一致。

---

## 2026-08-29 Seat 模块自动登录修复

**问题**：用户在 BIT101 登录后进入 Seat 页面，点击"选择座位"/"列表"均弹出"需要登录"提示。

**根因分析**：
1. seatlib 是独立 phpCAS 系统，BIT101 学校 Cookie 无法直接建立 seatlib session
2. `authenticateSeatlib()` 静默认证失败（cookie 不互通）
3. `SeatSession.kt` 解析 `api/cas/user` 返回的 `member` 字段时用了 `optJSONArray`，但 API 实际返回单个对象

**修改**：
- `SeatSession.kt`：`optJSONArray("member")` → `optJSONObject("member")`，修复 JSON 解析
- `SeatViewModel.kt`：监听 `LoginStatus.status.flow` 变化；新增 `tryAutoLogin()` 用存储的学号密码完整 CAS 登录
- `isLoggedIn` 改为 `StateFlow<Boolean>`，通过 `seatApi.token.isNotEmpty()` 驱动 UI
- `NewTaskScreen`/`TaskListScreen`/`SeatMapScreen`：使用新 `isLoggedIn` StateFlow，未登录弹提示框

**效果**：用户首次登录 BIT101 后进入 Seat 页面，自动完成 seatlib CAS 认证，无需手动输入密码。

---

## 2026-08-29 Seat 模块网络调试

**问题**：模拟器无法访问 seatlib.bit.edu.cn（学校防火墙封锁 TCP 443 到 10.0.0.0/8）。

**尝试**：路由器静态路由、Node.js HTTPS 代理（port 8443）均失败。

**结论**：模拟器无法用于 seat 功能调试，必须使用真机 + school WiFi。真机直连 seatlib 完全正常（HTTP 200）。

---

## 2026-08-29 Hilt 依赖注入修复

**问题**：点击底部"座"按钮后 App 崩溃（SIG 9 Killed）。

**根因**：`SeatViewModel` 缺少 `@HiltViewModel` 注解，且使用了不兼容的 `@ViewModelScoped`。

**修改**：
- `SeatViewModel.kt`：添加 `@HiltViewModel`，移除 `@ViewModelScoped`
- `SeatModule.kt`：简化为空模块（移除错误的 `@Singleton` binding）

---

## 2026-08-29 Seat 模块集成

**背景**：将座位预约功能集成进 BIT101-Android，复用已登录的学校会话。

**新增文件**：
- `features/seat/` 模块：SeatViewModel、SeatSession、SeatApi、模型类、UI 组件
- `IndexViewModel.kt`：添加 Seat 图标和路由
- `IndexScreen.kt`：添加 Seat composable route
- `build.gradle`（根目录、features 目录）：更新 include 配置

**核心功能**：
- 座位树查询（校区→楼层→区域级联）
- 图形化座位选择
- 单次/监控/优先三种预约模式
- 任务列表管理
- seatlib CAS 认证（通过 BIT101 会话自动恢复）
