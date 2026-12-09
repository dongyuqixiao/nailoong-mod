# 项目进度基线（PROGRESS）

## 项目基本信息
- **目标版本**：Minecraft `1.21.1` + Fabric API（PCL2 测试环境：Fabric Loader `0.20.1` + Fabric API `0.116.19`）+ Yarn `1.21.1+build.3` + Java `21`
- **Mod ID / Java 包名**：`nailoong`（资源命名空间）/ `com.yuqixiaodong.nailong`（源码包路径）
- **GitHub 仓库**：`https://github.com/dongyuqixiao/nailoong-mod.git`（`main` 分支）
- **当前成品包**：`build/libs/nailoong-1.0.0.jar`

## 已完成内容（v1.0.0 基线）
- **物品**：`nailoong:nailoong_gem`（奶龙宝石 / Nailoong Gem，注册于 `ModItems.java`，已加入原版原材料创造栏）。
- **方块**：`nailoong:nailoong_block`（奶块 / Nai Block，位于 `ModBlocks.java`、`NailoongBlock.java`、`NailoongBlockItem.java`）：
  - **资产**：基于「奶蛙 NaiWa」四视图的 41 元素、128×128 UV 一体化 3D 模型（源文件 `models/nailoong_block.bbmodel` 与 `models/nailoong_block.png` 已于 commit `fb1ae08` 存档），已导出并校验零报错。
  - **机制**：`HorizontalFacingBlock` 放置时正面朝向玩家、`.nonOpaque()` + Cutout 渲染层、四向旋转 `VoxelShape`、铁镐级硬度（`strength(5.0f, 6.0f).requiresTool()`，已配 `tags/block/mineable/pickaxe.json` 与 `needs_iron_tool.json`）、加入建筑方块创造栏。
  - **数据包**：`loot_table` 破坏掉落自身；`recipe` 支持 9 颗奶龙宝石合成 1 个奶块，以及 1 个奶块无序拆回 9 颗奶龙宝石。
- **音效**（`ModSounds.java`、`sounds.json`，音频位于 `assets/nailoong/sounds/wow.ogg` 与 `nai_block_sound.ogg`）：
  - 放置奶块广播播放 `wow`（客户端同步标记可见，避免放置瞬间二次触发视野音效）；
  - 工作台合成取出奶块播放 `wow`（带按玩家与 tick 去重，防止 Shift 批量叠音）；
  - 挖掘奶块客户端循环播放 `nai_block_mining`（`NailoongMiningSoundInstance.java`），松手/移开准星/破坏/退出世界时立刻停止；
  - 玩家 9 格内无遮挡进入视野（5 tick 节流、点积 > 0.5、`world.raycast` 检测）首次看见奶块播放 `wow`，带 45 秒（900 ticks）全局冷却。

## 已完成内容（v1.1.0 开发中，分支 `feat/v1.1.0`）
- **专属创造模式物品栏**（任务 1，已通过构建与 `runClient` 实测）：`nailoong:nailoong_group`（奶龙模组 / Nailoong Mod，注册于 `item/ModItemGroups.java`，在 `Nailoong.java` 初始化），图标为 `nailoong_gem`，已收录 `nailoong_gem` 与 `nailoong_block`，并同时保留二者的原版创造栏位；已补全 `zh_cn.json` / `en_us.json` 翻译键 `itemgroup.nailoong.nailoong_group`。

## 关键文件索引
- **Java 源码（`src/main/java/com/yuqixiaodong/nailong/`）**：
  - `Nailoong.java`（主入口）、`NailoongClient.java`（Cutout 渲染、挖掘循环音与视野音效）
  - `item/ModItems.java`、`item/ModItemGroups.java`、`item/NailoongBlockItem.java`
  - `block/ModBlocks.java`、`block/NailoongBlock.java`
  - `sound/ModSounds.java`、`client/sound/NailoongMiningSoundInstance.java`
- **客户端资产（`src/main/resources/assets/nailoong/`）**：
  - `sounds.json`、`sounds/wow.ogg`、`sounds/nai_block_sound.ogg`
  - `blockstates/nailoong_block.json`、`models/block/nailoong_block.json`、`models/item/nailoong_block.json`、`models/item/nailoong_gem.json`
  - `textures/block/nailoong_block.png`、`textures/item/nailoong_gem.png`、`lang/zh_cn.json`、`lang/en_us.json`
- **数据包（`src/main/resources/data/`）**：
  - `minecraft/tags/block/mineable/pickaxe.json`、`minecraft/tags/block/needs_iron_tool.json`
  - `nailoong/loot_table/blocks/nailoong_block.json`、`nailoong/recipe/nailoong_block.json`、`nailoong/recipe/nailoong_gem_from_nailoong_block.json`
- **建模工程源文件**：`models/nailoong_block.bbmodel`、`models/nailoong_block.png`

## 当前待办（TODO）
- [x] v1.1.0 任务 1：新增专属创造模式物品栏 `nailoong:nailoong_group` 并完成 `runClient` 实测。
- [ ] v1.1.0 任务 2：新增奶龙矿石（`nailoong_ore`）与深板岩奶龙矿石（`deepslate_nailoong_ore`）及配套标签、模型/贴图、掉落表与熔炉/高炉配方。
- [ ] 将最新成品包放入 PCL2 实机测试并在版本完成后统一合并/推送至 GitHub。
