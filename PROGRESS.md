# 项目进度基线（PROGRESS）

## 项目基本信息
- **目标版本**：Minecraft `1.21.1` + Fabric API（PCL2 测试环境：Fabric Loader `0.20.1` + Fabric API `0.116.19`）+ Yarn `1.21.1+build.3` + Java `21`
- **Mod ID / Java 包名**：`nailoong`（资源命名空间）/ `com.yuqixiaodong.nailong`（源码包路径）
- **GitHub 仓库**：`https://github.com/dongyuqixiao/nailoong-mod.git`（`main` 分支）
- **当前成品包**：`build/libs/nailoong-2.1.0.jar`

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

## 已完成内容（v1.1.0 基线）
- **专属创造模式物品栏**（任务 1，已通过构建与 `runClient` 实测）：`nailoong:nailoong_group`（奶龙模组 / Nailoong Mod，注册于 `item/ModItemGroups.java`，在 `Nailoong.java` 初始化），图标为 `nailoong_gem`，已收录 `nailoong_gem`、`nailoong_egg`、`yellow_peach`、`nailoong_block`、`nailoong_ore`、`deepslate_nailoong_ore`、`nailoong_chunks`，并保留各自原版创造栏位；已补全 `zh_cn.json` / `en_us.json` 翻译键 `itemgroup.nailoong.nailoong_group`。
- **奶龙矿石、深板岩奶龙矿石、奶蛋与矿石视野音效**（任务 2，已通过构建与 `runClient` 实测）：
  - **物品**：`nailoong:nailoong_egg`（奶蛋 / Nai Egg，注册于 `ModItems.java`，加入专属栏与原版原材料栏）；由 `models/nailoong_egg_src.jpg` 去白底导出为 256×256 透明 PNG `textures/item/nailoong_egg.png` 并配 `models/item/nailoong_egg.json`。
  - **方块**：`nailoong:nailoong_ore`（奶龙矿石，石头音效、`strength(3.0f, 3.0f).requiresTool()`）与 `nailoong:deepslate_nailoong_ore`（深板岩奶龙矿石，深板岩音效、`strength(4.5f, 3.0f).requiresTool()`），使用 `NailoongOreBlock.java`（继承普通 `Block`，挖掘不直接掉经验，附客户端放置回调），已加入专属栏、原版自然方块栏及 `mineable/pickaxe.json` / `needs_iron_tool.json`，并配套 blockstates、模型与 16×16 占位贴图。
  - **掉落表与烧炼配方**：`loot_table/blocks/nailoong_ore.json` 与 `deepslate_nailoong_ore.json` 采用 1.21.1 组件谓词判断精准采集（掉自身），非精准采集掉落 `1~2` 个 `nailoong:nailoong_egg`（支持 `fortune` 与 `explosion_decay`）；`recipe/` 下配备奶蛋与两种矿石的熔炉/高炉共 6 个烧炼配方（统一输出 `nailoong:nailoong_gem`、1.0 经验、`result.id` 格式）。
  - **矿石视野音效 `en`**：`sounds/en.ogg`（单声道 Ogg Vorbis）注册于 `ModSounds.EN`、`sounds.json` 与双语字幕；`NailoongClient.java` 重构为单次 5 tick 扫描同时检测奶块与两种矿石，矿石独立维护已见位置集合与 45 秒（900 ticks）冷却，同矿脉批量标记防叠音，手动放置矿石时通过回调即时标记防误触。
- **主世界三层地下矿石自然生成**（任务 3，已通过构建与新建世界实测）：
  - **矿脉蓝图（`data/nailoong/worldgen/configured_feature/`）**：`nailoong_ore.json`（`size = 9`）与 `nailoong_ore_small.json`（`size = 4`），均为 `minecraft:ore`、`discard_chance_on_air_exposure = 0.0`，分别替换 `stone_ore_replaceables` → `nailoong:nailoong_ore` 与 `deepslate_ore_replaceables` → `nailoong:deepslate_nailoong_ore`。
  - **三层投放规则（`data/nailoong/worldgen/placed_feature/`）**：`nailoong_ore_upper.json`（`count = 90`，`trapezoid` `Y = 64 ~ 384`）、`nailoong_ore_middle.json`（`count = 13`，`trapezoid` `Y = -48 ~ 72`）、`nailoong_ore_small.json`（`count = 14`，`uniform` `Y = -64 ~ 128`）。
  - **生物群系注入**：新增 `world/ModWorldGeneration.java` 通过 `BiomeModifications.addFeature(BiomeSelectors.foundInOverworld(), GenerationStep.Feature.UNDERGROUND_ORES, ...)` 注入上述 3 个特征，并在 `Nailoong.java` 初始化。
- **食物「黄桃」**（任务 4 批次 4A，已通过构建与 `runClient` 实测）：
  - **物品与食物属性**：`nailoong:yellow_peach`（黄桃 / Yellow Peach，注册于 `ModItems.java`，加入专属栏 `nailoong_group` 与原版食物栏 `ItemGroups.FOOD_AND_DRINK`），配置 `FoodComponent`：恢复 4 点饥饿值、饱和度系数 `0.6f`、`.snack()`、`.alwaysEdible()`，食用后 100% 赋予 15 秒生命恢复 III（`300 ticks, amplifier=2`）、60 秒抗性提升 II（`1200 ticks, amplifier=1`）、120 秒伤害吸收 IV（`2400 ticks, amplifier=3`）。
  - **贴图与模型**：由 `models/yellow_peach_src.jpg` 去白底并清除底部投影后导出为 256×256 透明 PNG（`textures/item/yellow_peach.png`），配 `models/item/yellow_peach.json` 及中英文翻译。
- **方块「奶龙尸块」核心机制**（任务 4 批次 4B，已完成代码、占位资源与构建校验）：
  - **方块与状态**：`nailoong:nailoong_chunks`（奶龙尸块 / Nailoong Chunks，注册于 `ModBlocks.java`，`NailoongChunksBlock.java` 继承 `HorizontalFacingBlock` 并实现 `getCodec()`），玻璃音效、`strength(0.6f)`、`.nonOpaque()` + Cutout 渲染层，加入专属栏 `nailoong_group` 与原版功能方块栏 `ItemGroups.FUNCTIONAL`；状态属性同时注册 `FACING` 与 `IntProperty REMAINING`（`1..5`，默认与放置为 `5`）。
  - **右键交互与弹出**：重写 1.21.1 `onUse`，服务端在 `pos.y + 0.85` 弹出 `ModItems.YELLOW_PEACH` 的 `ItemEntity`（带轻微向上初速度、`10 ticks` 拾取延迟与弹出音效），`remaining > 1` 时递减，`remaining == 1` 时移除方块并播放玻璃轻碎结束音效。
  - **防刷掉落表与合成表**：`loot_table/blocks/nailoong_chunks.json` 在 `remaining == 5` 时掉落方块自身、`remaining == 1~4` 时掉落对应数量的 `nailoong:yellow_peach`；`recipe/nailoong_chunks.json` 配置 3×3 有序合成（`DID` / `GNG` / `GNG`，即钻-铁-钻 / 玻-奶块-玻 / 玻-奶块-玻，输出 `result.id`）。
  - **机制与模型说明**：批次 4B 阶段已先完成 `blockstates/nailoong_chunks.json`（`multipart` 仅按 `facing` 四向旋转）与占位资源；精细 3D 建模参考图存档于 `models/nailoong_chunks_views.jpg`。
- **方块「奶龙尸块」3D 玻璃罐模型与 Translucent 半透明渲染**（任务 4 批次 4C，已完成构建校验与 `runClient` 实测）：
  - **精细 3D 模型与 256×256 贴图集**：基于 `models/nailoong_chunks_views.jpg` 制作的 112 元素、177 声明面、4 分组（`lid`、`glass_shell`、`peaches`、`front_label`）八角玻璃罐模型（源文件存档于 `models/nailoong_chunks.bbmodel` 与 `models/nailoong_chunks.png`，正式资产导出至 `assets/nailoong/models/block/nailoong_chunks.json` 与 `assets/nailoong/textures/block/nailoong_chunks.png`）；正面 3 段外凸贴合圆形标签与盖顶黑色 `乐:)` 采用硬边二值圆形裁剪（`alpha` 仅 `0/255`），玻璃外壁仅导出朝外面，内部多层金黄黄桃果肉与糖水核心严格内缩防 Z-fighting，并配置完整 `display` 变换与正常 `particle` 采样纹理。
  - **渲染层与精确碰撞箱**：`NailoongClient.java` 将 `ModBlocks.NAILOONG_CHUNKS` 渲染层升级为 `RenderLayer.getTranslucent()`；`NailoongChunksBlock.java` 更新为贴合底座、下弧、鼓肚、上肩、瓶颈与罐盖外轮廓的 6 段联合 `VoxelShape`。

