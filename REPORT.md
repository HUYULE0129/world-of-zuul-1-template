# 软件工程实训任务一报告



## 1. 项目概述



World of Zuul 是一个用 Java 写的文字冒险游戏。程序运行后，玩家通过控制台输入命令，在不同的房间之间移动。原始版本只有五个房间，支持的命令也只有 `help`、`go` 和 `quit`。



我在本地编译并运行了原始程序。输入 `help` 可以查看已有命令 输入 `go east` 或 `go west` 后会进入相邻房间，并显示新房间的出口 输入未知命令时，程序提示 `I don't know what you mean...` 输入 `quit` 后游戏结束。此时输入 `look` 还不能查看房间，因为原工程并没有实现这个命令。



整个工程包含六个 Java 类：`Main`、`Game`、`Parser`、`Command`、`CommandWords` 和 `Room`。



## 2. 原始代码结构



### 2.1 Main



`Main` 是程序入口。`main()` 方法中只做了两件事：创建一个 `Game` 对象，然后调用它的 `play()` 方法。游戏的主要过程都不在这里完成。



### 2.2 Game



`Game` 负责的事情比较多。它保存了一个 `Parser` 对象和玩家当前所在的房间 `currentRoom`。



`createRooms()` 中创建了五个房间，分别是校门外、教室、校园酒吧、计算机实验室和行政办公室，并通过 `setExit()` 设置它们之间的出口。校门外是游戏的起点。



`play()` 先输出欢迎信息，然后进入一个循环。循环每次调用 `parser.getCommand()` 获取命令，再交给 `processCommand()` 处理。只要 `processCommand()` 没有返回 `true`，循环就会继续，游戏结束后会输出告别信息。



`processCommand()` 目前通过几个 `if/else` 判断命令词。如果是 `help` 就调用 `printHelp()`，如果是 `go` 就调用 `goRoom()`，如果是 `quit` 就调用 `quit()`。其他命令统一当作未知命令处理。



移动时，`goRoom()` 会检查命令中是否有第二个单词。没有第二个单词就提示 `Go where?` 如果当前房间没有对应方向的出口，则提示 `There is no door!` 找到出口后才会修改 `currentRoom`。



### 2.3 Parser



`Parser` 用于取得并解析用户输入。它内部有一个 `CommandWords` 对象和一个 `Scanner`。



调用 `getCommand()` 后，程序先打印提示符 `>`，再读取用户输入的一整行内容。输入会被拆成单词，第一个单词保存到 `word1`，如果存在第二个单词就保存到 `word2`。后面的单词不会再使用。



`Parser` 会用 `CommandWords.isCommand()` 判断第一个单词是不是合法命令。合法时返回 `new Command(word1, word2)` 不合法时返回的命令词为 `null`，随后会由 `Command.isUnknown()` 判断为未知命令。



### 2.4 CommandWords



这个类保存原游戏支持的命令词，目前只有：



```text

go、quit、help

```



`isCommand()` 会循环比较数组中的命令，存在相同字符串就返回 `true`。`showAll()` 则把这些命令打印出来，`help` 命令会用到它。



如果要增加新命令，除了增加相应的处理代码，还要修改这个类里的命令数组。



### 2.5 Command



`Command` 封装一条解析后的命令，包含命令词 `commandWord` 和第二个单词 `secondWord`。例如输入 `go east`，得到的命令词是 `go`，第二个单词是 `east`。



`isUnknown()` 通过判断 `commandWord` 是否为 `null` 来识别未知命令。`hasSecondWord()` 用来判断是否带有附加参数，`goRoom()` 和 `quit()` 都会用到它。



这个类本身不执行命令，只负责保存解析结果。



### 2.6 Room



`Room` 表示游戏中的一个房间，保存房间描述 `description` 和出口集合 `exits`。



`exits` 使用 `HashMap<String, Room>`。其中字符串是方向名称，`Room` 是对应方向的相邻房间。调用 `setExit("east", theater)`，就表示向东可以进入 `theater`。



