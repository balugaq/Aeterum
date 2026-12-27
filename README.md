# Aeterum

为 Aeterum 服务器定制的 Slimefun4 内容型附属，添加了围绕六位神祇的物品、特殊能力与驯服玩法，并附带 Brewery 酒品分类菜单。原作为 figgnus，本仓库为 balugaq 维护版本。

## 主要内容

- **六位神祇物品与权限体系**（Demeter / Dionysos / Hades / Hermes / Poseidon / Zeus）：
  - 权限节点 `aeterum.<god>.use`（如 `aeterum.demeter.use`），提示与马匹驯服逻辑见 `gods/GodsUtils.java`。
  - 特色物品：高效骨粉/生长药水（Demeter）、随机效果药水（Dionysos）、黑暗珍珠/黑暗药水（Hades）、飞行物品/速度靴（Hermes）、水之护符/三叉戟强化（Poseidon）、雷电相关（Zeus）等。
  - 特殊马匹：花马、醉马、僵尸马、速度马、海马、飞马（Pegasus）等驯服与变身能力。
- **Brewery 酒品菜单**：独立物品分类，提供多种酒品（威士忌、啤酒、波本等）及酿造锅图标。
- **指令**：`/tame`（配合 `TameCommandTabCompleter`）。

## 前置插件

- Slimefun4（硬依赖）
- ExoticGarden（硬依赖）
- Brewery（硬依赖）
- 运行环境：Paper/Spigot 1.20+，Java 21+

## 安装与构建

1. 将构建好的 jar 放入 `plugins/` 目录，与上述前置插件一同启动服务器。
2. 本仓库使用 Gradle（Kotlin DSL）构建：

   ```bash
   ./gradlew clean build
   ```

   产物位于 `build/libs/`。

## 问题反馈

请在 <https://github.com/balugaq/Aeterum/issues> 提交 Issue，附上 `/sf versions` 完整输出与 `mclo.gs` 日志链接。