## 已完成内容（v1.2.0 基线，已正式发布：涵盖批次 1A / 1B / 1C / 2 / 3 / 4A / 4B）
- **批次 1A：补录 Skills、资源与数据重构、矿石改名与硬度调整**（已完成构建与 `runClient` 实测验收）：
  - **规范补录**：在 `RULES.md` 末尾新增 `## 工作区已安装的反重力 Skills` 章节，登记 `minecraft-modeling-item` 路径、定位与 1.21.1 离线审计命令。
  - **新增物品「奶蛋原体」**：注册 `nailoong:raw_nailoong_egg`（奶蛋原体 / Raw Nai Egg），复制沿用原 `nailoong_gem.png` 贴图至 `textures/item/raw_nailoong_egg.png` 并配 `models/item/raw_nailoong_egg.json`，加入专属栏 `nailoong_group` 与原版原材料栏 `ItemGroups.INGREDIENTS`。
  - **奶蛋接管原宝石合成与烧炼职责**：9 颗 `nailoong:nailoong_egg` ↔ 1 个 `nailoong:nailoong_block` 互转（`nailoong_block.json` 与 `nailoong_egg_from_nailoong_block.json`）；`raw_nailoong_egg` 与两种矿石的熔炉/高炉 6 份烧炼配方统一产出 `nailoong:nailoong_egg`；清理删除全部 7 份旧 `nailoong_gem_from_*` 配方防止冲突。
  - **矿石改名、硬度调整与掉落表更新**：保持 `nailoong:nailoong_ore` 与 `nailoong:deepslate_nailoong_ore` ID 与铁镐级挖掘要求不变，中英文译名改为「普通奶蛋矿 / Nai Egg Ore」与「深板岩奶蛋矿 / Deepslate Nai Egg Ore」（同步更新 `sounds.nailoong.en` 字幕为「奶蛋矿：En / Nai Egg Ore: En」）；硬度调整为 `strength(4.0f, 3.0f)` 与 `strength(5.5f, 3.0f)`；掉落表非精准采集改为掉落 `1~2` 个 `nailoong:raw_nailoong_egg`（保留精准采集掉自身、时运与防爆衰减）。
- **批次 1B：双奶蛋矿 3D 建模与渲染适配**（已完成构建与 `runClient` 实测验收）：
  - **双变体 3D 模型与 64×64 硬边图集**：依据 `models/奶蛋矿.jpg`（B 方案，岩石基座 + 7 层略胖像素金蛋）制作普通奶蛋矿与深板岩奶蛋矿 15 元素、76 声明面模型（共用几何与 UV 布局、仅替换石头/深板岩基座象限），源文件存档于 `models/nailoong_ore.bbmodel`、`models/nailoong_ore.png`、`models/deepslate_nailoong_ore.bbmodel`、`models/deepslate_nailoong_ore.png`，正式资产导出至 `models/block/` 与 `textures/block/`（均显式配置 `gui_light: "side"`、`particle` 与完整 `display` 变换）；4 份 `audit_model.py --profile java-legacy` 静态审计全部零错误且 `dependencies_complete: true`。
  - **渲染与碰撞箱适配**：`ModBlocks.java` 为两种矿石补加 `.nonOpaque()` 防止地下相邻岩壁面剔除透视；`NailoongClient.java` 注册 `RenderLayer.getCutout()`；`NailoongOreBlock.java` 新增贴合基座与蛋体轮廓且完全包覆中心 `(8,8,8)` 的 5 段组合 `VoxelShape`，保障 `en` 视野射线检测稳定命中。
- **批次 1C：奶龙宝石 3D 立体物品建模与动态流光精修**（已完成构建与 `runClient` 实测验收）：
  - **双层通透 3D 物品模型**：依据 `models/奶龙宝石.jpg` 将 `nailoong:nailoong_gem`（`models/item/nailoong_gem.json`）升级为 16 元素、71 声明面的独立 3D 立体物品模型（移除 `minecraft:item/generated` 父级）：最前排 2 个内发光不透明双晶核（`gem_core`，绕 `[8,8,8]` Z 轴旋转 `45°`，显式 `"shade": false`）+ 中间 9 个菲涅尔微透明外切面（`gem_body`，Z 轴 `45°`）+ 最后排 5 个不透明立体五官（`gem_face`，`0°` 眼眶/微凸翠绿虹膜/微笑薄片），显式配置 `"gui_light": "side"`、`texture_size: [128, 128]`、UV 精确 `÷ 8` 映射及完整 8 槽位 `display` 变换。
  - **动态流光图集与存档**：正式贴图 `textures/item/nailoong_gem.png` 升级为 9 帧 `128×1152` 垂直动画长图，配套 `textures/item/nailoong_gem.png.mcmeta`（首帧静置 50 ticks、1~8 帧每帧 2 ticks 完成白金斜向流光掠过晶体切面，总周期 66 ticks 且全程避开五官）；单帧 `128×128` 源工程与贴图存档于 `models/nailoong_gem.bbmodel` 与 `models/nailoong_gem.png`；两份 `audit_model.py --profile java-legacy` 静态审计均零错误、`dependencies_complete: true` 且通过 `.mcmeta` 帧校验。
- **批次 2：一阶「奶蛋」全套 9 件装备 + 奶龙尸块配方调整**（已完成构建与 `runClient` 实测验收）：
  - **一阶装备与数值基线**：新增 `ModTags.java`、`ModToolMaterials.NAILOONG_EGG`（耐久 650、挖速 7.0f、伤害加成 2.5f、附魔 15、斧攻速 `-3.05f`）与 `ModArmorMaterials.NAILOONG_EGG`（防御 靴 2 / 腿 6 / 胸 7 / 头 2、韧性 1.0f、附魔 12、耐久倍率 22、铁甲穿戴音效）；修复材料均采用 `Suppliers.memoize` 延迟求值指向 `ModBlocks.NAILOONG_BLOCK`；`Nailoong.java` 确保 `ModArmorMaterials` 先于 `ModItems` 初始化；全部 9 件装备（5 工具 + 4 盔甲）收录至 `nailoong_group` 与原版 `TOOLS`/`COMBAT` 创造栏。
  - **1.21.1 标签与合成配方**：新增独立方块黑名单标签 `nailoong:incorrect_for_nailoong_egg_tool`（仅 `#minecraft:needs_diamond_tool`，为批次 3 隔离宝石矿开采预留）、10 份原版物品附魔与纹饰标签（`swords`/`pickaxes`/`axes`/`shovels`/`hoes`/`head_armor`/`chest_armor`/`leg_armor`/`foot_armor`/`trimmable_armor`，均显式 `"replace": false`）以及 9 份有序工作台配方（胸甲/护腿/镐指定格位使用 `nailoong:nailoong_block`）；同步将 `recipe/nailoong_chunks.json` 顶行正中原料由铁锭替换为 `nailoong:nailoong_gem`。
  - **模型、贴图与译名**：配齐 9 份物品模型（5 `item/handheld` + 4 `item/generated`）、9 张 16×16 暖金像素图标、2 张 64×32 标准盔甲穿戴层贴图（`textures/models/armor/nailoong_egg_layer_1/2.png`）与双语译名。
