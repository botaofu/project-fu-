# 🎮 Maze Runner - 迷宫跑者游戏

## 📖 游戏背景故事

天空中的月亮是一个幻象。恶魔之王 **Il Dottore** 趁众神疏忽之际吞噬了真正的月亮，窃取了它的力量。月神 **Damselette** 召唤了勇敢的骑士 **Knight**，请求他穿越10个危险的迷宫，最终击败 Dottore，恢复月亮的光辉。

---

## 🚀 快速开始教程（小白必读）

### 环境要求

1. **Java JDK 17 或更高版本**
   - 下载地址：https://adoptium.net/
   - 安装后确保 `JAVA_HOME` 环境变量已设置

2. **IntelliJ IDEA**（推荐）或其他 Java IDE
   - 下载地址：https://www.jetbrains.com/idea/download/

### 第一步：导入项目

1. 打开 IntelliJ IDEA
2. 选择 `File` → `Open`
3. 导航到项目文件夹：`FoP项目-移动迷宫\1_fopws2526projectfop-xjzwescapecorps\fopws2526projectfop-xjzwescapecorps`
4. 点击 `OK` 打开项目
5. 等待 Gradle 自动下载依赖（可能需要几分钟）

### 第二步：运行游戏

项目已预配置好运行设置，直接使用即可：

1. 在右上角找到 **"Run Game"** 运行配置
2. 点击绿色的运行按钮 ▶️
3. 游戏窗口将会打开

> **注意**：如果遇到 "Could not create Java Virtual Machine" 错误，请检查运行配置中的 VM options 是否为空（Windows/Linux 用户不能有 `-XstartOnFirstThread` 参数）

### 手动配置（如果需要）

如果没有预配置的运行设置：
1. 点击 `Run` → `Edit Configurations...`
2. 点击 `+` 号，选择 `Application`
3. 配置如下：
   - **Name**: `Run Game`
   - **Main class**: `de.tum.cit.fop.maze.DesktopLauncher`
   - **Working directory**: `$MODULE_DIR$/../assets`
   - **Use classpath of module**: `desktop.main`
   - **VM options**: 留空（Windows/Linux）或 `-XstartOnFirstThread`（仅 macOS）
4. 点击 `Apply` 然后 `OK`

### 第三步：开始游戏

1. 点击绿色的运行按钮 ▶️
2. 游戏窗口将会打开
3. 开始你的冒险！

---

## 🎮 游戏操作指南

### 基本控制

| 按键 | 功能 |
|------|------|
| ↑ / W | 向上移动 |
| ↓ / S | 向下移动 |
| ← / A | 向左移动 |
| → / D | 向右移动 |
| Shift + 方向键 | 奔跑（消耗耐力） |
| 鼠标左键 | 攻击敌人 |
| ESC | 暂停游戏 / 打开菜单 |
| I | 放大视角 |
| O | 缩小视角 |
| 鼠标滚轮 | 缩放视角 |
| Y | 打开开发者控制台 |
| Q（暂停时） | 保存并返回主菜单 |

### 游戏目标

1. **收集钥匙** 🔑 - 在迷宫中找到钥匙
2. **避开陷阱** ⚠️ - 陷阱会造成伤害
3. **击败敌人** 👾 - 或者躲避他们
4. **到达出口** 🚪 - 拿到钥匙后才能打开出口

### 道具说明

| 道具 | 效果 | 图标 |
|------|------|------|
| ❤️ 红心 | 恢复50点生命值 | 红色爱心 |
| 🛡️ 护盾 | 抵挡一次伤害 | 蓝色盾牌 |
| 🧪 狂暴药水 | 30秒内移动速度提升 | 紫色药水瓶 |

### 陷阱说明

| 陷阱类型 | 效果 | 特点 |
|----------|------|------|
| ⚠️ 普通陷阱 | 造成伤害 | 始终可见 |
| 👁️ 暗影陷阱 | 造成30点伤害 | 靠近时才会显示，有冷却时间 |

> **提示**: 每个关卡会随机生成2-4个爱心、1-3个护盾、1-2个药水，以及1-5个暗影陷阱（根据关卡难度递增）

---

## 📁 项目结构

