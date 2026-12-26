package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 可以通过扩展该游戏的功能使它更有趣。
 *
 * <p>如果想开始执行这个游戏，用户需要创建 Game 类的一个实例并调用 play 方法。</p>
 *
 * <p>Game 类的实例将创建并初始化所有其他类：它创建所有房间，并将它们连接成迷宫；
 * 它创建解析器接收用户输入，并将用户输入转换成命令后开始运行游戏。</p>
 *
 * @author Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game
{
    /**
     * 玩家游戏开始时的最大负重。
     */
    private static final double INITIAL_MAX_CARRY_WEIGHT = 3.0;

    /**
     * 用于读取用户输入并生成命令对象。
     */
    private Parser parser;

    /**
     * 表示当前进行游戏的玩家，保存玩家所在房间和随身物品。
     */
    private Player player;

    /**
     * 保存命令词与对应处理器之间的映射。
     */
    private final Map<String, CommandHandler> commandHandlers;

    /**
     * 保存玩家实际经过的房间，用于执行 back 命令。
     * 栈顶表示玩家进入当前房间之前所在的房间。
     */
    private final Deque<Room> roomHistory;

    /**
     * 创建游戏，初始化房间地图、命令解析器和命令处理器。
     */
    @SuppressWarnings("this-escape")
    public Game()
    {
        Room startingRoom = createRooms();
        player = new Player("Explorer", startingRoom, INITIAL_MAX_CARRY_WEIGHT);
        parser = new Parser();
        commandHandlers = new HashMap<>();
        roomHistory = new ArrayDeque<>();
        registerCommandHandlers();
    }

    /**
     * 返回玩家当前所在的房间。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return player.getCurrentRoom();
    }

    /**
     * 返回当前玩家对象。
     *
     * @return 玩家对象
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * 注册当前版本支持的命令及其处理器。
     *
     * <p>除 quit 外，各命令处理器均返回 false，表示继续游戏；
     * quit 的返回值由 quit 方法决定。</p>
     */
    private void registerCommandHandlers()
    {
        commandHandlers.put("help", command -> {
            printHelp();
            return false;
        });

        commandHandlers.put("go", command -> {
            goRoom(command);
            return false;
        });

        commandHandlers.put("look", command -> {
            lookRoom();
            return false;
        });

        commandHandlers.put("take", command -> {
            takeItem(command);
            return false;
        });

        commandHandlers.put("drop", command -> {
            dropItem(command);
            return false;
        });

        commandHandlers.put("items", command -> {
            showItems();
            return false;
        });

        commandHandlers.put("eat", command -> {
            eatCookie(command);
            return false;
        });

        commandHandlers.put("back", command -> {
            goBack(command);
            return false;
        });

        commandHandlers.put("quit", this::quit);
    }

    /**
     * 创建所有房间对象并连接其出口，以构建游戏地图。
     *
     * <p>该方法同时把校门外设置为游戏的初始房间。</p>
     *
     * @return 玩家开始游戏时所在的房间
     */
    private Room createRooms()
    {
        Room outside, theater, pub, lab, office;

        // 创建五个房间对象。
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // 初始化各房间的出口，建立房间之间的通行关系。
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // 在部分房间中放入示例物品，供玩家查看。
        theater.addItem(new Item(
                "notebook", "a notebook for lecture notes", 1.0));
        pub.addItem(new Item(
                "sandwich", "a packed lunch", 1.5));
        lab.addItem(new Item(
                "usb-drive", "a small portable USB drive", 0.1));
        lab.addItem(new MagicCookie(
                "cookie", "a magic cookie that increases carry capacity", 0.2, 3.0));
        office.addItem(new Item(
                "folder", "a course project folder", 0.8));

        // 返回校门外作为玩家初始房间。
        return outside;
    }

    /**
     * 运行游戏主控循环，直到用户输入退出命令后结束程序。
     *
     * <p>循环会不断读取命令并交给 processCommand 方法处理，
     * 当该方法返回 true 时结束游戏并显示告别信息。</p>
     */
    public void play()
    {
        printWelcome();

        // 进入主命令循环，重复读取并执行命令，直到游戏结束。
        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息和当前房间的完整描述。
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 根据命令词把命令交给已经注册的处理器执行。
     *
     * @param command 待处理的游戏指令，由解析器根据用户输入生成
     * @return 如果执行的是游戏结束指令则返回 true，否则返回 false
     */
    private boolean processCommand(Command command)
    {
        // 无法识别的命令只给出提示，不结束游戏。
        if(command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        // 根据命令词查找对应的处理器。
        CommandHandler handler = commandHandlers.get(command.getCommandWord());

        if (handler == null) {
            return false;
        }

        // 调用处理器，并把是否结束游戏的结果返回给主循环。
        return handler.execute(command);
    }

    // 以下方法实现具体的用户命令。

    /**
     * 执行 help 指令，在终端打印游戏帮助信息。
     *
     * <p>此处会输出游戏说明以及用户可以输入的命令列表。</p>
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        parser.showCommands();
    }

    /**
     * 执行 go 指令，按照指定方向从当前房间移动到相邻房间。
     *
     * <p>如果没有给出方向，则提示玩家补充方向；如果当前房间没有对应出口，
     * 则打印错误提示；移动成功后显示新房间的完整描述。</p>
     *
     * @param command 当前待执行的移动命令
     */
    private void goRoom(Command command)
    {
        if(!command.hasSecondWord()) {
            // 没有第二个单词时无法确定移动方向。
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();

        // 尝试从当前房间找到指定方向的出口。
        Room nextRoom = player.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            // 移动成功前记录原房间，使 back 可以沿实际访问路径返回。
            roomHistory.push(player.getCurrentRoom());
            player.moveTo(nextRoom);
            System.out.println(player.getCurrentRoom().getLongDescription());
        }
    }

    /**
     * 执行 back 指令，返回玩家上一个经过的房间。
     *
     * <p>连续执行会沿访问历史逐层回退；历史为空时只给出提示，不改变玩家位置。</p>
     *
     * @param command 当前待执行的返回命令
     */
    private void goBack(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Back what?");
            return;
        }

        if(roomHistory.isEmpty()) {
            System.out.println("There is nowhere to go back to.");
            return;
        }

        player.moveTo(roomHistory.pop());
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行 look 指令，显示当前房间、出口和房间物品。
     */
    private void lookRoom()
    {
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 执行 take 指令，尝试拾取当前房间中的指定物品。
     *
     * <p>先检查当前房间是否存在该物品，再检查玩家是否可以继续携带。
     * 检查通过后，物品会从房间移除并加入玩家背包。</p>
     *
     * @param command 当前待执行的拾取命令
     */
    private void takeItem(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Take what?");
            return;
        }

        String itemName = command.getSecondWord();
        Item item = player.getCurrentRoom().findItem(itemName);

        if(item == null) {
            System.out.println("There is no " + itemName + " here.");
            return;
        }

        if(!player.canCarry(item)) {
            System.out.println("You cannot carry the " + item.getName()
                    + ": it would exceed your weight limit.");
            return;
        }

        // 负重检查通过后才移动物品，避免失败时把物品放入背包。
        if(player.addItem(item)) {
            player.getCurrentRoom().removeItem(item);
            System.out.println("You take the " + item.getName() + ".");
        }
    }

    /**
     * 执行 drop 指令，将指定物品或全部物品放回当前房间。
     *
     * <p>第二个单词为 all 时丢弃全部物品，否则只丢弃名称匹配的一件物品。</p>
     *
     * @param command 当前待执行的丢弃命令
     */
    private void dropItem(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Drop what?");
            return;
        }

        String itemName = command.getSecondWord();

        if("all".equalsIgnoreCase(itemName)) {
            List<Item> droppedItems = player.dropAllItems();

            if(droppedItems.isEmpty()) {
                System.out.println("You are not carrying anything.");
                return;
            }

            StringBuilder names = new StringBuilder();
            for(Item item : droppedItems) {
                if(names.length() > 0) {
                    names.append(", ");
                }
                names.append(item.getName());
            }

            System.out.println("You drop: " + names + ".");
            return;
        }

        if(player.dropItem(itemName).isPresent()) {
            System.out.println("You drop the " + itemName + ".");
        }
        else {
            System.out.println("You are not carrying " + itemName + ".");
        }
    }

    /**
     * 执行 items 指令，显示当前房间物品和玩家背包信息。
     */
    private void showItems()
    {
        System.out.println(player.getCurrentRoom().getItemsDescription());
        System.out.println(player.getInventoryDescription());
    }

    /**
     * 执行 eat 指令，吃掉玩家背包中的魔法饼干并增加负重上限。
     *
     * @param command 当前待执行的进食命令
     */
    private void eatCookie(Command command)
    {
        if(!command.hasSecondWord()) {
            System.out.println("Eat what?");
            return;
        }

        if(!"cookie".equalsIgnoreCase(command.getSecondWord())) {
            System.out.println("You can only eat a magic cookie.");
            return;
        }

        Optional<MagicCookie> eaten = player.eatMagicCookie();
        if(!eaten.isPresent()) {
            System.out.println("You are not carrying a magic cookie.");
            return;
        }

        System.out.println("You eat the magic cookie. Your maximum carry weight is now "
                + player.getMaxCarryWeight() + ".");
    }

    /**
     * 执行 quit 指令，决定是否结束游戏。
     *
     * <p>如果用户输入了多余参数，则提示 Quit what? 并继续游戏；
     * 没有多余参数时返回 true，通知主循环退出。</p>
     *
     * @param command 当前待执行的退出命令
     * @return 需要退出游戏时返回 true，否则返回 false
     */
    private boolean quit(Command command)
    {
        if(command.hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // 通知游戏主循环结束。
        }
    }
}
