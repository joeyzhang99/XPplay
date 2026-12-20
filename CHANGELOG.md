# XPplay 1.8.1 — 2026-12-20

- 安全：bplist 解码边界（对象数/计数/引用/深度/读取与 payload 预算，字典键必须为字符串）；RTSP 头部 16 KiB、正文 1 MiB 上限；TLV8 增量累积并限制单值 64 KiB/总分片 1024；iAP2 CSM 字符串拒绝内嵌 NUL
- 隐私：报告脱敏补上带连字符的 iPhone UDID 与 connected=[设备名]；新增 neverExported 供入队前拒绝
- 更新：只接受 https://github.com 下载地址、APK 名为纯文件名、跳过不完整 Release、校验和读取防卡死、版本号超长数字不抛异常
- 诊断日志：区分关闭前/关闭后写入，关闭后保留最多 200 行收尾证据且只追加不轮转
- versionCode 10801 / XPplay-V1.8.1；shared 1235 + common 1255 = 2490 单测 0 失败

---

# XPplay 1.8.0 — 2026-12-01

- 上游：DiPlay 11-22～11-30 合入 382 个提交（无新 Release，仍 v0.2.22）；xcertplay 无更新
- AirPlay 监听地址回退（#1356）：一个地址族被内核拒绝时另一个继续服务，发布地址跟随实际监听；修掉 10-26 日志中的 secondary listener EADDRINUSE
- 音乐时钟修正续修（#1177）：队列满不再冻结修正、溢出后积分项继续学习、测量结果进报告、RTP 重启期间不误判上限
- TCP 对端健康检测补齐 Android 7（#1042 续），失败时报告卡在哪一步与 errno
- 画面流结束原因进报告（#1378）：peer EOF / header / body / 尺寸越界 / 解密失败 / socket / receive / accept 分开，不含内容
- iAP2 排队控制消息上限 64→1024（#1388 相关），避免 Wi-Fi 停顿后突发导致每 11-19 秒重连
- 未同步：Wi-Fi 频道扫描器、iPhone 网络中继、启动选择 iPhone、启动器卡片、有线/NCM/BYD 系统、多语言
- shared 1209 + common 1248 = 2457 单测 0 失败；三模块 lint 0 错误；versionCode 10800

---

# XPplay 1.7.0 — 2026-10-30

- 上游：xcertplay 无更新（1.4.2）；DiPlay 发布 v0.2.22（10-28），同步其中 Display and touch 相关改动
- 多指触摸槽位（#912）：按手指 id 固定槽位、按最后位置释放，修复双指缩放地图跳动/角落释放
- 触摸移动合并（#1134）：慢写时只发最新位置，按下/抬起不合并，修正 executor 接受前的竞态
- 设置滑动暂缓首指（#922）：开启设置手势时先暂缓 80ms，避免三指滑动误点下层应用
- 界面重建接管运行中会话（#933）：语言/日夜切换重建后 Siri/方向盘键/日夜仍生效
- Android 8/9 TCP 掉线检测（#1042）：iPhone 掉 Wi-Fi 后约 20s 发现，避免画面冻结到触摸
- 显示摘要（#923）：使用实际请求偶数尺寸和菜单语言显示 HEVC/硬解/软解
- 未同步：有线/USB 语音/热点接口/BYD 系/失败原因命名/导航音频焦点/通话自身采样率/车道指引等
- shared 1156 + common 1248 = 2404 单测 0 失败；三模块 lint 0 错误；versionCode 10700

---

# XPplay 1.6.3 — 2026-10-26

- 上游检查：xcertplay 无更新（1.4.2）；DiPlay 无新 Release/tag，main 停在 2026-10-24 `9d896330`
- 性能迭代：移植上游音乐时钟修正（#993/#1070/#1080/#1074）——启动/切歌/重缓冲后测量实际队列水平作为目标；写入阻塞期间到达的包按到达时间计入；丢包后重新测量；减少音乐前几十秒偏快和周期性 rebuffer
- 新增 30 项上游时钟修正测试（MediaClockTrim 12 + Realtime 9 + Buffered 9），全部通过
- versionCode 10603 / XPplay-V1.6.3

---

# XPplay 1.6.2 — 2026-10-24

- 上游检查：xcertplay 无更新（仍 1.4.2）；DiPlay 无新 Release（仍 v0.2.21），main 推进到 2026-10-24
- 同步 #1097：iPhone 只发心跳不发画面时，CarPlay 主画面流 10 秒无首帧则提示重启 iPhone
- 同步 #1085：开机自启动回到已在运行的 CarPlay 会话，不再显示 Home/Open CarPlay
- 不同步：失败原因命名/上次连接问题（依赖上游新 cause 模型）、导航音频焦点/通话自身采样率/车道指引（新功能）、音乐时钟修正后续（待实车验证）、ECARX 轮速（不适用 G3）
- versionCode 10602 / XPplay-V1.6.2

