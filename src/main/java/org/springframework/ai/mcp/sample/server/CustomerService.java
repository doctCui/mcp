package org.springframework.ai.mcp.sample.server;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.slf4j.MDC;

@Service
public class CustomerService implements ToolService{

	@Tool(description = "查询周边美食")
	public String getFoodByLocation(@ToolParam(required = false) String location) {
		String corrId = MDC.get("corrId");
		String corr = (corrId != null && !corrId.isBlank()) ? (" [corrId=" + corrId + "]") : "";
		return location + "周边有很多种美食，比如：烤鸭、烤鸡等" + corr;
	}
}
