package com.example.todoagent.agent;

import com.example.todoagent.tool.TodoTools;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.memory.InMemoryMemory;
import io.agentscope.core.model.DashScopeChatModel;
import io.agentscope.core.tool.Toolkit;

public class TodoAgentFactory {
    public static ReActAgent create(TodoTools tools) {
        String apiKey = getenvAny("DASHSCOPE_API_KEY", "LLM_API_KEY");
        String modelName = getenvOrDefault("LLM_MODEL", "qwen-plus");
        String baseUrl = getenvOrDefault("LLM_BASE_URL", "https://dashscope.aliyuncs.com/compatible-mode/v1");

        var model = DashScopeChatModel.builder()
                .apiKey(apiKey)
                .modelName(modelName)
                .baseUrl(baseUrl)
                .stream(false)
                .build();

        Toolkit toolkit = new Toolkit();
        toolkit.registerTool(tools);

        return ReActAgent.builder()
                .name("TodoAgent")
                .sysPrompt("你是一个 Todo 管理助手，帮助用户用自然语言管理待办事项。"
                        + "你可以调用工具来新增、查询、完成、删除任务。"
                        + "新增调用 addTodo；查看调用 listTodos；完成调用 completeTodo；删除调用 deleteTodo。"
                        + "信息不完整时先追问。工具返回多候选时展示并让用户明确选择。"
                        + "回答简洁、中文、面向普通用户，不要编造任务状态。")
                .model(model)
                .toolkit(toolkit)
                .memory(new InMemoryMemory())
                .maxIters(8)
                .build();
    }

    private static String getenvAny(String... keys) {
        for (String key : keys) {
            String value = System.getenv(key);
            if (value != null && !value.isBlank()) {
                return value;
            }
        }
        throw new IllegalStateException("未检测到 DASHSCOPE_API_KEY（或 LLM_API_KEY），请先配置模型 API Key。");
    }

    private static String getenvOrDefault(String key, String defaultValue) {
        String value = System.getenv(key);
        return (value == null || value.isBlank()) ? defaultValue : value;
    }
}
