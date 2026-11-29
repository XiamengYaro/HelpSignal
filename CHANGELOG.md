# Changelog

## 1.1.0

### Fixed

- 世界禁用、权限关闭或致死死因应直接生效时，不再吞掉致命伤害。
- 倒地倒计时与救援任务现在可正确取消，避免重复任务、幽灵状态和救援者掉线误删目标状态。
- 外部死亡、插件关闭、配置重载、断线与倒计时结束都会清理或持久化状态。
- 倒地玩家不能再破坏方块、攻击、投掷攻击或通过传送逃离。
- `/sos` 的 `help.format`、`admin-format` 与文字颜色配置现在实际生效。
- 移除与 Bukkit 内置帮助命令冲突的 `/help` 别名，改用 `/signal`。
- `/unstuck` 不再把安全点落在危险方块、世界边界外或不安全重生点。
- GSit 起身操作改为正确的 `/lay` 切换，并在调用前检查玩家姿态。

### Added

- `/sos admin [message]` 与 `/sos [message]` 自定义求救内容。
- `/sos admin` Tab 补全。
- 救援权限、距离、视线、状态并发与移动中止检查。
- `allowed-damage-types`、`ignored-damage-causes`、`cancel-teleports`、`require-line-of-sight` 等配置。
- 可按世界启用倒地，并真正检查 `helpsignal.downed.use`。
- 倒地数据原子写入与断线恢复。
- 旧版 `config.yml` 缺少新键时自动使用内置默认值，不覆盖玩家已有配置与注释。
- MockBukkit 集成测试与 GitHub Actions。
- Paper 1.21.8 API 编译兼容检查。

### Changed

- 倒地标题、ActionBar、救援、重载与错误消息全部改为可配置文案。
- 平台声明修正为 Paper 1.20.1+，不再宣称原生 Spigot 兼容。
- 插件版本提升至 `1.1.0`。

## 1.0.0

- 初始发布：求救、脱离卡死、倒地倒计时、玩家救援与 GSit 联动。