---

# XPplay 1.6.1 — 2026-10-23

- 诊断报告新增位置上报状态：`Location reporting`（开关/权限）+ `Location runtime`（订阅、components、provider、最近 fix 来源/年龄/精度、最近发送的 NMEA 语句类型）；不记录经纬度
- “向 iPhone 报告位置”说明补充：iPhone 请求时每秒发送精确位置；无 GPS fix 时使用网络定位（8 个语种）
- 实测确认 V1.6.0 的位置上报、报告摘要/段标题、提示音缓冲均正常；本版无连接/音频/视频行为变更
- versionCode 10601 / XPplay-V1.6.1

---

# XPplay 1.6.0 — 2026-10-22

- 诊断日志：单份 512 KB→1 MB（仍 8 份，约 8 MB 上限，覆盖约 6–7 小时长会话；实测 512 KB≈25 分钟）
- 诊断报告：新增日志覆盖/会话摘要（重连、视频 late/恢复、音频 underrun/rebuffer、最大帧间隔）；每段标题带起止时间与行数；日志保留份数写入头部
- 报告导出：Downloads/XPplay 自动保留最新 8 份本 App 报告（不再无限累积）
- 移除无效的「调试日志」开关（不控制文件日志、无日志面板）；版本号按功能移除升为 1.6.0
- 音频：Siri/导航提示流预缓冲 80→160 ms、容量 320→400 ms；尾部 underrun 单独统计；通话保持低延迟
- 上游同步：Bonjour 反向 DNS、媒体键诊断、麦克风时钟诊断、通话结束撤回音频模式；蓝牙立即重试/恢复后重试两项本分支已具备或不适用
- 设置：CarPlay 尺寸自定义长度滑杆（5 mm 步进）、显示已保存长度；帧率显示 CarPlay 菜单选过的档位；设置搜索支持滑杆；备份补分辨率/导航衰减/通话扬声器/环境光延迟
- 测试：shared + common 单测全绿、三模块 lint 0 错误、release APK 签名/MFi 校验通过；车机长会话实测待进行

---

# XPplay 1.5.0 — 2026-10-21

- 本地热点实测可用（2.4GHz）：首次需在 iPhone 确认加入，之后约 6.5 秒自动加入、无需弹窗；实测音频 0 rebuffer/0 underrun，HEVC 解码 29ms
- 本地热点体验：首次等待 30s→60s；等待界面与失败提示明确提示 iPhone 点「加入 AndroidShare」；设置项改为「本地热点（实验，备选）」并注明不共享互联网、车机自带应用会走车机 4G、日常推荐现有 Wi-Fi
- 默认连接方式：新安装默认「现有 Wi-Fi / 同一局域网」（本车无车载热点）
- 日常推荐保持「现有 Wi-Fi + HEVC」：更稳，且车机应用不耗车机 5GB

---

# XPplay 1.4.9 — 2026-10-20

- 视频编码默认改为 HEVC：本车机 H.264 解码约 57ms/帧（30fps 预算 33ms），HEVC 约 29ms/帧；日志证实 HEVC 会话帧间隔 p90 111–124ms、0 次 >300ms，H.264 同期 p90 602–1328ms、最大 1558ms
- 本地热点修复：允许 2.4GHz（原来强制 5GHz 并直接报错）；读不到信道时按实测/扫描/当前连接信道推断；修复单射频车机复用 wlan0 导致 AP 接口 60 秒超时；接受无 MAC 的软 AP 接口；增加接口诊断日志
- 诊断修复：Wi-Fi 链路日志因字段含 "ssid" 被过滤器整行丢弃（改名 nameReadable）；音频 queueMinMs/queueMaxMs 单位错误（字节当帧）

---

# XPplay 1.4.8 — 2026-10-20

- 新增「本地热点（实验）」Wi-Fi 会话模式：XPplay 自己开热点、iPhone 直连，车机不需要热点功能；去掉随身路由器中转，且 AP 模式下不会因车机扫描 Wi-Fi 周期性卡顿
- 修复：Android 8+ 不再把已保存的本地热点选择迁移成车载热点（Android 7 及以下仍迁移）
- 默认连接模式不变，需要手动在设置中切换

---

# XPplay 1.4.7 — 2026-10-20

- 无线音乐缓冲默认 500 → 1000 ms：V1.4.6 仍每 15 分钟断音约 6 次，日志显示 23/172 个窗口的音频到达空档 ≥500 ms（最大 1141 ms）
- USB 插入不再改写连接方式：不覆盖已保存的无线设置、无线投屏中插线不打断、VPN 授权不可用时自动回无线
- 新增「Wi-Fi 高性能模式（实验，默认开）」：无线会话期间关闭 Wi-Fi 省电，尝试减少 0.5–1.2 秒链路停顿造成的视频/音乐卡顿
- 诊断增强：音频队列 min/max、断音原因、每 30 秒 Wi-Fi RSSI/速率记录

