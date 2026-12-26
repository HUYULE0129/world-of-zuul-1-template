package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 读取用户输入并将其解析为命令对象。
 *
 * <p>Parser 从标准输入读取一整行文字，取出其中的前两个单词，
 * 再通过 CommandWords 判断第一个单词是否为合法命令。
 * 解析完成后返回一个 Command 对象，具体的命令处理不由本类负责。</p>
 */
public class Parser
{
    /**
     * 保存游戏支持的合法命令词，用于判断输入命令是否有效。
     */
    private CommandWords commands;

    /**
     * 用于从标准输入读取用户输入的一行文字。
     */
    private Scanner reader;

    /**
     * 创建解析器，并初始化命令词集合和标准输入读取器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 从控制台读取一行输入，并将其解析为命令。
     *
     * @return 解析得到的命令
     */
    public Command getCommand()
    {
        System.out.print("> ");
        return parse(reader.nextLine());
    }

    /**
     * 将一行文本解析为命令对象。
     *
     * <p>解析器只使用前两个单词。第一个单词必须属于合法命令，
     * 否则返回未知命令。</p>
     *
     * @param inputLine 待解析的用户输入
     * @return 解析得到的命令
     */
    public Command parse(String inputLine)
    {
        String word1 = null;
        String word2 = null;

        // 按空白字符拆分输入，依次取出最多两个单词。
        Scanner tokenizer = new Scanner(inputLine);

        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        // 只有第一个单词合法时，才将它作为命令词。
        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            // 未知命令的命令词为 null。
            return new Command(null, word2);
        }
    }

    /**
     * 返回全部合法命令词组成的文本。
     *
     * @return 命令词列表
     */
    public String getCommandList()
    {
        return commands.getCommandList();
    }

    /**
     * 将所有合法命令输出到控制台。
     *
     * <p>实际输出工作由 CommandWords.showAll() 完成，
     * 本方法负责调用它。</p>
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
