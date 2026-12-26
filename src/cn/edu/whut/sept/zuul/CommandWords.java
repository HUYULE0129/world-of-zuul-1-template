package cn.edu.whut.sept.zuul;

/**
 * 管理 World of Zuul 中全部合法的命令词。
 *
 * <p>该类保存当前版本支持的命令，并负责判断一个输入单词是否为合法命令，
 * 以及将全部合法命令输出到控制台。</p>
 */
public class CommandWords
{
    /**
     * 保存当前版本支持的全部合法命令词。
     * 包括 go、quit、help、look、take、drop、items、eat 和 back。
     */
    private static final String[] validCommands = {
            "go", "quit", "help", "look", "take", "drop", "items", "eat", "back"
    };

    /**
     * 创建命令词管理对象。
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断给定字符串是否为游戏支持的合法命令。
     *
     * @param aString 待检查的命令词；传入 null 时返回 false
     * @return 当字符串与某个合法命令相同时返回 true，否则返回 false
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 返回包含全部合法命令词的文本。
     *
     * @return 以两个空格分隔的命令词文本
     */
    public String getCommandList()
    {
        return String.join("  ", validCommands);
    }

    /**
     * 将所有合法命令词输出到控制台。
     *
     * <p>该方法用于 help 命令的帮助信息，命令之间以两个空格分隔。</p>
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
