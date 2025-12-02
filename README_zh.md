# 硅石工艺（SilicaCraft）

SilicaCraft 是一个针对 Minecraft 1.21.4 + 的内容包，提供可再生的沙、砾石工艺，并带有一个 Paper 插件，使玩家可以投掷具有自定义外观的“石子”物品。

## 使用教程
使用圆石可以分解为四个石子。燧石可以由尸壳或者僵尸掉落，尸壳掉落的概率是僵尸的四倍。燧石和石子可以合成沙砾，沙砾和石英可以合成沙子。

具体无序配方：
  - 圆石 → 4 × 石子
  - 4 × 石子 → 圆石
  - 2燧石 + 2石子 → 2沙砾
  - 2沙砾 + 2石英 → 4沙子

## 仓库结构
  - `datapack/` – 仅包含 husk / zombie 的掉落表（石子相关合成已迁移到插件，由插件负责 NBT 判定）。
  - `resourcespack/` – 模型和贴图（包含自定义石子贴图），用于 datapack 和插件的视觉替换。
  - `plugin/` – Java 21 + Paper 插件源码，实现将石子作为投掷物并处理伤害逻辑。
  - `todos/` – 设计文档和原始石子贴图参考。

## 数据包（Datapack）使用方法
1. 使用构建产物 `build/SilicaCraft_Datapack_<version>.zip`。
2. 数据包包含 `data/minecraft/loot_tables/entities/{husk,zombie}.json`（其中添加了燧石掉落）。石子→砾石→沙子的链式合成现在由插件注册。
3. 运行 `/reload`（或重启服务端）以加载新的掉落表。

## 资源包（Resourcepack）使用方法
1. 构建产物 `build/SilicaCraft_Resourcepack_<version>.zip` 放到资源包文件夹中并激活。
2. 资源包内包含 `pebble.png`、`models/item/pebble.json`，以及 1.21.4 新的 `items/clay_ball.json` 定义；当粘土球带有 `minecraft:custom_model_data={strings:["pebble"]}` 时就会显示为石子贴图。

## PebbleCraft 插件（插件）
1. 要求：Java 21、Maven 3.9+，并使用 Paper 1.21.4（插件依赖 Paper 的 data-component API 来写入字符串型 Custom Model Data）。
2. 构建：`cd plugin && mvn -DskipTests package`（或者运行项目根目录下的 `./build.sh`，它会自动编译插件并生成分发包）。
3. 部署：把 `build/SilicaCraft_plugin_<version>.jar` 放到服务器的 `plugins/` 文件夹并重启。插件会在玩家使用符合条件的石子时投掷外观正确的雪球实体（带 `custom_pebble` 标签），并对命中的生物造成 2.0 伤害（1 心）。
4. 插件还会注册 Cobblestone <-> Pebbles、燧石+石子 -> 砾石、砾石+石英 -> 沙子的全套合成，解决 datapack 无法处理自定义模型数据配方的问题。
5. 可使用 `/silicacraft pebble speed <数值>` 调整投掷速度，或使用 `/silicacraft pebble cooldown <秒数>` 调整两次投掷之间的冷却（分别写入 `config.yml` 的 `throw-speed` 与 `throw-cooldown-seconds`）。

## 发布/分发
构建脚本将生成位于 `build/` 的三个产物：

- `SilicaCraft_plugin_<version>.jar` — 编译完成并重命名的插件 JAR（用于 `plugins/`）。
- `SilicaCraft_Datapack_<version>.zip` — 可直接放入 `datapacks/` 的数据包。
- `SilicaCraft_Resourcepack_<version>.zip` — 可直接放入 `resourcepacks/` 的资源包。

构建脚本会尝试从 `plugin/pom.xml` 中读取版本号；如果读取失败，会使用 `unversioned` 作为占位版本名。

## 版权/致谢
石子贴图 `pebble.png` 源自 石子 模组的素材（来源： https://www.mcmod.cn/item/485090.html ）。仅对尺寸做了必要调整，以适配本项目。
