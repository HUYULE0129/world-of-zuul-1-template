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
     * 从控制台读取一行用户输入，并将其解析为命令。
     *
     * <p>方法先输出提示符，然后读取用户输入的下一行。
     * 输入会被拆分为单词，最多使用前两个单词：
     * 第一个单词作为命令词，第二个单词作为可选的附加参数。
     * 如果第一个单词不是合法命令，则返回未知命令。</p>
     *
     * @return 解析得到的命令；输入为空或命令词无法识别时为未知命令
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        // 输出命令提示符，提示用户在控制台输入命令。
        System.out.print("> ");

        // 读取用户输入的完整一行内容。
        inputLine = reader.nextLine();

        // 使用 Scanner 按空白字符将输入内容拆分为单词。
        Scanner tokenizer = new Scanner(inputLine);

        // 依次取出最多两个单词，其余内容不参与当前命令解析。
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        // 只有第一个单词是合法命令时，才将它作为命令词保存。
        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            // 未知命令的命令词为 null，第二个单词不参与命令识别。
            return new Command(null, word2);
        }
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
