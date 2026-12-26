package cn.edu.whut.sept.zuul;

/**
 * World of Zuul 文字冒险游戏的程序入口。
 *
 * <p>main 方法创建 Game 对象，并调用 play 方法启动游戏主循环。</p>
 */
public class Main {

    /**
     * 创建程序入口类实例。
     *
     * <p>本类主要通过静态 main 方法启动游戏。</p>
     */
    public Main() {
    }

    /**
     * 启动 World of Zuul 游戏。
     *
     * @param args 命令行参数；当前程序不使用这些参数
     */
    public static void main(String[] args) {
        // 创建游戏对象，初始化房间和解析器。
        Game game = new Game();

        // 开始接收用户命令，直到玩家退出游戏。
        game.play();
    }
}