package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * 表示游戏中的玩家。
 *
 * <p>Player 保存玩家姓名、当前所在房间、随身物品和负重上限。
 * 玩家位置的改变、物品的添加和移除都由本类负责，其他类不能直接修改背包集合。</p>
 */
public class Player
{
    private static final double WEIGHT_EPSILON = 1.0e-9;

    /**
     * 玩家姓名。
     */
    private String name;

    /**
     * 玩家当前所在的房间。
     */
    private Room currentRoom;

    /**
     * 玩家随身携带的物品。
     */
    private List<Item> inventory;

    /**
     * 玩家可以携带的最大物品总重量。
     */
    private double maxCarryWeight;

    /**
     * 创建一名位于指定房间、具有指定负重上限的玩家。
     *
     * @param name 玩家姓名
     * @param currentRoom 玩家初始所在房间
     * @param maxCarryWeight 最大负重，必须大于零
     * @throws IllegalArgumentException 当参数不合法时
     */
    public Player(String name, Room currentRoom, double maxCarryWeight)
    {
        if(name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("玩家姓名不能为空");
        }
        if(currentRoom == null) {
            throw new IllegalArgumentException("玩家所在房间不能为空");
        }
        if(maxCarryWeight <= 0) {
            throw new IllegalArgumentException("玩家负重上限必须大于零");
        }

        this.name = name;
        this.currentRoom = currentRoom;
        this.maxCarryWeight = maxCarryWeight;
        inventory = new ArrayList<>();
    }

    /**
     * 返回玩家姓名。
     *
     * @return 玩家姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回玩家当前所在的房间。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 将玩家移动到另一个房间。
     *
     * @param destination 目标房间
     * @throws IllegalArgumentException 当目标房间为空时
     */
    public void moveTo(Room destination)
    {
        if(destination == null) {
            throw new IllegalArgumentException("目标房间不能为空");
        }
        currentRoom = destination;
    }

    /**
     * 返回玩家当前的负重上限。
     *
     * @return 最大可携带重量
     */
    public double getMaxCarryWeight()
    {
        return maxCarryWeight;
    }

    /**
     * 计算玩家当前携带物品的总重量。
     *
     * @return 背包物品重量之和
     */
    public double getCarriedWeight()
    {
        double totalWeight = 0;

        for(Item item : inventory) {
            totalWeight += item.getWeight();
        }

        return totalWeight;
    }

    /**
     * 返回玩家背包中的全部物品。
     *
     * <p>返回的是背包列表副本，外部修改该列表不会直接影响玩家内部背包。</p>
     *
     * @return 背包物品列表
     */
    public List<Item> getInventory()
    {
        return new ArrayList<>(inventory);
    }

    /**
     * 生成玩家背包中物品及携带重量的描述。
     *
     * <p>背包为空时显示 none；有物品时依次显示每件物品的名称、描述和重量，
     * 最后显示当前携带重量和最大负重。</p>
     *
     * @return 背包物品描述
     */
    public String getInventoryDescription()
    {
        StringBuilder result = new StringBuilder("Carried items:");

        if(inventory.isEmpty()) {
            result.append(" none");
        }
        else {
            for(Item item : inventory) {
                result.append("\n - ").append(item.getName())
                        .append(": ").append(item.getDescription())
                        .append(" (weight: ").append(formatWeight(item.getWeight())).append(")");
            }
        }

        result.append("\nCarried weight: ").append(formatWeight(getCarriedWeight()))
                .append("/").append(formatWeight(maxCarryWeight));
        return result.toString();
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
     * 判断玩家是否可以再携带指定物品。
     *
     * @param item 待判断的物品
     * @return 添加该物品后不超过负重上限时返回 true，否则返回 false
     * @throws IllegalArgumentException 当物品为空时
     */
    public boolean canCarry(Item item)
    {
        if(item == null) {
            throw new IllegalArgumentException("物品不能为空");
        }

        return getCarriedWeight() + item.getWeight()
                <= maxCarryWeight + WEIGHT_EPSILON;
    }

    /**
     * 尝试把一件物品加入玩家背包。
     *
     * <p>只有添加后不会超过负重上限时才会真正加入背包。</p>
     *
     * @param item 要携带的物品
     * @return 成功加入背包时返回 true，超过负重上限时返回 false
     * @throws IllegalArgumentException 当物品为空时
     */
    public boolean addItem(Item item)
    {
        if(!canCarry(item)) {
            return false;
        }

        inventory.add(item);
        return true;
    }

    /**
     * 按照名称从玩家背包中移除一件物品。
     *
     * <p>名称比较忽略大小写。如果存在多件同名物品，只移除最先找到的一件。</p>
     *
     * @param itemName 要移除的物品名称
     * @return 被移除的物品；背包中不存在该物品时返回空 Optional
     */
    public Optional<Item> removeItem(String itemName)
    {
        if(itemName == null) {
            return Optional.empty();
        }

        Iterator<Item> iterator = inventory.iterator();
        while(iterator.hasNext()) {
            Item item = iterator.next();
            if(item.getName() != null && item.getName().equalsIgnoreCase(itemName)) {
                iterator.remove();
                return Optional.of(item);
            }
        }

        return Optional.empty();
    }

    /**
     * 从玩家背包中取出一件物品并放回当前房间。
     *
     * @param itemName 要丢弃的物品名称
     * @return 被丢弃并放回房间的物品；背包中不存在该物品时返回空 Optional
     */
    public Optional<Item> dropItem(String itemName)
    {
        Optional<Item> removed = removeItem(itemName);
        if(removed.isPresent()) {
            currentRoom.addItem(removed.get());
        }
        return removed;
    }

    /**
     * 将玩家背包中的全部物品放回当前房间。
     *
     * @return 被丢弃的全部物品；背包原本为空时返回空列表
     */
    public List<Item> dropAllItems()
    {
        List<Item> droppedItems = new ArrayList<>(inventory);
        inventory.clear();

        for(Item item : droppedItems) {
            currentRoom.addItem(item);
        }

        return droppedItems;
    }

    /**
     * 吃掉背包中的一块魔法饼干。
     *
     * <p>饼干会从背包中移除，玩家最大负重按照饼干提供的数值增加。</p>
     *
     * @return 被吃掉的魔法饼干；背包中没有魔法饼干时返回空 Optional
     */
    public Optional<MagicCookie> eatMagicCookie()
    {
        Iterator<Item> iterator = inventory.iterator();

        while(iterator.hasNext()) {
            Item item = iterator.next();
            if(item instanceof MagicCookie) {
                MagicCookie cookie = (MagicCookie) item;
                iterator.remove();
                increaseMaxCarryWeight(cookie.getCapacityBonus());
                return Optional.of(cookie);
            }
        }

        return Optional.empty();
    }

    /**
     * 增加玩家的最大负重，用于魔法饼干等具有特殊效果的物品。
     *
     * @param amount 增加的重量，必须大于零
     * @throws IllegalArgumentException 当增加量不大于零时
     */
    public void increaseMaxCarryWeight(double amount)
    {
        if(amount <= 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new IllegalArgumentException("负重增加量必须是有限的正数");
        }

        maxCarryWeight += amount;
    }
}
