package cn.edu.whut.sept.zuul;

import java.util.List;

/**
 * 测试 Room 的出口、物品和描述功能。
 */
final class RoomTest
{
    /**
     * 禁止创建测试类实例。
     */
    private RoomTest()
    {
    }

    /**
     * 运行全部房间测试。
     */
    static void run()
    {
        Room hall = new Room("main hall");
        Room library = new Room("university library");
        hall.setExit("north", library);

        TestSupport.equal(library, hall.getExit("north"), "应返回正确出口房间");
        TestSupport.check(hall.getExit("east") == null, "不存在的出口应返回 null");

        Item book = new Item("book", "软件工程教材", 1.5);
        Item cookie = new Item("cookie", "一块饼干", 0.2);
        hall.addItem(book);
        hall.addItem(cookie);

        TestSupport.equal(2, hall.getItems().size(), "房间应保存两件物品");
        TestSupport.equal(book, hall.findItem("BOOK"), "按名称查找应忽略大小写");
        TestSupport.equal(null, hall.findItem("missing"), "不存在物品应返回 null");
        TestSupport.equal(1.7, hall.getTotalItemWeight(), "房间物品总重量应为 1.7");

        String description = hall.getLongDescription();
        TestSupport.check(description.contains("main hall"), "描述应包含房间名称");
        TestSupport.check(description.contains("Exits: north"), "描述应包含出口列表");
        TestSupport.check(description.contains("book"), "描述应包含物品名称");
        TestSupport.check(description.contains("软件工程教材"), "描述应包含物品说明");
        TestSupport.check(description.contains("Total item weight: 1.7"),
                "描述应包含格式化后的总重量");

        List<Item> copy = hall.getItems();
        copy.clear();
        TestSupport.equal(2, hall.getItems().size(),
                "修改返回列表不应影响房间内部物品");

        TestSupport.check(hall.removeItem(book), "存在的物品应成功移除");
        TestSupport.equal(1, hall.getItems().size(), "移除后物品数量应减少");
        TestSupport.check(!hall.removeItem(book), "重复移除同一物品应失败");
        TestSupport.check(!hall.removeItem(null), "移除 null 应安全返回 false");
        TestSupport.equal(0.2, hall.getTotalItemWeight(), "移除后重量应重新计算");
    }
}
