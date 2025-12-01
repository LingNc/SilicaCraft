1. 这是一个服务于可再生沙子和沙砾的组件，包含可以再生沙子沙砾，包含石子等物品，还有它相关的材质，你需要根据沙子再生和石子数据包TODO.md和石子投掷插件TODO.md的计划书完成整体的代码实现。目前适配1.21.x。
2. 目录结构按照（硅石工艺）
SilicaCraft
├── README.md
├── TODO.md
├── .gitignore
├── datapack
├── plugin
├── resourcespack
└── todos
    ├── paddle.png
    ├── 沙子再生和石子数据包TODO.md
    └── 石子投掷插件TODO.md
todos中是计划说明书和石子贴图。（贴图来源标注一下，用的这个mod https://www.mcmod.cn/item/485090.html） 中的花岗岩石子贴图）
3. 包名是lingnc/silicacraft.
4. 提供一个构建脚本build.sh,将数据包、资源包分别打包为zip然后放进build/目录中，并且把编译好的.jar也移动到build/中去。