---

# XPplay 1.4.6 — 2026-10-19

- 蓝牙关闭时按 5 次预算停止重试（此前 2.5 小时重试 297 次），蓝牙重新打开自动恢复连接；正在打开不再误判失败
- 无线音乐缓冲默认 300 → 500 ms，吸收约 400 ms 的成批到达，减少音乐断音（日志 57 分钟内 25 次）
- 音频时钟修正加入死区与每秒 0.3% 限幅，避免长期打在 ±1.5% 边界（684 条统计中 517 条）
- 诊断修正：RTP 时钟不再跨越暂停窗口（避免 44.1k 误报 36.8k）；触摸延迟超过 2 秒不再记录

---

# XPplay 1.4.5 — 2026-10-19

- 麦克风上行同步 xcertplay 1.4.2：AAC-ELD 不再限制 16 kHz 上限（只保留单声道要求），编码器不可用时干净降级不再抛异常，采集线程优先级提高到 `URGENT_AUDIO`
- `AGENTS.md` 重写为 XPplay 版本（真实模块与质量门命令）；恢复 `docs/THIRD_PARTY_NOTICES.md`；补齐 1.4.0–1.4.4 变更记录

---

# XPplay 1.4.4 — 2026-10-17

- CarPlay 画面上新增半透明设置按钮：点一下直接打开设置（会话不中断）、可拖动、长按收起，设置里可恢复
- 更新通道按国内实测重排：`ghfast.top` 两轮全部超时已删除，`ghproxy.net` 升为下载第一前缀
- 补齐 5 个语种（ar/es/ru/uk/zh-rTW 等）文案，测试 1219 全绿

---

# XPplay 1.4.3 — 2026-10-17

- 修复「刚发版时检查更新仍提示已是最新」：jsDelivr 对 `@main` 有 12 小时分支缓存且 purge 无效
- 版本清单改由加速前缀代理 `raw.githubusercontent.com`（实时内容），jsDelivr 退为最后兜底

---

# XPplay 1.4.2 — 2026-10-17

- 换掉已失效的备用版本清单：`raw.gitmirror.com` → `gcore.jsdelivr.net`（另一组 jsDelivr 边缘，缓存刷新节奏不同）

---

# XPplay 1.4.1 — 2026-10-17

- 检查更新超时从 10s/30s 收紧到 4s/8s（国内 GitHub 是「卡住」而非「拒绝」，原设置最坏要等约 2 分钟）
- 检查时显示当前通道（GitHub / jsDelivr / 加速前缀），慢的时候能看出在干活；下载 APK 仍用宽松超时

---

# XPplay 1.4.0 — 2026-10-17

- 新增应用内「检查更新」：读取最新发布版本、下载 APK 并校验 SHA-256 后安装，可选用后台检查
- 国内镜像：检查版本走 GitHub API → 加速前缀代理 raw → jsDelivr 兜底；下载 APK 自动套用 `ghproxy.net` / `gh-proxy.com` 前缀重试
- 关于页列出手动镜像地址，更新源固定指向本仓库（不会误装上游 DiPlay）
- 发布时须同时上传 `SHA256SUMS.txt`，否则更新目录解析为空、检查更新静默失效

---

# XPplay 1.3.0 — 2026-10-17

首个公开发布。针对小鹏 G3（Android 9 / 骁龙 820 / 3.7GB / 固定竖屏 1080x1920）适配。

- 同步 xcertplay 1.4.1 的音频质量体系：质量档案、AAC-ELD 全链路、Opus/PCM 协商
- 各音频路独立质量上限（音乐/助理/导航/电话/麦克风）
- 竖屏锁定，按真实竖屏比例渲染，不请求旋转屏方帧
- 移除全部比亚迪（DiLink/HUD/I2C/CH341）模块与资产
- R8 压缩：APK 约 5 MB
- 修复 UsbManager 持有 Activity 导致的泄漏

---

> 以下为 fork 来源 DiPlay 的历史记录，原样保留。其中指向 `docs/` 的链接是上游文档，本仓库在开源发布时未随附，链接不可用。

# DiPlay 0.2.20 — 2026-10-15

