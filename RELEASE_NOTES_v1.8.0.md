# XPplay v1.8.0

2026-12-01。上游 DiPlay 在 11-22～11-30 集中合入了 382 个提交（仍无新 Release，最新 tag 仍是 v0.2.22）。本版从中挑出与 G3（无线 CarPlay、Android 9、msm8996）相关的部分同步。

## 本版改动

### 1. 一个监听地址被内核拒绝时，另一个地址族继续服务（上游 #1356）

之前 IPv6 和 IPv4 两个监听地址必须同时绑定成功，否则整次绑定失败。10-26 的车机日志里出现过：

```text
AirPlay iAP tunnel secondary listener failed ... EADDRINUSE
```

现在：

- 内核明确拒绝的地址（EADDRNOTAVAIL、EINVAL、族不支持、缺 scope id，或连临时端口都绑不上）会被单独丢弃，另一个地址族照常服务；
- 只丢弃「地址本身不可用」的情况；仅端口被占用时仍走原来的换端口重试；
- 发布给 iPhone 的地址（Bonjour、iAP2）跟随实际有监听的地址族，不再指向一个没人监听的端口；
- 诊断报告记录被丢弃的地址族与原因，不含地址本身（例如 `IPv4 address unusable: BindException: ...`）。

### 2. 音乐时钟修正的三处续修（上游 #1177）

1.6.3 移植的时钟修正已在 10-26 车机实测稳定（`playbackRate` 44100 ±0.05%）。之后上游又修了三处：

- **队列满不再冻结修正**：之前每次「队列满丢包」都会重新测量目标，而测量期间修正按已学速率播放、不再学习，于是下一次丢包又把它重置——在有线 LPCM 上表现为队列持续满、每秒丢一个包长达 13 分钟。现在只有滞后保护（一次砍掉 1 秒以上）才重新测量；队列满只把「渲染器实际持有的量」告诉修正，目标上限压到它的 3/4。
- **溢出后仍能学习**：目标被压低后，若整条队列本身高于目标，会被误判成解码背压而冻结积分项。现在这种状态下积分项继续学习，直到水平回落到目标。
- **测量结果进报告**：新增 `Audio: clock trim measured targetFrames=... startFrames=... shortfallFrames=...`，可以看出修正最终定到哪个水平、启动时是否有迟到音频抬高了目标。每个流最多 10 行。
- 另修：RTP 时间戳重启期间队列满时，不再把「只剩音轨」当作上限（否则会让音乐以 1.5% 偏快播放约一分钟）。

### 3. Android 7～9 的 TCP 对端健康检测（上游 #1042 续）

1.7.0 已让 Android 8/9 生效；本版补齐：

- Android 7（API 24～25）通过反射调用 `Os.setsockoptInt` 完成同一套设置（keepalive 10s/3s/3 次、20 秒超时）；
- 失败时报告写明卡在哪一步（descriptor / setsockoptInt / 具体选项）与 errno，而不是只说「不可用」。

G3 是 Android 9，走的是 API 29 以下的「直接拿 descriptor」路径。

### 4. 画面流结束原因进报告（上游 #1378）

之前只知道「主画面流结束了」，不知道是 iPhone 关的、还是本机读不出来。现在报告会有一行 `screen stream ended type=110 reason=...`，取值例如：

```text
peer EOF
peer EOF in header after 10 of 128 bytes
peer EOF in body after 20 of 64 bytes
body size out of range bodySize=4294967295 max=8388608
frame decrypt failed frame=1 bodySize=68 error=AEADBadTagException
socket error SocketException: Connection reset
receive error IllegalStateException: ...
accept failed SocketException: ...
```

只含尺寸、计数器、异常类型与单行消息，不含画面内容。同时不再把「处理某一帧时抛出的 Error」误报成 iPhone 的 EOF。

### 5. iAP2 控制消息突发不再断链（上游 #1388 相关）

Wi-Fi 停顿后 iPhone 会把积压的路由更新（0x5201）一次性发来，超过 64 条排队控制消息会让链路以 `received-control queue limit exceeded` 结束，CarPlay 每 11–19 秒重连一次。上限从 64 提到 **1024**（1 MiB 字节上限不变）。这与 10-25 日志里连续 5 次 StartSession 重试的现象对应。

## 未同步的 v0.2.22 之后的改动

- **Wi-Fi 频道扫描器**（#1354 实际合入的内容）：新设置项，G3 走「现有 Wi-Fi」模式，收益不明确，暂不做；
- **iPhone 网络中继**（#1243）、**启动时选择 iPhone**（#1357）、**启动器卡片保留 CarPlay**（#1052）：新功能/实验项，暂不做；
- **弱性能车机模式**：PR 中最终被移出，未合入，无需处理；
- 有线 CarPlay / NCM / USB pump / BYD·Geely·Denza 仪表与 HUD / DiLink 3-5 / Wi-Fi Direct / 车载热点 / 法语·葡语·越南语：不适用 G3 或非必需。

## 验证

- 单测：shared **1209** + common **1248** = **2457，0 失败**；
- 三模块 lint：0 错误；
- 新增测试：监听地址回退（7 项）、时钟修正（53 项）、TCP 健康检测（10 项）、画面流结束原因（11 项）；
- 版本 `versionCode 10800` / `XPplay-V1.8.0`。

## 待车机验证

车机当前离线，本版尚未实车验证。下次连接后重点看：

1. 报告里是否出现 `screen stream ended ... reason=...`，值是否合理；
2. 是否还有 `secondary listener failed`；
3. 音乐长播的 `clock trim measured` 行与 `playbackRate` 是否稳定；
4. 连接阶段是否还需要 5 次 StartSession 重试。

## 校验和

```
611c88adc18cb58b283ef31e94444b8259b64f4acaec1c00f170cdf468989caf  XPplay-V1.8.0-release.apk
```
