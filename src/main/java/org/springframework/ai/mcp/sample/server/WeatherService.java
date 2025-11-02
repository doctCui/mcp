/*
* Copyright 2024 - 2024 the original author or authors.
*
* Licensed under the Apache License, Version 2.0 (the "License");
* you may not use this file except in compliance with the License.
* You may obtain a copy of the License at
*
* https://www.apache.org/licenses/LICENSE-2.0
*
* Unless required by applicable law or agreed to in writing, software
* distributed under the License is distributed on an "AS IS" BASIS,
* WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
* See the License for the specific language governing permissions and
* limitations under the License.
*/
package org.springframework.ai.mcp.sample.server;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.slf4j.MDC;

@Service
public class WeatherService implements ToolService{

	@Tool(description = "查询天气")
	public String getWeatherForecastByLocation(@ToolParam(required = false) String location) {
		String corrId = MDC.get("corrId");
		String corr = (corrId != null && !corrId.isBlank()) ? (" [corrId=" + corrId + "]") : "";
		return location + "今天气温21度，下午会有雷阵雨，注意保温" + corr;
	}

}