# 软件工程实训任务一报告

## 1. 项目概述

World of Zuul 是一个使用 Java 编写的文字冒险游戏。玩家在控制台输入命令，
在若干个房间之间移动，并查看房间、出口和物品。原始版本只有 `help`、`go`
和 `quit` 三个命令，地图中的房间也不能保存物品。

我在本地运行原始程序后，按照课程要求阅读并分析了原有代码，为全部源码补充了
Javadoc，并对命令分派进行了重构。功能方面增加了房间物品、玩家背包、负重限制、
魔法饼干和导航历史等功能。最后编写了不依赖第三方库的自动化测试。

本次完成的主要内容如下：

| 要求 | 完成情况 |
|---|---|
| 阅读、描述并运行原始工程 | 分析了原始六个类及它们之间的关系 |
| 使用 UML 表示结构 | 报告中保留了原始类图并增加了最终类图 |
| 按 Javadoc 规范标注代码 | 包、类、字段、方法、参数和返回值均有说明 |
| 改进命令分派设计 | 使用命令处理器映射替代连续的 `if/else` |
| 完成约三项功能扩充 | 房间物品与 `look`、玩家背包与物品命令、连续 `back` |
| 编写并运行单元测试 | 4 组测试共 113 项断言，全部通过 |
| 在根目录编写报告 | 本文件为最终报告 |

## 2. 原始代码结构分析

### 2.1 Main

`Main` 是程序入口。`main()` 创建一个 `Game` 对象，然后调用 `play()` 启动
游戏主循环，游戏中的主要逻辑不放在这个类中。

### 2.2 Game

原始 `Game` 保存 `Parser` 和玩家当前所在的房间 `currentRoom`。

`createRooms()` 创建校门外、教室、校园酒吧、计算机实验室和行政办公室五个房间，
并使用 `Room.setExit()` 设置房间之间的出口。校门外是初始房间。

`play()` 输出欢迎信息后进入循环。每轮通过 `Parser.getCommand()` 获得命令，
再交给 `processCommand()` 执行。如果该方法返回 `true`，循环结束。

原始 `processCommand()` 依次判断命令词是否为 `help`、`go` 或 `quit`。
移动由 `goRoom()` 处理。没有方向时会提示 `Go where?`，没有对应出口时会提示
`There is no door!`，否则更新当前房间并显示新房间描述。

### 2.3 Parser

`Parser` 保存一个 `CommandWords` 对象和一个读取标准输入的 `Scanner`。

原始 `getCommand()` 输出提示符 `>`，读取一整行文字并拆成单词。第一个单词
保存到 `word1`，存在第二个单词时保存到 `word2`，后续单词不使用。

如果第一个单词属于合法命令，则创建对应的 `Command`；否则创建命令词为
`null` 的未知命令。

### 2.4 CommandWords

原始版本在数组中保存 `go`、`quit` 和 `help`。`isCommand()` 判断一个单词
是否合法，`showAll()` 将命令打印出来供帮助信息使用。

### 2.5 Command

`Command` 是命令值对象，保存命令词 `commandWord` 和可选参数 `secondWord`。
它不执行命令。`isUnknown()` 通过命令词是否为 `null` 判断未知命令，
`hasSecondWord()` 判断是否存在附加参数。

### 2.6 Room

原始 `Room` 保存房间描述和 `HashMap<String, Room>` 类型的出口映射。
键表示方向，值表示该方向的相邻房间。`getLongDescription()` 将房间描述和
出口列表组合成文本。

原始房间没有物品集合，也没有查找或移除物品的方法。

## 3. 原始 UML 类图

```mermaid
classDiagram
    class Main {
        +main(args)
    }
    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play()
        -createRooms()
        -processCommand(command)
        -printHelp()
        -goRoom(command)
        -quit(command)
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand()
        +showCommands()
    }
    class CommandWords {
        -String[] validCommands
        +isCommand(aString)
        +showAll()
    }
    class Command {
        -String commandWord
        -String secondWord
        +getCommandWord()
        +getSecondWord()
        +isUnknown()
        +hasSecondWord()
    }
    class Room {
        -String description
        -HashMap exits
        +setExit(direction, neighbor)
        +getExit(direction)
        +getLongDescription()
    }
    Main ..> Game : 创建并启动
    Game *-- Parser : 持有
    Game *-- Room : 保存当前房间
    Parser *-- CommandWords : 持有
    Parser ..> Command : 创建
    Game ..> Command : 处理
    Room o-- Room : 出口关联
```

## 4. 原始设计的问题