- **批次 3：稀有「奶龙宝石矿」双变体 + 晶莹 3D 雕像 + 独家开采锁 + 奶蛋矿满方块性能优化**（已完成构建与 `runClient` 实测验收）：
  - **双宝石矿方块与晶莹 3D 模型**：新增 `nailoong:nailoong_gem_ore`（奶龙宝石矿 / Nai Gem Ore，`strength(5.0f, 6.0f)`）与 `nailoong:deepslate_nailoong_gem_ore`（深板岩奶龙宝石矿 / Deepslate Nai Gem Ore，`strength(6.5f, 6.0f)`），注册至专属栏 `nailoong_group` 与 `ItemGroups.NATURAL`；`NailoongGemOreBlock` 继承 `HorizontalFacingBlock` 并实现 `getCodec()` 及 5 段包覆 `(8,8,8)` 四向旋转 `VoxelShape`。依据 `models/奶龙宝石矿.jpg` 制作 33 元素、169 声明面的 3D 琥珀晶体奶龙雕像（源文件存档于 `models/nailoong_gem_ore.{bbmodel,png}` 与 `models/deepslate_nailoong_gem_ore.{bbmodel,png}`，注册 `RenderLayer.getTranslucent()`；按 `rock_base` → `"shade": false` 内发光晶核/欧泊肚皮 → 剔除内部贴合面的菲涅尔微透明 `amber_shell` → 不透明五官与爪趾顺序导出，`rock_bottom` 补齐 `"cullface": "down"`，`audit_model.py --profile java-legacy` 全 4 份零报错）。
  - **独家开采锁、掉落表与仿钻石自然生成**：新增方块标签 `nailoong:needs_nailoong_egg_tool` 追加进全部 6 档原版 `incorrect_for_{wooden,stone,iron,gold,diamond,netherite}_tool`（均显式 `"replace": false`，严禁加入 `needs_diamond_tool`）并收录进 `mineable/pickaxe.json`，实现仅奶蛋镐（及后续二阶宝石镐）可挖掘；掉落表精准采集掉自身，普通挖掘基础掉落 `1~2` 个 `nailoong:nailoong_gem` 并支持 `fortune` 与 `explosion_decay`。新增仿 1.21.1 钻石稀有度三层地下自然生成（`nailoong_gem_ore_{small,buried,large}`，`trapezoid` `above_bottom: -80..80`，仅替换 `stone_ore_replaceables` 与 `deepslate_ore_replaceables`，不顶掉原版钻石）。
  - **宝石视野音效与奶块挖掘音效复用**：`wow!.ogg` 无损重命名为单声道 `wow_gem.ogg` 并注册 `ModSounds.WOW_GEM` 与双语字幕；`NailoongClient.java` 扩展第 3 条独立视野频道（`seenGemOrePositions`、900 ticks / 45 秒冷却、同矿脉去重、切世界/退服清空与放置回调防误触），并在 `getBreakingNailoongBlockPos` 接入双宝石矿复用 `ModSounds.NAI_BLOCK_MINING` 循环挖掘音效。
  - **实测性能与视觉调整**：双奶蛋矿恢复标准不透明满方块（移除 `ModBlocks` 中的 `.nonOpaque()`、`NailoongClient` 中的 `Cutout` 注册及自定义 `VoxelShape`，保留放置回调与 `en` 视野音效，根治旁观透视与区块渲染卡顿）；模型恢复 `minecraft:block/cube_all`，贴图替换为基于 `models/奶蛋矿（2）.jpg` 居中 `1:1` 裁剪 LANCZOS 缩放的 `128×128` 全不透明奶龙正脸图（深板岩版压暗约 10% 并叠加 5px 暗灰硬边边框）；原 3D 奶蛋矿石源工程无损归档至 `models/archive/nailoong_ore.{bbmodel,png}`（移除旧 `deepslate_nailoong_ore.{bbmodel,png}`）；双奶蛋矿世界生成整体下调约 30%（`upper` `count` `90→72`、`middle` `13→10`、`small` `14→10`，`nailoong_ore` `size` `9→8`，且 `nailoong_ore` 与 `nailoong_ore_small` 均设 `discard_chance_on_air_exposure: 0.2`）。
- **批次 4A：二阶「奶龙宝石」全套 9 件中期装备、锻造升级、套装共鸣与「奶龙化」完整机制**（已完成构建与 `runClient` 实测验收）：
  - **二阶装备与锻造升级**：新增 `ModToolMaterials.NAILOONG_GEM`（耐久 `1800`、挖速 `8.5f`、伤害加成 `3.5f`、附魔值 `14`、空黑名单 `nailoong:incorrect_for_nailoong_gem_tool` 可挖黑曜石与双宝石矿）与 `ModArmorMaterials.NAILOONG_GEM`（防御 靴 3 / 腿 6 / 胸 8 / 头 3 总计 20、韧性 `2.5f`、击退抗性 `0.05f`、附魔值 `15`、耐久倍率 `35`、钻石甲音效、修复材料 `nailoong:nailoong_gem`、过渡层 `Nailoong.id("nailoong_gem")`）；注册 9 件装备（剑 `7.5/1.6`、镐 `5.5/1.2`、斧 `9.5/1.0`、锹 `6.0/1.0`、锄 `1.0/4.0` 与 4 件盔甲），归入 `nailoong_group` 与原版 `TOOLS`/`COMBAT`；补齐 9 份 `minecraft:smithing_transform` 锻造配方（`nailoong:nailoong_chunks` 模板 + `nailoong_egg_*` 基底 + `nailoong:nailoong_gem` 材料，`result.id` 格式）、10 份原版物品附魔/纹饰标签（`replace: false`）、9 张 16×16 晶耀图标与 2 张 64×32 过渡穿戴层贴图。
  - **动态 Tooltip、激活与工具共鸣**：`NailoongClient.java` 侧安全注册 `ItemTooltipCallback.EVENT` 按本地玩家穿齐状态实时切换 4 盔甲与 5 工具双语备注；服务端穿齐 4 件激活自动附加 `minecraft:binding_curse`（动态注册表安全读取）与 `DataComponentTypes.UNBREAKABLE`，持续赋予常驻 4 Buff（夜视 `>= 320 ticks` 防闪烁、抗性提升 II、抗火、速度 I）及 5 工具主手共鸣（剑→力量 I、镐/斧/锹→急迫 I、锄→饱和 I 切走约 1 秒自然消退）。
  - **「奶龙化」LIFO 诅咒系统、灵魂绑定与 OP 调试指令**：基于 Fabric Data Attachment（`ModAttachments.java` / `AssimilationData.java`）持久化 `assimilationTicks`、`curseStack` 与 `assimilatedDeath`；`NailoongAssimilationManager.java` 通过 `canAdvanceAssimilation` 仅在生存/冒险存活且穿齐 4 件时累加计时，每满 5 分钟（`6000 ticks`）从 8 选 1 负面池随机压栈 1 项并推送渐进式 ActionBar 提示，独立于着甲每 tick 维持 `curseStack` 抗牛奶（`POISON` `<= 24 ticks` 续至 `200 ticks` 防停摆，`NAUSEA`/`DARKNESS` `<= 100 ticks` 续至 `260 ticks` 防闪烁），预留 `reduceAssimilationTicks` LIFO 回滚接口；新增 `PlayerEntityMixin.java`（挂载至 `nailoong.mixins.json`）配合 `ServerPlayerEvents.COPY_FROM` 实现常规死亡灵魂绑定 4 件宝石盔甲不掉落且保留负面栈防逃课；累计 25 分钟（第 5 层）触发 `nailoong:nailoong_assimilation`（全 4 份 `bypasses_*` 标签 `replace: false`）处决 + `NAI_BLOCK_MINING` 大笑音效 + 剥离 `binding_curse`（`keepInventory` 下退回背包防重绑死循环），精准显示 `你被奶龙同化了。 / You have been assimilated by Nailoong.` 并于复活清空状态；新增 OP 调试指令 `/nailoong_assimilation status|add|reduce|reset`。（注：此为 v1.2.0 初版数值，后于 v1.3.0 调优为 4 分钟/层、20 分钟处决）
- **批次 4B：二阶奶龙宝石盔甲分部位 3D 琥珀晶体奶龙渲染与第一人称晶体手臂**（已完成构建与 `runClient` 实测验收）：
  - **分部位 3D 晶体模型**：新增 `client/model/NaiGemArmorModel.java`（`256×256` UV 空间），依据 `models/奶龙宝石矿.jpg` 三视图整体塑形约 31.5 单位高的胖梨形晶体奶龙并切片至 4 个盔甲槽位：圆润水滴锥形头（`HEAD`，含微斜椭圆翡翠宝石眼与极细平滑单弧线微笑 `‿`）、大面积凸起珠光乳白欧泊肚皮与溜肩弯曲护腹双臂（`CHEST`，并独立配置不带外移偏移的居中第一人称手臂 `fp_right_arm_*` / `fp_left_arm_*`）、短小圆锥尾与明显外分短粗小腿（`LEGS`）及外八三趾深焦糖蹼爪脚掌（`FEET`）。
  - **双 Pass 晶体渲染器**：新增 `client/render/NaiGemArmorRenderer.java`（并在 `NailoongClient.java` 注册 `EntityModelLayerRegistry` 与 `ArmorRenderer`），首次渲染惰性烘焙模型；`render` 与 `renderFirstPersonArm` 均严格采用单Pass顺序获取 `VertexConsumer`（先 `EntityCutoutNoCull` 内层后 `EntityTranslucentCull` 外壳），彻底规避原版 `BufferBuilder` fallback 冲突；内层隔离附魔紫光且发光金晶核全亮、欧泊肚皮经 `boostOpalLight` 最低亮度抬升防阴影发灰，外壳统一承载 `ItemRenderer.getArmorGlintConsumer` 附魔流光。
  - **防穿模隐藏与第一人称晶体爪**：新增客户端 Mixin `mixin/PlayerEntityRendererMixin.java`（挂载于 `nailoong.mixins.json` 的 `"client"` 数组），按穿戴槽位精确隐藏玩家对应肢体与外层皮肤，单穿护腿或靴子时保留原版腿脚防悬空断节（仅同时穿腿与靴时隐藏原版双腿）；穿戴奶龙宝石胸甲时在 `renderArm` 替换第一人称空手手臂为晶体奶龙爪（保留附魔光效判定）。
  - **`256×256` 高清双分离贴图**：新增 `textures/models/armor/nailoong_gem_armor_inner.png`（不透明晶核/珠光欧泊/深焦糖爪脚 + `0/255` 二值裁切翡翠双眼与微笑）与 `nailoong_gem_armor_shell.png`（蜂蜜金与暖琥珀菱形多切面晶体外壳，`alpha ≈ 174..222`），彻底消除 mipmap 渗色与矩形深棕横纹。
