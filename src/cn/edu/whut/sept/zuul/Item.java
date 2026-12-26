package cn.edu.whut.sept.zuul;

/**
 * 表示游戏世界中可以存放在房间内的物品。
 *
 * <p>每个物品都有名称、文字描述和重量。名称用于命令中指定物品，
 * 描述用于向玩家展示物品信息，重量用于后续实现玩家负重功能。</p>
 */
public class Item
{
    /**
     * 物品名称，用于命令匹配和显示。
     */
    private String name;

    /**
     * 物品的简单文字描述。
     */
    private String description;

    /**
     * 物品重量。
     */
    private double weight;

    /**
     * 创建具有指定名称、描述和重量的物品。
     *
     * @param name 物品名称
     * @param description 物品描述
     * @param weight 物品重量，不能小于零
     * @throws IllegalArgumentException 当重量小于零时
     */
    public Item(String name, String description, double weight)
    {
        if(weight < 0) {
            throw new IllegalArgumentException("物品重量不能小于零");
        }

        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 返回物品名称。
     *
     * @return 物品名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回物品描述。
     *
     * @return 物品的文字描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 返回物品重量。
     *
     * @return 物品重量
     */
    public double getWeight()
    {
        return weight;
    }
}