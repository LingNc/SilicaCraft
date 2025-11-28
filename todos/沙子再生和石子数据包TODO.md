项目说明书：沙子再生与石子工艺扩展 (Sand Regeneration & Pebble Crafting)
1. 项目概述
本项目旨在为 Minecraft Java版 1.21+ (Paper服务端) 制作一套配套的 数据包 (Data Pack) 与 资源包 (Resource Pack)。
核心目标是优化生存模式下的沙子获取途径，增加“石子”这一中间产物，并调整僵尸类生物的掉落物，使其更符合物理逻辑与游戏平衡。
2. 技术环境
 * 游戏版本： Minecraft Java Edition 1.21.x (必须支持 Components NBT 语法)
 * 服务端核心： Paper/Spigot
 * 实现方式： 原版数据包 (Data Pack) + 资源包 (Resource Pack)
 * 关键技术： CustomModelData (自定义模型数据) 与 1.21 新版 components 合成配方检测。
3. 功能需求详情
3.1 新增物品定义
我们需要引入一种“新”物品，名为 “石子” (Pebble)。
 * 基础物品 (载体)： minecraft:clay_ball (粘土球)
 * 显示名称： {"text":"石子", "italic":false}
 * 自定义数据 ID： CustomModelData: 1001
 * 资源包需求： 当粘土球拥有数据 1001 时，材质替换为 pebble.png。
3.2 战利品表修改 (Loot Tables)
修改原版生物的掉落逻辑，增加燧石 (Flint) 的产出，作为沙子合成的原材料之一。
| 生物 | 原版掉落 | 修改后掉落逻辑 | 备注 |
|---|---|---|---|
| 尸壳 (Husk) | 腐肉 | 高概率掉落燧石 
 - 腐肉 (原样保留)
 - 燧石：权重 1, 空气：权重 1 (约 50% 掉落 1-2 个) | 沙漠僵尸风化严重，掉落燧石很合理 |
| 僵尸 (Zombie) | 腐肉 | 低概率掉落燧石 
 - 腐肉 (原样保留)
 - 燧石：权重 1, 空气：权重 4 (约 20% 掉落 1 个) | 普通僵尸偶尔携带 |
3.3 合成配方 (Recipes)
所有配方需支持 1.21 的 components 匹配，确保只有名为“石子”的物品参与特定合成，防止普通粘土球滥用。
A. 石子获取 (分解)
 * 方式： 无序合成 (Crafting Shapeless)
 * 输入： 1x 圆石 (minecraft:cobblestone)
 * 输出： 4x 石子 (带 CustomModelData:1001 的粘土球)
B. 石子还原 (压缩)
 * 方式： 无序合成
 * 输入： 4x 石子 (严格检测 CustomModelData:1001)
 * 输出： 1x 圆石
C. 制造沙砾 (混合)
 * 方式： 无序合成
 * 输入： 2x 燧石 + 2x 石子
 * 输出： 2x 沙砾 (minecraft:gravel)
D. 制造沙子 (粉碎/混合)
 * 方式： 无序合成
 * 输入： 2x 沙砾 + 2x 石英 (minecraft:quartz)
 * 输出： 4x 沙子 (minecraft:sand)
4. 交付文件结构要求
请将完成的文件打包为 SandSystem_Project.zip，内部包含两个核心文件夹：
4.1 数据包 (Datapack)
路径：SandSystem_Datapack/data/
 * minecraft/loot_table/entities/ -> 存放 husk.json, zombie.json
 * myserver/recipe/ -> 存放 4 个核心合成配方 JSON
4.2 资源包 (Resourcepack)
路径：SandSystem_Resourcepack/assets/minecraft/
 * textures/item/pebble.png -> 石子贴图
 * models/item/clay_ball.json -> 定义 CustomModelData 的逻辑
 * models/item/pebble.json -> 指向贴图的模型文件
文档结束
