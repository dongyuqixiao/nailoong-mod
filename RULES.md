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
