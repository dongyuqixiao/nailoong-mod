# 奶龙模组（Nailoong Mod）

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-brightgreen?style=flat-square)
![Mod Loader](https://img.shields.io/badge/Loader-Fabric-blue?style=flat-square)
![Version](https://img.shields.io/badge/Version-v2.1.0-orange?style=flat-square)
![Java](https://img.shields.io/badge/Java-21-red?style=flat-square)
![License](https://img.shields.io/badge/License-CC0--1.0-lightgrey?style=flat-square)

一个围绕「奶龙」主题打造的 Minecraft `1.21.1`（Fabric）生存进阶模组。从地下会“发声”的专属矿脉起步，经历两阶装备锻造、3D 立体晶透外观与「奶龙化」诅咒试炼，到与神秘商贩交易、迎战村庄袭击，最终孵化并培养属于你的高阶战宠伙伴。

---

## 核心玩法框架

### 1. 两阶矿石与装备进阶
- **阶梯式采集线**：探索主世界地下的**奶蛋矿**与**奶龙宝石矿**（具备特色音效交互），经由一阶「奶蛋装备」解锁专属开采权限，并通过锻造台与特色容器方块进阶至二阶「奶龙宝石装备」。
- **3D 晶体外观与套装共鸣**：穿齐整套奶龙宝石盔甲可激活常驻强力增益、工具共鸣以及定制 3D 琥珀晶体立体外观与第一人称晶体手臂。

### 2. 「奶龙化」诅咒与反制体系
- **力量与代价并存**：持续穿戴全套奶龙宝石盔甲将不断累积「奶龙化」同化进度，逐步压栈无法用牛奶清除的负面诅咒，直至触发终极同化处决。
- **生态探索与抗同化手段**：挑战模组专属生物（奶娃、奶蛙等），配合强力补给食物「黄桃」与三阶**抗同化药剂**，在风险与收益之间建立完整的生存循环。

### 3. 豆奶交易与专属袭击战
- **成长型商贩「豆奶」**：内置 5 级阶梯式货单与趣味「开赌」免单机制，贯穿模组资源流转、药剂补给与高阶道具获取。
- **村庄袭击挑战**：使用专属道具触发高强度奶龙袭击波次，守护豆奶并赢取丰厚战利品。

### 4. 奶狗战宠与 3D 孵化系统
- **3×3 仪式孵化**：从高阶豆奶交易中获得 3D 奶狗孵化蛋，搭建专属奶块底座完成孵化并驯服。
- **战术副坦与移动仓库**：支持「跟随 / 警戒巡逻 / 坐下」三模式切换、护主嘲讽控场、友军免伤、27 格随身储物，以及阵亡自动打包为防火防爆休眠蛋的安全复活机制。

---

## 环境要求与安装

### 前置依赖
- **Minecraft**：`1.21.1`
- **Fabric Loader**：`>= 0.20.1`
- **Fabric API**：推荐 `0.116.19+1.21.1`（或兼容的 1.21.1 版本）
- **Java**：`Java 21` 及以上

### 安装步骤
1. 前往 [Releases](https://github.com/dongyuqixiao/nailoong-mod/releases) 页面下载最新主程序（如 `nailoong-2.1.0.jar`）。
2. 将 `.jar` 文件放入 `.minecraft/mods` 目录即可启动游戏。

---

## 本地源码构建

需提前安装 **JDK 21**，在仓库根目录执行：

```bash
# Windows (PowerShell / CMD)
.\gradlew.bat build

# Linux / macOS
./gradlew build
```

构建成品位于 `build/libs/nailoong-<version>.jar`。

---

## 后续路线图（v2.2.0+）

- **探索与 Boss 挑战**：解锁豆奶 Lv.5 遗迹探险地图，实装专属结构与中期小 Boss 战。
- **战宠觉醒进阶**：开放奶狗多阶段觉醒成长路线，拓展战斗协同与外观变化。

---

## 开源协议（License）

本项目基于 [CC0-1.0](LICENSE) 协议开源。
