package cn.edu.whut.sept.zuul;

/**
 * 为项目单元测试提供基础断言和通过计数。
 */
final class TestSupport
{
    private static int passedAssertions;

    /**
     * 禁止创建工具类实例。
     */
    private TestSupport()
    {
    }

    /**
     * 断言条件为真。
     *
     * @param condition 待检查条件
     * @param message 失败时显示的说明
     */
    static void check(boolean condition, String message)
    {
        if(!condition) {
            throw new AssertionError(message);
        }
        passedAssertions++;
    }

    /**
     * 断言两个对象相等。
     *
     * @param expected 期望值
     * @param actual 实际值
     * @param message 失败时显示的说明
     */
    static void equal(Object expected, Object actual, String message)
    {
        if(expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError(message
                    + "，期望值：" + expected + "，实际值：" + actual);
        }
        passedAssertions++;
    }

    /**
     * 断言两个浮点数在允许误差内相等。
     *
     * @param expected 期望值
     * @param actual 实际值
     * @param message 失败时显示的说明
     */
    static void equal(double expected, double actual, String message)
    {
        if(Math.abs(expected - actual) > 1.0e-9) {
            throw new AssertionError(message
                    + "，期望值：" + expected + "，实际值：" + actual);
        }
        passedAssertions++;
    }

    /**
     * 返回已经通过的断言数量。
     *
     * @return 断言通过数量
     */
    static int getPassedAssertions()
    {
        return passedAssertions;
    }
}
