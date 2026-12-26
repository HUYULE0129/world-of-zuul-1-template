package cn.edu.whut.sept.zuul;

/**
 * 测试 Parser 对输入文本的解析结果。
 */
final class ParserTest
{
    /**
     * 禁止创建测试类实例。
     */
    private ParserTest()
    {
    }

    /**
     * 运行全部命令解析测试。
     */
    static void run()
    {
        Parser parser = new Parser();

        Command go = parser.parse("  go   east   ignored  ");
        TestSupport.check(!go.isUnknown(), "go 应该是合法命令");
        TestSupport.equal("go", go.getCommandWord(), "命令词应为 go");
        TestSupport.equal("east", go.getSecondWord(), "第二个单词应为 east");
        TestSupport.check(go.hasSecondWord(), "go east 应包含第二个单词");

        Command look = parser.parse("look");
        TestSupport.equal("look", look.getCommandWord(), "look 应被正确解析");
        TestSupport.check(!look.hasSecondWord(), "look 不应包含第二个单词");

        Command take = parser.parse("take cookie");
        TestSupport.equal("take", take.getCommandWord(), "take 应被正确解析");
        TestSupport.equal("cookie", take.getSecondWord(), "take 的参数应为 cookie");

        Command unknown = parser.parse("dance wildly");
        TestSupport.check(unknown.isUnknown(), "未知命令词应被识别为未知命令");

        Command empty = parser.parse("    ");
        TestSupport.check(empty.isUnknown(), "空白输入应生成未知命令");

        String commands = parser.getCommandList();
        TestSupport.check(commands.contains("look"), "命令列表应包含 look");
        TestSupport.check(commands.contains("take"), "命令列表应包含 take");
        TestSupport.check(commands.contains("drop"), "命令列表应包含 drop");
        TestSupport.check(commands.contains("items"), "命令列表应包含 items");
        TestSupport.check(commands.contains("eat"), "命令列表应包含 eat");
        TestSupport.check(commands.contains("back"), "命令列表应包含 back");
    }
}