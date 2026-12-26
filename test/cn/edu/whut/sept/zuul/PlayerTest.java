package cn.edu.whut.sept.zuul;

import java.util.List;
import java.util.Optional;

/**
 * 测试 Player 的位置、背包、负重、丢弃和魔法饼干功能。
 */
final class PlayerTest
{
    /**
     * 禁止创建测试类实例。
     */
    private PlayerTest()
    {
    }

    /**
     * 运行全部玩家测试。
     */
    static void run()
    {
        testInitialStateAndMovement();
        testCapacityAndInventoryCopy();
        testRemoveAndDrop();
        testMagicCookie();
    }

    /**
     * 测试初始状态和玩家移动。
     */
    private static void testInitialStateAndMovement()
    {
        Room start = new Room("start room");
        Room destination = new Room("destination");
        Player player = new Player("Tester", start, 3.0);

        TestSupport.equal("Tester", player.getName(), "应保存玩家姓名");
        TestSupport.equal(start, player.getCurrentRoom(), "应保存在初始房间");
        TestSupport.equal(3.0, player.getMaxCarryWeight(), "初始负重应为 3.0");
        TestSupport.equal(0.0, player.getCarriedWeight(), "初始负重应为零");
        TestSupport.equal(0, player.getInventory().size(), "初始背包应为空");

        player.moveTo(destination);
        TestSupport.equal(destination, player.getCurrentRoom(), "移动后应位于目标房间");
    }

    /**
     * 测试添加物品、负重上限和背包副本。
     */
    private static void testCapacityAndInventoryCopy()
    {
        Room room = new Room("room");
        Player player = new Player("Tester", room, 3.0);

        Item book = new Item("book", "A textbook", 1.5);
        Item lunch = new Item("lunch", "A large lunch", 1.6);
        Item pen = new Item("pen", "A pen", 1.5);

        TestSupport.check(player.canCarry(book), "1.5 应不超过 3.0 的负重上限");
        TestSupport.check(player.addItem(book), "book 应成功加入背包");
        TestSupport.equal(1.5, player.getCarriedWeight(), "携带重量应为 1.5");
        TestSupport.equal(1, player.getInventory().size(), "背包中应有一件物品");

        TestSupport.check(!player.addItem(lunch), "1.5 加 1.6 超重，应添加失败");
        TestSupport.equal(1, player.getInventory().size(), "添加失败不应增加背包物品");
        TestSupport.equal(1.5, player.getCarriedWeight(), "添加失败不应改变携带重量");

        List<Item> copy = player.getInventory();
        copy.clear();
        TestSupport.equal(1, player.getInventory().size(),
                "修改返回列表不应影响玩家内部背包");

        TestSupport.check(player.addItem(pen), "总重量恰好 3.0 时应允许添加");
        TestSupport.equal(3.0, player.getCarriedWeight(), "两件物品总重量应为 3.0");
        TestSupport.equal(2, player.getInventory().size(), "背包中应有两件物品");
    }

    /**
     * 测试移除、指定丢弃、全部丢弃和失败情况。
     */
    private static void testRemoveAndDrop()
    {
        Room room = new Room("room");
        Player player = new Player("Tester", room, 4.0);
        Item book = new Item("book", "A textbook", 1.5);
        Item pen = new Item("pen", "A pen", 1.0);

        player.addItem(book);
        player.addItem(pen);

        TestSupport.check(!player.removeItem("missing").isPresent(),
                "移除不存在的物品应返回空 Optional");
        TestSupport.equal(2, player.getInventory().size(),
                "失败移除不应改变背包");

        Optional<Item> removed = player.removeItem("BOOK");
        TestSupport.check(removed.isPresent(), "移除名称比较应忽略大小写");
        TestSupport.equal(book, removed.get(), "应返回被移除的 book");
        TestSupport.equal(1, player.getInventory().size(), "背包应只剩一件物品");
        TestSupport.equal(null, room.findItem("book"), "单纯 removeItem 不放回房间");

        player.addItem(book);
        Optional<Item> dropped = player.dropItem("book");
        TestSupport.check(dropped.isPresent(), "dropItem 应返回被丢弃物品");
        TestSupport.equal(book, dropped.get(), "应丢弃 book");
        TestSupport.equal(book, room.findItem("book"), "丢弃物品应出现在当前房间");

        List<Item> allDropped = player.dropAllItems();
        TestSupport.equal(1, allDropped.size(), "dropAll 应返回剩余的一件物品");
        TestSupport.equal(0, player.getInventory().size(), "dropAll 后背包应为空");
        TestSupport.check(room.findItem("pen") != null, "pen 应被放回房间");
        TestSupport.equal(0.0, player.getCarriedWeight(), "全部丢弃后重量应为零");

        TestSupport.check(player.dropAllItems().isEmpty(), "空背包再次全部丢弃应返回空列表");
        TestSupport.check(!player.dropItem("missing").isPresent(),
                "丢弃不存在的物品应返回空 Optional");
    }

    /**
     * 测试魔法饼干的移除和负重增长效果。
     */
    private static void testMagicCookie()
    {
        Room room = new Room("lab");
        Player player = new Player("Tester", room, 3.0);
        MagicCookie cookie = new MagicCookie("cookie", "A magic cookie", 0.2, 3.0);

        TestSupport.check(player.addItem(cookie), "魔法饼干应作为普通物品加入背包");
        TestSupport.equal(0.2, player.getCarriedWeight(), "饼干重量应为 0.2");

        Optional<MagicCookie> eaten = player.eatMagicCookie();
        TestSupport.check(eaten.isPresent(), "背包中有饼干时应能吃掉");
        TestSupport.equal(cookie, eaten.get(), "应返回被吃掉的同一块饼干");
        TestSupport.equal(0, player.getInventory().size(), "吃掉后背包应为空");
        TestSupport.equal(0.0, player.getCarriedWeight(), "吃掉后不再计入饼干重量");
        TestSupport.equal(6.0, player.getMaxCarryWeight(), "负重上限应增加 3.0");
        TestSupport.check(!player.eatMagicCookie().isPresent(),
                "再次吃饼干应返回空 Optional");

        Item heavy = new Item("heavy", "A heavy item", 5.5);
        TestSupport.check(player.addItem(heavy), "负重增加到 6.0 后应能携带 5.5 的物品");
    }
}
