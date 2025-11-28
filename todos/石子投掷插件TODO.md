项目需求文档：自定义物品投掷系统 (Pebble Thrower)
1. 项目概述
本插件旨在配合服务器已有的“数据包+资源包”系统，实现特定自定义物品（石子）的物理投掷功能。
核心目标是让玩家手中的“石子”能够像雪球一样被扔出去，并且在飞行过程中，实体外观必须渲染为该自定义物品的材质，而非默认的雪球贴图。
注：本项目不需要飞行轨迹粒子特效 (Trails)，仅需实现投掷物理与外观同步。
2. 技术栈要求
 * 服务端核心： Paper / Spigot
 * API 版本： 1.21 (必须支持 1.21 新版实体元数据 API)
 * Java 版本： Java 21
3. 核心功能需求
3.1 物品识别逻辑 (Item Identification)
插件需监听玩家的交互事件，并识别特定的“弹药”物品。
 * 触发动作： 玩家右键点击 (Right Click Air/Block)。
 * 判定标准：
   * 材质 (Material): CLAY_BALL (粘土球)
   * 自定义模型数据 (CustomModelData): 1001
   * 可选： 检查物品名称是否包含“石子”，但以 CustomModelData 为准。
3.2 投掷逻辑 (Throwing Mechanics)
当判定通过后，执行以下逻辑：
 * 取消原版交互： 阻止原版粘土球可能产生的误操作。
 * 生成实体： 发射一个 Snowball (雪球) 类型的实体。
 * 外观同步 (关键需求)：
   * 调用 API 将该雪球实体的显示物品 (Item) 修改为玩家手中的石子 ItemStack。
   * 技术参考： 使用 ThrowableProjectile#setItem(ItemStack) 方法。
   * 效果： 飞出去的物体必须显示为“石子”的贴图，而不是白色的雪球。
 * 物理反馈：
   * 消耗物品： 玩家手中的石子数量 -1 (创造模式除外)。
   * 音效： 播放 ENTITY_SNOWBALL_THROW 音效。
 * 数据标记：
   * 给生成的实体添加一个 Scoreboard Tag（例如 "custom_pebble"），以便后续进行伤害判定。
3.3 伤害判定 (Combat)
监听 ProjectileHitEvent：
 * 判定： 检查投掷物是否带有 "custom_pebble" 标签。
 * 效果：
   * 如果击中生物 (Entity)：造成 2点 (1颗心) 的伤害。
   * 如果击中方块 (Block)：播放原本的撞击音效即可，无需额外破坏方块。
4. 开发细节注意事项 (给开发者)
排除项 (Out of Scope)
 * ❌ 不需要 编写任何粒子轨迹 (Particle Trails) 代码。
 * ❌ 不需要 复杂的抛物线计算，直接使用原版 launchProjectile 即可。
代码片段参考 (1.21 API)
为了确保外观正确渲染，请务必使用以下类似逻辑：
// 假设 player 是玩家，handItem 是手中的石子物品
Snowball projectile = player.launchProjectile(Snowball.class);

// 【核心步骤】这行代码决定了飞出去的是"石子"还是"雪球"
projectile.setItem(handItem); 

// 标记实体以便监听器识别
projectile.addScoreboardTag("custom_pebble");

5. 交付物
 * 编译完成的 .jar 插件文件。
 * 简单的 plugin.yml 配置。
文档结束
