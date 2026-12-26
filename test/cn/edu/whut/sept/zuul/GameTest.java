package cn.edu.whut.sept.zuul;

import java.util.List;

/**
 * 集成测试游戏命令及其引起的状态变化。
 */
final class GameTest
{
    /**
     * 禁止创建测试类实例。
     */
    private GameTest()
    {
    }

    /**
     * 运行全部游戏命令测试。
     */
    static void run()
    {
        testUnknownHelpAndQuit();
        testNavigationAndBackHistory();
        testInventoryCommands();
    }

    /**
     * 测试未知命令、帮助命令和退出命令。
     */
    private static void testUnknownHelpAndQuit()
    {
        Game game = new Game();

        TestSupport.check(!game.processCommand(new Command(null, null)),
                "未知命令不应退出游戏");
        TestSupport.check(!game.processCommand(new Command("help", null)),
                "help 后应继续游戏");
        TestSupport.check(!game.processCommand(new Command("quit", "now")),
                "quit 带多余参数时不应退出");
        TestSupport.check(game.processCommand(new Command("quit", null)),
                "合法 quit 应请求退出游戏");
    }

    /**
     * 测试移动、非法方向、连续返回和空历史。
     */
    private static void testNavigationAndBackHistory()
    {
        Game game = new Game();
        Room outside = game.getCurrentRoom();

        TestSupport.check(!game.processCommand(new Command("go", "east")),
                "go 应继续游戏");
        TestSupport.equal("in a lecture theater",
                game.getCurrentRoom().getShortDescription(), "应进入教室");

        TestSupport.check(!game.processCommand(new Command("go", "up")),
                "非法方向后游戏应继续");
        TestSupport.equal("in a lecture theater",
                game.getCurrentRoom().getShortDescription(), "非法方向不应改变房间");

        TestSupport.check(!game.processCommand(new Command("back", null)),
                "back 应继续游戏");
        TestSupport.equal(outside, game.getCurrentRoom(), "应返回校门外");

        TestSupport.check(!game.processCommand(new Command("back", null)),
                "空历史 back 应继续游戏");
        TestSupport.equal(outside, game.getCurrentRoom(), "空历史不应改变房间");

        TestSupport.check(!game.processCommand(new Command("back", "now")),
                "back 带参数应继续游戏");
        TestSupport.equal(outside, game.getCurrentRoom(), "非法 back 不应改变房间");

        // 建立 outside → theater → outside → lab 的实际访问历史。
        game.processCommand(new Command("go", "east"));
        game.processCommand(new Command("go", "west"));
        game.processCommand(new Command("go", "south"));
        TestSupport.equal("in a computing lab",
                game.getCurrentRoom().getShortDescription(), "应进入实验室");

        game.processCommand(new Command("back", null));
        TestSupport.equal("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription(), "第一次 back 应回校门外");
        game.processCommand(new Command("back", null));
        TestSupport.equal("in a lecture theater",
                game.getCurrentRoom().getShortDescription(), "第二次 back 应回教室");
        game.processCommand(new Command("back", null));
        TestSupport.equal(outside, game.getCurrentRoom(), "第三次 back 应回起点");
    }

    /**
     * 测试 take、eat、items、drop 和 drop all 的整体状态变化。
     */
    private static void testInventoryCommands()
    {
        Game game = new Game();
        Player player = game.getPlayer();

        game.processCommand(new Command("go", "south"));
        Room lab = game.getCurrentRoom();

        TestSupport.check(lab.findItem("cookie") instanceof MagicCookie,
                "实验室应存在魔法饼干");
        TestSupport.check(!game.processCommand(new Command("take", "missing")),
                "拾取不存在物品后应继续游戏");
        TestSupport.equal(0, player.getInventory().size(),
                "拾取失败不应改变背包");

        game.processCommand(new Command("take", "cookie"));
        TestSupport.equal(1, player.getInventory().size(), "cookie 应进入背包");
        TestSupport.equal(null, lab.findItem("cookie"), "cookie 应离开实验室");

        game.processCommand(new Command("eat", "cookie"));
        TestSupport.equal(0, player.getInventory().size(), "吃掉后背包应为空");
        TestSupport.equal(6.0, player.getMaxCarryWeight(), "负重上限应变为 6.0");

        game.processCommand(new Command("take", "usb-drive"));
        TestSupport.equal(1, player.getInventory().size(), "应带上 usb-drive");

        TestSupport.check(!game.processCommand(new Command("items", null)),
                "items 后应继续游戏");
        TestSupport.equal(1, player.getInventory().size(),
                "items 不应改变玩家背包");

        game.processCommand(new Command("drop", "usb-drive"));
        TestSupport.equal(0, player.getInventory().size(), "指定丢弃后背包应为空");
        TestSupport.check(lab.findItem("usb-drive") != null,
                "usb-drive 应回到实验室");

        // 再次带上它，并经过多个房间收集物品后测试 drop all。
        game.processCommand(new Command("take", "usb-drive"));
        game.processCommand(new Command("go", "north"));
        game.processCommand(new Command("go", "west"));
        game.processCommand(new Command("take", "sandwich"));
        game.processCommand(new Command("go", "east"));
        game.processCommand(new Command("go", "east"));
        game.processCommand(new Command("take", "notebook"));
        game.processCommand(new Command("go", "west"));
        game.processCommand(new Command("go", "south"));
        game.processCommand(new Command("go", "east"));
        game.processCommand(new Command("take", "folder"));

        TestSupport.equal(4, player.getInventory().size(), "背包应有四件物品");
        TestSupport.equal(3.4, player.getCarriedWeight(), "四件物品总重量应为 3.4");

        Room office = game.getCurrentRoom();
        game.processCommand(new Command("drop", "all"));
        TestSupport.equal(0, player.getInventory().size(), "drop all 后背包应为空");
        TestSupport.equal(0.0, player.getCarriedWeight(), "drop all 后重量应为零");
        TestSupport.check(office.findItem("folder") != null, "folder 应回到办公室");
        TestSupport.check(office.findItem("notebook") != null, "notebook 应回到办公室");
        TestSupport.check(office.findItem("sandwich") != null, "sandwich 应回到办公室");
        TestSupport.check(office.findItem("usb-drive") != null, "usb-drive 应回到办公室");

        List<Item> itemsInOffice = office.getItems();
        TestSupport.equal(4, itemsInOffice.size(), "办公室应有被丢弃的四件物品");
    }
}