1. `Game.processCommand()` 使用连续的 `if/else`。每增加一种命令都要修改
   同一个方法，方法会不断变长，也容易影响已有分支。
2. 游戏状态操作和 `System.out.println()` 混在许多方法中，测试业务逻辑比较
   不方便。
3. `Parser` 只能直接读取 `System.in`，没有接收字符串的解析入口，不易单独测试。
4. `Room` 不能保存物品，无法实现查看、拾取和丢弃。
5. 玩家位置保存在 `Game.currentRoom` 中，没有独立的对象保存姓名、当前位置、
   背包和负重。
6. 游戏没有记录实际走过的路径，无法返回上一个房间。
7. 工程没有自动化测试，扩充后缺少回归检查手段。

## 5. 实际完成的改进

### 5.1 命令分派重构

新增函数式接口 `CommandHandler`：

```java
public interface CommandHandler
{
    boolean execute(Command command);
}
```

`Game` 使用 `Map<String, CommandHandler> commandHandlers` 保存命令词与处理器
之间的映射。在 `registerCommandHandlers()` 中注册 `help`、`go`、`look`、
`take`、`drop`、`items`、`eat`、`back` 和 `quit`。

`processCommand()` 不再根据命令词写多个条件分支，而是：

1. 检查命令是否未知；
2. 根据命令词从映射中取得处理器；
3. 调用处理器的 `execute()`；
4. 将是否退出的结果返回给 `play()`。

以后增加命令时，主要工作是编写处理方法并增加一条注册语句。

### 5.2 房间物品与 look

新增 `Item` 类。每个物品保存名称、描述和重量，重量小于零时会抛出异常。

在 `Room` 中增加 `List<Item>` 类型的物品集合，并提供：

- `addItem()` 添加物品；
- `findItem()` 忽略大小写按名称查找；
- `removeItem()` 按对象引用移除；
- `getItems()` 返回列表副本；
- `getTotalItemWeight()` 计算总重量；
- `getItemsDescription()` 生成物品和总重量文本。

游戏地图中原来的部分房间被放入示例物品：

| 房间 | 物品 | 重量 |
|---|---|---:|
| 教室 | notebook | 1.0 |
| 酒吧 | sandwich | 1.5 |
| 计算机实验室 | usb-drive | 0.1 |
| 计算机实验室 | cookie | 0.2 |
| 行政办公室 | folder | 0.8 |

`look` 命令通过 `Room.getLongDescription()` 显示当前房间、出口、物品名称、
描述、单个物品重量和房间物品总重量。重量显示统一保留一位小数，避免出现
`0.30000000000000004` 这样的浮点误差文本。

### 5.3 玩家、背包与物品命令

玩家的当前位置从 `Game.currentRoom` 移到独立的 `Player` 对象中。玩家保存
姓名、当前房间、背包物品和最大负重。初始玩家名称为 `Explorer`，最大负重为
`3.0`。

`Player` 对背包进行封装，提供以下操作：

- `moveTo()` 修改所在房间；
- `canCarry()` 检查增加物品后是否超过负重；
- `addItem()` 在允许时把物品加入背包；
- `getInventory()` 返回背包副本；
- `getCarriedWeight()` 计算随身物品总重量；
- `removeItem()` 按名称移除一件物品；
- `dropItem()` 将指定物品放回当前房间；
- `dropAllItems()` 将全部物品放回当前房间；
- `getInventoryDescription()` 显示背包和重量信息。

#### take

输入 `take <物品>` 时，`Game.takeItem()` 先在当前房间查找物品。如果物品不存在，
提示 `There is no ... here.`。如果携带后超过负重，则拒绝拾取并给出提示，
物品仍留在房间。只有检查通过后才把物品从房间移入玩家背包。

#### drop 与 drop all

`drop <物品>` 从背包移除指定物品并放回当前房间。背包中没有该物品时提示
`You are not carrying ...`，状态不会改变。

`drop all` 把背包中的全部物品放回当前房间，并提示实际丢弃的物品名称。
背包原本为空时提示 `You are not carrying anything.`。

#### items

`items` 同时显示房间物品和玩家背包。输出包含房间物品总重量、每件携带物品的
名称、描述和重量，以及类似 `3.4/6.0` 的当前重量与最大负重。

### 5.4 魔法饼干

新增 `MagicCookie` 类并继承 `Item`，因此魔法饼干本身就是一种可以放在房间、
拾取和丢弃的物品。它额外保存 `capacityBonus`，表示吃掉后可以增加的负重。

