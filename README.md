<div align="center">

# HelpSignal

[![Stars](https://img.shields.io/github/stars/XiamengYaro/HelpSignal?style=for-the-badge&logo=data:image/svg%2bxml;base64,PHN2ZyB4bWxucz0iaHR0cDovL3d3dy53My5vcmcvMjAwMC9zdmciIHZlcnNpb249IjEiIHdpZHRoPSIxNiIgaGVpZ2h0PSIxNiI+PHBhdGggZD0iTTggLjI1YS43NS43NSAwIDAgMSAuNjczLjQxOGwxLjg4MiAzLjgxNSA0LjIxLjYxMmEuNzUuNzUgMCAwIDEgLjQxNiAxLjI3OWwtMy4wNDYgMi45Ny43MTkgNC4xOTJhLjc1MS43NTEgMCAwIDEtMS4wODguNzkxTDggMTIuMzQ3bC0zLjc2NiAxLjk4YS43NS43NSAwIDAgMS0xLjA4OC0uNzlsLjcyLTQuMTk0TC44MTggNi4zNzRhLjc1Ljc1IDAgMCAxIC40MTYtMS4yOGw0LjIxLS42MTFMNy4zMjcuNjY4QS43NS43NSAwIDAgMSA4IC4yNVoiIGZpbGw9IiNlYWM1NGYiLz48L3N2Zz4=&logoSize=auto&label=stars&labelColor=444444&color=eac54f)](https://github.com/XiamengYaro/HelpSignal/)
![GitHub Release](https://img.shields.io/github/v/release/XiamengYaro/HelpSignal?label=release&logo=github&style=for-the-badge)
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
[开源许可](LICENSE)

</div>

`HelpSignal` 是一个 Minecraft Spigot / Paper 服务端插件，提供求救信号、脱离卡死与倒地重伤系统。

## 核心能力与技术特性

- **求救信号**
  - **全服广播**：`/sos`（别名 `/help`、`/求救`）向全服广播求救，消息可点击传送到求救者位置。
  - **仅通知管理员**：`/sos admin` 仅向拥有 `helpsignal.admin` 权限的管理员发送求救。
- **脱离卡死**
  - `/unstuck` 使用螺旋搜索算法（`SafetyUtil`）把玩家传送到最近的安全位置。
- **倒地重伤系统**
  - **致命伤害拦截**：玩家遭受致命伤害时不会立即死亡，而是进入倒地状态；倒地期间无法移动、潜行、放置方块与使用物品，动作栏显示重伤倒计时，屏幕提示「您的伤势过重，请勿移动」。
  - **救援与死亡**：其他玩家右键倒地者可进行救援（读条时间可配置）；倒计时结束仍未被救则真正死亡，倒地者也可以用 `/die` 放弃治疗。
  - **状态保持与联动**：断线重连后继续倒计时；安装 [GSit](https://modrinth.com/plugin/gsit) 后联动趴下动画；倒地、救援、死亡等事件全服广播。

## 支持平台与环境

| 环境 | 版本 | 支持情况 | 说明 |
|---|---|---|---|
| Paper | 1.20.1 及以上 | ✓ 完整支持 | 构建时依赖 `paper-api 1.20.1-R0.1-SNAPSHOT` |
| Spigot | 1.20.1 及以上 | ✓ 支持 | 环境要求写明支持 Paper / Spigot |
| Java | 17 及以上 | ✓ 必需 | `pom.xml` 中 `java.version` 为 17 |
| GSit 插件 | 任意可用版本 | △ 可选 | 仅用于倒地趴下动画，不安装不影响其余功能 |

**✓ 完整支持**：核心功能均可使用。

**△ 可选**：缺少该组件时对应联动功能不可用，其余功能不受影响。

## 命令与权限

| 命令 | 说明 |
|---|---|
| `/sos` | 全服广播求救（别名 `/help`、`/求救`） |
| `/sos admin` | 仅向 OP 求救 |
| `/unstuck` | 脱离卡死 |
| `/die` | 倒地状态下放弃治疗直接死亡 |
| `/helpreload` | 重载配置 |

| 权限 | 默认 | 说明 |
|---|---|---|
| `helpsignal.use` | true | 使用求救命令 |
| `helpsignal.unstuck` | true | 使用脱离卡死 |
| `helpsignal.admin` | op | 接收管理员求救通知 |
| `helpsignal.reload` | op | 重载配置 |
| `helpsignal.downed.use` | true | 受倒地系统影响 |
| `helpsignal.downed.bypass` | op | 免疫倒地，直接死亡 |

## 安装、构建与配置

### 安装

1. 从 [Releases](https://github.com/XiamengYaro/HelpSignal/releases) 下载 `helpsignal-1.0.0.jar`；
2. 放入服务器 `plugins/` 目录并重启服务器；
3. 如需倒地趴下动画，同时安装 [GSit](https://modrinth.com/plugin/gsit)。

### 从源码构建

```bash
mvn clean package
```

构建产物位于 `target/helpsignal-1.0.0.jar`。

### 配置

首次启动后生成 `config.yml`，所有参数均可自定义：

```yaml
downed:
  enabled: true                    # 启用倒地系统
  death-countdown: 30              # 死亡倒计时（秒）
  rescue-time: 5                   # 救援读条时间（秒）
  revive-health-ratio: 0.5         # 复活血量比例
  revive-health-min: 4             # 最小复活血量
  enabled-worlds: []               # 启用世界（空=全部）
  allow-attack-downed: false       # 允许攻击倒地者
  downed-can-attack: false         # 倒地者可攻击他人
  monsters-ignore-downed: true     # 怪物无视倒地玩家
```

所有消息支持 `&` 颜色代码与变量替换：`%player%`（玩家名）、`%rescuer%`（施救者名）、`%target%`（被救者名）、`%time%`（倒计时秒数）。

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
    └── SafetyUtil.java            # 安全位置查找
```

## 许可证

本项目基于 [MIT License](LICENSE) 开源。可选联动插件 [GSit](https://modrinth.com/plugin/gsit) 由其作者独立维护。

## 统计数据

[![Star History Chart](https://api.star-history.com/svg?repos=XiamengYaro/HelpSignal&type=Date)](https://www.star-history.com/#XiamengYaro/HelpSignal&Date)

## 贡献者

[![](https://contrib.rocks/image?repo=XiamengYaro/HelpSignal)](https://github.com/XiamengYaro/HelpSignal/graphs/contributors)
