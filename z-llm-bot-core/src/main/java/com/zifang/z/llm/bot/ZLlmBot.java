package com.zifang.z.llm.bot;

import com.zifang.z.llm.bot.cli.AgentOptions;
import com.zifang.z.llm.bot.cli.ChatCommand;
import com.zifang.z.llm.bot.cli.GatewayCommand;
import com.zifang.z.llm.bot.cli.McpCommand;
import com.zifang.z.llm.bot.cli.PairCommand;
import com.zifang.z.llm.bot.cli.ReplCommand;
import com.zifang.z.llm.bot.cli.SendCommand;
import com.zifang.z.llm.bot.cli.ServeCommand;
import com.zifang.z.llm.bot.cli.SessionsCommand;
import com.zifang.z.llm.bot.cli.StatusCommand;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Mixin;
import picocli.CommandLine.Parameters;

import java.util.concurrent.Callable;

/**
 * z-llm-bot CLI — 本地 ReAct agent（z-agent-kernel provider + 内置工具 + 沙箱）。
 *
 * <pre>
 *   z-llm-bot "你好"                    单轮对话（等价于 chat 子命令）
 *   z-llm-bot                           进入终端 TUI
 *   z-llm-bot chat -v "读一下 README"    单轮 + 工具过程打到 stderr
 *   z-llm-bot repl                       终端 TUI（/status /sessions /confirm …）
 *   z-llm-bot serve --port 8080          HTTP + SSE + web 控制台（单通道）
 *   z-llm-bot gateway --webhook-port 8090 多通道常驻（HTTP + Webhook，可选 pairing）
 *   z-llm-bot status                     打印生效配置
 *   z-llm-bot send webhook <conv> <text> 脚本化外发到 channel
 *   z-llm-bot pair <8位码>                消费 gateway 发出的配对码
 *   z-llm-bot mcp serve                  反向：把 z-llm-bot 当 MCP server（stdio，只读会话/消息）
 * </pre>
 *
 * <p>模型 / key 默认取<b>当前 profile</b>（{@code -Dz.llm.bot.home} &gt; {@code ZLLM_BOT_HOME} &gt;
 * {@code ~/.z-llm-bot}）下的 {@code config.properties}，命令行选项只做覆盖。</p>
 */
@Command(name = "z-llm-bot", mixinStandardHelpOptions = true, version = BuildInfo.CLI_VERSION,
        subcommands = {ChatCommand.class, ReplCommand.class, ServeCommand.class, GatewayCommand.class,
                StatusCommand.class, SessionsCommand.class, SendCommand.class, PairCommand.class,
                McpCommand.class, com.zifang.z.llm.bot.cli.AcpCommand.class},
        description = "本地 agent 应用（ReAct + 工具 + 沙箱 + 会话）")
public class ZLlmBot implements Callable<Integer> {

    @Mixin
    AgentOptions options = new AgentOptions();

    @Parameters(arity = "0..1", paramLabel = "PROMPT", description = "直接提问（省略则进入 repl）")
    String prompt;

    public static void main(String[] args) {
        System.exit(new CommandLine(new ZLlmBot()).execute(args));
    }

    @Override
    public Integer call() throws Exception {
        if (prompt == null || prompt.trim().isEmpty()) {
            ReplCommand repl = new ReplCommand();
            repl.options = options;
            return repl.call();
        }
        ChatCommand chat = new ChatCommand();
        chat.options = options;
        chat.prompt = prompt;
        return chat.call();
    }
}
