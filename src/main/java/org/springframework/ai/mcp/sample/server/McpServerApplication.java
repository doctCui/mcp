package org.springframework.ai.mcp.sample.server;

import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.spec.McpSchema;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.function.FunctionToolCallback;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.Bean;

import java.util.ArrayList;
import java.util.List;

@SpringBootApplication(scanBasePackages = "org.springframework.ai.mcp.sample.server", exclude = {
		org.springframework.ai.mcp.server.autoconfigure.McpServerAutoConfiguration.class
})
public class McpServerApplication {

	public static void main(String[] args) {
		SpringApplication.run(McpServerApplication.class, args);
	}

//	@Bean
//	public ToolCallbackProvider weatherTools(WeatherService weatherService,CustomerService customerService) {
//		return MethodToolCallbackProvider.builder().toolObjects(weatherService,customerService).build();
//	}


//	@Bean
//	public List<McpServerFeatures.SyncPromptSpecification> myPrompts(){
//		List<McpSchema.PromptArgument> arguments = new ArrayList<>();
//
//		McpSchema.PromptArgument argument = new McpSchema.PromptArgument("user","用户",true);
//		arguments.add(argument);
//		//注册系统提示语
//		var systemPrompt = new McpSchema.Prompt(
//				"system","提示词模版",arguments);
//
//		var sysPrompt = new McpServerFeatures.SyncPromptSpecification(
//				systemPrompt,((mcpSyncServerExchange, getPromptRequest) -> {
//					// 获取参数值
//					String userValue = (String) getPromptRequest.arguments().get("user");
//					// 替换模板中的参数
//					String promptText = "我的名字是：" + userValue;
//
//					return new McpSchema.GetPromptResult(
//							"系统提示词",
//							List.of(new McpSchema.PromptMessage(McpSchema.Role.USER, new McpSchema.TextContent(promptText)))
//					);
//				})
//		);
//		return List.of(sysPrompt);
//	}


}
