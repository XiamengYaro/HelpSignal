<div align="center">

# HelpSignal

[![Stars](https://img.shields.io/github/stars/XiamengYaro/HelpSignal?style=for-the-badge&logo=data:image/svg%2bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZlcnNpb249IjEiIHdpZHRoPSIxNiIgaGVpZ2h0PSIxNiI+PHBhdGggZD0iTTggLjI1YS43NS43NSAwIDAgMSAuNjczLjQxOGwxLjg4MiAzLjgxNSA0LjIxLjYxMmEuNzUuNzUgMCAwIDEgLjQxNiAxLjI3OWwtMy4wNDYgMi45Ny43MTkgNC4xOTJhLjc1MS43NTEgMCAwIDEtMS4wODguNzkxTDggMTIuMzQ3bC0zLjc2NiAxLjk4YS43NS43NSAwIDAgMS0xLjA4OC0uNzlsLjcyLTQuMTk0TC44MTggNi4zNzRhLjc1Ljc1IDAgMCAxIC40MTYtMS4yOGw0LjIxLS42MTFMNy4zMjcuNjY4QS43NS43NSAwIDAgMSA4IC4yNVoiIGZpbGw9IiNlYWM1NGYiLz48L3N2Zz4=&logoSize=auto&label=stars&labelColor=444444&color=eac54f)](https://github.com/XiamengYaro/HelpSignal/)
![GitHub Release](https://img.shields.io/github/v/release/XiamengYaro/HelpSignal?label=release&logo=github&style=for-the-badge)
![CI](https://img.shields.io/github/actions/workflow/status/XiamengYaro/HelpSignal/ci.yml?label=CI&style=for-the-badge)
[![License](https://img.shields.io/github/license/XiamengYaro/HelpSignal?style=for-the-badge&labelColor=444444)](LICENSE)

[![Issues](https://img.shields.io/github/issues/XiamengYaro/HelpSignal?style=for-the-badge&label=issues&labelColor=444444&color=1F883D&logo=github)](https://github.com/XiamengYaro/HelpSignal/issues)
[![Pull requests](https://img.shields.io/github/issues-pr/XiamengYaro/HelpSignal?style=for-the-badge&label=pull%20requests&labelColor=444444&color=1F883D&logo=github)](https://github.com/XiamengYaro/HelpSignal/pulls)
![GitHub Downloads (all assets, all releases)](https://img.shields.io/github/downloads/XiamengYaro/HelpSignal/total?style=for-the-badge)
![Stack](https://img.shields.io/badge/stack-Java%2017%20%2B%20Paper-4F46E5?style=for-the-badge&labelColor=444444) <br />

[最新版本下载](https://github.com/XiamengYaro/HelpSignal/releases/latest) |
[核心能力](#核心能力与技术特性) |
[支持平台](#支持平台与环境) |
[安装与构建](#安装构建与配置)

[提交问题](https://github.com/XiamengYaro/HelpSignal/issues/new) |
[更新日志](CHANGELOG.md) |
[开源许可](LICENSE)

</div>

`HelpSignal` 是一个面向 Paper 服务端的求救、脱困与倒地救援插件。它把全服/管理员求救、安全传送、倒地状态机、救援读条和断线恢复收在一个轻量插件里。

## 核心能力与技术特性

- **求救信号**
  - **全服广播**：`/sos` 向全服广播求救，支持 `%player%`、`%world%`、`%x%`、`%y%`、`%z%` 与可点击传送。
  - **仅通知管理员**：`/sos admin` 仅向拥有 `helpsignal.admin` 权限的管理员发送求救。
  - **自定义内容**：`/sos 需要一艘船` 可附带经过长度与颜色码清理的简短说明；也可设置非广播模式，只通知管理员。
- **脱离卡死**
  - `/unstuck` 由近到远搜索可站立位置，检查双层空间、危险方块、配置的支撑方块、世界边界与重生点安全。
  - 倒地、载具和传送失败均有明确处理；成功传送后才进入冷却。
- **倒地重伤系统**
  - **致命伤害拦截**：仅在开启的世界和拥有 `helpsignal.downed.use` 时触发；`KILL`、`SUICIDE`、`VOID` 等致死不进入倒地，避免永久卡在虚空或命令击杀被吞。
  - **状态限制**：倒地期间不能移动、潜行、冲刺、飞行、滑翔、破坏/放置方块、使用物品、操作背包、丢弃/切换物品或传送；投掷物攻击与近战都由同一战斗策略限制。
  - **救援状态机**：右键倒地玩家开始读条，支持权限、距离、视线、重复救援、掉线、移动离开与倒计时并发保护；救援失败只取消本次救援，不会删除倒地状态。
  - **倒地伤害策略**：`allow-attack-downed` 单独控制玩家攻击，`allowed-damage-types` 可开放指定环境/生物伤害，`monsters-ignore-downed` 可取消怪物仇恨。
  - **可靠恢复**：断线保存剩余秒数，重连恢复；死亡、重载关闭、插件卸载与倒计时结束都会清理任务和状态文件；安装 [GSit](https://modrinth.com/plugin/gsit) 后可联动趴下/起身。
  - **全量可配置文案**：标题、ActionBar、聊天、冷却、救援、重载与错误提示均支持 `&` 颜色代码，不再混用硬编码文本。

## 支持平台与环境

| 环境 | 版本 | 支持情况 | 说明 |
|---|---|---|---|
| Paper | 1.20.1 及以上 | ✓ 完整支持 | 默认基于 `paper-api 1.20.1` 构建 |
| Paper | 1.21.8 | ✓ 编译兼容 | CI 使用 Java 21 对当前 Paper API 做额外编译检查 |
| Java | 17 及以上 | ✓ 必需 | 字节码目标为 Java 17 |
| GSit 插件 | 当前版本 | △ 可选 | 仅用于倒地趴下/起身动画 |

**✓ 完整支持**：核心功能均可使用；插件使用 Paper Adventure API，不承诺 CraftBukkit/Spigot 兼容。

**△ 可选**：缺少该组件时对应联动功能不可用，其余功能不受影响。

## 命令与权限

| 命令 | 说明 |
|---|---|
| `/sos [message]` | 全服广播求救，可附带简短说明（别名 `/signal`、`/求救`） |
| `/sos admin [message]` | 仅向 `helpsignal.admin` 求救 |
| `/unstuck` | 脱离卡死 |
| `/die` | 倒地状态下放弃治疗直接死亡 |
| `/helpreload` | 重载配置 |

| 权限 | 默认 | 说明 |
|---|---|---|
| `helpsignal.use` | true | 使用求救命令 |
| `helpsignal.unstuck` | true | 使用脱离卡死 |
| `helpsignal.admin` | op | 接收管理员求救通知 |
| `helpsignal.rescue` | true | 救援倒地玩家 |
| `helpsignal.reload` | op | 重载配置 |
| `helpsignal.downed.use` | true | 受倒地系统影响 |
| `helpsignal.downed.bypass` | op | 免疫倒地，直接死亡 |

## 安装、构建与配置

### 安装

1. 从 [Releases](https://github.com/XiamengYaro/HelpSignal/releases) 下载发布版；若最新 Release 尚未包含本次版本，按下方命令构建 `helpsignal-1.1.0.jar`；
2. 放入服务器 `plugins/` 目录并重启服务器；
3. 如需倒地趴下动画，同时安装 [GSit](https://modrinth.com/plugin/gsit)。

### 从源码构建

```bash
mvn clean verify
```

构建与 14 个自动化测试全部通过后，产物位于 `target/helpsignal-1.1.0.jar`。

额外验证当前 Paper API：

```bash
mvn clean compile -Dpaper.version=1.21.8-R0.1-SNAPSHOT
```

### 配置

首次启动后生成 `config.yml`，所有参数均可自定义：

```yaml
downed:
  enabled: true                    # 启用倒地系统
  death-countdown: 30              # 死亡倒计时（秒）
  rescue-time: 5                   # 救援读条时间（秒）
  rescue-distance: 3.0             # 救援最大距离
  require-line-of-sight: true      # 隔墙不能救援
  cancel-teleports: true           # 倒地时禁止传送逃逸
  initial-health-ratio: 0.5        # 倒地时保留的生命比例
  revive-health-ratio: 0.5         # 复活血量比例
  revive-health-min: 4             # 最小复活血量
  allowed-damage-types: []         # 允许伤害倒地者的来源；空=免疫
  ignored-damage-causes:           # 这些致命伤直接死亡，不进入倒地
    - "KILL"
    - "SUICIDE"
    - "VOID"
    - "WORLD_BORDER"
  enabled-worlds: []               # 启用世界（空=全部）
  allow-attack-downed: false       # 允许攻击倒地者
  downed-can-attack: false         # 倒地者可攻击他人
  monsters-ignore-downed: true     # 怪物无视倒地玩家
```

`allowed-damage-types` 支持 `ALL`、`PROJECTILE`、`MOB_ATTACK`、`ENTITY_ATTACK` 或 Bukkit `DamageCause` 名称。所有消息支持 `&` 颜色代码，可用变量以默认 `config.yml` 为准。

## 项目结构

```
com/xmcraft/helpsignal/
├── HelpSignalPlugin.java          # 主类
├── commands/
│   ├── HelpCommand.java           # /sos 求救命令
│   ├── UnstuckCommand.java        # /unstuck 脱离卡死
│   └── DieCommand.java            # /die 放弃治疗
├── config/
│   └── ConfigManager.java         # 配置管理
├── downed/
│   ├── DownedManager.java         # 倒地状态核心管理
│   └── DownedPlayer.java          # 倒地玩家数据
├── listeners/
│   ├── DamageListener.java        # 伤害事件监听
│   ├── DownedStateListener.java   # 倒地行为限制
│   └── RescueListener.java        # 救援交互监听
└── utils/
    ├── CooldownManager.java       # 冷却管理
    ├── GSitHelper.java            # GSit 联动
    ├── SafetyUtil.java            # 安全位置查找
    └── TextUtil.java              # Adventure/legacy 文本转换
```

## 自动化验证

- MockBukkit 集成测试覆盖 SOS 权限与模板、世界禁用、倒地禁破坏/禁传送、救援成功/离距中止、断线恢复、倒计时清理和安全落点。
- GitHub Actions 在 Java 17 下运行全部测试并上传 JAR，同时在 Java 21 下对 Paper 1.21.8 API 做编译兼容检查。

## 许可证

本项目基于 [MIT License](LICENSE) 开源。可选联动插件 [GSit](https://modrinth.com/plugin/gsit) 由其作者独立维护。

## 统计数据

[![Star History Chart](https://api.star-history.com/svg?repos=XiamengYaro/HelpSignal&type=Date)](https://www.star-history.com/#XiamengYaro/HelpSignal&Date)

## 贡献者

[![](https://contrib.rocks/image?repo=XiamengYaro/HelpSignal)](https://github.com/XiamengYaro/HelpSignal/graphs/contributors)
