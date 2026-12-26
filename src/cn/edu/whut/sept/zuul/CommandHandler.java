package cn.edu.whut.sept.zuul;

/**
 * 定义一种游戏命令的处理方法。
 *
 * <p>每种命令都对应一个 CommandHandler。Game 可以根据命令词找到对应的
 * 处理器并执行，从而避免在 processCommand 方法中不断添加 if 条件。</p>
 */
@FunctionalInterface
public interface CommandHandler {

    /**
     * 执行一条已经解析的命令。
     *
     * @param command 待处理的命令对象
     * @return 如果执行后需要结束游戏则返回 true，否则返回 false
     */
    boolean execute(Command command);
}