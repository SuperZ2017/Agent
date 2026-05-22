# Todo Agent (AgentScope Java CLI)

## 项目简介
这是一个基于 **AgentScope Java + ReActAgent** 的命令行 Todo Agent MVP。用户可以用自然语言新增、查询、完成、删除待办事项，数据存储在本地 `data/todos.json`。

## 技术栈
- Java 21
- Maven
- AgentScope Java
- Jackson
- Lombok

## 环境变量配置（阿里云 DashScope）
推荐使用以下变量：

- `DASHSCOPE_API_KEY`（必填，优先）
- `LLM_API_KEY`（可作为兼容兜底）
- `LLM_PROVIDER`（可选，默认 `dashscope`）
- `LLM_MODEL`（可选，默认 `qwen-plus`）
- `LLM_BASE_URL`（可选，默认 `https://dashscope.aliyuncs.com/compatible-mode/v1`）

示例：

```bash
export DASHSCOPE_API_KEY=your_dashscope_api_key
export LLM_PROVIDER=dashscope
export LLM_MODEL=qwen-plus
export LLM_BASE_URL=https://dashscope.aliyuncs.com/compatible-mode/v1
```

缺少 API Key 时会提示：
`未检测到 DASHSCOPE_API_KEY（或 LLM_API_KEY），请先配置模型 API Key。`

## 启动方式
```bash
mvn clean package
mvn exec:java -Dexec.mainClass=com.example.todoagent.Main
```

## 支持的命令示例
- 帮我添加一个任务：明天下午 3 点和产品开会，优先级高
- 列出所有未完成任务
- 把产品开会这个任务标记完成
- 删除买咖啡这个任务
- 今天有哪些任务？
- 退出 / exit / quit / q

## 数据文件位置
- `data/todos.json`

## 当前限制
- 日期解析为规则实现，不保证覆盖所有中文表达。
- 仅支持单用户本地 JSON 存储。
- 删除操作暂不二次确认。