`getExit()` 根据方向返回相邻房间，没有对应出口时返回 `null`。`getLongDescription()` 会把房间描述和出口列表组合成一段文字，显示给玩家。



原始 `Room` 中没有保存物品的集合，所以房间目前只能描述地点和出口，不能存放物品。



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

         -printWelcome()

         -processCommand(command)

         -printHelp()

         -goRoom(command)

         -quit(command)

     }



     class Parser {

         -CommandWords commands

         -Scanner reader

         +Parser()

         +getCommand()

         +showCommands()

     }



     class CommandWords {

         -String [] validCommands

         +CommandWords()

         +isCommand(aString)

         +showAll()

     }



     class Command {

         -String commandWord

         -String secondWord

         +Command(firstWord, secondWord)

         +getCommandWord()

         +getSecondWord()

         +isUnknown()

         +hasSecondWord()

     }



     class Room {

         -String description

         -HashMap exits

         +Room(description)

         +setExit(direction, neighbor)

         +getShortDescription()

         +getLongDescription()

         +getExit(direction)

     }



     Main ..> Game : 创建并启动

     Game  *-- Parser : 保存解析器

     Game  *-- Room : 保存当前房间

     Parser  *-- CommandWords : 保存命令词

     Parser ..> Command : 创建命令对象

     Game ..> Command : 处理命令

     Room o-- Room : 出口指向相邻房间

```



## 4. 阅读代码后发现的问题



我读完后感觉原代码结构比较直接，但有几个地方继续扩展时会比较麻烦。



最明显的是 `Game.processCommand()`。它现在通过多个 `if/else` 判断命令。只有三种命令时还能看清，但如果继续加入 `look`、`take`、`drop`、`back` 等命令，这个方法会不断变长，每加一个命令都要回来修改这里，也容易改错其他分支。



另外，很多方法直接使用 `System.out.println()` 输出文字。比如 `goRoom()` 既负责判断出口和修改房间，又负责打印提示。这样逻辑和显示混在一起，写测试时只能检查最终打印了什么，不能方便地调用方法检查返回结果。



`Parser` 也是类似的情况。它从 `System.in` 读取输入，但没有提供直接解析一段字符串的方法，因此想测试“输入 `go east` 会得到什么命令”时不太方便。



功能方面，`Room` 目前只能保存出口。如果要实现物品、背包、拾取和丢弃，就需要重新设计房间和玩家之间的职责。原代码也没有单独的 `Player` 类，玩家位置实际上由 `Game.currentRoom` 保存，玩家的姓名、背包和负重并没有地方存放。



游戏还没有记录实际走过的路径。房间出口只能表示地图连接，不能表示玩家刚才从哪里来，所以暂时无法实现 `back`。



最后，原工程没有单元测试。修改已有代码或增加功能后，只能重新运行程序手动输入命令检查，一些边界情况容易被遗漏。



## 5. 计划完成的改进



根据目前的代码，我准备先做下面这些内容。



首先，把 `processCommand()` 里的命令判断改掉。可以让每种命令对应一个独立的处理入口，再通过集合查找命令。这样增加命令时主要是添加新的处理器，不需要一直往原来的 `if/else` 中塞分支。



其次，扩充房间和玩家。房间需要能够保存任意数量的物品，每个物品有名称、描述和重量 新增 `Player` 类保存玩家所在房间、随身物品和负重上限。在此基础上实现 `look`、`take`、`drop`、`items` 等命令，并加入会增加负重的魔法饼干和 `eat cookie` 命令。



第三，增加 `back` 命令。可以在玩家每次合法移动前，把原房间保存到导航历史中 执行 `back` 时再从历史中取出上一个房间。这样可以连续回退到起点。



最后，整理代码并补充测试。源代码需要按照 Javadoc 规范添加注释，测试主要覆盖命令解析、房间出口、物品重量、拾取失败、丢弃物品、移动返回和命令分派等情况。完成后再补充实现过程、UML 和真实测试结果。



## 6. 实现与测试



目前实现和测试还未完成，后续会根据实际修改补充。