- **发布、文档与 CI 收尾**：`v1.2.0` 已打 Tag 并发布 GitHub Release（`d6fe27e`）；`README.md` 已重写为面向玩家的纯中文文档（`472c83a`）；`.github/workflows/build.yml` 已修正 JDK 21、接入 `gradle/actions/setup-gradle@v4` 缓存与 Google Maven Central 镜像绕开 429 限流并验证构建全绿（`286625b`）。

## 已完成基线（v2.0.0，已发布）
- **版本封板说明**：原 v1.3.0 批次 1~4 合并定版，正式作为 **v2.0.0** 大版本发布。
- **批次 1：底层同化扩展 + 状态栏「回归主的怀抱」彩色动效 + 6 件新物品与配方**（已完成构建与 `runClient` 实测验收）：
  - **底层同化精简与兼容**：负面池移除 `StatusEffects.GLOWING` 精简为 7 选 1；`AssimilationData` 扩展 `freezeTicks`（`optionalFieldOf("freeze_ticks", 0)` 向后兼容 v1.2.0 老存档）并在构造器静默清洗残留 `minecraft:glowing`。
  - **冷却冻结与防逃课接口**：`NailoongAssimilationManager` 新增服务端内存态 `50 ticks`（2.5 秒）全局近战普攻 ICD（附断线/停服自动清理）、`applyFreezeTicks`（`Math.max` 保底刷新）、`setFreezeTicks` 与公共侵蚀入口 `addAssimilationTicks(...)`；穿齐二阶甲且未冻结时复用跨阶段压栈与处决判定，未穿齐时叠加 15 秒「奶气侵染」满 3 层引爆 `6.0f` 魔法伤害 + 2 秒缓慢 II + 提示音与 ActionBar 提示。
  - **状态栏效果与流光循环动效**：`effect/ModStatusEffects.java` 注册 `return_to_master`（回归主的怀抱 / `Master's Embrace`）、`dounai_raid_omen`（袭击前兆）与 `nai_taint`（奶气侵染）；「回归主的怀抱」实时同步等级 `I~V` 与距 20 分钟处决倒计时（抗牛奶、降级/减时先移除再添加）；客户端新增 `ReturnToMasterEffectRenderer` / `ReturnToMasterTooltipComponent` 与 `"client"` 数组挂载的 `AbstractInventoryScreenMixin` / `DrawContextInvoker`，同时接管展开栏与窄屏悬停 Tooltip，呈现柔和虹彩流光 + `3.6s` 四拍左→右浮现/定格/消散循环动画。
  - **6 件新物品、配方与调试指令**：新增 `AntiAssimilationPotionItem`（一/二/三阶抗同化药剂，分别 `-1.5 / -5 / -10 分钟` 且三阶附 `3 分钟` 冻结，独立 CD `8s / 12s / 25s`、不返还空瓶）、`nailoong_gem_shard`（奶龙宝石碎块）、`RaidTriggerDrinkItem`（袭击触发饮品，挂 10 分钟 `dounai_raid_omen` 并返还 1 个玻璃瓶）与 `LetsGambleItem`（让我们开赌吧，带附魔微光）；补齐 3 份 `recipe/` 配方、`16×16` 物品贴图、`18×18` 效果图标与双语译名；`/nailoong_assimilation` 扩展显示冻结秒数并新增 `freeze <seconds>` 与 `erode <seconds> melee|skill`。
- **批次 2：新生物「奶娃」与「奶蛙」+ 全链路平衡调优**（已完成构建与 `runClient` 实测验收）：
  - **彩蛋备注与袭击/同化接口扩展**：`LetsGambleItem` 补全斜体金色豆奶保护彩蛋备注（`tooltip.nailoong.lets_gamble.flavor`）；新增 `entity/RaidParticipant.java` 袭击成员接口（`DataTracker` + NBT `"NailoongRaidMember"` / `"NailoongRaidId"`，设为袭击成员自动 `setPersistent()`）；`NailoongAssimilationManager` 新增 `DOUBLE_RATE_UNTIL_TICK`（`Math.max` 刷新 5 秒 `2x` 同化流速防叠乘）及同化处决死亡位置爆发金色粒子原地生成 1 只非持久化敌对 `NaiWaEntity`。
  - **普通怪「奶娃（`nailoong:nai_kid`）」与奶泡弹幕**：`0.72×1.02` 碰撞箱（24 HP、`0.26` 移速、`4.0` 攻、`2.0` 甲），依据 `models/奶娃三视图.jpg` 制作 `128×128` 淡奶油黄豆豆体 `NaiKidModel` 与 `NaiKidRenderer`；实现仿僵尸猪灵 24 格群体愤怒广播与贴脸交火持续刷新 `angerTime = 500`、统一 `isFriendlyTo(player)` 互斥校验（修复 `isAngryAt` 重载陷阱，非袭击成员面对穿齐二阶甲未激怒玩家友好停留播 `wow` 且贴身零伤零技能）；配备基础奶拳（20% `+4s` 走普攻 ICD）、馋桃冲锋（`1.35x` 加速削吸收盾并自回 4 血）、奶音起哄（≥3 只共享 12s CD，加移速 I 并使敌对玩家 5s `2x` 同化）与 `MilkBubbleEntity` 吐奶泡（2.0 伤 + 2s 缓慢 I）；注册主世界僵尸群系自然刷新（权重 `55`、组 `1~3`）与 1.21.1 掉落表（15% 一阶药剂受抢夺加成 + 15% 奶蛋原体）。
  - **精英怪「奶蛙（`nailoong:nai_wa`）」**：`0.96×1.95` 碰撞箱（110 HP、`0.24` 移速、`8.0` 攻、`6.0` 甲、`0.65` 抗击退），**严禁野外自然刷新**；直接复用 `models/nailoong_block.bbmodel` 41 元素放大 `1.95x` 重构 `NaiWaModel` 可动梨形骨骼（独立 `belly_dome`、肩驱双臂、髋驱双腿与外八焦糖蹼足），配套无重叠同 UV `256×256` 三表情零闪烁切换（`nai_wa` 微笑 / `nai_wa_angry` 半血愤怒 / `nai_wa_laugh` 眯眼张口露齿大笑）；从 `models/奶蛙大笑.mp4` 提取单声道 `nai_wa_laugh.ogg` 并实现客户端跟踪 `NaiWaLaughSoundInstance`；实现互斥技能机：重掌（45% `+12s`）、魔音呱鸣（14s CD，1.2s 鼓肚蓄力 7.5 格音波环 `+8s` + `4.0f` 魔伤，举盾减半 `+4s` 且免伤）、5 秒持续大笑（每秒施加缓慢 II + `+4s` 同化 + `1.5f` 魔伤并自回 `2.0f` 血；近战有效伤害立刻打断进 15t 僵直并瞬间停声，远程严禁打断）、长舌拉扯（10s CD，6.5~15 格拉扯 + `2.0f`）、半血蛙跳泰山压顶（`11.0f` 震地击飞含奶娃，扑空进入 `46 ticks / 2.3s` 前扑趴地硬直）与奶块认亲彩蛋；掉落保底 1 瓶二阶药剂（抢夺额外 `0%/15%/30%/45%`）+ 保底 1 个碎块（抢夺每级 `+30%`）。
  - **v1.3.0 全链路平衡调优**：同化周期调为 **4 分钟/层（4800t）、20 分钟（24000t）处决**；二阶宝石甲常驻抗性下调为 **抗性提升 I**；一/二/三阶抗同化药剂调为 `-1 / -4 / -8 分钟` 且三阶提供 `2.5 分钟`（3000t）**自然暂停 + 外部侵蚀减半（`APPLIED_HALVED_BY_FREEZE`）**；袭击触发饮品配方调为 `1 玻璃瓶 + 2 奶块 + 1 铁锭`；同步更新双语提示与 `docs/v1.3.0_plan.md`（含豆奶 5 级货单）。