```
fopws2526projectfop-xjzwescapecorps/
├── assets/                          # 游戏资源文件
│   ├── maps/                        # 地图文件 (.properties)
│   │   ├── level-1.properties       # 第1关
│   │   ├── level-2.properties       # 第2关
│   │   ├── ...
│   │   └── level-10.properties      # 第10关（最终Boss关）
│   ├── achievements.json            # 成就配置文件
│   ├── character.png                # 角色贴图
│   ├── mobs.png                     # 敌人贴图
│   ├── objects.png                  # 物品贴图
│   └── background.mp3               # 背景音乐
├── core/                            # 核心游戏代码
│   └── src/de/tum/cit/fop/maze/
│       ├── MazeRunnerGame.java      # 游戏主类
│       ├── Framework/               # 游戏对象类
│       │   ├── Player.java          # 玩家类
│       │   ├── Enemy.java           # 敌人基类
│       │   ├── ChasingEnemy.java    # 追击型敌人
│       │   ├── PatrolEnemy.java     # 巡逻型敌人
│       │   ├── EvadeEnemy.java      # 闪避型敌人
│       │   ├── Trap.java            # 陷阱类
│       │   ├── Key.java             # 钥匙类
│       │   └── Collectible.java     # 收集物类
│       ├── screens/                 # 游戏界面
│       │   ├── MenuScreen.java      # 主菜单
│       │   ├── GameScreen.java      # 游戏界面
│       │   ├── DialogueScreen.java  # 剧情对话界面
│       │   ├── SettingsScreen.java  # 设置界面
│       │   ├── SkillTreeScreen.java # 技能树界面
│       │   └── ...
│       ├── game/                    # 游戏逻辑
│       │   ├── GameController.java  # 游戏控制器
│       │   ├── GameState.java       # 游戏状态
│       │   └── MazeGenerator.java   # 迷宫生成器
│       └── utils/                   # 工具类
│           ├── SaveManager.java     # 存档管理
│           ├── AchievementManager.java # 成就管理
│           ├── SkillManager.java    # 技能管理
│           ├── HighScoreManager.java # 排行榜管理
│           └── DevConsole.java      # 开发者控制台
└── desktop/                         # 桌面启动器
    └── src/.../DesktopLauncher.java
```

---

## 🎯 游戏功能清单

### ✅ 核心功能

- [x] 四方向移动 + 奔跑
- [x] 生命值系统
- [x] 钥匙收集机制
- [x] 出口解锁机制
- [x] 3种障碍物（陷阱、追击敌人、巡逻敌人）
- [x] 受伤视觉反馈（变红）
- [x] HUD显示（生命、钥匙状态、出口箭头）
- [x] 游戏菜单（ESC暂停）
- [x] 胜利/失败界面

### ✅ 高级功能

- [x] 存档/读档系统（JSON序列化）
- [x] 无尽生存模式（程序化生成迷宫）
- [x] 成就系统（外部JSON配置）
- [x] 开发者控制台（Y键打开）
- [x] 排行榜系统
- [x] 技能树（永久升级）
- [x] 自定义按键绑定
- [x] 背景音乐和音效
- [x] 摄像机缩放
- [x] 10个精心设计的关卡
- [x] 剧情对话系统

### ✅ 敌人AI行为

- **巡逻型 (Patrol)**: 在固定区域来回移动
- **追击型 (Chase)**: 发现玩家后主动追击
- **闪避型 (Evade)**: 当玩家靠近时逃跑

---

## 🗺️ 地图文件格式

地图使用 Java Properties 文件格式：

```properties
# 坐标格式: x,y=类型
# 类型说明:
# 0 = 墙壁
# 1 = 入口
# 2 = 出口
# 3 = 陷阱
# 4 = 敌人
# 5 = 钥匙
# 7 = 红心（生命恢复）
# 8 = 护盾（抵挡伤害）
# 9 = 狂暴药水（速度提升）
# 10 = 暗影陷阱（隐藏陷阱）
# 
# 注意: 道具(7,8,9)和暗影陷阱(10)会在每关自动随机生成
# 无需手动在地图中添加

Width=15
Height=15
0,0=0
0,1=1
14,14=2
7,7=5
...
```

---

## 🛠️ 开发者控制台命令

按 `Y` 键打开控制台，输入命令后按回车执行。

### 基础命令

| 命令 | 中文说明 | 功能描述 |
|------|----------|----------|
| `help` | 帮助 | 显示所有可用命令 |
| `heal` | 恢复满血 | 将血量恢复到100 |
| `god` | 无敌模式 | 将血量设置为9999 |

### 物品命令

