# HelpSignal

一个 Minecraft Spigot/Paper 插件，提供求救信号与脱离卡死功能。

## 功能

- **求救信号** - `/sos` 命令向全服或管理员发送求救，支持点击传送
- **脱离卡死** - `/unstuck` 命令传送到最近安全位置
- 消息支持颜色代码
- 求救消息可点击传送
- 可配置冷却时间
- 安全位置螺旋搜索算法

## 命令

| 命令 | 说明 |
|------|------|
| `/sos` | 全服广播求救 |
| `/sos admin` | 仅向 OP 求救 |
| `/help` `/求救` | 别名 |
| `/unstuck` | 脱离卡死 |
| `/helpreload` | 重载配置 |

## 环境要求

- Java 17+
- Paper/Spigot 1.20.1+

## 安装

1. 下载 `helpsignal-1.0.0.jar`
2. 放入服务器 `plugins/` 目录
3. 重启服务器

## 构建

```bash
mvn clean package
```

构建产物位于 `target/helpsignal-1.0.0.jar`

## 配置

安装后生成 `config.yml`，可自定义冷却时间、消息格式等。

## 开发

- Java 17
- Maven
- Paper API 1.20.1
- Adventure API (点击消息)

## 项目结构

```
com/xmcraft/helpsignal/
├── HelpSignalPlugin.java      # 主类
├── commands/
│   ├── HelpCommand.java       # /sos 求救命令
│   └── UnstuckCommand.java    # /unstuck 脱离卡死
├── config/
│   └── ConfigManager.java     # 配置管理
└── utils/
    ├── CooldownManager.java   # 冷却管理
    └── SafetyUtil.java        # 安全位置查找
```

## 许可证

MIT License