- **批次 3：村庄持久化交易 NPC「豆奶」、固定 5 级升级交易 UI、开赌免单与彩蛋/音效接入**（已完成构建与 `runClient` 实测验收）：
  - **交易 NPC「豆奶（`nailoong:dounai`）」**：村民等高 `0.72×1.95`、57 块精雕圆润 `DounaiModel` 与 `256×256` 贴图（`textures/entity/dounai.png`）、支持拴绳与刷怪蛋（`dounai_spawn_egg`）、预留袭击态与热豆奶自保接口；
  - **村庄固定生成（`DounaiVillageSpawner` + `DounaiVillageSpawnState`）**：基于 `#minecraft:village` + `PersistentState` 去重，每村生成 1 只持久化豆奶，兼容新旧存档；
  - **专属固定 5 级升级交易 UI（`DounaiTradeScreen` / `DounaiTradeScreenHandler` / `DounaiNetworking`）**：12 项平衡货单（含批次 5 / v1.4.0 灰显预留槽）、单顾客独占锁、服务端权威校验、「让我们开赌吧」免单机制与位掩码持久化；
  - **整活假交易彩蛋与 4 个新音效**：新增假交易彩蛋（`1 奶块 → 1 奶龙尸块` 仅吞 1 奶块、0 产出、0 经验、防剧透防连吞），并注册接入 4 个新音效（`fuck.ogg` 预留袭击触发、`joke.ogg` 假交易、`true.ogg` / `flase.ogg` 开赌成败，均支持完整播放与重触 `StopSoundS2CPacket` 打断从头重播）。
- **批次 4：豆奶袭击战系统**（已完成构建与 `runClient` 实测验收）：
  - **袭击系统（`DounaiRaid`、`DounaiRaidManager`、`RaidTargetDounaiGoal`、`NailoongRaidCommand`）**：持有 `dounai_raid_omen` 靠近存活豆奶 12 格触发，播 `fuck.ogg`（`DOUNAI_RAID_START`）与 2D 流式循环袭击 BGM `attack.ogg`（`DOUNAI_RAID_BGM` + `DounaiRaidBgmSoundInstance` + `RaidBgmPayload`，随 BossBar 同步启停并压制原版音乐）；
  - **3 波递进刷怪**：`4+0 / 5+1 / 7+2`，共 16 奶娃 + 3 奶蛙，首档环带 `12~22` 格，波间 5 秒休整，残余 ≤3 只发光引导；
  - **方案 B 袭击仇恨中枢**：`RaidTargetDounaiGoal` Priority 1，9 秒受击嘲讽 / 7.5~11 格贴脸拦截 / 默认无视视线合围豆奶；袭击态奶娃关闭 24 格群体连坐；覆写 `canImmediatelyDespawn` 替代不可逆持久化；
  - **胜负与奖励**：豆奶阵亡不中止袭击（BossBar 变红且取消开赌奖励），清完 3 波且豆奶存活时回满血并向参战玩家发放 `LETS_GAMBLE` ×2；附 `/nailoong_raid status|stop` 调试指令。

## 已完成基线（v2.1.0，已发布）
- **新增战宠实体「奶狗（`nailoong:nai_dog`）」**（`NaiDogEntity`，`0.75×0.85` 碰撞箱、60 HP / 8 护甲 / 0.5 抗击退 / 4.0 攻击力，预留 `awakeningTier` 觉醒接口）：
  - **驯服与交互模式**：使用「黄桃」驯服并播放专属音效 `nai_dog.ogg`；Shift + 右键轮换 **跟随（FOLLOW）/ 警戒巡逻（GUARD）/ 坐下（SIT）** 3 种模式；
  - **分层喂食回血与 27 格储物**：支持喂食奶蛋 / 熟肉 / 奶块 / 黄桃分层回血（黄桃额外赋予抗性提升与伤害吸收强心针效果），直接右键打开 27 格持久化随身储物栏；
  - **护主嘲讽与友军免伤**：14 秒冷却（`TAUNT_COOLDOWN_TICKS = 280`）、10 格范围（`TAUNT_RADIUS = 10.0`）、5 秒强嘲讽（`TAUNT_DURATION_TICKS = 100`），附带声波粒子与联动豆奶袭击仇恨（`NaiDogTaunt`）；已驯服后免疫主人及主人所有物造成的友军误伤（不拦截 `/kill` 与虚空等无视无敌伤害）；
  - **高清 3D 模型与动画**：重做 `NaiDogEntityModel`（77 个 `Dilation` 倒角立方体、3 段 J 形弯钩尾、弧形垂耳与三趾肉爪）、`256×256` 高清贴图（`textures/entity/nai_dog.png`、`52×40` 脸部分辨率）及完整 4 套动画（待机呼吸摇尾、四足小跑、坐姿、护主吠叫），工程文件存档于 `models/nai_dog.bbmodel`。
- **新增「奶狗孵化蛋（`nailoong:nai_dog_egg`）」**（`NaiDogEggBlock`、`NaiDogEggBlockEntity`、`NaiDogEggItem`，复用归档 3D 岩石金蛋 `models/archive/nailoong_ore.bbmodel`）：
  - **3×3 奶块底座孵化**：放置于 3×3 纯奶块底座中心即可开始升温孵化，历时 3 分钟破壳生成未驯服奶狗（不消耗底座奶块）；
  - **休眠防损重生机制**：已驯服奶狗阵亡时自动打包为防火防爆永不消失的休眠蛋（保留原名与 27 格物品），优先直接进入主人背包，背包满格或主人离线时防损掉落并广播坐标；经历 150 秒冷却后于任意平地喂食「黄桃」或「奶块」即可满血唤醒并完整恢复 27 格储物栏内容。
- **经济与交易平衡**：
  - 解锁豆奶 Lv.4 交易槽位出售「奶狗孵化蛋」（`16 奶块 + 4 奶龙宝石`，支持 `15%` 概率开赌免单）；
  - 豆奶 Lv.2「黄桃」交易调整为 `9 奶蛋`（支持 `45%` 概率开赌免单）；
  - 奶龙尸块（`recipe/nailoong_chunks.json`）顶部钻石原料降格为金锭。

## 已完成内容（v2.2.0「Sigma 试炼篇」批次 1，`feat/v2.2.0` 分支，已完成构建校验）
- **文档基线纠偏与设计归档**：
  - 清理 `PROGRESS.md` 残留「25 分钟」旧文案，全文统一为 v1.3.0+ 基线 **4 分钟/层（4800 ticks）、20 分钟（24000 ticks）处决**（v1.2.0 历史记录加注调优说明）。
  - 新建 `docs/v2.2.0_plan.md`，完整归档地下封闭双层遗迹、11.5s 实机运镜、四重防逃课、经济闭环、守卫「健过身的奶蛙」与双门神「肌肉蛙」、520 HP 双形态「猛奶-Sigma」、奶狗 1 阶觉醒与跨 Boss 破宠公式、零前置饰品位「蛋白结晶」与 5 批次路线。
- **5 件新物品、配方、音乐唱片与「运动犬蛋白粉」偷吃彩蛋闭环**：
  - 注册 `nailoong:protein_powder`（蛋白粉，9 格对称合成）、`nailoong:clumped_protein_powder`（结块蛋白粉）、`nailoong:sport_dog_protein_powder`（运动犬蛋白粉，防火防爆掉落）、`nailoong:protein_crystal`（蛋白结晶，`maxCount(1)`，9 格对称合成）、`nailoong:sigma_ruin_map`（Sigma 遗迹探险地图占位物品，防主线程搜索未注册结构卡死）与 `nailoong:music_disc_sigma`（猛奶-Sigma 战斗 BGM 专属唱片，1.21.1 `JukeboxSong` 组件、`sigma_bgm.json` 比较器输出 15 / 时长 215.0s、复用流式 `sigma_bgm.ogg` 并追加 `c:music_discs` 标签 `"replace": false`），全数收录专属栏 `nailoong_group` 与对应原版创造栏，配齐 `16×16` 像素图标、物品模型与双语译名。
  - `SportDogProteinPowderItem` + `SportDogProteinManager`（`ModAttachments.SPORT_DOG_PROTEIN_DATA`）：优先拦截已驯服且 `awakeningTier == 0` 奶狗右键防误吃；对空气等长按偷吃赋予 10 秒反胃+失明与 ActionBar 提示，倒计时 200t 归零使用 `nailoong:sport_dog_protein_overdose`（全 4 份 `bypasses_*` 标签 `replace: false`）强制处决，并在 `COPY_FROM` / `AFTER_RESPAWN` 严格守恒返还 1 罐（满背包防火防爆掉落）。
