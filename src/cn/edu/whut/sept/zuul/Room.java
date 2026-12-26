package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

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
     * 创建具有指定描述的房间，并初始化一个空的出口集合。
     *
     * @param description 房间的文字描述
     */
    public Room(String description)
    {
        this.description = description;

        // 新创建的房间还没有设置任何出口，因此先创建一个空映射。
        exits = new HashMap<>();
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
     * 返回房间的完整描述。
     *
     * <p>完整描述包含玩家当前所在的房间信息，以及该房间的全部出口。
     * 该文本可以直接输出给玩家查看。</p>
     *
     * @return 包含房间描述和出口信息的文本
     */
    public String getLongDescription()
    {
        // 将所在位置描述与出口列表组合成一段完整信息。
        return "You are " + description + ".\n" + getExitString();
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