实验室中的魔法饼干重量为 `0.2`，负重增量为 `3.0`。玩家必须先执行
`take cookie`，再执行 `eat cookie`。吃掉后：

- 饼干从背包中移除，不再计入携带重量；
- 玩家最大负重由 `3.0` 增加到 `6.0`；
- 原本会超重的物品在增重后可以正常携带。

背包中没有饼干时再次执行 `eat cookie` 会提示
`You are not carrying a magic cookie.`。输入其他物品名时提示只能吃魔法饼干。

### 5.5 back 导航历史

`Game` 使用 `Deque<Room>` 保存玩家实际经过的房间，移动成功前把原房间压栈。
非法方向和缺少方向的 `go` 不会写入历史。

`back` 从栈顶取出上一个房间并让玩家移动过去。连续使用 `back` 会沿实际路径
逐层回退。例如：

```text
outside → theater → outside → lab
back → outside
back → theater
back → outside
```

历史为空时提示 `There is nowhere to go back to.`，玩家位置不变。

### 5.6 可测试性改进

`Parser.getCommand()` 现在只负责显示提示符、读取输入并调用 `parse()`。
新增的 `parse(String)` 可以直接解析一行文本，方便测试。`Parser` 和
`CommandWords` 均增加返回命令列表文本的方法，不需要捕获控制台输出才能检查
命令词。

`Game.processCommand()` 调整为同包可见，使同一包中的测试类可以直接执行命令，
再通过 `getCurrentRoom()`、`getPlayer()` 检查房间和背包状态。

## 6. 最终 UML 类图

```mermaid
classDiagram
    class Main {
        +main(args)
    }
    class Game {
        -Parser parser
        -Player player
        -Map commandHandlers
        -Deque roomHistory
        +Game()
        +play()
        +processCommand(command)
        +getCurrentRoom()
        +getPlayer()
        -registerCommandHandlers()
        -createRooms()
        -goRoom(command)
        -goBack(command)
        -takeItem(command)
        -dropItem(command)
        -showItems()
        -eatCookie(command)
    }
    class CommandHandler {
        <<interface>>
        +execute(command)
    }
    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand()
        +parse(inputLine)
        +getCommandList()
        +showCommands()
    }
    class CommandWords {
        -String[] validCommands
        +isCommand(aString)
        +getCommandList()
        +showAll()
    }
    class Command {
        -String commandWord
        -String secondWord
        +getCommandWord()
        +getSecondWord()
        +isUnknown()
        +hasSecondWord()
    }
    class Player {
        -String name
        -Room currentRoom
        -List inventory
        -double maxCarryWeight
        +moveTo(destination)
        +canCarry(item)
        +addItem(item)
        +removeItem(itemName)
        +dropItem(itemName)
        +dropAllItems()
        +eatMagicCookie()
    }
    class Room {
        -String description
        -HashMap exits
        -List items
        +setExit(direction, neighbor)
        +getExit(direction)
        +addItem(item)
        +findItem(itemName)
        +removeItem(item)
        +getTotalItemWeight()
        +getLongDescription()
    }
    class Item {
        -String name
        -String description
        -double weight
        +getName()
        +getDescription()
        +getWeight()
    }
    class MagicCookie {
        -double capacityBonus
        +getCapacityBonus()
    }
    Main ..> Game : 创建并启动
    Game *-- Parser : 组合
    Game *-- Player : 组合
    Game o-- CommandHandler : 保存命令处理器
    Game ..> Command : 分派
    Game o-- Room : 保存访问历史
    Parser *-- CommandWords : 组合
    Parser ..> Command : 创建
    CommandHandler ..> Command : 处理
    Player --> Room : 当前所在
    Player o-- Item : 背包聚合
    Room o-- Room : 出口指向相邻房间
    Room o-- Item : 房间保存物品
    MagicCookie --|> Item : 继承
```

## 7. 代码规范与注释

- Java 类名使用大驼峰，方法和字段使用小驼峰，常量使用大写下划线。
- 背包、物品集合和命令映射均保持私有，列表查询返回副本，外部不能直接破坏对象状态。
- 对玩家姓名、初始房间、负重、物品重量和魔法饼干增量进行参数合法性检查。
- 包使用 `package-info.java` 说明，每个类、字段、方法、参数和返回值均有 Javadoc。
- 行内注释主要解释业务意图和关键状态转换，没有逐行复述代码。

使用以下命令检查 Javadoc 文档结构：

