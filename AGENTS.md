# AGENTS.md — Aeterum

给在本仓库工作的 AI / 协作者的实操指南，动手前先读完。

## 1. 项目概况

为 Aeterum 服务器定制的 Slimefun4 内容型附属（原作者 figgnus，本仓库为 balugaq 维护版）。围绕六位神祇（Demeter、Dionysos、Hades、Hermes、Poseidon、Zeus）添加系列装备/物品与监听器（马匹驯服、特殊工具、药水、三叉戟等），并集成 Brewery 酒品分类菜单。

- Bukkit 插件名：`Aeterum`（见 `src/main/resources/plugin.yml`）
- 主类：`me.figgnus.aeterum.Aeterum`
- 依赖（plugin.yml）：`Slimefun、ExoticGarden、Brewery（均硬依赖）`
- Issue 跟踪：<https://github.com/balugaq/Aeterum/issues>

## 2. 技术栈与构建

- **构建系统**：Gradle（Kotlin DSL，`build.gradle.kts` + `gradle/libs.versions.toml`），由 Maven 迁移而来（`pom.xml` 已删除）。
- **Java 版本**：`options.release = 21`（编译 Java 21 字节码），运行环境建议 Java 21+。
- **构建命令**：`./gradlew clean build`（本地可用系统 `gradle clean build --console=plain`）。
- **产物**：`build/libs/Aeterum-<version>.jar`（shadowJar 产物，已注入版本号），`build/libs/` 之外的 `original`/旧 `target/` 文件不可部署。
- **版本号唯一来源**：`gradle.properties` 的 `version=`，`release.yml` 据此打 `v<version>` 标签发版。
- **plugin.yml 占位符**：为 `${version}`，由 `processResources` 的 `expand(...)` 注入，不要手填固定版本号。

## 3. 代码结构

```
├── src/main/java/me/figgnus/aeterum/
│   ├── Aeterum.java
│   ├── brewery_menu/  (1 类) — BreweryMenu
│   ├── gods/  (1 类) — GodsUtils
│   │   └── 子包: demeter, dionysos, hades, hermes, poseidon, zeus
│   ├── items/  (1 类) — SlimefunCustomItems
│   │   └── 子包: groups, item_listener, research, utils
│   ├── utils/  (3 类) — SnowballDemageListener, TameCommandExecutor, TameCommandTabCompleter
```

资源文件：`config.yml`、`plugin.yml`

### 核心模块

- `Aeterum.java`：注册物品分类（`CustomItemGroup` 等）、研究（Research）、监听器与 `/tame` 命令。
- `gods/<神名>/`：六位神祇各自的 SlimefunItem + Listener 实现。
- `gods/GodsUtils`：权限节点常量（`aeterum.<god>.use` 等）与提示文案。
- `brewery_menu/BreweryMenu`：Brewery 主题物品分类与药水物品。
- `items/`：自定义物品工具、研究、随机物品监听器。
- `utils/`：`TameCommandExecutor`、`TameCommandTabCompleter`、`SnowballDemageListener` 等。
- 依赖外部插件：`Brewery`（JitPack `com.github.DieReicheErethons:Brewery:3.1.1`）、`ExoticGarden`（JitPack `com.github.TheBusyBiscuit:ExoticGarden:master-SNAPSHOT`）均按 `compileOnly` 引入。

## 4. 依赖与红线

- Slimefun 相关 API 一律通过 `SlimefunAddon` 规范注册；硬依赖写 `depend`，可选联动写 `softdepend`。
- 当前 Gradle 编译依赖：spigot-api 1.20.4、Slimefun4 2025.1、Brewery 3.1.1、ExoticGarden master-SNAPSHOT（均 compileOnly）、shadow、run-paper。修改依赖请先更新 `gradle/libs.versions.toml`，不要在 `build.gradle.kts` 里硬写坐标。
- `compileJava.options.release` 与 Lombok 版本（当前 1.18.48）需与构建 JDK 匹配；旧 Lombok（<1.18.36）在高版本 JDK 上会注解处理失效。
- 提交前本地验收至少跑通 `gradle clean build`；不要把 `build/`、`.gradle/`、`run/`、`server/` 等产物提交进 git。
- 本仓库的 CI 包含 `build.yml`、`release.yml`、`test-compatibility.yml`，修改 workflow 后确保 `./gradlew` 前有 `chmod +x gradlew`。
