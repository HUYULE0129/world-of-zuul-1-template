package cn.edu.whut.sept.zuul;

/**
 * 表示能够增加玩家负重上限的特殊物品——魔法饼干。
 *
 * <p>魔法饼干具有普通物品的名称、描述和重量，同时额外保存吃掉后可以增加的
 * 最大负重值。</p>
 */
public class MagicCookie extends Item
{
    /**
     * 吃掉饼干后增加的最大负重。
     */
    private final double capacityBonus;

    /**
     * 创建一块魔法饼干。
     *
     * @param name 饼干名称
     * @param description 饼干描述
     * @param weight 饼干自身重量
     * @param capacityBonus 吃掉后增加的负重，必须大于零
     * @throws IllegalArgumentException 当负重增加量不合法时
     */
    public MagicCookie(String name, String description, double weight, double capacityBonus)
    {
        super(name, description, weight);

        if(capacityBonus <= 0 || Double.isNaN(capacityBonus) || Double.isInfinite(capacityBonus)) {
            throw new IllegalArgumentException("负重增加量必须是有限的正数");
        }

        this.capacityBonus = capacityBonus;
    }

    /**
     * 返回吃掉饼干后可以增加的负重。
     *
     * @return 最大负重增加量
     */
    public double getCapacityBonus()
    {
        return capacityBonus;
    }
}