- **零前置按 `E` 背包换页饰品位 + 「蛋白结晶」0～4 层被动 + `Z` 键「借命过载」**：
  - 新增 `AccessoryData`（`ModAttachments.ACCESSORY_DATA`，1 格定长列表结构预留 2~3 格扩展）、`AccessoryManager`、`InventoryScreenMixin` + `AccessoryTabButton`（在原版 `InventoryScreen` 玩家立绘框右上角渲染 16×16 切页按钮并实时跟随 `this.x`/`this.y`，不修改 `PlayerScreenHandler` 槽位）、仿原版 176×166 布局的 `AccessoryScreenHandler` / `AccessoryScreen`（含实时 3D 立绘、1 格饰品槽 + 2 格预留位、右侧层数/加成/过载面板与返回背包按钮，移除 `V` 键绑定）与轻量 `AccessoryHudOverlay`（移除快捷栏旁常驻格，平时 100% 隐藏，仅在 6s 借命过载激活期显示经验条上方金色进度条）；支持手持 Shift+右键快捷穿脱、死亡依 `keepInventory` 精准保留或掉落。
  - `PlayerEntityMixin` + 属性同步：实现 0～4 层全近战增伤（`+0%/+8%/+16%/+28%/+45%`）、攻速（`+0%/+0%/+8%/+15%/+20%`）与 3/4 层金晶粒子；3～4 层按 `Z` 键触发 6 秒「借命过载」（锁停同化与处决、额外 `+25%` 终伤、按蓄力缩放 `1.5f` 吸血、霸体免疫击退与 `sigma_stun`），结束或提前摘下立即触发无视三阶冻结的 `+45 秒（+900t）` 同化反噬（`NailoongAssimilationManager.addAssimilationTicksBypassFreeze`）。
- **Boss 通用底层基础设施与豆奶 Lv.5 交易解锁**：
  - 新增 `nailoong:sigma_stun`（威压硬直 `SigmaStunStatusEffect` + `SigmaStunHelper` + 客户端 `SigmaStunClientHandler` 与 `GameRendererMixin` / `KeyboardInputMixin` / `MinecraftClientMixin`）：FOV 拉近、屏幕震动、金色暗角与双端操作锁控，自带 8 秒免疫 CD、正面举盾反制（70t 破盾）与过载霸体免疫。
  - 新增通用跨阶破宠接口 `NailoongTierBoss` 与工具类 `BossPetSuppressionHelper`（按 `gap = bossTier - dogAwakeningTier` 提供嘲讽时长、转阶段真伤比例、二阶段伤害/破甲/治疗倍率与黄桃吸收屏蔽查询）。
  - 注册 `ModSounds.SIGMA_BOSS_BGM`（`sigma_bgm.ogg` `"stream": true`）与 `SigmaBossBgmSoundInstance` / `SigmaNetworking.SigmaBgmPayload`；扩展 `/nailoong_assimilation stun|bgm|overload_reset` 调试命令。
  - 解锁 `DounaiTradeOffers` Lv.5 槽位 A（`12 奶块 + 4 宝石 → Sigma 遗迹探险地图`，15% 开赌）与新增槽位 B（`3 结块蛋白粉 + 1 奶龙尸块 → 1 蛋白粉`，15% 开赌）。

## 关键文件索引
- **项目文档与 CI 配置**：`RULES.md`、`PROGRESS.md`、`README.md`、`docs/v1.3.0_plan.md`、`docs/v2.2.0_plan.md`、`.github/workflows/build.yml`
- **Java 源码（`src/main/java/com/yuqixiaodong/nailong/`）**：
  - `Nailoong.java`（主入口）、`NailoongClient.java`（Cutout/Translucent 渲染、`EntityModelLayerRegistry` / `EntityRendererRegistry` 与 `ArmorRenderer` 注册、`ItemTooltipCallback` 动态备注、奶块/宝石矿循环挖掘音、三频道视野音效、奶蛙大笑跟踪音效、饰品/过载快捷键与 HUD 渲染注册）
  - `attachment/AssimilationData.java`、`attachment/SportDogProteinData.java`、`attachment/AccessoryData.java`、`attachment/ModAttachments.java`（Fabric Data Attachment 持久化同化进度/冻结 ticks/诅咒栈、运动犬蛋白粉偷吃守恒与专属饰品槽）
  - `assimilation/NailoongAssimilationManager.java`（套装激活、常驻/工具共鸣、7 选 1 LIFO 诅咒、抗牛奶、减时/冻结/普攻 ICD 侵蚀与无视冻结反噬接口、过载锁停、状态栏同步、灵魂绑定移交与同化处决）
  - `accessory/AccessoryManager.java`、`client/accessory/AccessoryClientState.java`、`client/hud/AccessoryHudOverlay.java`、`client/screen/AccessoryScreen.java`、`client/screen/AccessoryTabButton.java`、`screen/AccessoryScreenHandler.java`（零前置按 `E` 背包换页饰品栏、「蛋白结晶」0~4 层被动与 Z 键「借命过载」）
  - `boss/NailoongTierBoss.java`、`boss/BossPetSuppressionHelper.java`、`boss/SigmaStunHelper.java`（Boss 通用跨阶破宠接口公式与威压硬直控制/免疫/举盾反制）
  - `effect/ModStatusEffects.java`、`effect/SigmaStunStatusEffect.java`、`client/effect/SigmaStunClientHandler.java`（自定义状态效果 `return_to_master`、`dounai_raid_omen`、`nai_taint`、`sigma_stun`）
  - `entity/ModEntities.java`、`entity/RaidParticipant.java`、`entity/NaiKidEntity.java`、`entity/NaiWaEntity.java`、`entity/MilkBubbleEntity.java`、`entity/DounaiEntity.java`、`entity/NaiDogEntity.java`、`entity/NaiDogTaunt.java`（奶娃、奶蛙、奶泡、豆奶、奶狗战宠、嘲讽机制及袭击接口）
  - `command/NailoongAssimilationCommand.java`（OP 调试指令 `/nailoong_assimilation`，含 `freeze` / `erode` / `stun` / `bgm` / `overload_reset`）
  - `raid/DounaiRaid.java`、`raid/DounaiRaidManager.java`、`raid/RaidTargetDounaiGoal.java`、`command/NailoongRaidCommand.java`（豆奶袭击战：波次、BossBar、仇恨中枢、结算与 `/nailoong_raid` 调试指令）
  - `client/model/NaiGemArmorModel.java`、`client/model/NaiKidModel.java`、`client/model/NaiWaModel.java`、`client/model/DounaiModel.java`、`client/model/NaiDogEntityModel.java`（二阶宝石盔甲、奶娃、奶蛙、豆奶与奶狗 3D 模型）
  - `client/render/NaiGemArmorRenderer.java`、`client/render/NaiKidRenderer.java`、`client/render/NaiWaRenderer.java`、`client/render/MilkBubbleRenderer.java`、`client/render/DounaiRenderer.java`、`client/render/NaiDogEntityRenderer.java`（双 Pass 晶体渲染与五只实体渲染器）
  - `client/screen/DounaiTradeScreen.java`、`screen/ModScreenHandlers.java`、`screen/DounaiScreenData.java`、`screen/DounaiTradeScreenHandler.java`、`network/DounaiNetworking.java`、`network/SigmaNetworking.java`、`trade/DounaiTradeOffer.java`、`trade/DounaiTradeOffers.java`（豆奶专属 5 级交易 UI、货单配置、Sigma/饰品网络同步与开赌校验）
  - `client/effect/ReturnToMasterEffectRenderer.java`、`client/effect/ReturnToMasterTooltipComponent.java`（客户端状态栏「回归主的怀抱」彩色流光逐字循环动画渲染与悬停 Tooltip 组件）
  - `mixin/ExampleMixin.java`、`mixin/PlayerEntityMixin.java`（常规死亡护甲灵魂绑定与饰品掉落、近战攻击被动/过载吸血回调）、`mixin/PlayerEntityRendererMixin.java`（客户端按槽位隐藏原版肢体与第一人称晶体手臂替换）、`mixin/AbstractInventoryScreenMixin.java`、`mixin/DrawContextInvoker.java`、`mixin/InventoryScreenMixin.java`、`mixin/GameRendererMixin.java`、`mixin/KeyboardInputMixin.java`、`mixin/MinecraftClientMixin.java`（纯客户端状态栏动画、背包饰品切页按钮、威压硬直镜头拉近/震动与输入/攻击封锁）
  - `item/ModItems.java`、`item/ModItemGroups.java`、`item/ModToolMaterials.java`、`item/ModArmorMaterials.java`、`item/NailoongBlockItem.java`、`item/AntiAssimilationPotionItem.java`、`item/RaidTriggerDrinkItem.java`、`item/LetsGambleItem.java`、`item/NaiDogEggItem.java`、`item/NailoongAccessoryItem.java`、`item/ProteinPowderItem.java`、`item/ClumpedProteinPowderItem.java`、`item/SportDogProteinPowderItem.java`、`item/SportDogProteinManager.java`、`item/ProteinCrystalItem.java`、`item/SigmaRuinMapItem.java`、`item/SigmaMusicDiscItem.java`
  - `block/ModBlocks.java`、`block/NailoongBlock.java`、`block/NailoongOreBlock.java`、`block/NailoongGemOreBlock.java`、`block/NailoongChunksBlock.java`、`block/NaiDogEggBlock.java`、`block/NaiDogEggBlockEntity.java`
  - `sound/ModSounds.java`、`client/sound/NailoongMiningSoundInstance.java`、`client/sound/NaiWaLaughSoundInstance.java`、`client/sound/DounaiRaidBgmSoundInstance.java`、`client/sound/SigmaBossBgmSoundInstance.java`
  - `util/ModTags.java`
  - `world/ModWorldGeneration.java`、`world/DounaiVillageSpawner.java`、`world/DounaiVillageSpawnState.java`