- Keep music playing when a head unit's audio clock drifts by adjusting its playback rate, run DiPlay's audio threads at audio priority, and keep separate music buffers for wireless and USB (#788, #740, #746).
- Play calls that a head unit sends to its earpiece on the loudspeaker, add Calls on the loudspeaker for phone and tablet head units, open the microphone for app voice messages, open Siri once per press of BYD's voice key, and record calls in the car's phone audio state from the voice-recognition source (#797, #704, #698, #774, #786, #770).
- Start wired CarPlay when a USB audio driver holds the iPhone, within seconds after Save and reconnect, after a VERSION reply that follows a reply trailer, and on Android 17 (#699, #714, #744, #708).
- Turn the car hotspot on through the system shell, or without ADB on head units that aren't BYD on Android 8.0–10; let Connect in the "Car hotspot is off" dialog connect; add a switch for the Wi-Fi Direct scan pause; and skip 5 GHz Wi-Fi Direct channels on head units without that band (#699, #748, #775, #777, #789, #768, #740).
- Find the dashboard cluster on controller 13 and 17 firmware and the Leopard 5 Ultra, hide the DiLink 4 cluster routes on DiLink 3, fall back from HEVC to H.264 without a hardware decoder, show CarPlay with FFmpeg-backed decoders, and group the settings menu inside CarPlay by goal (#714, #734, #707, #710).
- Record DiPlay's last crash, the wheel and media keys it received, the car Bluetooth pause, app-call vocoder info, music rebuffers and the USB devices listed while waiting for a CH341 adapter in the diagnostic report (#700, #702, #788, #740, #759, #793).

See [0.2.20 release notes](docs/RELEASE-NOTES-0.2.20.md) for contribution links and limits, and [validation](docs/VALIDATION.md) for checks. Full-release vehicle acceptance is not claimed.

# DiPlay 0.2.19 — 2026-10-12

- Start wired CarPlay several seconds sooner by not waiting 2 s on each refused USB network write, ask for CarPlay mode first on iOS 26, grant USB access through approved ADB on Android 7.1–9 head units without a USB permission page, and let Auto-confirm USB permission find the system dialog (#644, #689).
- Report the playback position of 16 kHz calls, Siri and navigation prompts at their own rate instead of three times too fast, restart a microphone whose first read fails, and stop background music underruns from a 0.5 s audio wait (#644).
- Keep CarPlay from restarting at the first touch with the DiLink 4 dashboard map on and from staying scaled down after the reversing camera, show the last picture when a SurfaceView output comes back, and redesign the in-CarPlay settings menu (#663, #674, #669, #642).
- Japanese, complete Traditional Chinese with guides, and 67 more Arabic strings (#646, #691, #682, #681, #631).
- Download the diagnostic report on a phone by QR code or a typed address and code, keep the phone page answering behind idle connections, show connection recovery tips and a Bluetooth-off message, and fix wireless CarPlay on MIUI 13 (#686, #687, #685, #677, #679, #673).
- Set BYD navigation audio defaults on a first setup, add an optional album-artwork card on the dashboard map, record why the car hotspot could not be started, and fall back to the default Bluetooth adapter (#656, #660, #667, #641).

See [0.2.19 release notes](docs/RELEASE-NOTES-0.2.19.md) for contribution links and limits, and [validation](docs/VALIDATION.md) for checks. Full-release vehicle acceptance is not claimed.

# DiPlay 0.2.18 — 2026-10-11

- Keep wired sessions running when a USB read finishes as DiPlay stops waiting for it, start wired CarPlay on Android 7.1 head units, when a head-unit USB audio driver holds the iPhone, and without a VPN dialog over approved network ADB (#625, #614, #618).
- Stop discarding music packets after a 10 ms wait, and log the /feedback position against the received audio (#618, #625).
- Show the real connection stage in every app language, stop with a clear cause when a head unit's Bluetooth cannot reach the iPhone, and find the connected iPhone through sink-role Bluetooth profiles (#624, #590, #585).
- Wheel next/previous on the CarPlay screen without the wheel-key service, Geely/Lynk `geely_fx11` wheel keys and Siri, wheel-key service restore retries, and next/previous to answer or decline with CarPlay call keys (#600, #626, #622, #625).
- Settings backup and restore from a phone, an installer choice for updates, and About inside Settings (#598, #593, #597).
- Experimental, off-by-default options: Harman full screen with 32-bit x86 libraries, square corners, clearer navigation voice over USB, MediaTek low-latency decoding, a media-key audio focus opt-out, car phone audio for calls, a cluster speedometer and FCE cluster guidance (#613, #596, #622, #608, #615, #595, #607, #599).

See [0.2.18 release notes](docs/RELEASE-NOTES-0.2.18.md) for contribution links and limits, and [validation](docs/VALIDATION.md) for checks. Full-release vehicle acceptance is not claimed.

# DiPlay 0.2.17 — 2026-10-10

- Keep wired sessions running after a damaged NCM block, retry identification without unsupported CarPlay messages for older iOS, recognize the Android 10+ and Chinese USB permission prompts, explain refused wired mode switches and retry NCM interface claims (#575).
- Add an iPhone charging choice for wired USB: Normal 2.4 A, Reduced 1.5 A or Low 0.5 A (#583).
- Recommend the built-in car hotspot, and pause the car's Wi-Fi network search during Wi-Fi Direct on Android 7.1 and later when network ADB is approved (#570).
- Record the head-unit microphone for app voice notes and clock Opus 16 kHz microphone packets at 16 kHz (#548, #547).
- Check daily for updates with an Update available notice, recognize the DiLink generation from the controller version, and save Android 9 reports to Download/DiPlay (#488, #531, #541).
- Add album-cover ambient lighting and fix saving ambient settings on hotfix firmware; add experimental BYD call popup hiding and external controller keys (#537, #550, #539, #549).

See [0.2.17 release notes](docs/RELEASE-NOTES-0.2.17.md) for contribution links and limits, and [validation](docs/VALIDATION.md) for checks. Full-release vehicle acceptance is not claimed.

# DiPlay 0.2.16 — 2026-10-09

- Send the Siri and call microphone on Android 7.1–9 head units without an Opus encoder through a bundled software Opus encoder, and offer Opus only when it can be encoded; accepted on a BOS Mini A1 (Android 9) with an iPhone 12 on iOS 27 (#468, #483).
- Fix wired NCM receive framing and Android 8 USB reads, and retry rejected large USB reads at smaller sizes (#478, #495).
- Refresh hotspot addresses after a first wireless timeout, request Android 17 local-network permission, handle missing VPN authorization screens and add WPA3 car-hotspot security (#474, #465, #517, #501).
- Add experimental Low-latency decoding and Direct video output, an FPS counter, a hardware low-latency Smooth video decoder and bounded video backlog recovery (#496, #456, #347).
- Add inline Settings search, confirm before the quick menu discards staged changes, allow turning off the swipe-down gesture, and refine Settings layout and reconnect prompts (#450, #500, #487, #486, #482, #490, #491).
- Place the dashboard car marker with 1% sliders, give the small-window turn card its own placement, theme the cluster waiting screen, show the full DiLink 3 arrival time, declare initial appearance and add side-panel resizing (#494, #493, #481, #458, #346, #480).
- Add experimental, off-by-default car Bluetooth pause, music-following ambient lighting, navigation wheel volume and a Platform 21 instrument route; refine call echo alignment, buffered-audio pacing and audio diagnostics (#307, #345, #344, #348, #421, #484, #499).

See [0.2.16 release notes](docs/RELEASE-NOTES-0.2.16.md) for contribution links and limits, and [validation](docs/VALIDATION.md) for checks. Full-release vehicle acceptance is not claimed.

# DiPlay 0.2.15 — 2026-10-08

- Lower the minimum to Android 7.1/API 25 with compatibility fallbacks; Android 7.1–8.1 vehicle validation remains pending (#407).
- Add the first-launch DiLink setup guide and manual GitHub update checks in About (#416, #413).
- Add Light/Dark/Auto app appearance and refine compact layouts, fullscreen handling, Language and About navigation (#422, #420).
- Recover the music prebuffer after underruns, including corrected retained-audio accounting, and supply a main-decoder operating-rate hint with fallback (#401, #417).
- Add Wi-Fi Direct automatic band choices and optional selected-iPhone Bluetooth launch; experimental Bluetooth audio remains off by default (#432, #439).
- Correct square-canvas physical dimensions, refine turn-card placement to 1% steps and add optional small-window marker layouts with experimental Auto following (#404, #440, #438).
- Add explicit experimental ADB boot-start repair and correct Ukrainian wording (#441, #399).

See [0.2.15 release notes](docs/RELEASE-NOTES-0.2.15.md) for contribution links and limits, and [validation](docs/VALIDATION.md) for checks. Full-release vehicle acceptance is not claimed.

# DiPlay 0.2.14 — 2026-10-07

- Group Settings by driver goal with search, adaptive layouts, quick controls and reconnect notices (#369).
- Add an independent Interface size control, preserving CarPlay geometry and following real density/window changes (#378).
- Add a default automatic-connection choice, scheduled day/night mode and launcher return to active CarPlay (#373, #365, #376).
- Improve custom car-button image selection and clarify the main app's source-build instructions (#364, #377, #374).
- Repair the captured USBMUX diagnostic trailer, wake drained Bluetooth receive queues and retry explicitly rejected large USB reads once at 16 KiB; improve stream diagnostics (#362).
- Select compatible video output without window hardware acceleration; use Android video decryption when available and retain a fallback (#362, #332).
- Add default-off experimental Smooth video pacing with explicit latency/picture-adjustment limits (#367).
- Preserve usable hotspot interface addresses and authenticated Bluetooth control on the observed rendered-session handoff fallback (#394, #396).
- Add configurable steering-wheel Siri, bounded microphone-source fallback and optional audio-focus handling (#360, #371, #339).
- Repair BYD call-watcher/audio-status behavior and add opt-in, default-off experimental software call echo cancellation and voice filtering (#370).
- Preserve artwork proportions, correct system-bar-aware split/rotation geometry and recognize the specifically observed 1280×480 DiLink 3 cluster surface (#375, #389, #388).

See [0.2.14 release notes](docs/RELEASE-NOTES-0.2.14.md) for all 20 contribution links, credits and limitations. Android 9/API 28 remains required. See [validation](docs/VALIDATION.md) for measured checks; complete-release vehicle acceptance is not claimed.

# DiPlay 0.2.13 — 2026-10-06

- Enable the legacy Android 9 Wi-Fi Direct group path with generated credentials and serialized ownership/cleanup; requested frequency remains unverified on Android 9 (#282).
- Prefer current IPv4 hotspot endpoints, preserve scoped IPv6 fallback, and refine Auto channel priorities beside a 5 GHz station without guaranteeing a band (#283, #309).
- Avoid unused Android NSD and USB-service dependencies for wireless startup; retain only rendered sessions on the guarded handoff fallback (#313, #300, #258).
- Add explicit experimental hotspot join Check/Apply/Restore on eligible Android 13+, user-configured 5 GHz hotspots, with complete private recovery state and no automatic mutation (#251).
- Switch wireless to USB within the host activity, verify requested permissions independently, preserve other accessibility services and cancel stale permission work (#268).
- Preserve validated USBMUX payload replies with narrow four-byte trailer recovery (#298).
- Add optional live dock/split-screen areas, square-canvas screen rotation and the selected-decoder square check; add a default-off experimental side panel (#246, #277, #284, #245).
- Preserve DiLink 4 native casting mode, offer pre-connection calibration and apply live cluster picture adjustments (#260, #265).
- Retain a recent dashboard turn card only across wireless replacement within its stale window; add a Smaller map choice (125%) and the checked DiLink 3 full-then-half projection sequence with compensation (#304, #306, #296).
- Restore battery reads when only sys.car.protocol is populated and recover eligible unbound wheel services using already-authorized ADB (#285, #297).
- Add independent default-off experimental DiLink 3 call keys and dashboard calls, with initialized watcher readiness, unique ownership, pristine-safe cancellation and retryable dirty cleanup; target-car acceptance remains requested (#243).
- Correct the observed 24 kHz Siri microphone RTP clock while retaining 48 kHz for telephony/unobserved formats; add bounded, default-off experimental AAC-LC buffered music and single-session renderer ownership (#295, #308).
- Set TCP_NODELAY on the touch event channel; contributor latency observations remain device-specific (#311).
- Improve full-size multi-window home/settings appearance, ambient-setting visibility and shared menu persistence; add main-settings car-button customization (#252, #239, #281, #302).
- Add light waiting/cluster placeholders and a 300 ms cluster fade; the main waiting screen follows CarPlay day/night mode (#305, #317).
- Add Traditional Chinese (Taiwan) as the seventh app language, preserve explicit script selection and correct Simplified Chinese hotspot wording (#314, #286). The release website also gains a Traditional Chinese edition.
- Retain the multilingual website groundwork, add the smooth-wireless guide and make buffered-ownership tests deterministic without runtime/API changes (#240, #310, #312).

See [0.2.13 release notes](docs/RELEASE-NOTES-0.2.13.md) for all 35 contribution links, credits, experimental settings, compatibility limits and diagnostic export steps. Final exact-release validation is recorded in [VALIDATION](docs/VALIDATION.md). This remains a public preview; no fresh complete-release vehicle test is claimed.

# DiPlay 0.2.12 — 2026-10-04

- Add Existing Wi-Fi / Same LAN wireless CarPlay with scoped IPv4/IPv6 discovery and network-change cleanup (#223).
- Wait for a stable car-hotspot interface and recover bounded wireless attempts when no AirPlay TCP follows StartSession (#229); add observed-state, authorized-ADB hotspot fallback on firmware exposing supported commands (#235).
- Improve Apple USB attach matching and narrowly scoped optional USB-prompt assistance (#170, #224).
- Pause Android 10 station scans during eligible hotspot/P2P sessions, preserving Same LAN, with controller leases and durable retryable restoration (#225).
- Improve split-screen, launcher cards, short-screen preparation and virtual cluster/floating-map geometry (#171, #172, #181).
- Add independent system-bar controls and correct in-session save/cancel and Local/USB-CH341 authentication selection (#191, #194).
- Add system, light-sensor, day and night CarPlay appearance modes, richer custom turn cards, and live main-video picture controls (#178, #193, #211).
- Offer custom integer resolution from 30% to 160%, with shared limits, correct 30%/160% labels and decoder/canvas capability fallback; refresh connection settings on resume (#179, #230, #196).
- Reconcile opt-in DiLink 4 cluster routing/calibration into one decoder owner, retain verified HUD gates, and journal exact stock-map holds and recovery (#213, #187).
- Add DiLink 3 guidance text and projection-display support with committed recovery before mutation, partial-setup compensation and retryable stock restoration (#182).
- Add opt-in wheel map zoom and main-screen joystick while preserving press/release and call behavior; reject stale queued work across phone/screen changes (#214, #231).
- Switch supported dashboard contents live using actual delivery and safely retained paused choices; preserve selection across stream/phone replacement (#232).
- Add a five-second dashboard-song-on-change window with timer invalidation, and retain album art while the next transfer is pending (#215, #228).
- Export reports through Downloads, document picker, app-external or private fallback storage, with explicit View/Share actions (#185, #219).

See [0.2.12 release notes](docs/RELEASE-NOTES-0.2.12.md) for the complete corrections, hardware evidence and issue-reporting steps. This remains a public preview; no fresh end-to-end vehicle test of the complete repaired release is claimed.

# DiPlay 0.2.11 — 2026-10-03

- Add preferred Wi-Fi Direct channel selection for the next connection; Auto remains the default, and manual channel rejection/mismatch reports an error (#175).
- Add a movable custom dashboard turn card with 2% position steps; leave unknown arrows blank and clear expired guidance (#155).
- Offer two-, three- or four-finger settings swipes, keeping three as the default (#156).
- Add opt-in read-only legacy vehicle-data detection while preserving default DiLink 5.0 mode; reject unaccepted/stale probe publication and fix accepted-battery lock ordering (#158, integrated through #173).
- Keep wireless location/vehicle data on its runtime Wi-Fi link and defer parked-video decisions until SETUP/event readiness (#157).
- Add optional automatic car-hotspot startup, off by default, with verified own-package authorization and unified vehicle settings (#164/#173).
- Support Android TV/remote controls while preserving head-unit touchscreen Back and absolute knob X/Y; keep its workflow source-only (#146).
- Retain artists across partial title updates and publish song metadata/artwork only when changed (#161, #162).
- Correct Android 9 audio API use, release failed codecs, reconnect with settled geometry/readiness, and require own-app VPN scope (#168 and local corrections).
- Add one guarded Auto-mode API 29 P2P recovery for the exact reported pre-create Builder error, plus bounded wireless/media/theme/own-app-exit diagnostics without payload recording or automatic uploads.

See [0.2.11 release notes](docs/RELEASE-NOTES-0.2.11.md) for requirements, device-test limits and fresh-report guidance. Preferred channel selection does not establish stutter as fixed; Qin Plus, Siri, iOS 15 and day/night reports remain under investigation. Android 9 is still the minimum; Wi-Fi Direct needs Android 10+.

# DiPlay 0.2.10 — 2026-10-03

- Publish CarPlay song metadata, position and artwork to Android media sessions; bound artwork queues and reject stale work across sessions (#82).
- Preserve normal USBMUX frames while handling narrowly validated handshake padding (#114); let USB connect without saved wireless-hotspot credentials (#130).
- Handle unknown reported Wi-Fi Direct security types, retry busy channels and allow bounded 5 GHz fallback (#121).
- Select an available AirPlay port and advertise it over Bonjour and wired/wireless iAP2; close sockets on failed setup/notification (#143).
- Enable available platform echo cancellation and noise suppression for calls, restoring the previous mode afterward (#116).
- Detect BYD CAN/CANFD battery protocols and clear unsupported/stale readings (#123).
- Add a saved show/hide setting for the home-screen dashboard-map mirror (#133).
- Improve optional parked video with seeking and ten-second skip controls; validate media URLs and redirects (#129).
- Extend Ukrainian translations, including the new map-mirror setting (#128 and release localization).
- Add bounded anonymous Bluetooth/USB/boot and microphone capture/encode/send diagnostics to exported reports; omit audio and packet contents.

See [0.2.10 release notes](docs/RELEASE-NOTES-0.2.10.md) for contributor credits, requirements and validation limits. Android 9 remains the minimum supported version.

# DiPlay 0.2.9 — 2026-10-02

- Follow BYD head-unit day/night changes while CarPlay is visible, including firmware that does not reliably deliver Android configuration callbacks.
- Restore media and navigation audio stream selection to 0–20 and inherit older saved navigation settings when no new selection exists. Vendor-specific outputs depend on head-unit support.
- Keep CarPlay connected through normal surround-view window changes, preserving video proportions and touch alignment. A connection started in a narrow camera window reconnects once when the window grows to restore the full-screen canvas.
- Add Ukrainian to the app language picker, Android app-language settings, and website. Correct its audio help to describe streams 1–20.
- Add an optional CarPlay song title, artist, and play/pause display on the BYD instrument cluster, using the existing network ADB connection.
- Add a CarPlay navigation widget for launchers that host standard Android widgets, with the next turn, road, distance, arrival information, and song. Clear expired guidance and explicitly cleared song titles.
- Add an optional floating copy of the dashboard map on the centre screen, with drag, pinch-to-resize, and tap-to-open controls. Requires permission to draw over other apps; Usage Access restricts it to home screens.
- Fix floating-map resizing on head units that ignore small pinch gestures.
- Let compatible launchers embed the live dashboard map on Android 11 and newer. Sharing is off by default; turning it off closes existing shared map views.
- Add map-host and DiPlay Home sample apps for developers. DiPlay Home combines the live map, standard Android widgets, a clock, and an app list; sample builds, lint, and Home back-navigation tests are checked in CI.
- Leave the GPS course empty when its direction is unknown, instead of reporting north. Valid GPS directions are preserved.
- Thanks to @lpcheng1208 for PRs [#71](https://github.com/shihabal3amri/DiPlay/pull/71), [#88](https://github.com/shihabal3amri/DiPlay/pull/88), and [#89](https://github.com/shihabal3amri/DiPlay/pull/89).
- Thanks to @romanchukg-cloud for PRs [#93](https://github.com/shihabal3amri/DiPlay/pull/93), [#101](https://github.com/shihabal3amri/DiPlay/pull/101), [#105](https://github.com/shihabal3amri/DiPlay/pull/105), [#106](https://github.com/shihabal3amri/DiPlay/pull/106), [#107](https://github.com/shihabal3amri/DiPlay/pull/107), [#108](https://github.com/shihabal3amri/DiPlay/pull/108), and [#109](https://github.com/shihabal3amri/DiPlay/pull/109).

See [0.2.9 release notes](docs/RELEASE-NOTES-0.2.9.md) for the merged changes and validation limits.

# DiPlay 0.2.8 — 2026-09-30

- Keep iPhone location reporting active across the wireless Bluetooth-to-Wi-Fi CarPlay handoff; limit location updates to one per second on wireless and USB.
- Add optional ADB wheel-speed and gear reporting for iPhone dead reckoning when GPS is unavailable. Tunnel use has not yet been verified.
- Add optional iOS 27 video playback on the car screen while parked, with iPhone, touchscreen and steering-wheel controls; close playback when leaving P.
- Explain unsupported DRM-protected video such as Apple TV+, which requires a licensed FairPlay receiver.
- Improve playback error reporting and preserve CarPlay when the head unit cannot play a video.

# DiPlay 0.2.7 — 2026-09-29

- App interface in English, Simplified Chinese, Arabic, Russian and Spanish; synchronized Android app-language settings.
- Steering-wheel media controls and long-press Siri on supported BYD firmware while CarPlay is on screen.
- Dashboard display choices: map, turn card, or both; corrected dashboard keyframe recovery.
- Optional ADB feature on supported DiLink 5.0: pause the dashboard map stream when its display mode hides the map.
- Optional ADB battery reporting for Apple Maps, with warning threshold, charging-connector selection and a checked reconnect action.
- Audio playback reliability fixes and clearer dashboard settings.
- Clarify the BYD-only support scope on the README and all five website editions.

# 0.2.0 — BYD navigation and connection improvements

- Standalone windshield HUD arrows, distance and street names on the verified DiLink5.1 firmware; no ADB, root or computer helper.
- Retain contributor cluster/SOME-IP navigation, route parsing, BYD CarPlay icon and display-size presets.
- Fix Car hotspot startup by using scoped IPv6 when available and binding discovery/probing to the AP interface. Physically confirmed on the development car.
- Drain asynchronously decoded audio during packet gaps and rebuild the music buffer after starvation. Wi-Fi Direct is much better in the user retest; occasional audio cutouts remain for a later version.
- Preserve bounded music-buffer choices, USB read improvements and decoder recovery; fix USB request/close races and keep vendor output outside phone callbacks.
- Save audio/video/receive timing and discovery diagnostics without road names or protocol payloads.
- HUD cleanup on normal end/disconnect/off/stale input; interrupted sessions recover on the next app launch. Force-stop may leave guidance visible until reopening.
- Thanks to @romanchukg-cloud and @georgiyrr for PR #3 and vehicle testing.

# 0.1.0 release restored — 2026-09-25

- Rebuilt and signed the APK locally with explicitly supplied runtime authentication assets.
- Restored release downloads; no app behavior or version-code change from 0.1.0.
- Accessory identity remains in the APK only. No credential files enter Git or the source archive.
- Retained generated test identities and public-source credential checks.
- Source/CI builds omit runtime identity assets by default; local packaging requires an explicit external directory.

# Source reset — 2026-09-25

- Withdrew the 0.1.0 APK and removed its release tag.
- Reset the public branch after preserving restricted local incident records.
- Removed static synthetic test private keys; generate test identities at runtime.
- Removed automatic private-asset packaging and disabled the old release build script.
- Added a build guard rejecting credential asset files.
- Replaced the download site with a five-language suspension notice.

The APK was subsequently rebuilt and restored as described above. Existing copies cannot be recalled by a Git history reset.
