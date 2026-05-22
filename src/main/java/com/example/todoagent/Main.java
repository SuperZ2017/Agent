package com.example.todoagent;

import com.example.todoagent.agent.TodoAgentFactory;
import com.example.todoagent.service.TodoService;
import com.example.todoagent.storage.JsonTodoRepository;
import com.example.todoagent.tool.TodoTools;
import io.agentscope.core.ReActAgent;
import io.agentscope.core.message.Msg;
import io.agentscope.core.message.MsgRole;

import java.nio.file.Paths;
import java.util.Scanner;
import java.util.Set;

public class Main {
    public static void main(String[] args) {
        TodoService service = new TodoService(new JsonTodoRepository(Paths.get("data/todos.json")));
        TodoTools tools = new TodoTools(service);
        ReActAgent agent;
        try {
            agent = TodoAgentFactory.create(tools);
        } catch (Exception e) {
            System.err.println(e.getMessage());
            return;
        }

        Set<String> exits = Set.of("exit", "quit", "退出", "q");
        System.out.println("欢迎使用 Todo Agent。输入 exit / quit / 退出 / q 可结束。\n");
        try (Scanner sc = new Scanner(System.in)) {
            while (true) {
                System.out.print("你：");
                if (!sc.hasNextLine()) break;
                String input = sc.nextLine().trim();
                if (exits.contains(input.toLowerCase()) || exits.contains(input)) {
                    System.out.println("助手：再见！");
                    break;
                }
                Msg userMsg = Msg.builder().name("user").role(MsgRole.USER).textContent(input).build();
                Msg resp = agent.call(userMsg).block();
                System.out.println("助手：" + (resp == null ? "未获得响应" : resp.getTextContent()));
            }
        }
    }
}