```powershell
$doc = Join-Path $env:TEMP "zuul-javadoc"
New-Item -ItemType Directory -Force -Path $doc | Out-Null

& "E:\JAVA\jdk\bin\javadoc.exe" `
    -encoding UTF-8 `
    -charset UTF-8 `
    -Xdoclint:all `
    -d $doc `
    (Get-ChildItem src\cn\edu\whut\sept\zuul\*.java).FullName
```

生成结束为 0 个错误或警告。

## 8. 单元测试

模板工程没有 Maven 或 Gradle，因此测试使用不依赖第三方库的 Java 运行器：
`TestSupport` 提供断言与计数，`ZuulTestRunner` 集中运行全部测试。任何断言失败
都会终止并返回非零状态。

| 测试类 | 覆盖内容 |
|---|---|
| `ParserTest` | 命令词、参数、多余单词、未知命令、空白输入、命令列表 |
| `RoomTest` | 出口、添加/查找/移除物品、重量、描述、列表副本 |
| `PlayerTest` | 移动、负重边界、背包副本、移除、指定/全部丢弃、魔法饼干 |
| `GameTest` | 未知命令、退出、导航历史、命令分派、拾取/丢弃/增重整体状态 |

执行全部源码与测试：

```powershell
$out = Join-Path $env:TEMP "zuul-final-test"
New-Item -ItemType Directory -Force -Path $out | Out-Null

$sources = @()
$sources += (Get-ChildItem src\cn\edu\whut\sept\zuul\*.java).FullName
$sources += (Get-ChildItem test\cn\edu\whut\sept\zuul\*.java).FullName

javac -encoding UTF-8 -Xlint:all -d $out $sources
java -cp $out cn.edu.whut.sept.zuul.ZuulTestRunner
```

实际输出：

```text
All tests passed: 113 assertions.
```

测试覆盖了正常流程、非法输入、负重恰好达到上限、超过上限、空背包、空历史、
重复操作、浮点数重量以及跨越多个类的状态变化。

## 9. 运行说明

编译：

```powershell
$out = Join-Path $env:TEMP "zuul-run"
New-Item -ItemType Directory -Force -Path $out | Out-Null

javac -encoding UTF-8 -d $out (Get-ChildItem src\cn\edu\whut\sept\zuul\*.java).FullName
```

启动：

```powershell
java -cp $out cn.edu.whut.sept.zuul.Main
```

最终支持的命令：

```text
help               显示帮助
go <direction>     按出口移动
look               查看当前房间和物品
take <item>        拾取物品并检查负重
drop <item>        丢弃一件指定物品
drop all           丢弃全部随身物品
items              查看房间和玩家背包信息
eat cookie         吃掉已携带的魔法饼干
back               返回实际经过的上一个房间
quit               退出游戏
```

## 10. Git 开发过程

全部功能和测试在个人仓库的 `feature/zuul-improvements` 分支中完成，并按阶段
提交到 GitHub。关键提交包括：

```text
6a2acf3 docs: add initial project analysis
5359285 docs: fix Mermaid diagram syntax
4a079ff docs: document Command class
3489012 docs: document CommandWords class
3dd6aff docs: document Parser class
908f00f docs: document Room class
215a539 docs: complete Game class documentation
2a1534d docs: document Main class
2520992 docs: add package documentation
a59a90e refactor: introduce CommandHandler contract
936bc2b refactor: replace command if-chain with handler map
52b682b feat: add item model
85a0079 feat: store items in rooms
c0bcacd feat: add room items and look command
c7108fd feat: add player inventory model
a079771 refactor: store player location in Player
a4ecf2c feat: add take command with weight limit
14f3ea8 feat: add drop and drop all commands
86ad8cd feat: add items command for rooms and inventory
de4e44a feat: add magic cookie and eat command
d49d090 feat: add back command with navigation history
6e1c425 refactor: extract testable parser methods
444be1b test: add parser unit tests
e1228b7 test: add room unit tests
95358bb test: add player unit tests
74e4573 refactor: expose command processing to package tests
eddc388 test: add game command integration tests
```

这些提交分别体现了分析、标注、重构、功能实现和测试过程，避免只在最后一次性
放入最终代码。

## 11. 总结与不足

本次实践使游戏从只有房间移动的基础上增加了物品和玩家背包，并通过命令处理器
映射降低了新增命令对主流程的修改范围。`Room`、`Player`、`Item` 和
`MagicCookie` 分别维护自己的数据和业务规则，最终测试可以检查单个对象，也可以
检查完整命令流程。

当前游戏仍然是单机文本界面，没有网络多人、数据库或图形界面。魔法饼干固定放在
计算机实验室，不是随机生成。背包只限制总重量，不限制物品件数。这些都可以作为
后续扩展方向。