- **客户端与 Mixin 配置（`src/main/resources/`）**：
  - `fabric.mod.json`、`nailoong.mixins.json`
  - `assets/nailoong/`：
    - `sounds.json`、`sounds/wow.ogg`、`sounds/nai_block_sound.ogg`、`sounds/en.ogg`、`sounds/wow_gem.ogg`、`sounds/nai_wa_laugh.ogg`、`sounds/fuck.ogg`、`sounds/joke.ogg`、`sounds/true.ogg`、`sounds/flase.ogg`、`sounds/attack.ogg`、`sounds/nai_dog.ogg`、`sounds/sigma_bgm.ogg`
    - `blockstates/`：`nailoong_block.json`、`nailoong_ore.json`、`deepslate_nailoong_ore.json`、`nailoong_gem_ore.json`、`deepslate_nailoong_gem_ore.json`、`nailoong_chunks.json`、`nai_dog_egg.json`
    - `models/block/`：`nailoong_block.json`、`nailoong_ore.json`、`deepslate_nailoong_ore.json`、`nailoong_gem_ore.json`、`deepslate_nailoong_gem_ore.json`、`nailoong_chunks.json`、`nai_dog_egg.json`
    - `models/item/`：`nailoong_block.json`、`nailoong_gem.json`、`nailoong_gem_shard.json`、`raw_nailoong_egg.json`、`nailoong_egg.json`、`yellow_peach.json`、`anti_assimilation_potion_{1,2,3}.json`、`dounai_raid_brew.json`、`lets_gamble.json`、`protein_powder.json`、`clumped_protein_powder.json`、`sport_dog_protein_powder.json`、`protein_crystal.json`、`sigma_ruin_map.json`、`music_disc_sigma.json`、`nai_kid_spawn_egg.json`、`nai_wa_spawn_egg.json`、`dounai_spawn_egg.json`、`nai_dog_spawn_egg.json`、`nai_dog_egg.json`、`nailoong_ore.json`、`deepslate_nailoong_ore.json`、`nailoong_gem_ore.json`、`deepslate_nailoong_gem_ore.json`、`nailoong_chunks.json`、`nailoong_{egg,gem}_{sword,pickaxe,axe,shovel,hoe,helmet,chestplate,leggings,boots}.json`
    - `textures/block/`：`nailoong_block.png`、`nailoong_ore.png`、`deepslate_nailoong_ore.png`、`nailoong_gem_ore.png`、`deepslate_nailoong_gem_ore.png`、`nailoong_chunks.png`、`nai_dog_egg.png`
    - `textures/entity/`：`nai_kid.png`、`nai_wa.png`、`nai_wa_angry.png`、`nai_wa_laugh.png`、`milk_bubble.png`、`dounai.png`、`nai_dog.png`
    - `textures/item/`：`nailoong_gem.png`、`nailoong_gem.png.mcmeta`、`nailoong_gem_shard.png`、`raw_nailoong_egg.png`、`nailoong_egg.png`、`yellow_peach.png`、`anti_assimilation_potion_{1,2,3}.png`、`dounai_raid_brew.png`、`lets_gamble.png`、`protein_powder.png`、`clumped_protein_powder.png`、`sport_dog_protein_powder.png`、`protein_crystal.png`、`sigma_ruin_map.png`、`music_disc_sigma.png`、`nailoong_{egg,gem}_{sword,pickaxe,axe,shovel,hoe,helmet,chestplate,leggings,boots}.png`
    - `textures/mob_effect/`：`return_to_master.png`、`dounai_raid_omen.png`、`nai_taint.png`、`sigma_stun.png`
    - `textures/models/armor/`：`nailoong_egg_layer_{1,2}.png`、`nailoong_gem_layer_{1,2}.png`、`nailoong_gem_armor_{inner,shell}.png`
    - `lang/zh_cn.json`、`lang/en_us.json`
- **数据包（`src/main/resources/data/`）**：
  - `minecraft/tags/block/mineable/pickaxe.json`、`minecraft/tags/block/needs_iron_tool.json`、`minecraft/tags/block/incorrect_for_{wooden,stone,iron,gold,diamond,netherite}_tool.json`
  - `minecraft/tags/damage_type/bypasses_{armor,resistance,invulnerability,effects}.json`
  - `minecraft/tags/item/`：`swords.json`、`pickaxes.json`、`axes.json`、`shovels.json`、`hoes.json`、`head_armor.json`、`chest_armor.json`、`leg_armor.json`、`foot_armor.json`、`trimmable_armor.json`
  - `nailoong/damage_type/`：`nailoong_assimilation.json`、`sport_dog_protein_overdose.json`
  - `nailoong/jukebox_song/`：`sigma_bgm.json`
  - `c/tags/item/`：`music_discs.json`
  - `nailoong/tags/block/`：`incorrect_for_nailoong_egg_tool.json`、`incorrect_for_nailoong_gem_tool.json`、`needs_nailoong_egg_tool.json`
  - `nailoong/loot_table/blocks/`：`nailoong_block.json`、`nailoong_ore.json`、`deepslate_nailoong_ore.json`、`nailoong_gem_ore.json`、`deepslate_nailoong_gem_ore.json`、`nailoong_chunks.json`
  - `nailoong/loot_table/entities/`：`nai_kid.json`、`nai_wa.json`
  - `nailoong/recipe/`：`nailoong_block.json`、`nailoong_egg_from_nailoong_block.json`、`nailoong_chunks.json`、`nailoong_gem_from_shards.json`、`anti_assimilation_potion_3.json`、`dounai_raid_brew.json`、`protein_powder.json`、`protein_crystal.json`、`nailoong_egg_from_smelting_raw_nailoong_egg.json`、`nailoong_egg_from_blasting_raw_nailoong_egg.json`、`nailoong_egg_from_smelting_nailoong_ore.json`、`nailoong_egg_from_blasting_nailoong_ore.json`、`nailoong_egg_from_smelting_deepslate_nailoong_ore.json`、`nailoong_egg_from_blasting_deepslate_nailoong_ore.json`、`nailoong_{egg,gem}_{sword,pickaxe,axe,shovel,hoe,helmet,chestplate,leggings,boots}.json` / `*_smithing.json`
  - `nailoong/worldgen/configured_feature/`：`nailoong_ore.json`、`nailoong_ore_small.json`、`nailoong_gem_ore_{small,buried,large}.json`
  - `nailoong/worldgen/placed_feature/`：`nailoong_ore_upper.json`、`nailoong_ore_middle.json`、`nailoong_ore_small.json`、`nailoong_gem_ore_{small,buried,large}.json`
- **建模与贴图源文件**：`models/nailoong_block.bbmodel`、`models/nailoong_block.png`、`models/nailoong_egg_src.jpg`、`models/yellow_peach_src.jpg`、`models/nailoong_chunks_views.jpg`、`models/nailoong_chunks.bbmodel`、`models/nailoong_chunks.png`、`models/奶蛋矿.jpg`、`models/奶蛋矿（2）.jpg`、`models/奶龙宝石.jpg`、`models/奶龙宝石矿.jpg`、`models/nailoong_gem.bbmodel`、`models/nailoong_gem.png`、`models/nailoong_gem_ore.bbmodel`、`models/nailoong_gem_ore.png`、`models/deepslate_nailoong_gem_ore.bbmodel`、`models/deepslate_nailoong_gem_ore.png`、`models/archive/nailoong_ore.bbmodel`、`models/archive/nailoong_ore.png`、`models/奶娃三视图.jpg`、`models/奶蛙三视图.jpg`、`models/奶蛙愤怒.png`、`models/奶蛙大笑.mp4`、`models/豆奶三视图.jpg`、`models/奶狗三视图.jpg`、`models/nai_dog.bbmodel`、`models/奶龙-sigma-双形态三视图.jpg`

