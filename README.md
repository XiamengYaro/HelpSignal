# HelpSignal

 一个 Minecraft Spigot/Paper 插件，提供求救信号、脱离卡死与倒地重伤系统。

## 功能

### 求救信号
- `/sos` 向全服广播求救，消息可点击传送
- `/sos admin` 仅向管理员发送求救

### 脱离卡死
- `/unstuck` 传送到最近安全位置，螺旋搜索算法

### 倒地重伤系统
- 玩家遭受致命伤害时不会立即死亡，进入倒地状态
- 倒地期间无法移动、潜行、放置方块、使用物品
- 动作栏显示重伤倒计时
- 其他玩家右键倒地者可进行救援
- 倒计时结束未被救则真正死亡
- 屏幕提示 "您的伤势过重，请勿移动"
- 断线重连后继续倒计时
- 联动 GSit 插件趴下动画（需安装 GSit）
- 所有事件全服广播

## 命令

| 命令 | 说明 |
|------|------|
| `/sos` | 全服广播求救 |
| `/sos admin` | 仅向 OP 求救 |
| `/help` `/求救` | 别名 |
| `/unstuck` | 脱离卡死 |
| `/die` | 倒地状态下放弃治疗直接死亡 |
| `/helpreload` | 重载配置 |

## 权限

| 权限 | 默认 | 说明 |
|------|------|------|
| `helpsignal.use` | true | 使用求救命令 |
| `helpsignal.unstuck` | true | 使用脱离卡死 |
| `helpsignal.admin` | op | 接收管理员求救通知 |
| `helpsignal.reload` | op | 重载配置 |
| `helpsignal.downed.use` | true | 受倒地系统影响 |
| `helpsignal.downed.bypass` | op | 免疫倒地直接死亡 |

## 环境要求

- Java 17+
- Paper/Spigot 1.20.1+
- GSit（可选，用于倒地趴下动画）

## 安装

1. 下载 `helpsignal-1.0.0.jar`
2. 放入服务器 `plugins/` 目录
3. 重启服务器
4. 如需倒地趴下动画，同时安装 [GSit](https://modrinth.com/plugin/gsit)

## 构建

```bash
mvn clean package
```

构建产物位于 `target/helpsignal-1.0.0.jar`

## 配置

安装后生成 `config.yml`，所有参数均可自定义。

### 倒地系统配置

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

### 消息配置

所有消息支持 `&` 颜色代码，支持变量替换：
- `%player%` - 玩家名
- `%rescuer%` - 施救者名
- `%target%` - 被救者名
- `%time%` - 倒计时秒数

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

MIT License
