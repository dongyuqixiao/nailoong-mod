# 开发规范（RULES）

## 项目基础信息

- **Mod ID**：`nailoong`（注意：双 `o`）
- **Java 包名 / Group**：`com.yuqixiaodong.nailong`（注意：包名末尾为单 `o`，与 Mod ID 区分）
- **主入口类**：`com.yuqixiaodong.nailong.Nailoong`
- **版本与运行环境**：
  - **Minecraft**：`1.21.1`
  - **Yarn 映射表**：`1.21.1+build.3`
  - **Fabric Loader**：`0.20.1`
  - **Fabric API**：`0.116.19+1.21.1`
  - **Fabric Loom**：`1.17.21`
  - **Java**：`21`

## 开发规范

1. **技术栈与映射表**
   - 严格使用 **Minecraft 1.21.1**、**Fabric API** 和 **Yarn 映射表**（`1.21.1+build.3`）。
   - 所有类、方法、字段名及 API 调用必须符合 1.21.1 Yarn 映射规范，严禁混用 Mojang 映射或其他 Minecraft 版本的过时 API。

2. **标识符构造规范**
   - 构造 `Identifier` 必须使用 `Identifier.of(namespace, path)`（本模组资源也可使用工具方法 `Nailoong.id(path)`）。
   - 严禁使用旧版 `new Identifier(...)` 构造方式。

3. **物品数据存储规范**
   - 物品数据读写必须使用 Minecraft 1.21 引入的 **Data Components** 体系（如 `DataComponentTypes`、`ComponentType`、`ItemStack#get`、`ItemStack#set` 等）。
   - 严禁使用旧版 `NbtCompound` / `ItemStack#getNbt()` / `ItemStack#getOrCreateNbt()` 等 NBT 写法。

4. **强制遵守原则**
   - 后续所有代码新增、修改与重构，都必须先阅读并严格遵守本 `RULES.md` 文件中的全部开发规范。

## 核心标识红线

- **Mod ID 与命名空间**：`modid`、资源命名空间（`assets/nailoong/`）与数据命名空间（`data/nailoong/`）统一为 `nailoong`（**双 `o`**）。
- **Java 源码包路径**：Java 包名与源码目录固定为 `com.yuqixiaodong.nailong`（**单 `o`**）。
- **严禁误建包路径**：新建类必须严格遵循现有 `com.yuqixiaodong.nailong.*` 目录结构，禁止新建 `nailoong` 拼写的 Java 包。

## Minecraft 1.21.1 规范

- **数据包单数目录**：`data/<namespace>/` 下强制使用单数目录名（`recipe/`、`loot_table/`、`tags/block/` 等），禁止使用旧版复数目录（如 `recipes/`、`loot_tables/`、`tags/blocks/`）。
- **配方输出格式**：配方 JSON 的输出字段统一使用 `result.id`（不再使用旧版 `result.item`）。
- **方块与渲染要求**：
  - `HorizontalFacingBlock` 子类必须实现 `getCodec()`（配合 `createCodec(...)`）。
  - 非完整立方体方块模型必须配置 `.nonOpaque()`，并在客户端入口注册 `BlockRenderLayerMap.INSTANCE.putBlock(..., RenderLayer.getCutout())`。
- **资源命名规范**：所有资源与数据文件名必须全小写（含下划线/数字）。
- **数据包标签安全**：修改或追加任何 `data/minecraft/tags/**/*.json` 时必须显式声明 `"replace": false`，严禁覆盖原版标签。
- **侧安全与 Mixin 分流**：严禁在通用类中引用 `MinecraftClient`（客户端动态提示、渲染等逻辑统一走客户端入口与事件回调）；纯客户端 Mixin 必须挂载于 `nailoong.mixins.json` 的 `"client"` 数组。
- **实体/自定义多 Pass 渲染防坑**：1.21.1 自定义贴图 `RenderLayer` 共用 fallback `BufferBuilder`，严禁同时提前获取两个 `VertexConsumer`，必须严格完成 Pass 1 全部绘制后再获取并绘制 Pass 2；严禁在 `onInitializeClient()` 中提前调用 `getEntityModelLoader().getModelPart(...)`，须惰性烘焙或在 `EntityRendererFactory.Context` 中获取。

