package cn.edu.whut.sept.zuul;

/**
 * 表示从用户输入中解析得到的一条命令。
 *
 * <p>Command 对象保存命令词和可选的第二个单词。它只封装解析后的命令信息，
 * 不负责判断业务操作是否成功，也不负责执行命令。</p>
 */
public class Command
{
    /**
     * 命令词，例如 go、help 或 quit。
     * 当用户输入的命令无法识别时，该值为 null。
     */
    private String commandWord;

    /**
     * 命令的第二个单词，通常作为附加参数。
     * 例如 go east 中的 east。没有附加参数时该值为 null。
     */
    private String secondWord;

    /**
     * 创建一个命令对象。
     *
     * @param firstWord 命令词；命令无法识别时可以为 null
     * @param secondWord 可选的第二个单词；没有附加参数时可以为 null
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 返回该命令的命令词。
     *
     * @return 命令词；如果命令未知则返回 null
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 返回该命令的第二个单词。
     *
     * @return 第二个单词；如果用户没有输入附加参数则返回 null
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断该命令是否为未知命令。
     *
     * @return 当命令词为 null 时返回 true，否则返回 false
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断该命令是否带有第二个单词。
     *
     * @return 当第二个单词不为 null 时返回 true，否则返回 false
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