## 当前待办（TODO）
- [x] v1.1.0 任务 1：新增专属创造模式物品栏 `nailoong:nailoong_group` 并完成 `runClient` 实测。
- [x] v1.1.0 任务 2：新增奶龙矿石、深板岩奶龙矿石、奶蛋 `nailoong_egg`、掉落表、烧炼配方与矿石视野音效 `en` 并完成 `runClient` 实测。
- [x] v1.1.0 任务 3：实现主世界地下自然生成（仿原版铁矿三层结构：2 个 `configured_feature` + 3 个 `placed_feature` + `ModWorldGeneration.java`）并完成新建世界实测。
- [x] v1.1.0 任务 4（批次 4A）：新增食物「黄桃」（`nailoong:yellow_peach`）及强力药水增益、贴图、模型与翻译，并完成实测。
- [x] v1.1.0 任务 4（批次 4B）：新增可交互容器方块「奶龙尸块」（`nailoong:nailoong_chunks`）核心机制（右键弹出黄桃、5 次消耗、防刷掉落表、multipart 占位模型与工作台合成表）。
- [x] 任务 4 批次 4C：依据 `models/nailoong_chunks_views.jpg` 制作奶龙尸块 3D 玻璃罐模型与 Translucent 半透明渲染，升级 `v1.1.0` 并合并回 `main`（已完成构建与 `runClient` 实测）。
- [x] v1.2.0 批次 1A：补录 Skills 章节、新增奶蛋原体、奶蛋接管奶块互转与烧炼、矿石改名及硬度与掉落表调整（已完成构建与 `runClient` 实测验收）。
- [x] v1.2.0 批次 1B：依据 `models/奶蛋矿.jpg` 为双奶蛋矿制作 3D 模型、`.nonOpaque()` + Cutout 渲染与组合 `VoxelShape`（已完成构建与 `runClient` 实测验收）。
- [x] v1.2.0 批次 1C：依据 `models/奶龙宝石.jpg` 将 `nailoong_gem` 升级为带 `gui_light: "side"` 与全槽位 `display` 的 3D 立体物品模型（已完成双层晶核/微透明切面/9 帧动态流光精修、静态审计与 `runClient` 实测验收）。
- [x] v1.2.0 批次 2：新增一阶「奶蛋」全套 9 件装备（工具/盔甲材质、标签、配方、16×16 图标与 64×32 穿戴贴图）并调整奶龙尸块配方（已完成构建与 `runClient` 实测验收）。
- [x] v1.2.0 批次 3：新增双变体稀有「奶龙宝石矿」（3D 晶莹琥珀雕像、独家开采锁、仿钻石三层自然生成、`wow_gem` 视野音效与奶块同款循环挖掘音），并完成双奶蛋矿满方块性能优化、128×128 正脸贴图替换与生成量下调约 30%，以及旧 3D 奶蛋矿石源工程无损归档至 `models/archive/`（已完成构建与 `runClient` 实测验收）。
- [x] v1.2.0 批次 4A：新增二阶「奶龙宝石」全套 9 件中期装备、奶龙尸块锻造升级、客户端侧安全动态 Tooltip、穿齐激活与常驻/工具共鸣、「奶龙化」LIFO 诅咒系统、灵魂绑定 Mixin 及 `/nailoong_assimilation` OP 调试指令（已完成构建与 `runClient` 实测验收）。
- [x] v1.2.0 批次 4B：基于 `models/奶龙宝石矿.jpg` 实现二阶奶龙宝石盔甲分部位 3D 琥珀晶体奶龙 `ArmorRenderer` 渲染、防穿模玩家肢体按槽位隐藏与第一人称晶体手臂（已完成构建与 `runClient` 实测验收）。
- [x] v1.3.0 批次 1：底层同化扩展（移除发光 7 选 1 诅咒池与老档兼容、`freezeTicks`、2.5 秒普攻 ICD、防逃课「奶气侵染」）、状态栏自定义效果「回归主的怀抱」流光循环动效与 6 件新物品（三阶抗同化药剂、奶龙宝石碎块、袭击触发饮品、让我们开赌吧）（已完成构建与 `runClient` 实测验收）。
- [x] v1.3.0 批次 2：新增普通怪「奶娃」与精英怪「奶蛙」（建模、AI 行为、同化技能、掉落表、自然生成及同化处决死亡彩蛋，并完成全链路数值平衡调优与文档同步）。
- [x] v1.3.0 批次 3：新增村庄持久化交易者「豆奶」、独立固定 5 级升级交易 UI、「让我们开赌吧」概率免单开赌机制、假交易彩蛋与 4 项配套音效（已完成构建与 `runClient` 实测验收）。
- [x] v1.3.0 批次 4：新增「豆奶袭击战」（独立世界级袭击管理器、专属 BossBar、3 波递进刷怪、豆奶热豆奶泼洒自保与存活奖励）。
- [x] v2.1.0（原 v1.3.0 批次 5 顺延）：新增战宠「奶狗」（黄桃驯服/3 模式切换/分层喂食/27 格储物/14s CD 10 格护主嘲讽/友军免伤/256×256 高清 3D 模型与 `nai_dog.bbmodel`）、复用 `models/archive/nailoong_ore.bbmodel` 的 3×3 奶块平台孵化蛋与休眠重生系统、豆奶 Lv.4 奶狗孵化蛋交易及经济平衡调整（已发布）。
- [x] v2.2.0 批次 1（`feat/v2.2.0`）：底座、经济、饰品与 Boss 基础设施（文档纠偏与 `v2.2.0_plan.md`、4 件新物品+探险占位地图与运动犬蛋白粉偷吃守恒闭环、零前置饰品位「蛋白结晶」被动与 `Z` 键「借命过载」、`sigma_stun` 硬直/跨阶破宠接口/`sigma_bgm.ogg` 播放器、豆奶 Lv.5 两项新交易解锁；已完成构建校验）。
- [ ] v2.2.0 批次 2：奶狗 1 阶觉醒（接通运动犬蛋白粉喂食觉醒）+ 遗迹守卫「健过身的奶蛙」与双门神「肌肉蛙」。
- [ ] v2.2.0 批次 3：核心小 Boss「猛奶-Sigma」（520 HP 双形态、炎魔震波、威压硬直、高风险抢断、2x 同化流速与掉落表）。
- [ ] v2.2.0 批次 4：地下封闭双层遗迹结构、`sigma_ruin_map` 真实定位、重燃祭坛、11.5s 卡点实机运镜与四重防逃课。
- [ ] v2.2.0 批次 5：全流程联调验收、数值平衡打磨与 v2.2.0 封板发布。

## 后续规划与远期灵感池（v2.2.0+）
- **说明**：`v1.3.0` 设计蓝图见 `docs/v1.3.0_plan.md`；`v2.2.0`「Sigma 试炼篇」定稿设计蓝图与五批次路线见 `docs/v2.2.0_plan.md`。
- **下一主线候选 · v2.2.0「Sigma 试炼篇」（中期小 Boss 与战宠觉醒）**：
  - **遗迹与召唤**：解锁豆奶 Lv.5 满级遗迹探险地图，实装专属小型遗迹结构、仪式召唤与中期小 Boss **「猛奶-Sigma」**。
  - **核心机制「同化污染」**：Boss 攻击与咆哮强行灌注同化进度，让三阶抗同化药剂、黄桃与奶狗嘲讽全面上岗。
  - **战利品双线进阶**：
    1. 推进奶狗 **`awakeningTier` 觉醒**（外观晶化升级、嘲讽强化、替主人分担同化速度 / 替死触发休眠）。
    2. **「同化走钢丝狂暴流」专属武装/遗物**（高优先级偏好：随当前同化层数 1～4 层梯度强化伤害与技能，4 层红线解锁大招，鼓励控层打爆发）。
- **远期主线 · v2.3.0+「终焉圣殿篇」**：
  - 最终大 Boss、大型终局建筑，以及仿末影之眼的「奶龙之眼」投掷定位终局圣殿。
- **远期灵感池（可选调剂 / 支线内容）**：
  - **邪道实用道具**：奶蛋连发炮（消化后期溢出奶蛋，支持 Shift 切换发射远程「黄桃医疗弹」奶前排宠物/队友）；红石「魔性留声机」（通电播放魔性语音，兼顾大范围聚怪或吓退苦力怕等红石刷怪塔功能）。
  - **后期资源黑洞**：3D 玻璃罩「奶龙盲盒扭蛋机」（消耗多余奶块/宝石抽取机制型非数值膨胀遗物，如替身奶偶、贪吃黄桃核、声控护符）。
  - **沉浸与联机整活细节**：高同化（3～4 层）屏幕暗角与幻听彩蛋；玩家触发 20 分钟同化处决时原地生成刻有玩家 ID 的迷你琥珀雕像纪念碑。