## 3D 模型与音频规范

- **Blockbench Java 方块模型导出约束**：
  - 元素坐标严格限制在 `-16 ~ 32` 范围内；
  - 单元素仅允许**单轴**旋转，且角度限于 `0` / `±22.5` / `±45`；
  - 使用 128×128 纹理贴图时，导出 Java 模型 JSON 的 UV 坐标需精确除以 `8` 归一化至 `[0, 16]`。
- **世界内 3D 音效格式**：游戏世界内带空间定位衰减的 3D 音效必须是**单声道（`-ac 1`）** Ogg Vorbis（`.ogg`）格式。
- **模型规范边界与临时文件清理**：上述 `-16 ~ 32` 坐标、单轴 `0` / `±22.5` / `±45` 旋转约束及 `minecraft-modeling-item` Skill 仅适用于 `java_block`（方块/物品模型），`EntityModel` / `ModelPart` 实体与盔甲模型支持任意旋转与自定义 UV 尺寸；任何临时 Python/Pillow 生成脚本或预览图必须写入 `build/tmp/` 或执行完毕立即删除，禁止残留。

## AI 协作规范

- **开工先读记忆**：新对话开始执行任何开发任务前，必须先读取根目录 `RULES.md` 与 `PROGRESS.md`。
- **完成后同步进度**：每次完成新功能并构建通过后，必须同步更新 `PROGRESS.md` 的基线、文件索引与待办状态。
- **按任务克制调用视觉检查**：纯代码编写或脚本任务禁止调用多余的 Blockbench 离屏截屏或视觉自检循环。

## 工作区已安装的反重力 Skills

本工作区 `.agents/skills/` 已安装以下本地 Skill，涉及相关任务时必须优先按其规范与工具链执行：

### `minecraft-modeling-item`
- **路径**：`.agents/skills/minecraft-modeling-item/`（入口：`SKILL.md`，脚本说明：`references/tools.md`）
- **定位**：面向 Minecraft Java 版（`java_block`）物品与方块的 3D 建模、像素上色、UV 规划、低组件优化、外发光描边与离线结构审计（不用于通用实体骨骼动画或纯服务端开发）。
- **常用离线命令（无需打开 Blockbench，依赖 Python 3.10+ / Pillow）**：
  - **结构审计**（本项目 1.21.1 固定使用 `--profile java-legacy` 校验坐标、单轴 `0/±22.5/±45` 旋转、UV 与依赖）：
    ```powershell
    python .agents/skills/minecraft-modeling-item/scripts/audit_model.py <模型.bbmodel或Java模型.json> --profile java-legacy --assets-root src/main/resources/assets --output build/tmp/model_audit/<报告名>.json
    ```
  - **成本预算校验**：`python .agents/skills/minecraft-modeling-item/scripts/audit_cost.py <模型.bbmodel> --profile java-legacy --plan <预算.json> --output build/tmp/model_audit/<成本报告>.json`
  - **纹理/描边/优化候选**：`texture_tools.py`、`outline_builder.py`、`optimize_model.py`（均只写独立候选，不直接覆盖源文件）。
- **实时 Blockbench MCP 工具（可选）**：仅当桌面端 Blockbench 已启用 MCP（默认 `http://localhost:3000/bb-mcp`）且确需多视角视觉复核时，先用 `bb_doctor.py` 探测，再按需使用 `bb_snapshot.py` / `bb_capture.py`；纯离线生成与代码任务禁止无谓调用离屏截图循环。
- **使用纪律**：审计与调试报告一律写入 `src/main/resources/assets` 之外（如 `build/tmp/model_audit/`），交付前同时对 `models/*.bbmodel` 与导出的正式 JSON 完成 `audit_model.py` 检查。
