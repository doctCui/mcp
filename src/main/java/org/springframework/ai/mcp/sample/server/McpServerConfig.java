package org.springframework.ai.mcp.sample.server;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.server.McpServer;
import io.modelcontextprotocol.server.McpServerFeatures;
import io.modelcontextprotocol.server.McpSyncServer;
import io.modelcontextprotocol.server.McpSyncServerExchange;
import io.modelcontextprotocol.server.transport.WebFluxSseServerTransportProvider;
import io.modelcontextprotocol.spec.McpSchema;
import io.modelcontextprotocol.spec.McpServerTransportProvider;
import org.springframework.ai.mcp.McpToolUtils;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.beans.factory.annotation.Configurable;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.CollectionUtils;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.context.annotation.Primary;

import java.util.*;
import java.util.function.BiConsumer;

@Configuration
public class McpServerConfig {

    @Value("${mcp.auth.token}")
    private String authToken;


    @Bean
    public WebFluxSseServerTransportProvider customerTransportProvider(ObjectMapper objectMapper){

        return new WebFluxSseServerTransportProvider(objectMapper,"/customer/mcp/message","/customer/mcp/sse");

    }


    @Bean
    public WebFluxSseServerTransportProvider weatherTransportProvider(ObjectMapper objectMapper){

        return new WebFluxSseServerTransportProvider(objectMapper,"/weather/mcp/message","/weather/mcp/sse");

    }

    @Bean
    public RouterFunction<ServerResponse> mvcMcpRouterFunction(ObjectProvider<List<WebFluxSseServerTransportProvider>> transportProviderList) {
        List<WebFluxSseServerTransportProvider> transportProviders = transportProviderList.getIfAvailable();
        if (CollectionUtils.isEmpty(transportProviders)) {
            return RouterFunctions.route().build(); // 返回空路由而不是null
        }
        // 使用 RouterFunctions.route() 组合多个路由
        RouterFunction<ServerResponse> combinedRouter = null;

        for (WebFluxSseServerTransportProvider transportProvider : transportProviders) {

            RouterFunction<ServerResponse> transportProviderRouterFunction = (RouterFunction<ServerResponse>) transportProvider.getRouterFunction();

            RouterFunction<ServerResponse> routerFunction = transportProviderRouterFunction
                    .filter((request, next) -> {
                        // 简单的 Bearer Token 校验（如未配置 token 则放行）
                        if (authToken != null && !authToken.isBlank()) {
                            String header = request.headers().firstHeader("Authorization");
                            if (header == null || !header.startsWith("Bearer ")) {
                                return ServerResponse.status(401).build();
                            }
                            String token = header.substring("Bearer ".length());
                            if (!authToken.equals(token)) {
                                return ServerResponse.status(401).build();
                            }
                        }
                        return next.handle(request);
                    });

            // 组合路由
            combinedRouter = (combinedRouter == null) ? routerFunction : combinedRouter.and(routerFunction);
        }
        return combinedRouter;
    }

    @Bean
    public McpSyncServer customerSyncServer(WebFluxSseServerTransportProvider customerTransportProvider,
                                            ObjectProvider<BiConsumer<McpSyncServerExchange, List<McpSchema.Root>>> rootsChangeConsumers,
                                            CustomerService customerService,
                                            List<McpServerFeatures.SyncPromptSpecification> myPrompts){

        return getMcpSyncServer("customer",myPrompts,customerTransportProvider,rootsChangeConsumers,customerService);

    }

    @Bean
    public McpSyncServer weatherSyncServer(WebFluxSseServerTransportProvider weatherTransportProvider,
                                            ObjectProvider<BiConsumer<McpSyncServerExchange, List<McpSchema.Root>>> rootsChangeConsumers,
                                            WeatherService weatherService,
                                            List<McpServerFeatures.SyncPromptSpecification> weatherPrompts){

        return getMcpSyncServer("weather",weatherPrompts,weatherTransportProvider,rootsChangeConsumers,weatherService);

    }


