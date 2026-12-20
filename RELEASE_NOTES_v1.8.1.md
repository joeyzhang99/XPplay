# XPplay v1.8.1

2026-12-20。上游 DiPlay 仍是 v0.2.22（最新 Release），但 `main` 自 V1.8.0 之后没有新提交；本版是从 382 个提交的核对清单里，继续挑出**安全加固与更新通道**那一批（V1.8.0 之后的第二批）。

## 本版改动

### 1. 安全加固（解析 iPhone 发来的数据）

- **bplist 解码边界**（上游 `411f0b60`）：对象数、容器计数、引用全部来自对端，现在先对照数据长度校验再分配/递归。恶意 plist 过去可导致 OutOfMemoryError / StackOverflowError；现在以 `IllegalArgumentException` 失败，由控制循环正常捕获。
  - 同时补上对象读取预算（按正文大小计算）和 payload 复制预算，共享的 key/图片仍能正常解码。
  - 字典键必须为字符串。
- **RTSP 控制通道上限**：头部上限 16 KiB、正文上限 1 MiB，超过抛 `ProtocolException`，避免对端让程序无限缓冲。
- **TLV8 解码**（配对消息）：改为增量累积，避免每个分片都整段复制（O(n²)）；单个值上限 64 KiB、总分片上限 1024，恶意 `/pair-setup`、`/pair-verify` 正文无法强制无限分配。
- **iAP2 CSM 字符串**：拒绝内嵌 NUL，与 `string()` 的解析规则一致。

### 2. 隐私：诊断报告脱敏

- 带连字符的 iPhone UDID（如 `00008110-001E2C3A0123401E`）以前会漏进导出报告，现在是 `[identifier]`；
- `connected=[设备名列表]` 统一替换为 `connected=[redacted]`，空列表 `connected=[]` 保持不变；
- 新增 `neverExported()` 供日志队列在入队前快速拒绝（TRACE/PHONE/多行）。

### 3. 更新通道加固

- 只接受 `https://github.com` 的下载地址（拒绝带用户名/端口/其他主机的地址）；
- APK 名必须是纯文件名（不能含路径），因为会被拼进缓存目录；
- 某个 Release 缺少 APK 或校验和时跳过它，继续看更旧的 Release，而不是直接放弃；
- 校验和读取遇到「不再前进的流」时退出循环，不再可能永久卡住；
- 版本号里的超长数字用 `toIntOrNull` 解析，不会抛异常。

### 4. 诊断日志

- 日志条目区分「关闭前」与「关闭后」：关闭后仍需记录的收尾证据（例如释放 Wi-Fi 扫描暂停、延后交还链路）会写入文件，最多 200 行；
- 关闭后的写入只追加，不再轮转或截断，避免与下一个会话争抢同一路径。

## 未做

- `Ntb16Codec` 的 NDP 边界修正是有线（NCM）路径，本车 USB 不可用；但改动已一并合入（纯解析器加固，无行为影响）。
- 其余 P2/P3 文件（音频、网络、连接等）留到下一批，按实车优先级处理。

## 验证

- 单测：shared **1235** + common **1255** = **2490，0 失败**；
- 三模块 lint：0 错误；
- 新增上游测试：`BplistCodecHostileInputTest` 20 项、`Ntb16CodecTest` 9 项、`UpdateCatalogTest` 9 项；本地补 `DiagnosticRedactorTest` 的 UDID/设备名两项。

## 版本号

- `versionCode 10801` / `versionName XPplay-V1.8.1`（安全加固与小修复，无新增设置）

## 校验和

```
eddfdfeb6e9d13e0dfcdcee6d7a0a5a5590f9a74dbdf527d6b91434792f1ae7d  XPplay-V1.8.1-release.apk
```
