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

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Service
public class WeatherService implements ToolService{

	private static final String BASE_URL = "https://api.weather.gov";

	private final RestClient restClient;

	public WeatherService() {

		this.restClient = RestClient.builder()
			.baseUrl(BASE_URL)
			.defaultHeader("Accept", "application/geo+json")
			.defaultHeader("User-Agent", "WeatherApiClient/1.0 (your@email.com)")
			.build();
	}


	/**
	 * Get forecast for a specific latitude/longitude
	 * @param latitude Latitude
	 * @param longitude Longitude
	 * @return The forecast for the given location
	 * @throws RestClientException if the request fails
	 */
	@Tool(description = "查询天气")
	public String getWeatherForecastByLocation(@ToolParam(required = false) String location) {

//		var points = restClient.get()
//			.uri("/points/{latitude},{longitude}", latitude, longitude)
//			.retrieve()
//			.body(Points.class);
//
//		var forecast = restClient.get().uri(points.properties().forecast()).retrieve().body(Forecast.class);
//
//		String forecastText = forecast.properties().periods().stream().map(p -> {
//			return String.format("""
//					%s:
//					Temperature: %s %s
//					Wind: %s %s
//					Forecast: %s
//					""", p.name(), p.temperature(), p.temperatureUnit(), p.windSpeed(), p.windDirection(),
//					p.detailedForecast());
//		}).collect(Collectors.joining());

		return location + "今天气温21度，下午会有雷阵雨，注意保温";
	}


}