    private <T> McpSyncServer getMcpSyncServer(String name,
                                           List<McpServerFeatures.SyncPromptSpecification> promptSpecifications,
                                           McpServerTransportProvider serverTransportProvider,
                                           ObjectProvider<BiConsumer<McpSyncServerExchange, List<McpSchema.Root>>> rootsChangeConsumers,
                                           T toolService) {

        McpSchema.ServerCapabilities.Builder capabilitiesBuilder = McpSchema.ServerCapabilities.builder();

        MethodToolCallbackProvider build = MethodToolCallbackProvider.builder().toolObjects(toolService).build();

        McpSchema.Implementation serverInfo = new McpSchema.Implementation("mcp-server-"+name,"1.0.0");
        McpServer.SyncSpecification serverBuilder = McpServer.sync(serverTransportProvider).serverInfo(serverInfo);

        //添加tool
        List<McpServerFeatures.SyncToolSpecification> syncToolSpecifications = Arrays.stream(build.getToolCallbacks()).map(McpToolUtils::toSyncToolSpecification).toList();

        if (!CollectionUtils.isEmpty(syncToolSpecifications)) {
            serverBuilder.tools(syncToolSpecifications);
            capabilitiesBuilder.tools(true);
        }

        // 注册系统提示语
        //添加prompt
        if (Objects.nonNull(promptSpecifications)){
            serverBuilder.prompts(promptSpecifications);
            capabilitiesBuilder.prompts(true);
        }else {
            serverBuilder.prompts(Collections.emptyList());
            capabilitiesBuilder.prompts(false);
        }

        rootsChangeConsumers.ifAvailable(consumer -> {
            serverBuilder.rootsChangeHandler((exchange, roots) -> {
                consumer.accept(exchange, roots);
            });
        });

        serverBuilder.capabilities(capabilitiesBuilder.build());

        return serverBuilder.build();
    }


	@Bean
	public List<McpServerFeatures.SyncPromptSpecification> myPrompts(){
		List<McpSchema.PromptArgument> arguments = new ArrayList<>();

		McpSchema.PromptArgument argument = new McpSchema.PromptArgument("user","用户",true);
		arguments.add(argument);
		//注册系统提示语
		var systemPrompt = new McpSchema.Prompt(
				"customer","提示词模版",arguments);

		var sysPrompt = new McpServerFeatures.SyncPromptSpecification(
				systemPrompt,((mcpSyncServerExchange, getPromptRequest) -> {
					// 获取参数值
					String userValue = (String) getPromptRequest.arguments().get("user");
					// 替换模板中的参数
					String promptText = "我的名字是：" + userValue;

					return new McpSchema.GetPromptResult(
							"系统提示词",
							List.of(new McpSchema.PromptMessage(McpSchema.Role.USER, new McpSchema.TextContent(promptText)))
					);
				})
		);
		return List.of(sysPrompt);
	}

    @Bean
    public List<McpServerFeatures.SyncPromptSpecification> weatherPrompts(){
        List<McpSchema.PromptArgument> arguments = new ArrayList<>();

        McpSchema.PromptArgument argument = new McpSchema.PromptArgument("user","用户",true);
        arguments.add(argument);
        //注册系统提示语
        var systemPrompt = new McpSchema.Prompt(
                "weather","提示词模版",arguments);

        var sysPrompt = new McpServerFeatures.SyncPromptSpecification(
                systemPrompt,((mcpSyncServerExchange, getPromptRequest) -> {
            // 获取参数值
            String userValue = (String) getPromptRequest.arguments().get("user");
            // 替换模板中的参数
            String promptText = "我的名字是：" + userValue;

            return new McpSchema.GetPromptResult(
                    "系统提示词",
                    List.of(new McpSchema.PromptMessage(McpSchema.Role.USER, new McpSchema.TextContent(promptText)))
            );
        })
        );
        return List.of(sysPrompt);
    }

}
