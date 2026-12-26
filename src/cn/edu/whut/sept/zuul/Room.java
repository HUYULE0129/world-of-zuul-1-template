package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 表示游戏地图中的一个房间。
 *
 * <p>每个 Room 对象保存房间的文字描述，以及一个记录方向与相邻房间关系的
 * 出口映射。玩家进入房间时可以根据这些出口移动到相邻房间。</p>
 */
public class Room
{
    /**
     * 保存房间的文字描述，玩家进入房间时会看到这段信息。
     */
    private String description;

    /**
     * 保存房间的出口映射。
     * 键是方向名称，例如 east、west；值是该方向连接的相邻房间。
     */
    private HashMap<String, Room> exits;

    /**
     * 保存当前房间内的全部物品。
     */
    private List<Item> items;

    /**
     * 创建具有指定描述的房间，并初始化空的出口集合和物品列表。
     *
     * @param description 房间的文字描述
     */
    public Room(String description)
    {
        this.description = description;

        // 新创建的房间还没有设置任何出口，因此先创建一个空映射。
        exits = new HashMap<>();

        // 新创建的房间中还没有物品，因此先创建一个空列表。
        items = new ArrayList<>();
    }

    /**
     * 为指定方向设置相邻房间。
     *
     * <p>方向作为键，相邻房间作为值保存在出口映射中。
     * 如果相同方向已经存在出口，则新房间会替换原来的房间。</p>
     *
     * @param direction 出口方向名称
     * @param neighbor 该方向连接的相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        // 将方向和相邻房间组成一组键值对保存。
        exits.put(direction, neighbor);
    }

    /**
     * 返回房间的简短描述。
     *
     * @return 创建房间时保存的文字描述
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 向当前房间添加一件物品。
     *
     * @param item 要放入房间的物品
     */
    public void addItem(Item item)
    {
        items.add(item);
    }

    /**
     * 返回当前房间中的全部物品。
     *
     * <p>返回的是物品列表副本，外部修改该列表不会直接影响房间内部集合。</p>
     *
     * @return 包含当前房间所有物品的列表
     */
    public List<Item> getItems()
    {
        return new ArrayList<>(items);
    }

    /**
     * 按照名称查找当前房间中的物品。
     *
     * <p>名称比较忽略大小写。如果房间中存在多件同名物品，
     * 返回最先找到的一件。</p>
     *
     * @param itemName 要查找的物品名称
     * @return 找到的物品；不存在时返回 null
     */
    public Item findItem(String itemName)
    {
        if(itemName == null) {
            return null;
        }

        for(Item item : items) {
            if(item.getName() != null && item.getName().equalsIgnoreCase(itemName)) {
                return item;
            }
        }

        return null;
    }

    /**
     * 从当前房间移除指定的物品对象。
     *
     * @param item 要移除的物品
     * @return 成功移除时返回 true，房间中不存在该物品时返回 false
     */
    public boolean removeItem(Item item)
    {
        if(item == null) {
            return false;
        }

        return items.remove(item);
    }

    /**
     * 计算当前房间中全部物品的总重量。
     *
     * @return 房间物品重量之和；没有物品时返回 0
     */
    public double getTotalItemWeight()
    {
        double totalWeight = 0;

        for(Item item : items) {
            totalWeight += item.getWeight();
        }

        return totalWeight;
    }

    /**
     * 返回房间的完整描述。
     *
     * <p>完整描述包含玩家当前所在的房间信息、该房间的全部出口和房间物品。
     * 该文本可以直接输出给玩家查看。</p>
     *
     * @return 包含房间描述、出口和物品信息的文本
     */
    public String getLongDescription()
    {
        // 将所在位置描述、出口列表和物品列表组合成一段完整信息。
        return "You are " + description + ".\n"
                + getExitString() + "\n"
                + getItemsDescription();
    }

    /**
     * 生成当前房间物品信息的文本。
     *
     * <p>没有物品时显示 none；有物品时依次显示每件物品的名称、
     * 描述和重量，最后给出所有物品的总重量。</p>
     *
     * @return 房间物品描述
     */
    public String getItemsDescription()
    {
        if(items.isEmpty()) {
            return "Items: none";
        }

        String result = "Items:";

        for(Item item : items) {
            result += "\n - " + item.getName()
                    + ": " + item.getDescription()
                    + " (weight: " + formatWeight(item.getWeight()) + ")";
        }

        result += "\nTotal item weight: " + formatWeight(getTotalItemWeight());
        return result;
    }

    /**
     * 将重量格式化为显示文本。
     *
     * @param weight 待格式化的重量
     * @return 保留一位小数的重量文本
     */
    private String formatWeight(double weight)
    {
        return String.format(Locale.ROOT, "%.1f", weight);
    }

    /**
     * 根据出口映射生成出口列表文本。
     *
     * <p>返回结果以“Exits:”开头，后面依次列出当前房间的全部方向。</p>
     *
     * @return 包含全部出口方向的文本
     */
    private String getExitString()
    {
        String returnString = "Exits:";

        // 取得出口映射中的所有方向名称。
        Set<String> keys = exits.keySet();

        // 将所有方向名称依次追加到返回文本中。
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 根据方向查找当前房间的相邻房间。
     *
     * @param direction 要查询的方向名称
     * @return 该方向连接的相邻房间；如果不存在对应出口则返回 null
     */
    public Room getExit(String direction)
    {
        // 根据方向键从出口映射中取得相邻房间。
        return exits.get(direction);
    }
}
