package org.springframework.ai.mcp.sample.server;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

@Service
public class CustomerService implements ToolService{



    @Tool(description = "查询周边美食")
    public String getFoodByLocation(@ToolParam(required = false) String location) {


        return location + "周边有很多种美食，比如：烤鸭、烤鸡等";
    }

}