| 命令 | 中文说明 | 功能描述 |
|------|----------|----------|
| `give key` | 给予钥匙 | 获得钥匙并开启出口 |
| `give shield` | 给予护盾 | 激活护盾，抵挡一次伤害 |
| `give berserk` | 给予狂暴药水 | 激活30秒速度提升 |
| `give life` | 给予生命 | 增加一条额外生命 |
| `give xp` | 给予经验 | 获得100点经验值 |

### 设置命令

| 命令 | 中文说明 | 功能描述 |
|------|----------|----------|
| `set score <数值>` | 设置分数 | 例如: `set score 1000` |
| `set lives <数值>` | 设置生命数 | 例如: `set lives 5` |
| `set health <数值>` | 设置血量 | 例如: `set health 100` |

### 游戏控制命令

| 命令 | 中文说明 | 功能描述 |
|------|----------|----------|
| `killall` | 清除敌人 | 移除地图上所有敌人 |
| `next` | 跳过关卡 | 直接进入下一关 |
| `reveal` | 显示陷阱 | 显示所有隐藏的暗影陷阱 |
| `clear` | 清除陷阱 | 移除地图上所有陷阱 |

### 传送和生成命令

| 命令 | 中文说明 | 功能描述 |
|------|----------|----------|
| `tp <x> <y>` | 传送 | 传送到指定坐标，例如: `tp 10 10` |
| `spawn heart` | 生成爱心 | 在玩家旁边生成一个爱心 |
| `spawn shield` | 生成护盾 | 在玩家旁边生成一个护盾 |
| `spawn berserk` | 生成药水 | 在玩家旁边生成一个狂暴药水 |

> **注意**: 控制台字体暂不支持中文显示，命令注释使用拼音标注

---

## 🏆 成就系统

成就定义在 `assets/achievements.json` 文件中：

```json
[
  {
    "id": "first_blood",
    "name": "First Blood",
    "description": "Kill your first enemy",
    "conditionType": "ENEMY_KILLED",
    "targetValue": 1
  },
  ...
]
```

---

## 💾 存档系统

游戏自动保存在 `savegame.json` 文件中，包含：
- 玩家位置
- 生命值和血量
- 分数
- 当前关卡
- 道具状态

---

## 🎨 UML 类图概述

```
                    ┌─────────────┐
                    │    Game     │
                    │ (libGDX)    │
                    └──────┬──────┘
                           │
                    ┌──────▼──────┐
                    │MazeRunnerGame│
                    └──────┬──────┘
                           │
        ┌──────────────────┼──────────────────┐
        │                  │                  │
┌───────▼───────┐  ┌───────▼───────┐  ┌───────▼───────┐
│  MenuScreen   │  │  GameScreen   │  │DialogueScreen │
└───────────────┘  └───────┬───────┘  └───────────────┘
                           │
                    ┌──────▼──────┐
                    │GameController│
                    └──────┬──────┘
                           │
        ┌──────────────────┼──────────────────┐
        │                  │                  │
┌───────▼───────┐  ┌───────▼───────┐  ┌───────▼───────┐
│    Player     │  │    Enemy      │  │  Collectible  │
│  (extends     │  │  (abstract)   │  │               │
│   Object)     │  └───────┬───────┘  └───────────────┘
└───────────────┘          │
                    ┌──────┴──────┐
                    │             │
            ┌───────▼───┐ ┌───────▼───┐
            │ChasingEnemy│ │PatrolEnemy│
            └───────────┘ └───────────┘
```

---

## ❓ 常见问题解答

### Q: 游戏无法启动？
A: 检查以下几点：
1. 确保 JDK 17+ 已安装
2. 确保 Working Directory 设置为 `assets` 文件夹
3. Windows/Linux 用户删除 `-XstartOnFirstThread` VM 选项

### Q: 找不到地图文件？
A: 确保 Working Directory 正确设置为 `assets` 文件夹

### Q: 游戏卡顿？
A: 尝试按 `O` 键缩小视角，减少渲染范围

### Q: 如何添加新关卡？
A: 在 `assets/maps/` 文件夹中创建新的 `.properties` 文件，按照上述格式编写

---

## 👥 团队成员

- [在此添加团队成员姓名]

---

## 📜 许可证

本项目仅用于 TUM FoP 课程学习目的。

---

## 🎉 祝你游戏愉快！

穿越迷宫，击败 Dottore，恢复月亮的光辉！🌙
