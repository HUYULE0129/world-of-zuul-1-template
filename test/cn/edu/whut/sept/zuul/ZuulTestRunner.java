package cn.edu.whut.sept.zuul;

/**
 * 集中运行 World of Zuul 的全部单元测试。
 */
public final class ZuulTestRunner
{
    /**
     * 禁止创建测试运行器实例。
     */
    private ZuulTestRunner()
    {
    }

    /**
     * 执行测试；发生断言失败时以非零状态退出。
     *
     * @param args 命令行参数，本程序不使用
     */
    public static void main(String[] args)
    {
        try {
            ParserTest.run();
            RoomTest.run();
            PlayerTest.run();
            GameTest.run();
            System.out.println("All tests passed: "
                    + TestSupport.getPassedAssertions() + " assertions.");
        }
        catch(AssertionError failure) {
            System.err.println("Test failure: " + failure.getMessage());
            System.exit(1);
        }
    }
}
